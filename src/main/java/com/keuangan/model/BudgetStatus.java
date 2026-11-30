package com.keuangan.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Status penggunaan anggaran per kategori untuk tampilan dan pemantauan. */
public record BudgetStatus(
        String category,
        BigDecimal limit,
        BigDecimal spent,
        BigDecimal remaining,
        int percentage,
        boolean exceeded
) {

    public static BudgetStatus of(String category, BigDecimal limit, BigDecimal spent) {
        BigDecimal actualSpent = spent != null ? spent : BigDecimal.ZERO;
        BigDecimal actualLimit = limit != null ? limit : BigDecimal.ZERO;
        BigDecimal remaining = actualLimit.subtract(actualSpent);
        boolean exceeded = actualSpent.compareTo(actualLimit) > 0;
        int percentage = 0;
        if (actualLimit.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal ratio = actualSpent.multiply(new BigDecimal(100))
                    .divide(actualLimit, 0, RoundingMode.HALF_UP);
            percentage = Math.min(ratio.intValue(), 100);
        }
        return new BudgetStatus(category, actualLimit, actualSpent, remaining, percentage, exceeded);
    }
}
