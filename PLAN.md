# Rencana Implementasi — Aplikasi Pencatatan Keuangan

Dokumen ini adalah *step-by-step plan* berdasarkan `README.md`. Folder proyek saat ini **baru berisi `README.md`**, sehingga seluruh kode dibuat dari awal.

---

## 0. Ringkasan Pemahaman

Aplikasi web pencatat pemasukan/pengeluaran:

- **Stack:** Java 17/21 + Spring Boot 3 (Web + Thymeleaf) + Maven + Jackson + Bootstrap CDN.
- **Penyimpanan:** file lokal `data/transaksi.json` (tanpa database, tanpa API eksternal), persist setelah restart.
- **Fitur:** tambah & hapus transaksi, lihat daftar, ringkasan saldo, laporan per kategori/bulan (strategi bisa diganti), alert otomatis saat budget kategori terlampaui.
- **Design Pattern wajib (implementasi manual, bukan sekadar anotasi):**

| Pattern | Kategori | Kelas |
|---|---|---|
| Factory Method | Creational | `TransactionFactory` |
| Builder | Creational | `TransactionBuilder` |
| Facade | Structural | `FinanceFacade` |
| Strategy | Behavioral | `ReportStrategy`, `CategoryReport`, `MonthlyReport` |
| Observer | Behavioral | `BudgetListener`, `BudgetAlertListener`, `BudgetService` |
| Adapter (bonus) | Structural | `Exporter`, `CsvExporterAdapter`, `JsonExporterAdapter` |

- **Alur:** Browser → `TransaksiController` → `FinanceFacade` → Factory/Builder → Repository → JSON; Facade → `BudgetService` → Observer; Facade → `ReportStrategy`.
- **Pembagian tim:** A = model + storage; B = logika bisnis; C = facade + controller + tampilan. Branch: `main`, `feature/model-storage`, `feature/business-logic`, `feature/facade-web`.

### Kondisi lingkungan saat ini (periode: 2026-12-01)

| Item | Status | Tindakan |
|---|---|---|
| JDK | Terpasang **25.0.1**, tidak ada JDK 17/21 | Install JDK 17 atau 21, **atau** targetkan `release 17` via `maven-compiler-plugin` dan uji kompatibilitas Spring Boot 3 di JDK 25 |
| Maven | **Belum terpasang** | Install Maven, atau gunakan Maven Wrapper (`mvnw`) agar tidak bergantung instalasi global |
| Git | 2.46.1 tersedia | Folder belum berupa repo → perlu `git init` |
| Folder proyek | Hanya `README.md` | Buat seluruh struktur dari nol |

> **Rekomendasi:** pasang JDK 21 + Maven Wrapper sebelum mulai coding, agar sesuai README (`Java 17 atau 21`, `Spring Boot 3`).

---

## 1. Fase 0 — Persiapan Proyek & Git

**Tujuan:** fondasi yang bisa di-`mvn spring-boot:run`.

1. Inisialisasi Git: `git init`, buat `.gitignore` (`target/`, `.idea/`, `*.class`, dll.), commit awal berisi `README.md` + `PLAN.md`.
2. Buat branch kerja: `feature/model-storage`, `feature/business-logic`, `feature/facade-web` dari `main`.
3. Buat `pom.xml`:
   - `spring-boot-starter-parent` 3.x
   - `java.version` = 17 (atau 21)
   - dependensi: `spring-boot-starter-web`, `spring-boot-starter-thymeleaf`, `spring-boot-starter-validation`, `spring-boot-starter-test` (scope test)
   - Jackson sudah ikut dari `starter-web` (tidak perlu ditambah manual)
4. Buat struktur folder sesuai README:
   ```
   src/main/java/com/keuangan/
     KeuanganApplication.java
     controller/ facade/ factory/ model/ observer/ strategy/ repository/
   src/main/resources/templates/
   src/main/resources/application.properties
   data/
   ```
