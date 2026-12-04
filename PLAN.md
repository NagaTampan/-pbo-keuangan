# Rencana Implementasi — Aplikasi Pencatatan Keuangan

Dokumen ini adalah *step-by-step plan* berdasarkan `README.md`. Seluruh tahapan perancangan, implementasi, pengujian, dan dokumentasi kini telah selesai.

---

## 0. Ringkasan Pemahaman

Aplikasi web pencatat pemasukan/pengeluaran:

- **Stack:** Java 17/21/25 + Spring Boot 3 (Web + Thymeleaf + Validation) + Maven Wrapper + Jackson + Bootstrap CDN.
- **Penyimpanan:** file lokal `data/transaksi.json` (tanpa database, tanpa API eksternal), persist setelah restart.
- **Fitur:** tambah & hapus transaksi, lihat daftar, ringkasan saldo, laporan per kategori/bulan (strategi bisa diganti), alert otomatis saat budget kategori terlampaui, ekspor CSV & JSON.
- **Design Pattern (implementasi manual, bukan sekadar anotasi):**

| Pattern | Kategori | Kelas |
|---|---|---|
| Factory Method | Creational | `TransactionFactory`, `IncomeFactory`, `ExpenseFactory`, `TransactionFactoryRegistry` |
| Builder | Creational | `TransactionBuilder` |
| Facade | Structural | `FinanceFacade` |
| Strategy | Behavioral | `ReportStrategy`, `CategoryReport`, `MonthlyReport`, `ReportContext` |
| Observer | Behavioral | `BudgetListener`, `BudgetAlertListener`, `BudgetService` |
| Adapter (bonus) | Structural | `Exporter`, `CsvExporterAdapter`, `JsonExporterAdapter` |

- **Alur:** Browser → `TransaksiController` → `FinanceFacade` → Factory/Builder → Repository → JSON; Facade → `BudgetService` → Observer; Facade → `ReportStrategy`; Facade → `Exporter`.
- **Pembagian tim:** A = model + storage; B = logika bisnis; C = facade + controller + tampilan + adapter. Branch: `main`, `feature/model-storage`, `feature/business-logic`, `feature/facade-web`.

### Kondisi lingkungan & hasil eksekusi (Windows)

| Item | Status | Keterangan |
|---|---|---|
| JDK | Terpasang **25.0.1** | `pom.xml` menargetkan Java **17** (`--release 17`) dan kompilasi/eksekusi berhasil sempurna di JDK 25 |
| Maven | Maven Wrapper aktif | `mvnw`, `mvnw.cmd`, `.mvn/wrapper/` dengan Maven 3.9.9 → jalankan `.\mvnw.cmd ...` |
| JAVA_HOME | Dikonfigurasi di terminal | Set ke `$env:JAVA_HOME = "C:\Program Files\Java\jdk-25"` |
| Git | 2.46.1 aktif | Branch `feature/model-storage`, `feature/business-logic`, `feature/facade-web`, dan `main` sudah tersinkronisasi |
| Versi Spring Boot | 3.5.16 | Sesuai README (Spring Boot 3) |
| Unit Tests | 39/39 Lulus | Controller, Exporter, Facade, Factory, Model, Observer, Repository, Strategy |

