package com.keuangan.factory;

import com.keuangan.model.Expense;
import com.keuangan.model.Income;
import com.keuangan.model.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Locale;

/**
 * Factory Method: memutuskan kelas konkret (Income atau Expense) yang dibuat
 * berdasarkan tipe transaksi. Builder hanya menyusun field, factory yang memilih tipe.
 */
public class TransactionFactory {

    public static final String INCOME = Income.TYPE;
    public static final String EXPENSE = Expense.TYPE;

    public Transaction createTransaction(String type, String id, BigDecimal amount,
                                         String category, String note, LocalDate date) {
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Tipe transaksi wajib diisi");
        }
        return switch (type.trim().toLowerCase(Locale.ROOT)) {
            case INCOME -> new Income(id, amount, category, note, date);
            case EXPENSE -> new Expense(id, amount, category, note, date);
            default -> throw new IllegalArgumentException("Tipe transaksi tidak dikenal: " + type);
        };
    }

    public Transaction createTransaction(String type) {
        return createTransaction(type, null, null, null, null, null);
    }
}
