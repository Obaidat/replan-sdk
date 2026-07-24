package com.replan.mobile.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.replan.ai.dto.request.*;
import com.replan.ai.dto.response.AIResponse;
import com.replan.ai.model.RestructuringScenario;
import com.replan.ai.service.AIService;
import com.replan.common.ReferenceNumberGenerator;
import com.replan.mobile.dto.request.RequestRestructureRequest;
import com.replan.mobile.dto.response.*;
import com.replan.mobile.exception.MobileConflictException;
import com.replan.mobile.exception.MobileForbiddenException;
import com.replan.mobile.util.LoanDisplayNames;
import com.replan.mobile.util.MobileConstants;
import com.replan.mobile.util.MobileStatusMapper;
import com.replan.mobile.util.RestructuringTypeParser;
import com.replan.common.ResourceNotFoundException;
import com.replan.cases.*;
import com.replan.customer.*;
import com.replan.loan.*;
import com.replan.employee.*;
import com.replan.cases.enums.CaseStatus;
import com.replan.cases.enums.HardshipType;
import com.replan.cases.enums.RestructuringType;
import com.replan.cases.repository.LoanCaseRepository;
import com.replan.loan.repository.LoanRepository;
import com.replan.loan.service.LoanEligibilityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

/**
 * A customer self-service "restructuring request" (BACKEND_REQUIREMENTS.md
 * Features 4/6/7/8/9) IS a {@link LoanCase} — see CaseStatus and its ACTIVE
 * /CANCELLABLE groupings. This reuses the exact same committee workflow
 * (CaseService, Decision, RestructuringOrder) rather than modelling a
 * parallel "request" entity, so a case opened from the mobile app and one
 * opened by an officer are indistinguishable to the committee side.
 */
@Service
@RequiredArgsConstructor
public class MobileRestructuringService {

    private static final String REFERENCE_PREFIX = "LR";

    private final LoanRepository loanRepository;
    private final LoanCaseRepository caseRepository;
    private final LoanEligibilityService eligibilityService;
    private final ReferenceNumberGenerator referenceNumberGenerator;
    private final AIService aiService;
    private final ObjectMapper objectMapper;

    @Transactional
    public RequestRestructureResponse submitRequest(Customer customer, RequestRestructureRequest request) throws Exception {

        Loan loan = loanRepository.findById(request.getLoanId())
                .orElseThrow(() -> new ResourceNotFoundException("Loan", request.getLoanId()));

        if (!loan.getCustomer().getId().equals(customer.getId())) {
            throw new MobileForbiddenException("This loan does not belong to the authenticated customer.");
        }

        if (!eligibilityService.isEligibleForRestructuring(loan)) {
            throw new MobileConflictException(
                    "This loan is not currently eligible for restructuring (already under review or inactive).");
        }

        RestructuringType restructuringType = RestructuringTypeParser.parse(request.getRestructuringType());

        LoanCase loanCase = LoanCase.builder()
                .applicationNumber(referenceNumberGenerator.temporary())
                .customer(customer)
                .loan(loan)
                .status(CaseStatus.SUBMITTED)
                .priority(com.replan.cases.enums.CasePriority.MEDIUM)
                .restructuringType(restructuringType)
                .build();

        caseRepository.save(loanCase);

        loanCase.setApplicationNumber(referenceNumberGenerator.forId(REFERENCE_PREFIX, loanCase.getId()));
        eligibilityService.syncFromCaseStatus(loan, loanCase.getStatus());

        RestructuringOrder order = RestructuringOrder.builder()
                .loanCase(loanCase)
                .requestedInstallment(loan.getCurrentInstallment())
                .currentTermMonths(loan.getTermMonths())
                .requestedTermMonths(loan.getTermMonths())
                .restructureType(restructuringType.name())
                .hardshipType(HardshipType.OTHER)
                .reasonText(request.getReasonOfRestructure().trim())
                .build();

        loanCase.setRestructuringOrder(order);
        caseRepository.save(loanCase);

        CustomerDto customerDto = CustomerDto.builder()
                .id(customer.getId())
                .name(customer.getFullName())
                .nationalId(customer.getNationalId())
                .birthDate(customer.getBirthDate())
                .employer(customer.getEmployer())
                .monthlySalary(customer.getMonthlySalary())
                .netSalary(customer.getNetSalary())
                .email(customer.getEmail())
                .phone(customer.getPhone())
                .build();

        LoanDto loanDto = LoanDto.builder()
                .id(loan.getId())
                .accountNumber(loan.getAccountNumber())
                .loanType(loan.getLoanType())
                .originalAmount(loan.getOriginalAmount())
                .remainingBalance(loan.getRemainingBalance())
                .currentInstallment(loan.getCurrentInstallment())
                .interestRate(loan.getInterestRate())
                .termMonths(loan.getTermMonths())
                .loanStartDate(loan.getStartDate())
                .loanMaturityDate(loan.getMaturityDate())
                .loanStatus(loan.getStatus().name())
                .build();

        RestructuringRequestDto restructuring = RestructuringRequestDto.builder()
                .reason(order.getReasonText())
                .type(order.getRestructureType())
                .build();

        DocumentDto document = DocumentDto.builder()
                .type("SALARY_STATEMENT")
                .file("/home/a3baidat/Desktop/Data_Ai/Salary_Statement/mock_data_test_case_7_manager.pdf")
                .build();

        AIRequest aiRequest = AIRequest.builder()
                .id(loanCase.getId())
                .applicationNumber(loanCase.getApplicationNumber())
                .status(loanCase.getStatus().name())
                .priority(loanCase.getPriority() != null ? loanCase.getPriority().name() : null)
                .createdAt(loanCase.getCreatedAt())
                .updatedAt(loanCase.getUpdatedAt())
                .customer(customerDto)
                .loan(loanDto)
                .restructuringRequest(restructuring)
                .documents(List.of(document))
                .build();

        System.out.println("\n================ AI REQUEST ================\n");
        System.out.println(
                objectMapper.writerWithDefaultPrettyPrinter()
                        .writeValueAsString(aiRequest)
        );

        try {

            AIResponse response = aiService.process(aiRequest);

            System.out.println("\n================ AI RESPONSE ================\n");
            System.out.println(
                    objectMapper.writerWithDefaultPrettyPrinter()
                            .writeValueAsString(response)
            );

        } catch (org.springframework.web.client.HttpStatusCodeException ex) {

            System.err.println("\n================ AI ERROR ================\n");
            System.err.println("Status: " + ex.getStatusCode());
            System.err.println("Response Body:");
            System.err.println(ex.getResponseBodyAsString());

            throw ex;

        } catch (Exception ex) {

            ex.printStackTrace();
            throw ex;
        }

        return RequestRestructureResponse.builder()
                .requestId(loanCase.getApplicationNumber())
                .status(MobileStatusMapper.applicationStatus(loanCase.getStatus()))
                .submittedAt(toUtc(loanCase.getCreatedAt()))
                .estimatedReviewTime(MobileConstants.ESTIMATED_REVIEW_TIME)
                .nextStepMessage("Our loan specialists will review your request and notify you if "
                        + "additional information is required.")
                .build();
    }

