package com.example.banktransactions;

import com.example.banktransactions.dto.CsvParseResult;
import com.example.banktransactions.service.CsvParsingService;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
class CsvParsingServiceTest {

    @Mock
    private Validator validator;

    private CsvParsingService csvParsingService;

    @BeforeEach
    void setUp() {
        csvParsingService = new CsvParsingService(validator);
    }

    @Test
    void shouldParseCorrectCsvWithCommas() throws IOException {
        String content = """
                         IBAN,Date,Currency,Category,Amount
                         PL123,2024-02-01,PLN,FOOD,100.00
                         PL456,2024-02-02,EUR,SALARY,2000.00
                         """;
        MockMultipartFile file = new MockMultipartFile("file", "test.csv", "text/csv", content.getBytes(StandardCharsets.UTF_8));

        CsvParseResult result = csvParsingService.parse(file, null);

        assertEquals(2, result.validTransactions().size());
        assertTrue(result.errors().isEmpty());
    }

    @Test
    void shouldAutoDetectSemicolonSeparator() throws IOException {
        String content = """
                         IBAN;Date;Currency;Category;Amount
                         PL123;2024-02-01;PLN;FOOD;100.00
                         """;
        MockMultipartFile file = new MockMultipartFile("file", "test.csv", "text/csv", content.getBytes(StandardCharsets.UTF_8));

        CsvParseResult result = csvParsingService.parse(file, null);

        assertEquals(1, result.validTransactions().size());
        assertEquals("PL123", result.validTransactions().get(0).getIban());
    }

    @Test
    void shouldCaptureErrorsForMalformedRows() throws IOException {
        String content = """
                         IBAN,Date,Currency,Category,Amount
                         PL123,2024-02-01,PLN,FOOD,100.00
                         WRONG_ROW,2024-02-02
                         """;
        MockMultipartFile file = new MockMultipartFile("file", "test.csv", "text/csv", content.getBytes(StandardCharsets.UTF_8));

        CsvParseResult result = csvParsingService.parse(file, ',');

        assertEquals(1, result.validTransactions().size());
        assertFalse(result.errors().isEmpty());
        assertTrue(result.errors().get(0).contains("Row 3"));
    }
}
