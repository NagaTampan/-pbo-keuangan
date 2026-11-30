package com.keuangan.controller;

import com.keuangan.facade.FinanceFacade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "app.data.file=target/test-data/transaksi.json",
        "app.budget.file=target/test-data/budget.json"
})
class TransaksiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FinanceFacade facade;

    @BeforeEach
    void resetData() throws IOException {
        Path file = Path.of("target/test-data/transaksi.json");
        Files.createDirectories(file.getParent());
        Files.writeString(file, "[]");
        Path budgetFile = Path.of("target/test-data/budget.json");
        Files.deleteIfExists(budgetFile);
        facade.clearAlerts();
    }

    @Test
    void halamanAwalTampil() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(content().string(containsString("Aplikasi Pencatatan Keuangan")))
                .andExpect(content().string(containsString("Kelola & Pemantauan Budget Kategori")));
    }

    @Test
    void tambahTransaksiDanTampilDiDaftar() throws Exception {
        mockMvc.perform(post("/transaksi")
                        .param("type", "income")
                        .param("amount", "1000000")
                        .param("category", "gaji")
                        .param("note", "gaji bulanan")
                        .param("date", "2026-12-01"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(content().string(containsString("Transaksi berhasil ditambahkan")))
                .andExpect(content().string(containsString("gaji bulanan")))
                .andExpect(content().string(containsString("1000000.00")));
    }

    @Test
    void alertBudgetMunculSaatPengeluaranMelebihiBatas() throws Exception {
        mockMvc.perform(post("/transaksi")
                        .param("type", "expense")
                        .param("amount", "600000")
                        .param("category", "makan")
                        .param("note", "makan besar")
                        .param("date", "2026-12-02"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Peringatan Budget!")))
                .andExpect(content().string(containsString("Budget kategori")));
    }

    @Test
    void inputTidakValidKembaliKeForm() throws Exception {
        mockMvc.perform(post("/transaksi")
                        .param("type", "income")
                        .param("amount", "0")
                        .param("category", "")
                        .param("date", "2026-12-01"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(content().string(containsString("Jumlah harus lebih dari 0")));
    }

    @Test
    void exportCsvBerhasil() throws Exception {
        facade.addTransaction("income", new BigDecimal("750000"), "bonus", "proyek sampingan", LocalDate.of(2026, 6, 1));

        mockMvc.perform(get("/export/csv"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("transaksi.csv")))
                .andExpect(content().string(containsString("proyek sampingan")))
                .andExpect(content().string(containsString("750000")));
    }

    @Test
    void exportJsonBerhasil() throws Exception {
        facade.addTransaction("expense", new BigDecimal("45000"), "makan", "bakso", LocalDate.of(2026, 6, 2));

        mockMvc.perform(get("/export/json"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("transaksi.json")))
                .andExpect(content().string(containsString("\"type\" : \"expense\"")))
                .andExpect(content().string(containsString("bakso")));
    }

    @Test
    void kelolaBudgetTambahDanHapus() throws Exception {
        // Tambah budget liburan
        mockMvc.perform(post("/budget")
                        .param("category", "liburan")
                        .param("limit", "1500000"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(content().string(containsString("Budget kategori liburan berhasil disimpan")))
                .andExpect(content().string(containsString("liburan")))
                .andExpect(content().string(containsString("1500000.00")));

        // Hapus budget liburan
        mockMvc.perform(post("/budget/liburan/hapus"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(content().string(containsString("Budget kategori liburan berhasil dihapus")));
    }
}
