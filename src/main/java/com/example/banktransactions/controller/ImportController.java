package com.example.banktransactions.controller;

import com.example.banktransactions.dto.ImportResponse;
import com.example.banktransactions.service.TransactionImportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/imports")
@RequiredArgsConstructor
@Tag(name = "Import", description = "Transaction import operations")
@SecurityRequirement(name = "basicAuth")
public class ImportController {

    private final TransactionImportService importService;


    @Operation(summary = "Post transactions",
               description = "Import transactions from CSV file")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved import details"),
            @ApiResponse(responseCode = "400", description = "Bad Request"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - check credentials"),
            @ApiResponse(responseCode = "415", description = "Unsupported Media Type - only multipart/form-data is allowed"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ImportResponse> importTransactions(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) Character separator) {
        ImportResponse response = importService.importTransactions(file, separator);

        return ResponseEntity.ok(response);
    }


    @Operation(summary = "Get import details",
               description = "Check the specific import details")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved import details"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - check credentials"),
            @ApiResponse(responseCode = "404", description = "Import not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/{importId}")
    public ResponseEntity<ImportResponse> getImportDetails(@PathVariable String importId) {
        ImportResponse response = importService.getImportDetails(importId);
        return ResponseEntity.ok(response);
    }
}