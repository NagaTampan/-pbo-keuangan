package com.keuangan.strategy;

import com.keuangan.model.Transaction;
import com.keuangan.model.TransactionBuilder;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class MonthlyReportTest {

    private final MonthlyReport report = new MonthlyReport();

    @Test
    void groupsByYearMonth() {
        List<Transaction> transactions = List.of(
                TransactionBuilder.create().type("expense").amount(new BigDecimal("100"))
                        .category("makan").date(LocalDate.of(2026, 1, 5)).build(),
                TransactionBuilder.create().type("expense").amount(new BigDecimal("250"))
                        .category("transport").date(LocalDate.of(2026, 1, 20)).build(),
                TransactionBuilder.create().type("income").amount(new BigDecimal("500"))
                        .category("gaji").date(LocalDate.of(2026, 2, 1)).build());

        Map<String, ReportEntry> result = report.generate(transactions);

        assertThat(result).containsOnlyKeys("2026-01", "2026-02");
        assertThat(result.get("2026-01").expense()).isEqualByComparingTo("350");
        assertThat(result.get("2026-02").income()).isEqualByComparingTo("500");
    }

    @Test
    void strategyCanBeSwitchedAtRuntime() {
        List<Transaction> transactions = List.of(
                TransactionBuilder.create().type("expense").amount(new BigDecimal("100"))
                        .category("makan").date(LocalDate.of(2026, 1, 5)).build());

        ReportContext context = new ReportContext(List.of(new CategoryReport(), new MonthlyReport()));
        assertThat(context.getActiveStrategy().getName()).isEqualTo("category");

        context.setStrategy("monthly");
        assertThat(context.generate(transactions)).containsKey("2026-01");
    }
}
