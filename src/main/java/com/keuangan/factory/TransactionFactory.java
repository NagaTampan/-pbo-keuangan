package com.keuangan.factory;

import com.keuangan.model.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Creator pada Factory Method (GoF).
 *
 * <p>Method {@link #createTransaction(String, BigDecimal, String, String, LocalDate)}
 * adalah template method yang alurnya ditetapkan di sini. Keputusan kelas konkret
 * diserahkan ke subclass melalui {@link #doCreate(String, BigDecimal, String,
 * String, LocalDate)} — dengan demikian subclass yang menentukan objek yang dibuat.</p>
 */
public abstract class TransactionFactory {

    /** Template method: alur pembuatan transaksi, tidak diubah oleh subclass. */
    public final Transaction createTransaction(String id, BigDecimal amount,
                                               String category, String note,
                                               LocalDate date) {
        return doCreate(id, amount, category, note, date);
    }

    /** Factory Method: diimplementasikan oleh ConcreteCreator. */
    protected abstract Transaction doCreate(String id, BigDecimal amount,
                                            String category, String note,
                                            LocalDate date);

    /** Identitas creator, dipakai {@link TransactionFactoryRegistry} sebagai kunci. */
    public abstract String getType();
}