    @Transactional(readOnly = true)
    public TrackRequestResponse trackRequest(Customer customer, String requestId) {
        LoanCase loanCase = findOwnedCase(customer, requestId);
        CaseStatus status = loanCase.getStatus();
        LocalDate submittedDate = loanCase.getCreatedAt().toLocalDate();
        boolean decided = status == CaseStatus.APPROVED || status == CaseStatus.REJECTED
                || status == CaseStatus.CANCELLED;

        return TrackRequestResponse.builder()
                .loanName(LoanDisplayNames.of(loanCase.getLoan()))
                .applicationStatus(MobileStatusMapper.applicationStatus(status))
                .applicationReference(loanCase.getApplicationNumber())
                .submittedDate(submittedDate)
                .estimatedCompletion(MobileConstants.ESTIMATED_REVIEW_TIME)
                .timeline(buildTimeline(status, submittedDate, decided))
                .latestUpdate(LatestUpdateResponse.builder()
                        .message(latestUpdateMessage(status))
                        .lastUpdatedAt(toUtc(loanCase.getUpdatedAt()))
                        .build())
                .whatsNext(List.of(
                        "Our team reviews your submitted information.",
                        "Additional documents may be requested if needed.",
                        "You'll receive a notification once a decision has been made."))
                .build();
    }

    @Transactional
    public CancelRestructureResponse cancelRequest(Customer customer, String requestId) {
        LoanCase loanCase = findOwnedCase(customer, requestId);
        if (!CaseStatus.CANCELLABLE.contains(loanCase.getStatus())) {
            throw new MobileConflictException(
                    "This request is not in a cancellable state (" + loanCase.getStatus() + ").");
        }

        loanCase.setStatus(CaseStatus.CANCELLED);
        caseRepository.save(loanCase);
        eligibilityService.syncFromCaseStatus(loanCase.getLoan(), CaseStatus.CANCELLED);

        return CancelRestructureResponse.builder()
                .applicationReference(loanCase.getApplicationNumber())
                .status(MobileStatusMapper.applicationStatus(loanCase.getStatus()))
                .cancellationDate(LocalDate.now())
                .build();
    }

    @Transactional
    public AdditionalInformationResponse submitAdditionalInformation(Customer customer, String requestId) {
        LoanCase loanCase = findOwnedCase(customer, requestId);
        if (loanCase.getStatus() != CaseStatus.NEED_MORE_INFORMATION) {
            throw new MobileConflictException(
                    "This request is not currently awaiting additional information.");
        }

        loanCase.setStatus(CaseStatus.UNDER_REVIEW);
        caseRepository.save(loanCase);

        return AdditionalInformationResponse.builder()
                .requestId(loanCase.getApplicationNumber())
                .status(MobileStatusMapper.applicationStatus(loanCase.getStatus()))
                .build();
    }

