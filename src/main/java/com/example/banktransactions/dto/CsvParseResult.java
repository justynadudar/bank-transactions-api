package com.example.banktransactions.dto;

import java.util.List;

public record CsvParseResult(
        List<TransactionCsvDto> validTransactions,
        List<String> errors
) {
}
