package com.example.banktransactions;

import com.example.banktransactions.dto.CsvParseResult;
import com.example.banktransactions.dto.ImportResponse;
import com.example.banktransactions.dto.TransactionCsvDto;
import com.example.banktransactions.exception.ImportException;
import com.example.banktransactions.exception.InvalidImportException;
import com.example.banktransactions.exception.ResourceNotFoundException;
import com.example.banktransactions.model.ImportLog;
import com.example.banktransactions.repository.ImportLogRepository;
import com.example.banktransactions.repository.TransactionRepository;
import com.example.banktransactions.service.CsvParsingService;
import com.example.banktransactions.service.TransactionImportService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.anyList;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionImportServiceTest {

    @Mock
    private CsvParsingService csvParsingService;
    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private ImportLogRepository importLogRepository;

    @InjectMocks
    private TransactionImportService importService;

    @Test
    void shouldImportTransactionsSuccessfully() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "test.csv", "text/csv", "content".getBytes());

        TransactionCsvDto validDto = TransactionCsvDto.builder()
                .iban("PL123")
                .date(LocalDate.now())
                .currency("PLN")
                .category("FOOD")
                .amount(new BigDecimal("100"))
                .build();

        CsvParseResult parseResult = new CsvParseResult(
                List.of(validDto),
                List.of("Row 2 error: Invalid IBAN")
        );

        ImportLog savedLog = ImportLog.builder()
                .id("LOG_123")
                .fileName("test.csv")
                .totalRows(2)
                .successfulRows(1)
                .failedRows(1)
                .errorDetails(List.of("Row 2 error: Invalid IBAN"))
                .build();

        when(csvParsingService.parse(any(), any())).thenReturn(parseResult);
        when(importLogRepository.save(any(ImportLog.class))).thenReturn(savedLog);

        ImportResponse response = importService.importTransactions(file, ',');

        verify(transactionRepository, times(1)).saveAll(anyList());
        verify(importLogRepository, times(1)).save(any(ImportLog.class));

        assertEquals("LOG_123", response.importId());
        assertEquals(1, response.successfulRows());
        assertEquals(1, response.failedRows());
        assertEquals("Import processed", response.message());
    }

    @Test
    void shouldThrowInvalidImportExceptionWhenFileIsEmpty() {
        MockMultipartFile emptyFile = new MockMultipartFile("file", "", "text/csv", new byte[0]);

        assertThrows(InvalidImportException.class, () -> importService.importTransactions(emptyFile, ','));
    }

    @Test
    void shouldThrowImportExceptionOnParsingFailure() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "test.csv", "text/csv", "content".getBytes());
        when(csvParsingService.parse(any(), any())).thenThrow(new RuntimeException("IO Error"));

        ImportException ex = assertThrows(ImportException.class, () -> importService.importTransactions(file, ','));
        assertEquals("IO Error", ex.getMessage());
    }

    @Test
    void shouldReturnImportDetailsSuccessfully() {
        String importId = "ID_1";
        ImportLog log = ImportLog.builder()
                .id(importId)
                .fileName("test.csv")
                .errorDetails(List.of())
                .build();

        when(importLogRepository.findById(importId)).thenReturn(Optional.of(log));

        ImportResponse response = importService.getImportDetails(importId);

        assertEquals(importId, response.importId());
        assertEquals("Import processed", response.message());
    }

    @Test
    void shouldThrowResourceNotFoundExceptionWhenImportLogMissing() {
        when(importLogRepository.findById("MISSING")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> importService.getImportDetails("MISSING"));
    }
}
