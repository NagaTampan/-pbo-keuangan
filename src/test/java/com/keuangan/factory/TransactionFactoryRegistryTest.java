package com.keuangan.factory;

import com.keuangan.model.Income;
import com.keuangan.model.Transaction;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TransactionFactoryRegistryTest {

    @Test
    void ignoresCaseAndWhitespace() {
        TransactionFactoryRegistry registry = TransactionFactoryRegistry.defaultRegistry();

        assertThat(registry.resolve(" InCoMe ")).isInstanceOf(IncomeFactory.class);
    }

    @Test
    void acceptsNewCreatorWithoutChangingBuilder() {
        TransactionFactory custom = new TransactionFactory() {
            @Override
            public String getType() {
                return "bonus";
            }

            @Override
            protected Transaction doCreate(String id, BigDecimal amount, String category,
                                           String note, LocalDate date) {
                return new Income(id, amount, category, note, date);
            }
        };
        TransactionFactoryRegistry registry = new TransactionFactoryRegistry(List.of(custom));

        Transaction transaction = registry.resolve("bonus")
                .createTransaction("T-03", new BigDecimal("100000"), "bonus", null, LocalDate.now());

        assertThat(transaction).isInstanceOf(Income.class);
    }
}
