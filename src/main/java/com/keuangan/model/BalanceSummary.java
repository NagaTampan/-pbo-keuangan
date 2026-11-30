package com.keuangan.model;

import java.math.BigDecimal;
import java.util.Collection;

/** Ringkasan saldo: total pemasukan, total pengeluaran, dan saldo akhir. */
public record BalanceSummary(BigDecimal totalIncome, BigDecimal totalExpense, BigDecimal balance) {

    public static BalanceSummary from(Collection<Transaction> transactions) {
        BigDecimal income = BigDecimal.ZERO;
        BigDecimal expense = BigDecimal.ZERO;
        for (Transaction transaction : transactions) {
            if (transaction.isIncome()) {
                income = income.add(transaction.getAmount());
            } else if (transaction.isExpense()) {
                expense = expense.add(transaction.getAmount());
            }
        }
        return new BalanceSummary(income, expense, income.subtract(expense));
    }
}
