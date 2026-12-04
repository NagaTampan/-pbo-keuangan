package com.keuangan.factory;

import com.keuangan.model.Income;
import com.keuangan.model.Transaction;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class IncomeFactoryTest {

    private final IncomeFactory factory = new IncomeFactory();

    @Test
    void usesIncomeTypeConstant() {
        assertThat(factory.getType()).isEqualTo(Income.TYPE);
    }

    @Test
    void createsIncomeThroughFactoryMethod() {
        Transaction transaction = factory.createTransaction("T-01", new BigDecimal("75000"),
                "gaji", "bonus", LocalDate.of(2026, 12, 1));

        assertThat(transaction).isInstanceOf(Income.class);
        assertThat(transaction.getSignedAmount()).isEqualByComparingTo("75000");
    }
}
