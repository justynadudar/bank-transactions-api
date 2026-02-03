package com.example.banktransactions.repository;

import com.example.banktransactions.model.ImportLog;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ImportLogRepository extends MongoRepository<ImportLog, String> {
}
