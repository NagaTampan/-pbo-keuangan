package com.keuangan.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TransactionBuilderTest {

    @Test
    void buildsTransactionWithDefaults() {
        Transaction transaction = TransactionBuilder.create()
                .type("expense")
                .amount(new BigDecimal("15000"))
                .category(" transport ")
                .note("  ojek  ")
                .build();

        assertThat(transaction).isInstanceOf(Expense.class);
        assertThat(transaction.getId()).isNotBlank();
        assertThat(transaction.getDate()).isEqualTo(LocalDate.now());
        assertThat(transaction.getCategory()).isEqualTo("transport");
        assertThat(transaction.getNote()).isEqualTo("ojek");
    }

    @Test
    void usesExplicitIdAndDate() {
        Transaction transaction = TransactionBuilder.create()
                .type("income")
                .id("T-001")
                .amount(new BigDecimal("500000"))
                .category("gaji")
                .date(LocalDate.of(2026, 1, 31))
                .build();

        assertThat(transaction.getId()).isEqualTo("T-001");
        assertThat(transaction.getDate()).isEqualTo(LocalDate.of(2026, 1, 31));
    }

    @Test
    void rejectsInvalidAmountAndCategory() {
        assertThatThrownBy(() -> TransactionBuilder.create()
                .type("income").amount(BigDecimal.ZERO).category("gaji").build())
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> TransactionBuilder.create()
                .type("income").amount(new BigDecimal("1")).category(" ").build())
                .isInstanceOf(IllegalArgumentException.class);
    }
}
