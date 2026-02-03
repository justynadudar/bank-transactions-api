package com.example.banktransactions.dto;

import lombok.Builder;
import java.util.List;

@Builder
public record ImportResponse(
        String importId,
        String fileName,
        int totalRows,
        int successfulRows,
        int failedRows,
        List<String> errorDetails,
        String message
) {
}