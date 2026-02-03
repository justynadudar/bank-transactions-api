package com.example.banktransactions;

import com.example.banktransactions.dto.StatisticsReport;
import com.example.banktransactions.model.Transaction;
import com.example.banktransactions.service.StatisticsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StatisticsServiceTest {

    @Mock
    private MongoTemplate mongoTemplate;

    @InjectMocks
    private StatisticsService statisticsService;

    @Test
    void shouldReturnCorrectSummaryAndList() {
        Transaction t1 = Transaction.builder().amount(new BigDecimal("50.00")).currency("USD").build();
        Transaction t2 = Transaction.builder().amount(new BigDecimal("25.50")).currency("USD").build();

        when(mongoTemplate.find(any(Query.class), eq(Transaction.class)))
                .thenReturn(List.of(t1, t2));

        StatisticsReport report = statisticsService.getReport(null, null, null, null);

        assertEquals(2, report.summary().count());
        assertEquals(0, new BigDecimal("75.50").compareTo(report.summary().totalAmount()));
        assertEquals(2, report.transactions().size());
    }

    @Test
    void shouldReturnEmptyReportWhenNoTransactionsFound() {
        when(mongoTemplate.find(any(Query.class), eq(Transaction.class)))
                .thenReturn(List.of());

        StatisticsReport report = statisticsService.getReport("PL123", null, null, null);

        assertEquals(0, report.summary().count());
        assertEquals(0, BigDecimal.ZERO.compareTo(report.summary().totalAmount()));
        assertTrue(report.transactions().isEmpty());
    }

    @Test
    void shouldApplyCorrectCriteriaToQuery() {
        ArgumentCaptor<Query> queryCaptor = ArgumentCaptor.forClass(Query.class);
        when(mongoTemplate.find(queryCaptor.capture(), eq(Transaction.class)))
                .thenReturn(List.of());

        statisticsService.getReport("PL123", "FOOD", 2024, 2);

        Query capturedQuery = queryCaptor.getValue();
        String queryString = capturedQuery.toString();

        assertTrue(queryString.contains("iban\" : \"PL123"));
        assertTrue(queryString.contains("category\" : \"FOOD"));
        assertTrue(queryString.contains("transactionDate\" : { \"$gte"));
    }


}
