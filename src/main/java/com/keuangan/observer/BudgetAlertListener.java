package com.keuangan.observer;

import com.keuangan.model.BudgetAlertEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** ConcreteObserver: menyimpan dan mencatat setiap peringatan budget. */
@Component
public class BudgetAlertListener implements BudgetListener {

    private static final Logger log = LoggerFactory.getLogger(BudgetAlertListener.class);

    private final List<BudgetAlertEvent> alerts = new CopyOnWriteArrayList<>();

    @Override
    public void onBudgetExceeded(BudgetAlertEvent event) {
        alerts.add(event);
        log.warn("{}", event.getMessage());
    }

    public List<BudgetAlertEvent> getAlerts() {
        return List.copyOf(alerts);
    }

    public void clear() {
        alerts.clear();
    }
}
