package com.example.banktransactions.controller;

import com.example.banktransactions.dto.StatisticsReport;
import com.example.banktransactions.service.StatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/statistics")
@RequiredArgsConstructor
@Tag(name = "Statistics", description = "Transaction statistics and aggregations")
public class StatisticsController {

    private final StatisticsService statisticsService;

    @Operation(
            summary = "Get transaction statistics and list",
            description = "Returns a summary (total amount, count) and a full list of transactions based on filters."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved statistics"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - check credentials"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping
    public ResponseEntity<StatisticsReport> getReport(
            @Parameter(description = "Filter by account IBAN") @RequestParam(required = false) String iban,
            @Parameter(description = "Filter by category (e.g. GROCERIES)") @RequestParam(required = false) String category,
            @Parameter(description = "Year (YYYY)") @RequestParam(required = false) Integer year,
            @Parameter(description = "Month (1-12)") @RequestParam(required = false) Integer month) {

        return ResponseEntity.ok(statisticsService.getReport(iban, category, year, month));
    }
}