    @Transactional(readOnly = true)
    public RestructureResultResponse getResult(Customer customer, String requestId) {
        LoanCase loanCase = findOwnedCase(customer, requestId);
        CaseStatus status = loanCase.getStatus();
        if (status != CaseStatus.APPROVED && status != CaseStatus.REJECTED) {
            throw new MobileConflictException(
                    "This application has not been decided yet (" + status + ").");
        }

        Decision decision = loanCase.getDecision();
        if (decision == null) {
            // Shouldn't happen — submitDecision always creates one — but a
            // 409 is a safer failure mode than a 500/NPE here.
            throw new MobileConflictException("This application has not been decided yet.");
        }

        var builder = RestructureResultResponse.builder()
                .requestId(loanCase.getApplicationNumber())
                .status(MobileStatusMapper.applicationStatus(status))
                .decidedAt(toUtc(decision.getDecidedAt()));

        if (status == CaseStatus.APPROVED) {
            builder.approvedTerms(approvedTerms(loanCase, decision));
        } else {
            String reason = decision.getNotes() != null && !decision.getNotes().isBlank()
                    ? decision.getNotes()
                    : "Your current financial information does not meet the eligibility "
                            + "requirements for loan restructuring at this time.";
            builder.rejection(RejectionResponse.builder().reason(reason).build());
        }
        return builder.build();
    }

    private ApprovedTermsResponse approvedTerms(LoanCase loanCase, Decision decision) {
        RestructuringScenario scenario = decision.getSelectedScenario();
        LocalDate effectiveDate = decision.getDecidedAt().toLocalDate();
        if (scenario != null) {
            return ApprovedTermsResponse.builder()
                    .monthlyPayment(scenario.getMonthlyInstallment())
                    .interestRate(loanCase.getLoan().getInterestRate())
                    .remainingTermMonths(scenario.getLoanDurationMonths())
                    .effectiveDate(effectiveDate)
                    .currency(MobileConstants.CURRENCY)
                    .build();
        }
        // No scenario was selected on the decision — fall back to the
        // case's restructuring order so the (required) approvedTerms block
        // is still fully populated.
        RestructuringOrder order = loanCase.getRestructuringOrder();
        return ApprovedTermsResponse.builder()
                .monthlyPayment(order != null ? order.getRequestedInstallment() : loanCase.getLoan().getCurrentInstallment())
                .interestRate(loanCase.getLoan().getInterestRate())
                .remainingTermMonths(order != null ? order.getRequestedTermMonths() : loanCase.getLoan().getTermMonths())
                .effectiveDate(effectiveDate)
                .currency(MobileConstants.CURRENCY)
                .build();
    }

    private LoanCase findOwnedCase(Customer customer, String requestId) {
        LoanCase loanCase = caseRepository.findByApplicationNumber(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Restructuring request " + requestId));
        if (!loanCase.getCustomer().getId().equals(customer.getId())) {
            throw new MobileForbiddenException("This request does not belong to the authenticated customer.");
        }
        return loanCase;
    }

    private List<TimelineStepResponse> buildTimeline(CaseStatus status, LocalDate submittedDate, boolean decided) {
        boolean underReviewStarted = status != CaseStatus.SUBMITTED;

        TimelineStepResponse submitted = TimelineStepResponse.builder()
                .title("Request Submitted").status("completed").date(submittedDate).build();

        TimelineStepResponse review = TimelineStepResponse.builder()
                .title("Under Review")
                .status(decided ? "completed" : underReviewStarted ? "current" : "upcoming")
                .description(decided || !underReviewStarted ? null
                        : "Your restructuring request is currently being reviewed by our loan specialists.")
                .build();

        TimelineStepResponse decisionPending = TimelineStepResponse.builder()
                .title("Decision Pending")
                .status(decided ? "completed" : "upcoming")
                .description(decided ? null : "We'll notify you once a final decision has been made.")
                .build();

        return List.of(submitted, review, decisionPending);
    }

    private String latestUpdateMessage(CaseStatus status) {
        return switch (status) {
            case SUBMITTED -> "Your request has been received and is queued for review.";
            case UNDER_REVIEW -> "Your application is currently under review. No action is "
                    + "required from you at this time.";
            case NEED_MORE_INFORMATION -> "We need some additional information from you to "
                    + "continue processing your request.";
            case APPROVED -> "Your application has been approved.";
            case REJECTED -> "Your application has been rejected.";
            case CANCELLED -> "This request has been cancelled.";
        };
    }

    private OffsetDateTime toUtc(java.time.LocalDateTime dateTime) {
        return dateTime == null ? null : dateTime.atOffset(ZoneOffset.UTC);
    }
}
