package com.keuangan.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Event yang dikirim BudgetService kepada observer saat budget terlampaui. */
public record BudgetAlertEvent(String category, BigDecimal limit, BigDecimal spent,
                               LocalDateTime occurredAt) {

    public String getMessage() {
        return "Budget kategori '" + category + "' terlampaui! Pengeluaran "
                + spent + " melebihi batas " + limit + ".";
    }
}
