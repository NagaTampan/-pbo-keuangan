# Aplikasi Pencatatan Keuangan
 
Aplikasi web sederhana untuk mencatat pemasukan dan pengeluaran, dibuat dengan **Java OOP** dan **Spring Boot**. Project ini dikerjakan untuk memenuhi tugas kelompok penerapan **Design Pattern** (Creational, Structural, Behavioral).
 
## Anggota Kelompok
 
| Nama | NIM | Kontribusi |
|---|---|---|
| Aaron | - | Model, Storage (Factory, Builder) |
| Adit| - | Logika bisnis (Strategy, Observer) |
| Erland | - | Facade, Controller, Tampilan, Adapter |
 
## Fitur
 
- **Pencatatan Transaksi**: Tambah transaksi pemasukan (*income*) dan pengeluaran (*expense*).
- **Manajemen Data**: Lihat daftar transaksi, tanggal, kategori, catatan, dan hapus transaksi.
- **Ringkasan Saldo**: Perhitungan otomatis total masuk, total keluar, dan saldo kas secara *real-time*.
- **Laporan Fleksibel (Strategy Pattern)**: Laporan agregat yang dapat diganti kapan saja tanpa memuat ulang logika backend:
  - Laporan per kategori
  - Laporan per bulan (*yyyy-MM*)
- **Kelola & Pemantauan Anggaran (Observer Pattern)**:
  - Atur, perbarui, dan hapus batas *budget* per kategori langsung dari antarmuka web.
  - Tabel pemantauan dengan *progress bar* persentase pemakaian dan sisa anggaran *real-time*.
  - Peringatan otomatis (*alert*) saat total pengeluaran suatu kategori melampaui batas anggaran.
- **Ekspor Data (Adapter Pattern)**: Ekspor seluruh transaksi ke file **CSV** atau **JSON** secara seragam langsung dari antarmuka web.
- **Persistensi Data Lokal**: Data transaksi (`data/transaksi.json`) dan budget (`data/budget.json`) disimpan di file lokal, tetap ada setelah aplikasi di-restart tanpa memerlukan database eksternal.

## Teknologi
 
- Java 17 / 21 / 25
- Spring Boot 3 (Spring Web, Thymeleaf, Validation)
- Maven / Maven Wrapper (`mvnw`)
- Jackson untuk serialisasi polimorfik JSON
- Bootstrap 5 (via CDN) untuk tampilan responsif

## Design Pattern yang Diterapkan
 
| No | Pattern | Kategori | Class / Interface | Fungsi di Aplikasi |
|---|---|---|---|---|
| 1 | **Factory Method** | Creational | `TransactionFactory` (Creator abstrak), `IncomeFactory`, `ExpenseFactory` (ConcreteCreator), `TransactionFactoryRegistry` | Subclass creator menentukan objek `Income` atau `Expense`; registry hanya memilih creator sesuai tipe dari form |
| 2 | **Builder** | Creational | `TransactionBuilder` | Menyusun objek `Transaction` dengan banyak field (`id`, `date`, `category`, `note`, `amount`) secara *fluent* dan tervalidasi |
| 3 | **Facade** | Structural | `FinanceFacade` | Satu pintu masuk bagi controller untuk mengorkestrasi model, penyimpanan, strategi laporan, kelola & alert anggaran, dan ekspor |
| 4 | **Strategy** | Behavioral | `ReportStrategy`, `ReportContext`, `CategoryReport`, `MonthlyReport` | Mengganti algoritma perhitungan laporan (*per kategori* vs *per bulan*) saat runtime tanpa memodifikasi kode pemanggil |
| 5 | **Observer** | Behavioral | `BudgetListener`, `BudgetAlertListener`, `BudgetService` | Mengelola batas anggaran, memantau pengeluaran, dan mengirim peringatan otomatis saat batas terlampaui |
| 6 | **Adapter** (Bonus) | Structural | `Exporter`, `CsvExporterAdapter`, `JsonExporterAdapter` | Mengadaptasi format data transaksi ke file CSV dan JSON dengan *interface* ekspor seragam |
 
Dokumentasi visual UML lengkap (Class Diagram & Sequence Diagram) tersedia di [docs/uml/DIAGRAMS.md](docs/uml/DIAGRAMS.md).

## Struktur Project
 
