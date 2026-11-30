package com.keuangan.exporter;

import com.keuangan.model.Transaction;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/** ConcreteAdapter: menyesuaikan data transaksi ke format CSV. */
@Component
public class CsvExporterAdapter implements Exporter {

    @Override
    public String getFormat() {
        return "csv";
    }

    @Override
    public String getContentType() {
        return "text/csv; charset=UTF-8";
    }

    @Override
    public String getFileName() {
        return "transaksi.csv";
    }

    @Override
    public String export(List<Transaction> transactions) {
        String header = "id,tipe,tanggal,kategori,catatan,jumlah";
        String rows = transactions.stream()
                .map(this::toRow)
                .collect(Collectors.joining(System.lineSeparator()));
        return header + System.lineSeparator() + rows;
    }

    private String toRow(Transaction transaction) {
        return String.join(",",
                escape(transaction.getId()),
                escape(transaction.getType()),
                escape(String.valueOf(transaction.getDate())),
                escape(transaction.getCategory()),
                escape(transaction.getNote()),
                escape(String.valueOf(transaction.getAmount())));
    }

    private String escape(String value) {
        String safe = value == null ? "" : value;
        return "\"" + safe.replace("\"", "\"\"") + "\"";
    }
}
