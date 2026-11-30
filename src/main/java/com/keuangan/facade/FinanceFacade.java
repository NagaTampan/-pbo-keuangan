package com.keuangan.facade;

import com.keuangan.exporter.Exporter;
import com.keuangan.model.BalanceSummary;
import com.keuangan.model.BudgetAlertEvent;
import com.keuangan.model.BudgetStatus;
import com.keuangan.model.Transaction;
import com.keuangan.model.TransactionBuilder;
import com.keuangan.observer.BudgetAlertListener;
import com.keuangan.observer.BudgetService;
import com.keuangan.repository.TransactionRepository;
import com.keuangan.strategy.ReportContext;
import com.keuangan.strategy.ReportEntry;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Satu pintu masuk bagi controller: seluruh operasi keuangan lewat facade ini. */
@Service
public class FinanceFacade {

    private final TransactionRepository repository;
    private final ReportContext reportContext;
    private final BudgetService budgetService;
    private final BudgetAlertListener alertListener;
    private final Map<String, Exporter> exporters = new LinkedHashMap<>();

    public FinanceFacade(TransactionRepository repository, ReportContext reportContext,
                         BudgetService budgetService, BudgetAlertListener alertListener,
                         List<Exporter> availableExporters) {
        this.repository = repository;
        this.reportContext = reportContext;
        this.budgetService = budgetService;
        this.alertListener = alertListener;
        availableExporters.forEach(exporter -> exporters.put(exporter.getFormat(), exporter));
    }

    public Transaction addTransaction(String type, BigDecimal amount, String category,
                                      String note, LocalDate date) {
        Transaction transaction = TransactionBuilder.create()
                .type(type)
                .amount(amount)
                .category(category)
                .note(note)
                .date(date)
                .build();
        repository.save(transaction);
        budgetService.check(repository.findAll());
        return transaction;
    }

    public boolean deleteTransaction(String id) {
        boolean deleted = repository.deleteById(id);
        if (deleted) {
            budgetService.check(repository.findAll());
        }
        return deleted;
    }

    public List<Transaction> listTransactions() {
        return repository.findAll().stream()
                .sorted(Comparator.comparing(Transaction::getDate).reversed())
                .toList();
    }

    public BalanceSummary getSummary() {
        return BalanceSummary.from(repository.findAll());
    }

    public Map<String, ReportEntry> getReport() {
        return reportContext.generate(repository.findAll());
    }

    public void setReportStrategy(String name) {
        reportContext.setStrategy(name);
    }

    public String getActiveStrategyName() {
        return reportContext.getActiveStrategy() == null
                ? "" : reportContext.getActiveStrategy().getName();
    }

    public String getActiveStrategyDisplayName() {
        return reportContext.getActiveStrategy() == null
                ? "" : reportContext.getActiveStrategy().getDisplayName();
    }

    public Map<String, String> getReportStrategies() {
        return reportContext.getAvailableStrategies();
    }

    public List<BudgetAlertEvent> getAlerts() {
        return alertListener.getAlerts();
    }

    public void clearAlerts() {
        alertListener.clear();
    }

    public Map<String, BigDecimal> getBudgets() {
        return budgetService.getBudgets();
    }

    public void setBudget(String category, BigDecimal limit) {
        budgetService.setBudget(category, limit);
        budgetService.check(repository.findAll());
    }

    public boolean deleteBudget(String category) {
        boolean deleted = budgetService.deleteBudget(category);
        if (deleted) {
            budgetService.check(repository.findAll());
        }
        return deleted;
    }

    public List<BudgetStatus> getBudgetStatuses() {
        Map<String, BigDecimal> budgets = budgetService.getBudgets();
        Map<String, BigDecimal> spentByCategory = repository.findAll().stream()
                .filter(Transaction::isExpense)
                .collect(Collectors.groupingBy(
                        t -> t.getCategory().toLowerCase(),
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)));

        return budgets.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> BudgetStatus.of(
                        entry.getKey(),
                        entry.getValue(),
                        spentByCategory.getOrDefault(entry.getKey().toLowerCase(), BigDecimal.ZERO)))
                .toList();
    }

    public Exporter getExporter(String format) {
        Exporter exporter = exporters.get(format);
        if (exporter == null) {
            throw new IllegalArgumentException("Format ekspor tidak dikenal: " + format);
        }
        return exporter;
    }

    public Map<String, String> getExportFormats() {
        Map<String, String> formats = new LinkedHashMap<>();
        exporters.forEach((format, exporter) -> formats.put(format, exporter.getFileName()));
        return formats;
    }

    public String export(String format) {
        return getExporter(format).export(listTransactions());
    }
}
