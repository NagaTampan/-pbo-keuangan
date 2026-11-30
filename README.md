# Aplikasi Pencatatan Keuangan
 
Aplikasi web sederhana untuk mencatat pemasukan dan pengeluaran, dibuat dengan **Java OOP** dan **Spring Boot**. Project ini dikerjakan untuk memenuhi tugas kelompok penerapan **Design Pattern** (Creational, Structural, Behavioral).
 
## Anggota Kelompok
 
| Nama | NIM | Kontribusi |
|---|---|---|
| Anggota A | - | Model, Storage (Factory, Builder) |
| Anggota B | - | Logika bisnis (Strategy, Observer) |
| Anggota C | - | Facade, Controller, Tampilan |
 
## Fitur
 
- Tambah transaksi (pemasukan / pengeluaran)
- Lihat daftar transaksi dan hapus transaksi
- Ringkasan saldo (total masuk, total keluar, saldo)
- Laporan per kategori atau per bulan (strategi dapat diganti)
- Peringatan otomatis jika pengeluaran suatu kategori melewati batas budget
- Data disimpan di file lokal (`data/transaksi.json`), tetap ada setelah aplikasi di-restart
## Teknologi
 
- Java 17 atau 21
- Spring Boot 3 (Spring Web, Thymeleaf)
- Maven
- Jackson (bawaan Spring Boot) untuk baca/tulis JSON
- Bootstrap (via CDN) untuk tampilan
## Design Pattern yang Diterapkan
 
| No | Pattern | Kategori | Class | Fungsi di aplikasi |
|---|---|---|---|---|
| 1 | Factory Method | Creational | `TransactionFactory` | Membuat objek `Income` atau `Expense` berdasarkan tipe transaksi |
| 2 | Builder | Creational | `TransactionBuilder` | Menyusun objek `Transaction` dengan banyak field (tanggal, kategori, catatan, jumlah) |
| 3 | Facade | Structural | `FinanceFacade` | Satu pintu masuk untuk controller: tambah transaksi, hitung saldo, buat laporan, cek budget |
| 4 | Strategy | Behavioral | `ReportStrategy`, `CategoryReport`, `MonthlyReport` | Mengganti cara perhitungan laporan tanpa mengubah kode pemanggil |
| 5 | Observer | Behavioral | `BudgetListener`, `BudgetAlertListener`, `BudgetService` | Memberi peringatan otomatis saat budget kategori terlampaui |
| Bonus | Adapter | Structural | `Exporter`, `CsvExporterAdapter`, `JsonExporterAdapter` | Ekspor data ke CSV/JSON lewat interface seragam (jika waktu cukup) |
 
## Struktur Project
 
```
PBO/
├── pom.xml
├── data/
│   └── transaksi.json
└── src/main/
    ├── java/com/keuangan/
    │   ├── KeuanganApplication.java
    │   ├── controller/   TransaksiController
    │   ├── facade/       FinanceFacade
    │   ├── factory/      TransactionFactory
    │   ├── model/        Transaction, Income, Expense, TransactionBuilder
    │   ├── observer/     BudgetListener, BudgetAlertListener, BudgetService
    │   ├── strategy/     ReportStrategy, CategoryReport, MonthlyReport
    │   └── repository/   TransactionRepository
    └── resources/
        ├── templates/    index.html
        └── application.properties
```
 
## Alur Kerja Singkat
 
```
Browser -> TransaksiController -> FinanceFacade
                                      |-- TransactionFactory / Builder -> Transaction
                                      |-- TransactionRepository -> data/transaksi.json
                                      |-- BudgetService -> (Observer) BudgetListener
                                      `-- ReportStrategy -> laporan
```
 
## Cara Menjalankan
 
1. Pastikan sudah terpasang **JDK 17 atau 21** dan **Maven**.
2. Clone repository:
```bash
git clone <url-repository>
cd keuangan
```
3. Jalankan aplikasi:
```bash
mvn spring-boot:run
```
4. Buka browser di **http://localhost:8080**
## Pembagian Branch (Git)
 
- `main` : versi stabil
- `feature/model-storage` : Anggota A
- `feature/business-logic` : Anggota B
- `feature/facade-web` : Anggota C
Gabungkan ke `main` melalui pull request setelah dites.
 
## Checklist Pengerjaan
 
- [ ] Setup project dan struktur package
- [ ] Model: `Transaction`, `Income`, `Expense`
- [ ] `TransactionFactory` dan `TransactionBuilder`
- [ ] `TransactionRepository` (baca/tulis JSON)
- [ ] `ReportStrategy` dan dua implementasinya
- [ ] Observer untuk alert budget
- [ ] `FinanceFacade`
- [ ] `TransaksiController` dan `index.html`
- [ ] Validasi input dan pengujian semua fitur
- [ ] (Bonus) Adapter ekspor CSV/JSON
- [ ] Diagram UML per pattern untuk presentasi
 
## Catatan
 
- Data disimpan di file lokal, tanpa database dan tanpa API eksternal.
- Setiap pattern diimplementasikan manual (interface dan class sendiri), bukan sekadar anotasi `@Service` atau `@Autowired`.