5. Buat `data/transaksi.json` berisi `[]` supaya repository tidak error saat first-run.
6. Isi `application.properties`: port 8080, `spring.thymeleaf.cache=false`, `app.data.file=data/transaksi.json`, budget default per kategori (mis. `app.budget.makan=500000`).

**Selesai jika:** `mvn spring-boot:run` berhasil (halaman masih 404 boleh) dan struktur package terbentuk.

---

## 2. Fase 1 — Model & Storage (Anggota A, branch `feature/model-storage`)

**Pattern:** Factory Method + Builder. **Fitur:** struktur data + persistensi JSON.

1. `model/Transaction.java` — kelas dasar/abstrak berisi字段 umum: `id`, `amount` (`BigDecimal`), `category`, `note`, `localDateTime`/`date`, dan `getType()`.
   - Tambahkan anotasi Jackson `@JsonTypeInfo(use = Id.NAME, include = As.PROPERTY, property = "type")` + `@JsonSubTypes` agar `Income`/`Expense` bisa dibaca kembali dari JSON secara benar. **Ini krusial** untuk fitur "tetap ada setelah restart".
2. `model/Income.java` dan `model/Expense.java` — turunan `Transaction`, implement `getType()` = `"income"` / `"expense"`. Boleh ditambah `getSignedAmount()` (+ / −) untuk perhitungan saldo.
3. `model/TransactionBuilder.java` — fluent builder:
   `TransactionBuilder.create()` → `.type("expense")` → `.amount(...)` → `.category(...)` → `.note(...)` → `.date(...)` → `.build()`.
   Saat `build()`, panggil `TransactionFactory` untuk membuat objek konkret, lalu isi field umum.
4. `factory/TransactionFactory.java` — `create(String type, ...)` / `createTransaction(String type)` mengembalikan `Income` atau `Expense`; lempar `IllegalArgumentException` untuk tipe selain `income`/`expense`.
5. `repository/TransactionRepository.java` — interface: `List<Transaction> findAll()`, `void saveAll(List<Transaction>)`, `void add(Transaction)`, `boolean deleteById(String)`, `Optional<Transaction> findById(String)`.
6. `repository/JsonFileTransactionRepository.java` — implementasi dengan `ObjectMapper`:
   - baca file → `List<Transaction>` (tangani file belum ada/kosong → list kosong);
   - tulis dengan `writerWithDefaultPrettyPrinter()`;
   - tulis atomik (file temp → rename) agar tidak korup saat aplikasi mati mendadak;
   - `synchronized` atau `ReentrantReadWriteLock` untuk keamanan konkurensi.

**Selesai jika:** unit test membuktikan `Income`/`Expense` bisa diserialisasi → deserialize → tipe tetap benar, dan `add`/`delete` bertahan setelah repository dibuat ulang.

---

## 3. Fase 2 — Logika Bisnis (Anggota B, branch `feature/business-logic`)

**Pattern:** Strategy + Observer. **Fitur:** ringkasan saldo, laporan, alert budget.

### 3a. Strategy

1. `strategy/ReportStrategy.java` — interface, mis.:
   ```java
   String getName();
   Map<String, BigDecimal> generate(List<Transaction> transactions);
   ```
2. `strategy/CategoryReport.java` — agregat pengeluaran/pemasukan per kategori.
3. `strategy/MonthlyReport.java` — agregat per bulan (`yyyy-MM`).
4. `strategy/ReportContext.java` (opsional tapi dianjurkan) — menyimpan strategy aktif + `setStrategy(...)` + `generate(...)` agar strategi bisa diganti runtime tanpa mengubah pemanggil. Daftarkan strategy dalam `Map<String, ReportStrategy>` (`category`, `monthly`).

### 3b. Budget & Observer

