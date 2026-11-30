package com.keuangan.facade;

import com.keuangan.exporter.CsvExporterAdapter;
import com.keuangan.exporter.JsonExporterAdapter;
import com.keuangan.model.BalanceSummary;
import com.keuangan.model.BudgetStatus;
import com.keuangan.model.Transaction;
import com.keuangan.observer.BudgetAlertListener;
import com.keuangan.observer.BudgetConfig;
import com.keuangan.observer.BudgetService;
import com.keuangan.repository.JsonFileTransactionRepository;
import com.keuangan.repository.TransactionRepository;
import com.keuangan.strategy.CategoryReport;
import com.keuangan.strategy.MonthlyReport;
import com.keuangan.strategy.ReportContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class FinanceFacadeTest {

    @TempDir
    Path tempDir;

    private FinanceFacade facade;
    private BudgetAlertListener alertListener;

    @BeforeEach
    void setUp() {
        Path jsonFile = tempDir.resolve("transaksi.json");
        TransactionRepository repository = new JsonFileTransactionRepository(jsonFile);

        ReportContext reportContext = new ReportContext(List.of(new CategoryReport(), new MonthlyReport()));

        BudgetConfig budgetConfig = new BudgetConfig();
        budgetConfig.setLimits(Map.of("makan", new BigDecimal("100000")));

        alertListener = new BudgetAlertListener();
        BudgetService budgetService = new BudgetService(budgetConfig, List.of(alertListener));

        facade = new FinanceFacade(
                repository,
                reportContext,
                budgetService,
                alertListener,
                List.of(new CsvExporterAdapter(), new JsonExporterAdapter())
        );
    }

    @Test
    void addTransactionCalculatesBalanceAndChecksBudget() {
        facade.addTransaction("income", new BigDecimal("500000"), "gaji", "bonus", LocalDate.of(2026, 4, 1));
        facade.addTransaction("expense", new BigDecimal("150000"), "makan", "restoran", LocalDate.of(2026, 4, 2));

        List<Transaction> list = facade.listTransactions();
        assertThat(list).hasSize(2);

        BalanceSummary summary = facade.getSummary();
        assertThat(summary.totalIncome()).isEqualByComparingTo("500000");
        assertThat(summary.totalExpense()).isEqualByComparingTo("150000");
        assertThat(summary.balance()).isEqualByComparingTo("350000");

        assertThat(facade.getAlerts()).hasSize(1);
        assertThat(facade.getAlerts().get(0).category()).isEqualTo("makan");
    }

    @Test
    void deleteTransactionUpdatesSummaryAndState() {
        Transaction tx = facade.addTransaction("income", new BigDecimal("300000"), "freelance", "proyek", LocalDate.now());
        assertThat(facade.listTransactions()).hasSize(1);

        boolean deleted = facade.deleteTransaction(tx.getId());
        assertThat(deleted).isTrue();
        assertThat(facade.listTransactions()).isEmpty();
        assertThat(facade.getSummary().balance()).isEqualByComparingTo("0");
    }

    @Test
    void switchesReportStrategy() {
        facade.addTransaction("income", new BigDecimal("1000000"), "gaji", null, LocalDate.of(2026, 5, 1));
        facade.setReportStrategy("monthly");
        assertThat(facade.getActiveStrategyName()).isEqualTo("monthly");
        assertThat(facade.getReport()).containsKey("2026-05");

        facade.setReportStrategy("category");
        assertThat(facade.getActiveStrategyName()).isEqualTo("category");
        assertThat(facade.getReport()).containsKey("gaji");
    }

    @Test
    void exportsDataCorrectly() {
        facade.addTransaction("income", new BigDecimal("1000000"), "gaji", "gaji mei", LocalDate.of(2026, 5, 1));

        String csv = facade.export("csv");
        assertThat(csv).contains("\"gaji\"");

        String json = facade.export("json");
        assertThat(json).contains("\"type\" : \"income\"");
    }

    @Test
    void canManageBudgetsAndCheckStatus() {
        facade.addTransaction("expense", new BigDecimal("80000"), "transport", "bensin", LocalDate.now());
        facade.setBudget("transport", new BigDecimal("100000"));

        List<BudgetStatus> statuses = facade.getBudgetStatuses();
        assertThat(statuses).hasSize(2);

        BudgetStatus transportStatus = statuses.stream()
                .filter(s -> s.category().equals("transport"))
                .findFirst().orElseThrow();

        assertThat(transportStatus.limit()).isEqualByComparingTo("100000");
        assertThat(transportStatus.spent()).isEqualByComparingTo("80000");
        assertThat(transportStatus.remaining()).isEqualByComparingTo("20000");
        assertThat(transportStatus.percentage()).isEqualTo(80);
        assertThat(transportStatus.exceeded()).isFalse();

        // Hapus budget
        assertThat(facade.deleteBudget("transport")).isTrue();
        assertThat(facade.getBudgetStatuses()).noneMatch(s -> s.category().equals("transport"));
    }
}
