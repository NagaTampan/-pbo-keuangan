package com.keuangan.strategy;

import com.keuangan.model.Transaction;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Map;
import java.util.TreeMap;

/** ConcreteStrategy: mengelompokkan transaksi berdasarkan kategori. */
@Component
public class CategoryReport implements ReportStrategy {

    @Override
    public String getName() {
        return "category";
    }

    @Override
    public String getDisplayName() {
        return "Per Kategori";
    }

    @Override
    public Map<String, ReportEntry> generate(Collection<Transaction> transactions) {
        Map<String, ReportEntry> result = new TreeMap<>();
        for (Transaction transaction : transactions) {
            String key = transaction.getCategory();
            result.put(key, result.getOrDefault(key, ReportEntry.empty()).add(transaction));
        }
        return result;
    }
}
