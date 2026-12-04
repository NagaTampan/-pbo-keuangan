package com.keuangan.factory;

import com.keuangan.model.Expense;
import com.keuangan.model.Transaction;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

/** ConcreteCreator: menentukan bahwa transaksi yang dibuat adalah {@link Expense}. */
@Component
public class ExpenseFactory extends TransactionFactory {

    @Override
    public String getType() {
        return Expense.TYPE;
    }

    @Override
    protected Transaction doCreate(String id, BigDecimal amount,
                                   String category, String note, LocalDate date) {
        return new Expense(id, amount, category, note, date);
    }
}
