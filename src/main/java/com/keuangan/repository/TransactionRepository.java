package com.keuangan.repository;

import com.keuangan.model.Transaction;

import java.util.List;
import java.util.Optional;

/** Kontrak penyimpanan transaksi (bisa ditukar implementasinya). */
public interface TransactionRepository {

    List<Transaction> findAll();

    Optional<Transaction> findById(String id);

    void save(Transaction transaction);

    void saveAll(List<Transaction> transactions);

    boolean deleteById(String id);
}
