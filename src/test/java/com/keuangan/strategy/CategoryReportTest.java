package com.keuangan.strategy;

import com.keuangan.model.Transaction;
import com.keuangan.model.TransactionBuilder;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class CategoryReportTest {

    private final CategoryReport report = new CategoryReport();

    @Test
    void groupsByCategory() {
        List<Transaction> transactions = List.of(
                TransactionBuilder.create().type("income").amount(new BigDecimal("1000"))
                        .category("gaji").date(LocalDate.of(2026, 1, 1)).build(),
                TransactionBuilder.create().type("expense").amount(new BigDecimal("300"))
                        .category("makan").date(LocalDate.of(2026, 1, 2)).build(),
                TransactionBuilder.create().type("expense").amount(new BigDecimal("200"))
                        .category("makan").date(LocalDate.of(2026, 2, 2)).build());

        Map<String, ReportEntry> result = report.generate(transactions);

        assertThat(result).containsOnlyKeys("gaji", "makan");
        assertThat(result.get("makan").expense()).isEqualByComparingTo("500");
        assertThat(result.get("makan").net()).isEqualByComparingTo("-500");
        assertThat(result.get("gaji").income()).isEqualByComparingTo("1000");
    }

    @Test
    void hasNameAndDisplayName() {
        assertThat(report.getName()).isEqualTo("category");
        assertThat(report.getDisplayName()).isNotBlank();
    }
}
