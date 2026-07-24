package com.replan.web.service;

import com.replan.web.dto.response.HistoryItemResponse;
import com.replan.web.dto.response.PagedResponse;
import com.replan.web.model.LoanCase;
import com.replan.web.model.enums.CaseStatus;
import com.replan.web.model.enums.DecisionType;
import com.replan.web.repository.LoanCaseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HistoryService {

    private final LoanCaseRepository caseRepository;

    private static final List<CaseStatus> HISTORY_STATUSES = List.of(
            CaseStatus.APPROVED, CaseStatus.REJECTED);

    @Transactional(readOnly = true)
    public PagedResponse<HistoryItemResponse> listHistory(
            String search, String decisionType, int page, int pageSize) {

        DecisionType decisionTypeEnum = decisionType != null && !decisionType.isBlank()
                ? DecisionType.valueOf(decisionType.toUpperCase()) : null;

        String searchParam = (search != null && !search.isBlank())
                ? "%" + search.trim().toLowerCase() + "%" : null;

        Page<LoanCase> result = caseRepository.findHistoryCases(
                HISTORY_STATUSES,
                searchParam,
                decisionTypeEnum,
                PageRequest.of(page - 1, pageSize));

        return PagedResponse.of(result, HistoryItemResponse::from);
    }
}
