package com.example.banktransactions.service;

import com.example.banktransactions.dto.StatisticsReport;
import com.example.banktransactions.model.Transaction;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final MongoTemplate mongoTemplate;

    public StatisticsReport getReport(String iban, String category, Integer year, Integer month) {
        final Query query = new Query();

        if (iban != null) {
            query.addCriteria(Criteria.where("iban").is(iban));
        }

        if (category != null) {
            query.addCriteria(Criteria.where("category").is(category.toUpperCase()));
        }

        if (year != null && month != null) {
            final LocalDate start = LocalDate.of(year, month, 1);
            final LocalDate end = start.plusMonths(1).minusDays(1);
            query.addCriteria(Criteria.where("transactionDate").gte(start).lte(end));
        }

        final List<Transaction> transactions = mongoTemplate.find(query, Transaction.class);

        final BigDecimal totalAmount = transactions.stream()
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        final long count = transactions.size();

        return new StatisticsReport(
                new StatisticsReport.Summary(totalAmount, count),
                transactions
        );
    }
}
