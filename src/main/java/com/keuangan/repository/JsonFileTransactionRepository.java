package com.keuangan.repository;

import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.keuangan.model.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/** Implementasi repository yang menyimpan seluruh data dalam satu file JSON. */
@Component
public class JsonFileTransactionRepository implements TransactionRepository {

    private final Path file;
    private final JsonMapper mapper;
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    @Autowired
    public JsonFileTransactionRepository(@Value("${app.data.file}") String dataFile) {
        this.file = Paths.get(dataFile);
        this.mapper = JsonMapper.builder()
                .addModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .build();
    }

    /** Dipakai pengujian: membuat repository dengan lokasi file sementara. */
    public JsonFileTransactionRepository(Path file) {
        this.file = file;
        this.mapper = JsonMapper.builder()
                .addModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .build();
    }

    @Override
    public List<Transaction> findAll() {
        lock.readLock().lock();
        try {
            if (!Files.exists(file)) {
                return new ArrayList<>();
            }
            String json = Files.readString(file, StandardCharsets.UTF_8);
            if (json.isBlank()) {
                return new ArrayList<>();
            }
            Transaction[] transactions = mapper.readValue(json, Transaction[].class);
            return new ArrayList<>(Arrays.asList(transactions));
        } catch (IOException e) {
            throw new UncheckedIOException("Gagal membaca data: " + file, e);
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public Optional<Transaction> findById(String id) {
        return findAll().stream()
                .filter(transaction -> id.equals(transaction.getId()))
                .findFirst();
    }

    @Override
    public void save(Transaction transaction) {
        List<Transaction> transactions = findAll();
        transactions.removeIf(existing -> existing.getId().equals(transaction.getId()));
        transactions.add(transaction);
        saveAll(transactions);
    }

    @Override
    public void saveAll(List<Transaction> transactions) {
        lock.writeLock().lock();
        try {
            Path parent = file.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Path temp = Files.createTempFile(parent == null ? Paths.get(".") : parent, "transaksi-", ".tmp");
            try {
                mapper.writerWithDefaultPrettyPrinter().writeValue(temp.toFile(), transactions);
                try {
                    Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING,
                            StandardCopyOption.ATOMIC_MOVE);
                } catch (AtomicMoveNotSupportedException e) {
                    Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                Files.deleteIfExists(temp);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Gagal menulis data: " + file, e);
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public boolean deleteById(String id) {
        List<Transaction> transactions = findAll();
        boolean removed = transactions.removeIf(transaction -> id.equals(transaction.getId()));
        if (removed) {
            saveAll(transactions);
        }
        return removed;
    }
}
