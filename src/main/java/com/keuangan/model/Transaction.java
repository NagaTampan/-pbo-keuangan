package com.keuangan.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Kelas dasar untuk semua transaksi.
 *
 * <p>Enum/tipe transaksi ditulis sebagai properti "type" di JSON. Penggunaan
 * {@code As.EXISTING_PROPERTY} membuat satu properti yang sama dipakai baik sebagai
 * discriminator Jackson maupun sebagai data transaksi, sehingga tidak ada duplikat
 * field "type" saat file dibaca kembali setelah aplikasi di-restart.</p>
 */
@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.EXISTING_PROPERTY,
        property = "type",
        visible = true
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = Income.class, name = Income.TYPE),
        @JsonSubTypes.Type(value = Expense.class, name = Expense.TYPE)
})
@JsonIgnoreProperties(ignoreUnknown = true)
public abstract class Transaction {

    private String id;
    private BigDecimal amount;
    private String category;
    private String note;
    private LocalDate date;
    private String type;

    /** Konstruktor tanpa argumen diperlukan Jackson saat membaca JSON. */
    protected Transaction() {
    }

    protected Transaction(String id, BigDecimal amount, String category,
                          String note, LocalDate date, String type) {
        this.id = id;
        this.amount = amount;
        this.category = category;
        this.note = note;
        this.date = date;
        this.type = type;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    @JsonIgnore
    public boolean isIncome() {
        return Income.TYPE.equals(type);
    }

    @JsonIgnore
    public boolean isExpense() {
        return Expense.TYPE.equals(type);
    }

    /** Nomor bertanda: positif untuk pemasukan, negatif untuk pengeluaran. */
    @JsonIgnore
    public BigDecimal getSignedAmount() {
        return isIncome() ? amount : amount.negate();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Transaction that)) {
            return false;
        }
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Transaction{id='" + id + "', type='" + type + "', amount=" + amount
                + ", category='" + category + "', date=" + date + '}';
    }
}
