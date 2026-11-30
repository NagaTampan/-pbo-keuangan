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

    private final TransactionFactory factory = new TransactionFactory();

    @Test
    void createsIncome() {
        Transaction transaction = factory.createTransaction("income", "1",
                new BigDecimal("100000"), "gaji", "bonus", LocalDate.of(2026, 12, 1));

        assertThat(transaction).isInstanceOf(Income.class);
        assertThat(transaction.isIncome()).isTrue();
        assertThat(transaction.getSignedAmount()).isEqualByComparingTo("100000");
    }

    @Test
    void createsExpense() {
        Transaction transaction = factory.createTransaction("expense", "2",
                new BigDecimal("25000"), "makan", "siang", LocalDate.of(2026, 12, 1));

        assertThat(transaction).isInstanceOf(Expense.class);
        assertThat(transaction.isExpense()).isTrue();
        assertThat(transaction.getSignedAmount()).isEqualByComparingTo("-25000");
    }

    @Test
    void acceptsUpperCaseType() {
        assertThat(factory.createTransaction("INCOME")).isInstanceOf(Income.class);
    }

    @Test
    void rejectsUnknownOrBlankType() {
        assertThatThrownBy(() -> factory.createTransaction("transfer"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> factory.createTransaction("  "))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