1. `model/BudgetAlertEvent.java` — data event: kategori, batas budget, total pengeluaran, waktu.
2. `observer/BudgetListener.java` — interface `void onBudgetExceeded(BudgetAlertEvent event)`.
3. `observer/BudgetAlertListener.java` — implementasi nyata: simpan/format pesan peringatan (bisa juga `@Component` yang mencatat log; tetap pertahankan interface Observer-nya).
4. `observer/BudgetService.java` — *subject*: `Map<String, BigDecimal> budgets`, `registerListener`, `removeListener`, `check(Collection<Transaction>)` yang menghitung total pengeluaran per kategori dan `notifyListeners(...)` hanya jika `total > batas`. Cegah duplikat listener.
5. `model/BalanceSummary.java` — record `totalIncome`, `totalExpense`, `balance`, plus service kecil `SummaryService` untuk menghitungnya dari `List<Transaction>`.

**Selesai jika:** unit test membuktikan (a) kedua strategy menghasilkan agregat berbeda dengan input sama, (b) alert hanya muncul saat total **melebihi** batas, (c) listener bisa didaftarkan/dilepas.

---

## 4. Fase 3 — Facade & Web (Anggota C, branch `feature/facade-web`)

**Pattern:** Facade. **Fitur:** satu pintu masuk + UI.

1. `facade/FinanceFacade.java` — `@Service`/`@Component` yang mengorkestrasi semua komponen:
   - `addTransaction(String type, BigDecimal amount, String category, String note, LocalDate date)` → Factory/Builder → Repository → `BudgetService.check(...)`;
   - `deleteTransaction(String id)`, `listTransactions()`, `getSummary()`, `generateReport(String strategyName)`, `getBudgets()`.
   - Facade harus menjadi **satu-satunya API yang dipakai controller** (controller tidak boleh memanggil repository/factory langsung).
2. `controller/TransaksiController.java` — `@Controller`:
   - `GET /` → model berisi daftar transaksi, summary, report default, daftar nama strategy, alert budget;
   - `POST /transaksi` → bind form, validasi (`@Valid` + `@NotNull/@Positive/@NotBlank`, atau manual), lalu `facade.addTransaction(...)`, `redirect:/` dengan flash attribute;
   - `POST /transaksi/{id}/hapus` → `facade.deleteTransaction(id)`, redirect;
   - `GET /laporan?strategy=monthly` → ganti strategy lewat facade (bukan hardcode).
   - Tangani error dengan `BindingResult` → kembali ke form + pesan error.
3. `resources/templates/index.html` — Thymeleaf + Bootstrap CDN:
   - form tambah (tipe radio/select, jumlah, kategori, catatan, tanggal);
   - kartu ringkasan: total masuk, total keluar, saldo;
   - tabel daftar transaksi + tombol hapus;
   - dropdown/report tabs untuk memilih strategy (category vs monthly);
   - area alert budget (merah) dari flash attribute.
4. Hal-hal UI: format mata uang Indonesia, tanda `+`/`−` per baris, pesan "belum ada transaksi" saat tabel kosong.

**Selesai jika:**用户 bisa tambah → muncul di tabel → saldo berubah → hapus → saldo kembali, dan ganti strategy mengubah tampilan laporan tanpa rebuild.

---

## 5. Fase 4 — Integrasi, Validasi & Pengujian

1. Jalankan `mvn spring-boot:run`, buka `http://localhost:8080`.
2. Uji manual (browser/curl) seluruh skenario:
   - tambah income & expense, cek ringkasan saldo;
   - hapus transaksi;
   - restart aplikasi → data tetap ada (buktikan `transaksi.json` terbaca);
   - laporan kategori vs bulanan;
   - budget terlampaui → alert muncul.
3. Perkuat validasi: jumlah > 0, kategori tidak kosong, tanggal valid, tipe hanya `income`/`expense`, batas budget > 0.
4. Tambah `src/test/java` (JUnit 5 + AssertJ, bawaan `starter-test`):
   - `TransactionFactoryTest`, `TransactionBuilderTest`, `JsonFileTransactionRepositoryTest` (pakai `@TempDir`);
   - `CategoryReportTest`, `MonthlyReportTest`, `BudgetServiceTest` (Mockito/mock listener);
   - `FinanceFacadeTest`, dan `MockMvc` test untuk controller (opsional).
