package com.example.banktransactions.dto;

import com.opencsv.bean.CsvBindByName;
import com.opencsv.bean.CsvDate;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionCsvDto {

    @NotBlank(message = "IBAN cannot be empty")
    @Pattern(regexp = "^[A-Z]{2}\\d{2}[A-Z0-9]{11,30}$", message = "Invalid IBAN format")
    @CsvBindByName(column = "IBAN", required = true)
    private String iban;

    @NotNull(message = "Date is required")
    @CsvDate("yyyy-MM-dd")
    @CsvBindByName(column = "Date", required = true)
    private LocalDate date;

    @NotBlank(message = "Currency is required")
    @Size(min = 3, max = 3, message = "Currency must be 3 letters (ISO)")
    @CsvBindByName(column = "Currency", required = true)
    private String currency;

    @NotBlank(message = "Category is required")
    @CsvBindByName(column = "Category", required = true)
    private String category;

    @NotNull(message = "Amount is required")
    @CsvBindByName(column = "Amount", required = true)
    private BigDecimal amount;
}
