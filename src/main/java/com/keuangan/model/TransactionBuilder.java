package com.keuangan.model;

import com.keuangan.factory.TransactionFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Builder: menyusun objek Transaction yang memiliki banyak field. Nilai default
 * (id dan tanggal) diisi di sini; keputusan kelas konkret diserahkan ke factory.
 */
public class TransactionBuilder {

    private final TransactionFactory factory;

    private String type;
    private String id;
    private BigDecimal amount;
    private String category;
    private String note;
    private LocalDate date;

    public TransactionBuilder(TransactionFactory factory) {
        this.factory = Objects.requireNonNull(factory, "factory wajib diisi");
    }

    public static TransactionBuilder create() {
        return new TransactionBuilder(new TransactionFactory());
    }

    public TransactionBuilder type(String type) {
        this.type = type;
        return this;
    }

    public TransactionBuilder id(String id) {
        this.id = id;
        return this;
    }

    public TransactionBuilder amount(BigDecimal amount) {
        this.amount = amount;
        return this;
    }

    public TransactionBuilder category(String category) {
        this.category = category;
        return this;
    }

    public TransactionBuilder note(String note) {
        this.note = note;
        return this;
    }

    public TransactionBuilder date(LocalDate date) {
        this.date = date;
        return this;
    }

    public Transaction build() {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Jumlah transaksi harus lebih dari 0");
        }
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Kategori wajib diisi");
        }
        String finalId = (id == null || id.isBlank()) ? UUID.randomUUID().toString() : id;
        LocalDate finalDate = (date == null) ? LocalDate.now() : date;
        String finalNote = (note == null) ? "" : note.trim();

        return factory.createTransaction(type, finalId, amount, category.trim(), finalNote, finalDate);
    }
}
