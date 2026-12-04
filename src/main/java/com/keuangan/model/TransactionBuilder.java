package com.keuangan.model;

import com.keuangan.factory.TransactionFactoryRegistry;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Builder: menyusun objek Transaction yang memiliki banyak field. Nilai default
 * (id dan tanggal) diisi di sini; pemilihan ConcreteCreator diserahkan ke registry,
 * dan keputusan kelas produk ada di factory method milik creator tersebut.
 */
public class TransactionBuilder {

    private final TransactionFactoryRegistry registry;

    private String type;
    private String id;
    private BigDecimal amount;
    private String category;
    private String note;
    private LocalDate date;

    public TransactionBuilder(TransactionFactoryRegistry registry) {
        this.registry = Objects.requireNonNull(registry, "registry wajib diisi");
    }

    public static TransactionBuilder create() {
        return new TransactionBuilder(TransactionFactoryRegistry.defaultRegistry());
    }

    public static TransactionBuilder create(TransactionFactoryRegistry registry) {
        return new TransactionBuilder(registry);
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

        return registry.resolve(type)
                .createTransaction(finalId, amount, category.trim(), finalNote, finalDate);
    }
}
