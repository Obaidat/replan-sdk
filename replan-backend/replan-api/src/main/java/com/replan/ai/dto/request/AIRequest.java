package com.replan.ai.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Builder
@JsonInclude(JsonInclude.Include.ALWAYS)
public record AIRequest(

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        Long id,
        String applicationNumber,
        String status,
        String priority,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime createdAt,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime updatedAt,
        CustomerDto customer,
        LoanDto loan,
        RestructuringRequestDto restructuringRequest,
        List<DocumentDto> documents) {

    public AIRequest {
        documents = (documents == null)
                ? List.of()
                : Collections.unmodifiableList(new ArrayList<>(documents));
    }
}
