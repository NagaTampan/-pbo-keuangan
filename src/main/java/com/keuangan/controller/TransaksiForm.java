package com.keuangan.controller;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Form binding untuk input transaksi dari browser. */
public class TransaksiForm {

    @NotBlank(message = "Tipe transaksi wajib dipilih")
    private String type;

    @NotNull(message = "Jumlah wajib diisi")
    @DecimalMin(value = "0.01", message = "Jumlah harus lebih dari 0")
    private BigDecimal amount;

    @NotBlank(message = "Kategori wajib diisi")
    private String category;

    private String note;

    @NotNull(message = "Tanggal wajib diisi")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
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
}
