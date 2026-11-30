package com.keuangan.exporter;

import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.keuangan.model.Transaction;
import org.springframework.stereotype.Component;

import java.util.List;

/** ConcreteAdapter: menyesuaikan data transaksi ke format JSON. */
@Component
public class JsonExporterAdapter implements Exporter {

    private final JsonMapper mapper = JsonMapper.builder()
            .addModule(new JavaTimeModule())
            .build();

    @Override
    public String getFormat() {
        return "json";
    }

    @Override
    public String getContentType() {
        return "application/json; charset=UTF-8";
    }

    @Override
    public String getFileName() {
        return "transaksi.json";
    }

    @Override
    public String export(List<Transaction> transactions) {
        try {
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(transactions);
        } catch (Exception e) {
            throw new IllegalStateException("Gagal mengekspor JSON", e);
        }
    }
}
