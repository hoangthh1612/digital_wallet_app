package com.ewallet.paymentgateway.infrastructure.client.dto;

import java.util.List;

/** Mirror lai cau truc org.springframework.data.domain.Page ma bank simulator tra ve cho GET /transactions */
public record TransactionPageResponse(
        List<TransactionResponse> content,
        int totalPages,
        long totalElements,
        int number,
        int size
) {}