```
PBO/
├── pom.xml
├── mvnw / mvnw.cmd
├── data/
│   ├── transaksi.json
│   └── budget.json
├── docs/
│   └── uml/
│       └── DIAGRAMS.md
└── src/
    ├── main/
    │   ├── java/com/keuangan/
    │   │   ├── KeuanganApplication.java
    │   │   ├── controller/   TransaksiController, TransaksiForm
    │   │   ├── exporter/     Exporter, CsvExporterAdapter, JsonExporterAdapter
    │   │   ├── facade/       FinanceFacade
    │   │   ├── factory/      TransactionFactory (abstrak), IncomeFactory, ExpenseFactory, TransactionFactoryRegistry
    │   │   ├── model/        Transaction, Income, Expense, TransactionBuilder, BalanceSummary, BudgetAlertEvent, BudgetStatus
    │   │   ├── observer/     BudgetListener, BudgetAlertListener, BudgetService, BudgetConfig
    │   │   ├── strategy/     ReportStrategy, ReportContext, ReportEntry, CategoryReport, MonthlyReport
    │   └── repository/   TransactionRepository, JsonFileTransactionRepository
    │   └── resources/
    │       ├── templates/    index.html
    │       └── application.properties
    └── test/
        └── java/com/keuangan/
            ├── controller/   TransaksiControllerTest
            ├── exporter/     ExporterTest
            ├── facade/       FinanceFacadeTest
            ├── factory/      TransactionFactoryTest, IncomeFactoryTest, ExpenseFactoryTest, TransactionFactoryRegistryTest
            ├── model/        TransactionBuilderTest
            ├── observer/     BudgetServiceTest
            ├── repository/   JsonFileTransactionRepositoryTest
            └── strategy/     CategoryReportTest, MonthlyReportTest
```
 
## Alur Kerja Singkat
 
```
Browser -> TransaksiController -> FinanceFacade
                                      |-- TransactionBuilder -> TransactionFactoryRegistry -> ConcreteFactory -> Transaction (Income/Expense)
                                      |-- TransactionRepository -> data/transaksi.json
                                      |-- BudgetService (Subject) -> BudgetListener (Observer)
                                      |-- ReportContext -> ReportStrategy (CategoryReport / MonthlyReport)
                                      `-- Exporter (Adapter) -> CsvExporterAdapter / JsonExporterAdapter
```
 
## Cara Menjalankan

### Persyaratan
- Terpasang **JDK 17, 21, atau 25**.
- Maven sudah disertakan via **Maven Wrapper** di dalam project (`mvnw.cmd` untuk Windows, `./mvnw` untuk Linux/macOS).

### Menjalankan di Windows (PowerShell / Command Prompt)

1. Buka terminal di folder project (`D:\XAMPP\htdocs\PBO`).
2. Pastikan `JAVA_HOME` mengarah ke folder JDK Anda (contoh untuk JDK yang terpasang):
   ```powershell
   $env:JAVA_HOME = "C:\Program Files\Java\jdk-25"
   ```
3. Jalankan aplikasi menggunakan Maven Wrapper:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
4. Buka peramban (browser) di **http://localhost:8080**.

### Menjalankan Unit Test
Untuk memastikan seluruh unit test (39 pengujian) lulus:
```powershell
.\mvnw.cmd test
```

## Pembagian Branch (Git)
 
- `main` : versi stabil
- `feature/model-storage` : Anggota A (Model, Jackson polymorphism, Builder, Factory, Repository)
- `feature/business-logic` : Anggota B (Strategy laporan, Observer budget service & alert, Ringkasan saldo)
- `feature/facade-web` : Anggota C (Facade, Controller web, Tampilan Bootstrap, Adapter ekspor)

### Menghubungkan ke GitHub (Opsional jika ingin di-push)
Jika nanti ingin mengunggah ke repositori GitHub:
```bash
git remote add origin https://github.com/USERNAME/NAMA-REPO.git
git branch -M main
git push -u origin main
```
 
## Checklist Pengerjaan
 
- [x] Setup project dan struktur package
- [x] Model: `Transaction`, `Income`, `Expense` (dengan Jackson polymorphic serialization)
- [x] `TransactionFactory` (Creator abstrak), `IncomeFactory` & `ExpenseFactory` (ConcreteCreator), `TransactionFactoryRegistry`, dan `TransactionBuilder` (Builder)
- [x] `TransactionRepository` dan `JsonFileTransactionRepository` (baca/tulis JSON lokal dengan atomic write)
- [x] `ReportStrategy`, `ReportContext`, serta implementasi `CategoryReport` dan `MonthlyReport` (Strategy)
- [x] `BudgetListener`, `BudgetAlertListener`, dan `BudgetService` (Observer dengan kelola budget & alert otomatis)
- [x] `FinanceFacade` (Facade sebagai antarmuka tunggal controller)
- [x] `TransaksiController` dan `index.html` (Thymeleaf, form validasi, pemantauan & kelola budget, unduh CSV/JSON)
- [x] Validasi input dan pengujian komprehensif (39 unit test lulus tanpa error)
- [x] (Bonus) Adapter ekspor CSV/JSON (`Exporter`, `CsvExporterAdapter`, `JsonExporterAdapter`)
- [x] Diagram UML lengkap per pattern untuk presentasi ([docs/uml/DIAGRAMS.md](docs/uml/DIAGRAMS.md))
 
## Catatan
 
- Data disimpan di file lokal (`data/transaksi.json` dan `data/budget.json`), tanpa ketergantungan database dan tanpa API eksternal.
- Setiap pattern diimplementasikan manual (interface dan class sendiri), bukan sekadar anotasi bawaan Spring.
