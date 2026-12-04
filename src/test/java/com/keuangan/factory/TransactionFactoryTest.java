package com.keuangan.factory;

import com.keuangan.model.Expense;
import com.keuangan.model.Income;
import com.keuangan.model.Transaction;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TransactionFactoryTest {

    private final TransactionFactoryRegistry registry =
            TransactionFactoryRegistry.defaultRegistry();

    @Test
    void createsIncome() {
        Transaction transaction = registry.resolve("income").createTransaction("1",
                new BigDecimal("100000"), "gaji", "bonus", LocalDate.of(2026, 12, 1));

        assertThat(transaction).isInstanceOf(Income.class);
        assertThat(transaction.isIncome()).isTrue();
        assertThat(transaction.getSignedAmount()).isEqualByComparingTo("100000");
    }

    @Test
    void createsExpense() {
        Transaction transaction = registry.resolve("expense").createTransaction("2",
                new BigDecimal("25000"), "makan", "siang", LocalDate.of(2026, 12, 1));

        assertThat(transaction).isInstanceOf(Expense.class);
        assertThat(transaction.isExpense()).isTrue();
        assertThat(transaction.getSignedAmount()).isEqualByComparingTo("-25000");
    }

    @Test
    void acceptsUpperCaseType() {
        assertThat(registry.resolve("INCOME").createTransaction(null, null, null, null, null))
                .isInstanceOf(Income.class);
    }

    @Test
    void rejectsUnknownOrBlankType() {
        assertThatThrownBy(() -> registry.resolve("transfer"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> registry.resolve("  "))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