5. Pastikan `mvn test` hijau.

**Selesai jika:** semua checklist fungsional README tercentang dan `mvn test` lolos.

---

## 6. Fase 5 — Bonus & Dokumentasi (jika waktu cukup)

1. **Adapter:** `Exporter` interface (`String export(List<Transaction>)` + `String getContentType()`/`getFileName()`), `CsvExporterAdapter`, `JsonExporterAdapter` (bisa memakai `ObjectMapper`).
2. Endpoint unduh: `GET /export/csv` dan `/export/json` di controller (tetap lewat facade), dengan header `Content-Disposition`.
3. **Diagram UML per pattern** di `docs/uml/` (PlantUML/Mermaid): Factory, Builder, Facade, Strategy, Observer, Adapter. Sertakan file `.puml` + render PNG/SVG bila memungkinkan.
4. Rapikan README: centang checklist, isi nama/NIM anggota, tambahkan cara ekspor & tautan diagram.

---

## 7. Urutan & Integrasi Tim

```
Fase 0 (bersama / Anggota C lead)
   ↓
Fase 1 (A) ──┐
Fase 2 (B) ──┼──→ merge ke main ──→ Fase 3 (C) ──→ Fase 4 (bersama) ──→ Fase 5 (bonus)
             └── kontrak disepakati lebih awal: signature Transaction, Repository, ReportStrategy, BudgetService
```

**Aturan integrasi:**
- Sepakati dulu *interface/contract* (field `Transaction`, method repository, method strategy, event budget) sebelum coding paralel, supaya branch mudah di-merge.
- Tiap branch wajib lulus `mvn test` sebelum pull request ke `main`.
- Gunakan PR + review singkat, lalu hapus branch setelah merge.

---

## 8. Definition of Done (keseluruhan)

- [ ] Proyek Spring Boot 3 bisa dijalankan dengan `mvn spring-boot:run` di `http://localhost:8080`.
- [ ] 5 pattern + Adapter (bonus) terimplementasi sebagai interface & kelas nyata, bukan hanya anotasi.
- [ ] Tambah/lihat/hapus transaksi berfungsi; saldo (masuk, keluar, saldo) benar.
- [ ] Laporan bisa diganti category ↔ monthly tanpa mengubah controller.
- [ ] Alert budget muncul otomatis via Observer saat pengeluaran kategori > batas.
- [ ] Data tersimpan di `data/transaksi.json` dan tetap ada setelah restart.
- [ ] Validasi input + unit test (`mvn test`) lolos.
- [ ] Diagram UML per pattern tersedia dan README diperbarui.

---

## 9. Keputusan Desain yang Perlu Diperhatikan

1. **Jackson polymorphism** wajib karena `Transaction` adalah tipe abstrak; tanpa `@JsonTypeInfo`, `Income` akan terbaca sebagai `Transaction` biasa saat restart.
2. **Uang gunakan `BigDecimal`**, jangan `double`, agar tidak ada pembulatan.
3. **Factory + Builder berkolaborasi**: Factory memutuskan kelas konkret (`Income`/`Expense`), Builder menyusun field — jangan salah satu menggantikan yang lain.
4. **Facade sebagai satu-satunya pintu controller** agar pattern terlihat jelas di presentasi.
5. **Budget config** dibaca dari `application.properties` (atau kelas `BudgetConfig`) agar mudah diubah tanpa hardcode.
6. **Pattern manual**: meskipun kelas boleh menjadi Spring bean (`@Component`), relasi Factory/Builder/Strategy/Observer/Facade harus tetap terlihat dari kode (interface + pemanggilan eksplisit), bukan semata `@Autowired`.
