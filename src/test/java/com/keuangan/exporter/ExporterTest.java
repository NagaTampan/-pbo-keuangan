package com.keuangan.exporter;

import com.keuangan.model.Expense;
import com.keuangan.model.Income;
import com.keuangan.model.Transaction;
import com.keuangan.model.TransactionBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ExporterTest {

    private List<Transaction> sampleTransactions;

    @BeforeEach
    void setUp() {
        Transaction inc = TransactionBuilder.create()
                .type("income")
                .id("tx-1")
                .amount(new BigDecimal("2500000"))
                .category("gaji")
                .note("gaji bulanan")
                .date(LocalDate.of(2026, 3, 1))
                .build();

        Transaction exp = TransactionBuilder.create()
                .type("expense")
                .id("tx-2")
                .amount(new BigDecimal("50000"))
                .category("makan")
                .note("makan siang, \"enak\"")
                .date(LocalDate.of(2026, 3, 2))
                .build();

        sampleTransactions = List.of(inc, exp);
    }

    @Test
    void csvExporterProducesValidCsv() {
        Exporter csvExporter = new CsvExporterAdapter();
        assertThat(csvExporter.getFormat()).isEqualTo("csv");
        assertThat(csvExporter.getFileName()).isEqualTo("transaksi.csv");
        assertThat(csvExporter.getContentType()).contains("text/csv");

        String output = csvExporter.export(sampleTransactions);
        assertThat(output).startsWith("id,tipe,tanggal,kategori,catatan,jumlah");
        assertThat(output).contains("\"tx-1\",\"income\",\"2026-03-01\",\"gaji\",\"gaji bulanan\",\"2500000\"");
        assertThat(output).contains("\"tx-2\",\"expense\",\"2026-03-02\",\"makan\",\"makan siang, \"\"enak\"\"\",\"50000\"");
    }

    @Test
    void jsonExporterProducesValidJson() {
        Exporter jsonExporter = new JsonExporterAdapter();
        assertThat(jsonExporter.getFormat()).isEqualTo("json");
        assertThat(jsonExporter.getFileName()).isEqualTo("transaksi.json");
        assertThat(jsonExporter.getContentType()).contains("application/json");

        String output = jsonExporter.export(sampleTransactions);
        assertThat(output).contains("\"id\" : \"tx-1\"");
        assertThat(output).contains("\"type\" : \"income\"");
        assertThat(output).contains("\"amount\" : 2500000");
        assertThat(output).contains("\"id\" : \"tx-2\"");
        assertThat(output).contains("\"type\" : \"expense\"");
        assertThat(output).contains("\"amount\" : 50000");
    }
}
