package com.keuangan.factory;

import com.keuangan.model.Income;
import com.keuangan.model.Transaction;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

/** ConcreteCreator: menentukan bahwa transaksi yang dibuat adalah {@link Income}. */
@Component
public class IncomeFactory extends TransactionFactory {

    @Override
    public String getType() {
        return Income.TYPE;
    }

    @Override
    protected Transaction doCreate(String id, BigDecimal amount,
                                   String category, String note, LocalDate date) {
        return new Income(id, amount, category, note, date);
    }
}
