package com.keuangan.observer;

import com.keuangan.model.BudgetAlertEvent;
import com.keuangan.model.Transaction;
import com.keuangan.model.TransactionBuilder;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BudgetServiceTest {

    @Test
    void notifiesOnlyWhenExpenseExceedsLimit() {
        List<BudgetAlertEvent> received = new ArrayList<>();
        BudgetService service = new BudgetService(
                Map.of("makan", new BigDecimal("100000"), "transport", new BigDecimal("50000")),
                List.of(received::add));

        List<Transaction> transactions = List.of(
                TransactionBuilder.create().type("expense").amount(new BigDecimal("60000"))
                        .category("makan").build(),
                TransactionBuilder.create().type("expense").amount(new BigDecimal("50000"))
                        .category("transport").build(),
                TransactionBuilder.create().type("expense").amount(new BigDecimal("50000"))
                        .category("makan").build(),
                TransactionBuilder.create().type("income").amount(new BigDecimal("999999"))
                        .category("makan").build());

        List<BudgetAlertEvent> events = service.check(transactions);

        assertThat(events).hasSize(1);
        assertThat(received).hasSize(1);
        assertThat(received.get(0).category()).isEqualTo("makan");
        assertThat(received.get(0).spent()).isEqualByComparingTo("110000");
        assertThat(received.get(0).getMessage()).contains("makan");
    }

    @Test
    void listenerCanBeRemoved() {
        List<BudgetAlertEvent> received = new ArrayList<>();
        BudgetListener listener = received::add;
        BudgetService service = new BudgetService(
                Map.of("makan", new BigDecimal("100")), List.of(listener));
        List<Transaction> transactions = List.of(
                TransactionBuilder.create().type("expense").amount(new BigDecimal("200"))
                        .category("makan").build());

        service.removeListener(listener);
        service.check(transactions);

        assertThat(received).isEmpty();
    }

    @Test
    void canSetAndModifyBudget() {
        BudgetService service = new BudgetService(Map.of(), List.of());
        service.setBudget("hiburan", new BigDecimal("250000"));

        assertThat(service.getBudgets()).containsEntry("hiburan", new BigDecimal("250000"));

        service.setBudget("hiburan", new BigDecimal("300000"));
        assertThat(service.getBudgets().get("hiburan")).isEqualByComparingTo("300000");
    }

    @Test
    void canDeleteBudget() {
        BudgetService service = new BudgetService(Map.of("makan", new BigDecimal("100000")), List.of());
        assertThat(service.deleteBudget("makan")).isTrue();
        assertThat(service.getBudgets()).doesNotContainKey("makan");
        assertThat(service.deleteBudget("makan")).isFalse();
    }

    @Test
    void rejectsInvalidBudgetInput() {
        BudgetService service = new BudgetService(Map.of(), List.of());
        assertThatThrownBy(() -> service.setBudget("", new BigDecimal("100000")))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.setBudget("makan", BigDecimal.ZERO))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.setBudget("makan", new BigDecimal("-5000")))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
