package com.keuangan.factory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Resolver dari string tipe (berasal dari form web) ke ConcreteCreator.
 *
 * <p>Ini bukan bagian dari Factory Method — tugasnya hanya memilih creator yang
 * tepat. Keputusan kelas produk tetap ada di subclass melalui
 * {@link TransactionFactory#doCreate(String, BigDecimal, String, String, LocalDate)}.</p>
 */
@Component
public class TransactionFactoryRegistry {

    private final Map<String, TransactionFactory> factories;

    @Autowired
    public TransactionFactoryRegistry(List<TransactionFactory> factories) {
        this.factories = factories.stream().collect(Collectors.toMap(
                factory -> factory.getType().trim().toLowerCase(Locale.ROOT),
                Function.identity(),
                (first, second) -> first));
    }

    /** Dipakai pengujian dan fallback tanpa Spring. */
    public static TransactionFactoryRegistry defaultRegistry() {
        return new TransactionFactoryRegistry(List.of(new IncomeFactory(), new ExpenseFactory()));
    }

    public TransactionFactory resolve(String type) {
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Tipe transaksi wajib diisi");
        }
        TransactionFactory factory = factories.get(type.trim().toLowerCase(Locale.ROOT));
        if (factory == null) {
            throw new IllegalArgumentException("Tipe transaksi tidak dikenal: " + type);
        }
        return factory;
    }
}
