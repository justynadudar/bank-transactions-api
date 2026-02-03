package com.example.banktransactions.service;

import com.example.banktransactions.dto.CsvParseResult;
import com.example.banktransactions.dto.ImportResponse;
import com.example.banktransactions.dto.TransactionCsvDto;
import com.example.banktransactions.exception.ImportException;
import com.example.banktransactions.exception.InvalidImportException;
import com.example.banktransactions.exception.ResourceNotFoundException;
import com.example.banktransactions.model.ImportLog;
import com.example.banktransactions.model.Transaction;
import com.example.banktransactions.repository.ImportLogRepository;
import com.example.banktransactions.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionImportService {

    private final CsvParsingService csvParsingService;
    private final TransactionRepository transactionRepository;
    private final ImportLogRepository importLogRepository;

    public ImportResponse importTransactions(MultipartFile file, Character separator) {
        if (file.isEmpty()) {
            throw new InvalidImportException("Imported file is empty");
        }
        final String fileName = file.getOriginalFilename();
        final LocalDateTime now = LocalDateTime.now();

        try {
            final CsvParseResult parseResult = csvParsingService.parse(file, separator);

            final List<Transaction> transactions = parseResult.validTransactions().stream()
                    .map(dto -> mapToEntity(dto, now))
                    .toList();

            if (!transactions.isEmpty()) {
                transactionRepository.saveAll(transactions);
            }

            final ImportLog logEntry = ImportLog.builder()
                    .fileName(fileName)
                    .importedAt(now)
                    .totalRows(transactions.size() + parseResult.errors().size())
                    .successfulRows(transactions.size())
                    .failedRows(parseResult.errors().size())
                    .errorDetails(parseResult.errors())
                    .build();

            final ImportLog savedLog = importLogRepository.save(logEntry);

            return mapToResponse(savedLog);

        } catch (Exception e) {
            log.error("Critical import error", e);
            throw new ImportException(e.getMessage());
        }
    }

    private Transaction mapToEntity(TransactionCsvDto dto, LocalDateTime importTime) {
        return Transaction.builder()
                .iban(dto.getIban().replaceAll("\\s+", ""))
                .transactionDate(dto.getDate())
                .currency(dto.getCurrency().toUpperCase())
                .category(dto.getCategory().trim().toUpperCase())
                .amount(dto.getAmount())
                .createdAt(importTime)
                .build();
    }

    private ImportResponse mapToResponse(ImportLog logEntry) {
        return ImportResponse.builder()
                .importId(logEntry.getId())
                .fileName(logEntry.getFileName())
                .totalRows(logEntry.getTotalRows())
                .successfulRows(logEntry.getSuccessfulRows())
                .failedRows(logEntry.getFailedRows())
                .errorDetails(logEntry.getErrorDetails())
                .message("Import processed")
                .build();
    }


    public ImportResponse getImportDetails(String importId) {
        final ImportLog importLog = importLogRepository.findById(importId)
                .orElseThrow(() -> new ResourceNotFoundException("Import not found with ID: " + importId));

        return ImportResponse.builder()
                .importId(importLog.getId())
                .fileName(importLog.getFileName())
                .totalRows(importLog.getTotalRows())
                .successfulRows(importLog.getSuccessfulRows())
                .failedRows(importLog.getFailedRows())
                .errorDetails(importLog.getErrorDetails())
                .message(importLog.getErrorDetails().size() == 1 ? importLog.getErrorDetails()
                        .get(0) : "Import processed")
                .build();
    }
}