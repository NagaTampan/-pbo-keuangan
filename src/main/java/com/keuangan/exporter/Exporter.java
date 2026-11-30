package com.keuangan.exporter;

import com.keuangan.model.Transaction;

import java.util.List;

/** Adapter: antarmuka seragam untuk mengekspor daftar transaksi. */
public interface Exporter {

    String getFormat();

    String getContentType();

    String getFileName();

    String export(List<Transaction> transactions);
}
