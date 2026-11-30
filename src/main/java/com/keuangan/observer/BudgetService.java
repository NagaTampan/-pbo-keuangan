package com.keuangan.observer;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.keuangan.model.BudgetAlertEvent;
import com.keuangan.model.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

/**
 * Subject pada Observer: mengelola batas budget per kategori,
 * menghitung pengeluaran, dan memberi tahu listener saat budget terlampaui.
 */
@Component
public class BudgetService {

    private final Map<String, BigDecimal> budgets = new ConcurrentHashMap<>();
    private final List<BudgetListener> listeners = new CopyOnWriteArrayList<>();
    private Path storageFile;
    private final JsonMapper mapper = JsonMapper.builder().build();

    @Autowired
    public BudgetService(BudgetConfig config, List<BudgetListener> listeners,
                         @Value("${app.budget.file:data/budget.json}") String budgetFile) {
        if (budgetFile != null && !budgetFile.isBlank()) {
            this.storageFile = Paths.get(budgetFile);
        }
        if (config != null && config.getLimits() != null) {
            config.getLimits().forEach((cat, lim) -> this.budgets.put(cat.toLowerCase(), lim));
        }
        loadFromFile();
        if (listeners != null) {
            this.listeners.addAll(listeners);
        }
    }

    /** Konstruktor alternatif untuk kompatibilitas. */
    public BudgetService(BudgetConfig config, List<BudgetListener> listeners) {
        this(config, listeners, null);
    }

    /** Konstruktor untuk pengujian tanpa Spring / file. */
    public BudgetService(Map<String, BigDecimal> budgets, List<BudgetListener> listeners) {
        if (budgets != null) {
            budgets.forEach((cat, lim) -> this.budgets.put(cat.toLowerCase(), lim));
        }
        if (listeners != null) {
            this.listeners.addAll(listeners);
        }
    }

    public void setBudget(String category, BigDecimal limit) {
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Kategori budget tidak boleh kosong.");
        }
        if (limit == null || limit.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Batas budget harus lebih dari 0.");
        }
        budgets.put(category.trim().toLowerCase(), limit);
        saveToFile();
    }

    public boolean deleteBudget(String category) {
        if (category == null) {
            return false;
        }
        boolean removed = budgets.remove(category.trim().toLowerCase()) != null;
        if (removed) {
            saveToFile();
        }
        return removed;
    }

    public Map<String, BigDecimal> getBudgets() {
        return new HashMap<>(budgets);
    }

    public void registerListener(BudgetListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeListener(BudgetListener listener) {
        listeners.remove(listener);
    }

    /**
     * Memeriksa semua transaksi dan mengembalikan event yang baru saja dikirim.
     * Peringatan hanya muncul jika pengeluaran > batas (bukan >=).
     */
    public List<BudgetAlertEvent> check(Collection<Transaction> transactions) {
        Map<String, BigDecimal> spentByCategory = transactions.stream()
                .filter(Transaction::isExpense)
                .collect(Collectors.groupingBy(
                        t -> t.getCategory().toLowerCase(),
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)));

        List<BudgetAlertEvent> events = new ArrayList<>();
        budgets.forEach((category, limit) -> {
            BigDecimal spent = spentByCategory.getOrDefault(category, BigDecimal.ZERO);
            if (spent.compareTo(limit) > 0) {
                BudgetAlertEvent event = new BudgetAlertEvent(category, limit, spent, LocalDateTime.now());
                events.add(event);
                listeners.forEach(listener -> listener.onBudgetExceeded(event));
            }
        });
        return events;
    }

    private synchronized void loadFromFile() {
        if (storageFile == null || !Files.exists(storageFile)) {
            return;
        }
        try {
            String json = Files.readString(storageFile, StandardCharsets.UTF_8);
            if (!json.isBlank()) {
                Map<String, BigDecimal> saved = mapper.readValue(json, new TypeReference<Map<String, BigDecimal>>() {});
                if (saved != null) {
                    saved.forEach((cat, lim) -> budgets.put(cat.toLowerCase(), lim));
                }
            }
        } catch (IOException ignored) {
        }
    }

    private synchronized void saveToFile() {
        if (storageFile == null) {
            return;
        }
        try {
            Path parent = storageFile.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            mapper.writerWithDefaultPrettyPrinter().writeValue(storageFile.toFile(), budgets);
        } catch (IOException ignored) {
        }
    }
}
