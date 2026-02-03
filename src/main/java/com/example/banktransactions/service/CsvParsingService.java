package com.example.banktransactions.service;

import com.example.banktransactions.dto.CsvParseResult;
import com.example.banktransactions.dto.TransactionCsvDto;
import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;
import com.opencsv.bean.HeaderColumnNameMappingStrategy;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.Comparator;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class CsvParsingService {
    private static final char DEFAULT_SEPARATOR = ',';
    private static final List<Character> POSSIBLE_SEPARATORS = List.of(',', ';', '\t');

    private final Validator validator;

    public CsvParseResult parse(MultipartFile file, Character userSelectedSeparator) throws IOException {
        final char finalSeparator = resolveSeparator(file, userSelectedSeparator);

        final HeaderColumnNameMappingStrategy<TransactionCsvDto> strategy = new HeaderColumnNameMappingStrategy<>();
        strategy.setType(TransactionCsvDto.class);

        try (Reader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {

            final CsvToBean<TransactionCsvDto> csvToBean = new CsvToBeanBuilder<TransactionCsvDto>(reader)
                    .withMappingStrategy(strategy)
                    .withSeparator(finalSeparator)
                    .withThrowExceptions(false)
                    .withVerifier(new TransactionValidator(validator))
                    .build();

            final List<TransactionCsvDto> validDTOs = csvToBean.parse();

            final List<String> errorDetails = csvToBean.getCapturedExceptions().stream()
                    .map(ex -> {
                        final String message = ex.getMessage() == null && ex.getCause() != null ? ex.getCause()
                                .getMessage() : ex.getMessage();

                        return "Row " + ex.getLineNumber() + " error: " + message;
                    })
                    .toList();

            return new CsvParseResult(validDTOs, errorDetails);
        }
    }

    private char resolveSeparator(MultipartFile file, Character userSelectedSeparator) {
        final char detectedSeparator = detectSeparator(file);

        if (userSelectedSeparator != null && userSelectedSeparator != detectedSeparator) {
            log.warn("User selected '{}', but detected '{}'. Using detected separator.",
                     userSelectedSeparator, detectedSeparator);
            return detectedSeparator;
        } else {
            return (userSelectedSeparator != null) ? userSelectedSeparator : detectedSeparator;
        }
    }

    private char detectSeparator(MultipartFile file) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            final String header = reader.readLine();
            if (header == null) {
                return DEFAULT_SEPARATOR;
            }

            return POSSIBLE_SEPARATORS.stream()
                    .max(Comparator.comparingLong(sep -> countOccurrences(header, sep)))
                    .filter(sep -> countOccurrences(header, sep) > 0)
                    .orElse(DEFAULT_SEPARATOR);

        } catch (IOException e) {
            log.error("Could not read file for separator detection", e);
            return DEFAULT_SEPARATOR;
        }
    }

    private long countOccurrences(String text, char character) {
        return text.chars().filter(ch -> ch == character).count();
    }

}

