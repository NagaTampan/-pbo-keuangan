package com.keuangan.model;

import com.fasterxml.jackson.annotation.JsonTypeName;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Transaksi pemasukan (ConcreteProduct dari Factory Method). */
@JsonTypeName(Income.TYPE)
public class Income extends Transaction {

    public static final String TYPE = "income";

    public Income() {
        setType(TYPE);
    }

    public Income(String id, BigDecimal amount, String category,
                  String note, LocalDate date) {
        super(id, amount, category, note, date, TYPE);
    }
}
