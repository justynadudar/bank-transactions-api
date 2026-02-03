package com.example.banktransactions;

import com.example.banktransactions.dto.TransactionCsvDto;
import com.example.banktransactions.service.TransactionValidator;
import com.opencsv.exceptions.CsvConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransactionValidatorTest {

    private TransactionValidator transactionValidator;

    @BeforeEach
    void setUp() {
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
        transactionValidator = new TransactionValidator(validator);
    }

    @Test
    void shouldAcceptValidTransaction() throws Exception {
        TransactionCsvDto dto = createValidDto();
        assertTrue(transactionValidator.verifyBean(dto));
    }

    @ParameterizedTest(name = "Should throw exception for {1}")
    @MethodSource("provideInvalidTransactions")
    void shouldThrowExceptionForInvalidData(TransactionCsvDto invalidDto, String expectedMessagePart) {
        CsvConstraintViolationException exception = assertThrows(
                CsvConstraintViolationException.class,
                () -> transactionValidator.verifyBean(invalidDto)
        );

        assertTrue(exception.getMessage().contains(expectedMessagePart),
                   "Expected message to contain: " + expectedMessagePart + " but was: " + exception.getMessage());
    }

    private static Stream<Arguments> provideInvalidTransactions() {
        return Stream.of(
                Arguments.of(createValidDtoWith(d -> d.setIban("INVALID")), "Invalid IBAN format"),
                Arguments.of(createValidDtoWith(d -> d.setIban("")), "IBAN cannot be empty"),

                Arguments.of(createValidDtoWith(d -> d.setCurrency("PLNN")), "Currency must be 3 letters"),
                Arguments.of(createValidDtoWith(d -> d.setCurrency("")), "Currency is required"),

                Arguments.of(createValidDtoWith(d -> d.setAmount(null)), "Amount is required"),
                Arguments.of(createValidDtoWith(d -> d.setDate(null)), "Date is required"),
                Arguments.of(createValidDtoWith(d -> d.setCategory(" ")), "Category is required")
        );
    }

    private static TransactionCsvDto createValidDto() {
        return TransactionCsvDto.builder()
                .iban("PL12345678901234567890123456")
                .date(LocalDate.now())
                .currency("PLN")
                .category("FOOD")
                .amount(new BigDecimal("100.00"))
                .build();
    }

    private static TransactionCsvDto createValidDtoWith(java.util.function.Consumer<TransactionCsvDto> modifier) {
        TransactionCsvDto dto = createValidDto();
        modifier.accept(dto);
        return dto;
    }
}