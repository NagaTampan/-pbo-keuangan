package com.keuangan.repository;

import com.keuangan.model.Transaction;
import com.keuangan.model.TransactionBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JsonFileTransactionRepositoryTest {

    @TempDir
    Path tempDir;

    private Path file;
    private JsonFileTransactionRepository repository;

    @BeforeEach
    void setUp() {
        file = tempDir.resolve("transaksi.json");
        repository = new JsonFileTransactionRepository(file);
    }

    @Test
    void returnsEmptyListWhenFileDoesNotExist() {
        assertThat(repository.findAll()).isEmpty();
    }

    @Test
    void preservesConcreteTypeAfterReload() {
        Transaction income = TransactionBuilder.create()
                .type("income").amount(new BigDecimal("1000000"))
                .category("gaji").date(LocalDate.of(2026, 12, 1)).build();
        Transaction expense = TransactionBuilder.create()
                .type("expense").amount(new BigDecimal("75000"))
                .category("makan").date(LocalDate.of(2026, 12, 2)).build();

        repository.save(income);
        repository.save(expense);

        JsonFileTransactionRepository reloaded = new JsonFileTransactionRepository(file);
        List<Transaction> transactions = reloaded.findAll();

        assertThat(transactions).hasSize(2);
        assertThat(transactions.get(0)).isInstanceOf(com.keuangan.model.Income.class);
        assertThat(transactions.get(1)).isInstanceOf(com.keuangan.model.Expense.class);
        assertThat(transactions.get(0).getAmount()).isEqualByComparingTo("1000000");
        assertThat(transactions.get(1).getDate()).isEqualTo(LocalDate.of(2026, 12, 2));
    }

    @Test
    void deletesById() {
        Transaction transaction = TransactionBuilder.create()
                .type("income").amount(new BigDecimal("100"))
                .category("gaji").id("T-1").build();
        repository.save(transaction);

        assertThat(repository.deleteById("T-1")).isTrue();
        assertThat(repository.findAll()).isEmpty();
        assertThat(repository.deleteById("T-1")).isFalse();
    }
}
