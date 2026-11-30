package com.keuangan.strategy;

import com.keuangan.model.Transaction;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Context dari Strategy: menyimpan strategy aktif dan memungkinkan penggantian
 * strategy saat runtime tanpa mengubah kode pemanggil.
 */
@Component
public class ReportContext {

    private final Map<String, ReportStrategy> strategies = new LinkedHashMap<>();
    private ReportStrategy activeStrategy;

    public ReportContext(List<ReportStrategy> availableStrategies) {
        for (ReportStrategy strategy : availableStrategies) {
            strategies.put(strategy.getName(), strategy);
        }
        if (!strategies.isEmpty()) {
            activeStrategy = strategies.values().iterator().next();
        }
    }

    public void setStrategy(String name) {
        ReportStrategy selected = strategies.get(name);
        if (selected == null) {
            throw new IllegalArgumentException("Strategy laporan tidak dikenal: " + name);
        }
        this.activeStrategy = selected;
    }

    public ReportStrategy getActiveStrategy() {
        return activeStrategy;
    }

    public Map<String, String> getAvailableStrategies() {
        Map<String, String> options = new LinkedHashMap<>();
        strategies.forEach((name, strategy) -> options.put(name, strategy.getDisplayName()));
        return options;
    }

    public Map<String, ReportEntry> generate(Collection<Transaction> transactions) {
        if (activeStrategy == null) {
            return Map.of();
        }
        return activeStrategy.generate(transactions);
    }
}