**Cara jalankan di Windows (PowerShell):**
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-25"
.\mvnw.cmd spring-boot:run
```

---

## 1. Fase 0 — Persiapan Proyek & Git (Selesai)
- Inisialisasi Git, setup branch `feature/*` dan `main`.
- Setup `pom.xml`, struktur package, `application.properties`, file `data/transaksi.json`.

---

## 2. Fase 1 — Model & Storage (Anggota A - Selesai)
- `Transaction` (abstrak) dengan Jackson polymorphic serialization (`@JsonTypeInfo`, `@JsonSubTypes`).
- `Income` dan `Expense` konkret.
- `TransactionBuilder` (*fluent builder*).
- `TransactionFactory` (Creator abstrak), `IncomeFactory` & `ExpenseFactory` (ConcreteCreator), `TransactionFactoryRegistry` (*factory method* GoF).
- `TransactionRepository` dan `JsonFileTransactionRepository` (baca/tulis atomik JSON).
- Unit tests: `TransactionFactoryTest`, `IncomeFactoryTest`, `ExpenseFactoryTest`, `TransactionFactoryRegistryTest`, `TransactionBuilderTest`, `JsonFileTransactionRepositoryTest`.

---

## 3. Fase 2 — Logika Bisnis (Anggota B - Selesai)
- `ReportStrategy` interface, `CategoryReport`, `MonthlyReport`, dan `ReportContext` (Strategy Pattern).
- `BudgetAlertEvent`, `BudgetListener` interface, `BudgetAlertListener`, `BudgetService` (Observer Pattern).
- `BalanceSummary` record untuk kalkulasi ringkasan saldo.
- Unit tests: `CategoryReportTest`, `MonthlyReportTest`, `BudgetServiceTest`.

---

## 4. Fase 3 — Facade & Web (Anggota C - Selesai)
- `FinanceFacade` mengorkestrasi seluruh subsistem (Repository, Builder, Factory, Strategy, Observer, Exporter).
- `TransaksiController` web endpoint (`/`, `/transaksi`, `/transaksi/{id}/hapus`, `/export/{format}`).
- `index.html` Thymeleaf + Bootstrap 5: kartu saldo, form transaksi, tabel riwayat, ganti strategi laporan, peringatan batas budget, dan tombol unduh CSV/JSON.

---

## 5. Fase 4 — Integrasi, Validasi & Pengujian (Selesai)
- Validasi input form (`@Valid`, jumlah > 0, tipe valid, kategori tidak kosong).
- 39 unit tests komprehensif (`mvn test`) hijau tanpa kegagalan.

---

## 6. Fase 5 — Bonus & Dokumentasi (Selesai)
- Adapter Pattern: `Exporter`, `CsvExporterAdapter`, `JsonExporterAdapter`.
- Endpoint ekspor file (`GET /export/csv`, `GET /export/json`).
- Diagram UML lengkap (Class Diagram & Sequence Diagram) di `docs/uml/DIAGRAMS.md`.
- Pembaruan README.md.

---

## 8. Definition of Done (keseluruhan)

- [x] Proyek Spring Boot 3 bisa dijalankan dengan `mvn spring-boot:run` di `http://localhost:8080`.
- [x] 5 pattern + Adapter (bonus) terimplementasi sebagai interface & kelas nyata, bukan hanya anotasi.
- [x] Tambah/lihat/hapus transaksi berfungsi; saldo (masuk, keluar, saldo) benar.
- [x] Laporan bisa diganti category ↔ monthly tanpa mengubah controller.
- [x] Alert budget muncul otomatis via Observer saat pengeluaran kategori > batas.
- [x] Data tersimpan di `data/transaksi.json` dan tetap ada setelah restart.
- [x] Validasi input + unit test (`mvn test`) lolos (39 tests).
- [x] Diagram UML per pattern tersedia di `docs/uml/DIAGRAMS.md` dan README diperbarui.

---

## 9. Keputusan Desain yang Perlu Diperhatikan

1. **Jackson polymorphism** wajib karena `Transaction` adalah tipe abstrak; dengan `@JsonTypeInfo`, `Income` dan `Expense` dapat dibedakan secara akurat saat restart.
2. **Uang gunakan `BigDecimal`**, bukan `double`, untuk mencegah ketidakakuratan floating-point.
3. **Factory + Builder berkolaborasi**: Builder menyusun atribut dan validasi, lalu meminta `TransactionFactoryRegistry` memilih ConcreteCreator; `doCreate()` di subclass yang memutuskan kelas konkret (`Income`/`Expense`).
4. **Facade sebagai satu-satunya pintu controller** agar controller tetap bersih dan decoupling terjaga.
5. **Budget config** dibaca dari `application.properties` via `BudgetConfig`.
6. **Pattern manual**: implementasi berupa interface dan class Java OOP murni.
