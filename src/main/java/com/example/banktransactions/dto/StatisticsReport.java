package com.example.banktransactions.dto;

import com.example.banktransactions.model.Transaction;
import java.math.BigDecimal;
import java.util.List;

public record StatisticsReport(
        Summary summary,
        List<Transaction> transactions
) {
    public record Summary(
            BigDecimal totalAmount,
            long count
    ) {
    }
}