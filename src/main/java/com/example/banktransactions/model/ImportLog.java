package com.example.banktransactions.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "import_logs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImportLog {

    @Id
    private String id;

    private String fileName;

    @CreatedDate
    private LocalDateTime importedAt;

    private int totalRows;

    private int successfulRows;

    private int failedRows;

    private List<String> errorDetails;
}