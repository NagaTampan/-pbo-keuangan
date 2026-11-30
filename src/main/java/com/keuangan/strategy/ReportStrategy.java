package com.keuangan.strategy;

import com.keuangan.model.Transaction;

import java.util.Collection;
import java.util.Map;

/** Strategy: cara mengagregasi transaksi ke dalam laporan. */
public interface ReportStrategy {

    /** Nama unik strategy, dipakai dropdown di UI. */
    String getName();

    /** Judul yang ditampilkan di UI. */
    String getDisplayName();

    Map<String, ReportEntry> generate(Collection<Transaction> transactions);
}
