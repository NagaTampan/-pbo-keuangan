package com.keuangan.observer;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/** Batas budget per kategori dari application.properties (app.budget.*). */
@Component
@ConfigurationProperties(prefix = "app.budget")
public class BudgetConfig {

    private Map<String, BigDecimal> limits = new HashMap<>();

    public Map<String, BigDecimal> getLimits() {
        return limits;
    }

    public void setLimits(Map<String, BigDecimal> limits) {
        this.limits = limits != null ? limits : new HashMap<>();
    }
}
