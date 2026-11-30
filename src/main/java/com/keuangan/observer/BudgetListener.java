package com.keuangan.observer;

import com.keuangan.model.BudgetAlertEvent;

/** Observer: menerima notifikasi saat budget suatu kategori terlampaui. */
public interface BudgetListener {

    void onBudgetExceeded(BudgetAlertEvent event);
}
