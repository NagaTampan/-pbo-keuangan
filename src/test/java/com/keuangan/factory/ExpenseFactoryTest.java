package com.keuangan.factory;

import com.keuangan.model.Expense;
import com.keuangan.model.Transaction;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class ExpenseFactoryTest {

    private final ExpenseFactory factory = new ExpenseFactory();

    @Test
    void usesExpenseTypeConstant() {
        assertThat(factory.getType()).isEqualTo(Expense.TYPE);
    }

    @Test
    void createsExpenseThroughFactoryMethod() {
        Transaction transaction = factory.createTransaction("T-02", new BigDecimal("45000"),
                "makan", "siang", LocalDate.of(2026, 12, 1));

        assertThat(transaction).isInstanceOf(Expense.class);
        assertThat(transaction.getSignedAmount()).isEqualByComparingTo("-45000");
    }
}
