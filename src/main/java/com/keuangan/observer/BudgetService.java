package com.keuangan.observer;

import com.keuangan.model.BudgetAlertEvent;
import com.keuangan.model.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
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
 * Subject pada Observer: menghitung pengeluaran per kategori, lalu memberi tahu
 * seluruh listener yang terdaftar bila total melebihi batas budget.
 */
@Component
public class BudgetService {

    private final Map<String, BigDecimal> budgets = new ConcurrentHashMap<>();
    private final List<BudgetListener> listeners = new CopyOnWriteArrayList<>();

    @Autowired
    public BudgetService(BudgetConfig config, List<BudgetListener> listeners) {
        this(new HashMap<>(config.getLimits()), listeners);
    }

    /** Konstruktor untuk pengujian tanpa Spring. */
    public BudgetService(Map<String, BigDecimal> budgets, List<BudgetListener> listeners) {
        this.budgets.putAll(budgets);
        this.listeners.addAll(listeners);
    }

    public void registerListener(BudgetListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeListener(BudgetListener listener) {
        listeners.remove(listener);
    }

    public Map<String, BigDecimal> getBudgets() {
        return new HashMap<>(budgets);
    }

    /**
     * Memeriksa semua transaksi dan mengembalikan event yang baru saja dikirim.
     * Peringatan hanya muncul jika pengeluaran > batas (bukan >=).
     */
    public List<BudgetAlertEvent> check(Collection<Transaction> transactions) {
        Map<String, BigDecimal> spentByCategory = transactions.stream()
                .filter(Transaction::isExpense)
                .collect(Collectors.groupingBy(
                        Transaction::getCategory,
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
}
