package com.keuangan.model;

import com.fasterxml.jackson.annotation.JsonTypeName;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Transaksi pengeluaran (ConcreteProduct dari Factory Method). */
@JsonTypeName(Expense.TYPE)
public class Expense extends Transaction {

    public static final String TYPE = "expense";

    public Expense() {
        setType(TYPE);
    }

    public Expense(String id, BigDecimal amount, String category,
                   String note, LocalDate date) {
        super(id, amount, category, note, date, TYPE);
    }
}
