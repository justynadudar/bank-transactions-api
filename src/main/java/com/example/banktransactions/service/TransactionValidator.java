package com.example.banktransactions.service;

import com.example.banktransactions.dto.TransactionCsvDto;
import com.opencsv.bean.BeanVerifier;
import com.opencsv.exceptions.CsvConstraintViolationException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import java.util.Set;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class TransactionValidator implements BeanVerifier<TransactionCsvDto> {
    private final Validator validator;

    @Override
    public boolean verifyBean(TransactionCsvDto bean) throws CsvConstraintViolationException {
        final Set<ConstraintViolation<TransactionCsvDto>> violations = validator.validate(bean);

        if (!violations.isEmpty()) {
            final String msg = violations.stream()
                    .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                    .collect(Collectors.joining(", "));

            throw new CsvConstraintViolationException(msg);
        }
        return true;
    }
}
