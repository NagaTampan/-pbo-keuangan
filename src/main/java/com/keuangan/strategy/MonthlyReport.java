package com.keuangan.strategy;

import com.keuangan.model.Transaction;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Map;
import java.util.TreeMap;

/** ConcreteStrategy: mengelompokkan transaksi berdasarkan bulan (yyyy-MM). */
@Component
public class MonthlyReport implements ReportStrategy {

    private static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("yyyy-MM");

    @Override
    public String getName() {
        return "monthly";
    }

    @Override
    public String getDisplayName() {
        return "Per Bulan";
    }

    @Override
    public Map<String, ReportEntry> generate(Collection<Transaction> transactions) {
        Map<String, ReportEntry> result = new TreeMap<>();
        for (Transaction transaction : transactions) {
            String key = transaction.getDate().format(MONTH);
            result.put(key, result.getOrDefault(key, ReportEntry.empty()).add(transaction));
        }
        return result;
    }
}
