package com.keuangan.strategy;

import com.keuangan.model.Transaction;

import java.math.BigDecimal;

/** Satu baris laporan: total pemasukan, pengeluaran, dan selisihnya. */
public record ReportEntry(BigDecimal income, BigDecimal expense, BigDecimal net) {

    public static ReportEntry empty() {
        return new ReportEntry(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
    }

    public ReportEntry add(Transaction transaction) {
        BigDecimal amount = transaction.getAmount();
        if (transaction.isIncome()) {
            return new ReportEntry(income.add(amount), expense, net.add(amount));
        }
        if (transaction.isExpense()) {
            return new ReportEntry(income, expense.add(amount), net.subtract(amount));
        }
        return this;
    }
}
