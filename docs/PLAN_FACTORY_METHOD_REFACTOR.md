# Planning — Migrasi ke Factory Method (GoF) yang Sesuai Definisi

> Status: **SELESAI dieksekusi** — build hijau, 39 test lulus, smoke test HTTP 200.
> Tujuan: mengganti `TransactionFactory` dari *Simple Factory* (satu class + `switch`) menjadi
> **Factory Method** versi GoF: `Creator` abstrak + `ConcreteCreator` yang menentukan objek dibuat.
> Branch kerja yang disarankan: `feature/factory-method-refactor` (jangan langsung ke `main`).

---

## 1. Masalah saat ini

`src/main/java/com/keuangan/factory/TransactionFactory.java` adalah class konkret tunggal:

```java
return switch (type.trim().toLowerCase(Locale.ROOT)) {
    case INCOME  -> new Income(...);
    case EXPENSE -> new Expense(...);
    default -> throw new IllegalArgumentException(...);
};
```

Secara ketat GoF, ini adalah **Simple Factory**, bukan Factory Method:

- tidak ada `Creator` abstrak,
- tidak ada subclass yang meng-override method pembuat,
- keputusan kelas diambil oleh `switch` di dalam class itu sendiri,
- `TransactionBuilder.create()` meng-hardcode `new TransactionFactory()`.

Yang sudah benar dan **tidak diubah**: pewarisan di sisi produk (`Income extends Transaction`, `Expense extends Transaction`) dan `@JsonTypeName` / `@JsonSubTypes` untuk Jackson.

---

## 2. Keputusan desain

### 2.1 Arti "pindah ke Factory Method" di sini

| Elemen GoF | Implementasi baru |
|---|---|
| `Product` | `Transaction` (abstract) — **tetap** |
| `ConcreteProduct` | `Income`, `Expense` — **tetap** |
| `Creator` | `TransactionFactory` → diubah jadi **abstract** |
| `factoryMethod()` | `protected abstract Transaction doCreate(...)` |
| `ConcreteCreator` | `IncomeFactory`, `ExpenseFactory` (baru) |
| `template method` | `public final Transaction createTransaction(...)` di Creator |

Method `public final` di Creator memanggil `doCreate()` yang diimplementasikan subclass.
Dengan itu **subclass yang menentukan kelas yang dibuat** — sesuai definisi GoF.

### 2.2 Ke mana `switch`-nya pergi?

`switch` **tidak bisa hilang**, karena input berupa string dari form web. Yang berubah adalah *lokasinya*:

```text
SEBELUM:  switch ada di dalam factory  → factory memutuskan kelas
SESUDAH:  Map<String, TransactionFactory> lookup → klien memilih creator,
          lalu creator yang memutuskan kelas lewat doCreate()
```

Pemetaan string → creator dilakukan oleh kelas baru `TransactionFactoryRegistry`.
Ini **bukan bagian dari pola**, hanya *resolver* / jembatan dari input HTTP ke creator.
Poin ini penting untuk ditekankan saat presentasi supaya tidak terlihat seperti "Switch cuma dipindah".

### 2.3 Opsi wiring: mana yang dipilih

| | Opsi A — Registry default statis (REKOMENDASI) | Opsi B — Penuh Spring DI |
|---|---|---|
| Cara `TransactionBuilder.create()` tetap bebas argumen | `defaultRegistry()` berisi `new IncomeFactory(), new ExpenseFactory()` | harus disuntikkan |
| Perubahan di `FinanceFacade` | **tidak ada** | tambah 1 constructor param |
| Perubahan di `FinanceFacadeTest` | **tidak ada** | harus diubah |
| 33 test lama | tetap lolos tanpa sentuhan | sebagian perlu update |
| Factory tetap `@Component` | ya (disiapkan untuk DI) | ya, benar-benar dipakai Spring |

**Rekomendasi: Opsi A untuk sebelum presentasi**, lalu Opsi B sebagai perbaikan berikutnya kalau waktu memungkinkan.
Alasannya: risiko paling rendah, 33 test tetap hijau, dan esensi GoF (inheritance di creator) sudah terpenuhi.

---

## 3. Target struktur file

```text
src/main/java/com/keuangan/factory/
├── TransactionFactory.java        ← DIUBAH: abstract Creator
├── IncomeFactory.java             ← BARU: ConcreteCreator
├── ExpenseFactory.java            ← BARU: ConcreteCreator
└── TransactionFactoryRegistry.java ← BARU: resolver string → creator

src/main/java/com/keuangan/model/
└── TransactionBuilder.java        ← DIUBAH: pakai registry, bukan factory konkret

src/test/java/com/keuangan/factory/
├── TransactionFactoryTest.java    ← DITULIS ULANG
├── IncomeFactoryTest.java         ← BARU (opsional tapi disarankan)
└── ExpenseFactoryTest.java        ← BARU (opsional tapi disarankan)
```

Tidak ada perubahan di: `Income.java`, `Expense.java`, `Transaction.java`,
`FinanceFacade.java`, `TransaksiController.java`, repository, strategy, observer, exporter.

---

## 4. Detail implementasi

### 4.1 `TransactionFactory.java` → abstract Creator

```java
public abstract class TransactionFactory {

    /** Template method: alur pembuatan ditetapkan di sini. */
    public final Transaction createTransaction(String id, BigDecimal amount,
                                               String category, String note,
                                               LocalDate date) {
        return doCreate(id, amount, category, note, date);
    }

    /** Factory Method: subclass yang memutuskan kelas konkret. */
    protected abstract Transaction doCreate(String id, BigDecimal amount,
                                            String category, String note,
                                            LocalDate date);

    /** Identitas creator, dipakai registry sebagai kunci. */
    public abstract String getType();
}
```

Catatan: validasi (`amount > 0`, kategori wajib) **tetap di Builder**, tidak dipindah ke sini,
supaya tidak ada duplikasi aturan.

### 4.2 `IncomeFactory.java` / `ExpenseFactory.java` → ConcreteCreator

```java
@Component
public class IncomeFactory extends TransactionFactory {

    @Override
    public String getType() {
        return Income.TYPE;                 // "income" — pakai konstanta yang sama dgn Jackson
    }

    @Override
    protected Transaction doCreate(String id, BigDecimal amount,
                                   String category, String note, LocalDate date) {
        return new Income(id, amount, category, note, date);
    }
}
```

Pola yang sama untuk `ExpenseFactory` dengan `Expense.TYPE` dan `new Expense(...)`.

### 4.3 `TransactionFactoryRegistry.java` → resolver

```java
@Component
public class TransactionFactoryRegistry {

    private final Map<String, TransactionFactory> factories;

    @Autowired
    public TransactionFactoryRegistry(List<TransactionFactory> factories) {
        this.factories = factories.stream().collect(Collectors.toMap(
                factory -> factory.getType().trim().toLowerCase(Locale.ROOT),
                Function.identity()));
    }

    /** Dipakai test & fallback tanpa Spring. */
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
```

Perilaku lama yang harus tetap sama: huruf besar/kecil dan spasi diabaikan; tipe kosong atau asing → `IllegalArgumentException`.

### 4.4 `TransactionBuilder.java` → pakai registry

```java
private final TransactionFactoryRegistry registry;

public TransactionBuilder(TransactionFactoryRegistry registry) {
    this.registry = Objects.requireNonNull(registry, "registry wajib diisi");
}

public static TransactionBuilder create() {                    // API lama, untuk 33 test
    return new TransactionBuilder(TransactionFactoryRegistry.defaultRegistry());
}

public static TransactionBuilder create(TransactionFactoryRegistry registry) { // API baru
    return new TransactionBuilder(registry);
}

public Transaction build() {
    // validasi & default tetap seperti sekarang ...
    return registry.resolve(type)
            .createTransaction(finalId, amount, category.trim(), finalNote, finalDate);
}
```

`import com.keuangan.factory.TransactionFactory` diganti dengan import registry.
`.type("income")` **tidak berubah** — jadi semua test yang memakai fluent API tetap kompil.

---

## 5. Dampak ke pengujian

| File test | Perubahan | Alasan |
|---|---|---|
| `factory/TransactionFactoryTest.java` | **Tulis ulang** | `new TransactionFactory()` tidak lagi mungkin (abstract) |
| `factory/IncomeFactoryTest.java` | **Baru** | uji `getType()` + hasil `Income` |
| `factory/ExpenseFactoryTest.java` | **Baru** | uji `getType()` + hasil `Expense` |
| `model/TransactionBuilderTest.java` | Tidak ada | `create()` no-arg dipertahankan |
| `strategy/CategoryReportTest`, `MonthlyReportTest` | Tidak ada | memakai `TransactionBuilder.create()` |
| `observer/BudgetServiceTest` | Tidak ada | idem |
| `repository/JsonFileTransactionRepositoryTest` | Tidak ada | idem |
| `exporter/ExporterTest` | Tidak ada | idem |
| `facade/FinanceFacadeTest` | Tidak ada (Opsi A) | facade tidak disentuh |
| `controller/TransaksiControllerTest` | Tidak ada | tidak referensikan factory |

### Konversi `TransactionFactoryTest` (4 test lama tetap sama maknanya)

```java
private final TransactionFactoryRegistry registry =
        TransactionFactoryRegistry.defaultRegistry();

@Test void createsIncome() {
    Transaction t = registry.resolve("income").createTransaction("1", ...);
    assertThat(t).isInstanceOf(Income.class);
}

@Test void createsExpense() {
    Transaction t = registry.resolve("expense").createTransaction("2", ...);
    assertThat(t).isInstanceOf(Expense.class);
}

@Test void acceptsUpperCaseType() {
    assertThat(registry.resolve("INCOME").createTransaction(null, null, null, null, null))
            .isInstanceOf(Income.class);
}

@Test void rejectsUnknownOrBlankType() {
    assertThatThrownBy(() -> registry.resolve("transfer")).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> registry.resolve("  ")).isInstanceOf(IllegalArgumentException.class);
}
```

Test baru yang disarankan (3 tambahan):

- `IncomeFactoryTest.usesIncomeTypeConstant()` → `getType()` sama dengan `Income.TYPE`
- `ExpenseFactoryTest.usesExpenseTypeConstant()` → idem
- `TransactionFactoryRegistryTest.createsFromCustomFactory()` → daftarkan factory dummy, buktikan registry bisa diperluas tanpa mengubah Builder

Jumlah test aktual setelah eksekusi: **33 → 39** (4 lama + 2 + 2 + 2 baru; semua lulus).

---

## 6. Dampak ke dokumentasi

| File | Yang diubah |
|---|---|
| `README.md` baris 38–47 | Baris Factory Method: sebut `TransactionFactory` (abstrak) + `IncomeFactory` + `ExpenseFactory` + `TransactionFactoryRegistry` |
| `README.md` baris 63–72 | Tambah 3 file di struktur `factory/` |
| `README.md` baris 90–97 | Alur: `Builder → Registry → ConcreteFactory → Income/Expense` |
| `docs/uml/DIAGRAMS.md` bagian 2 | Class diagram: `TransactionFactory <<abstract>>`, `IncomeFactory`, `ExpenseFactory`, relasi `extends`, dan registry |
| `docs/PLAN.md` baris 109 | Kalimat "Factory + Builder berkolaborasi" diperjelas: Builder memanggil registry, creator yang memutuskan kelas |
| `docs/SKRIP_PRESENTASI.md` slide 4 + lampiran Q&A | Narasi Factory Method diperbarui; tambah jawaban "kenapa ada `TransactionFactoryRegistry`?" |

---

## 7. Langkah kerja

- [ ] **Fase 0** — Buat branch `feature/factory-method-refactor` dari `main`. **Tidak dilakukan**: perubahan dikerjakan langsung di `main` karena ada file `data/transaksi.json` yang belum tersimpan; silakan buat commit/branch sendiri setelah siap.
- [x] **Fase 1** — Ubah `TransactionFactory` jadi `abstract` + `doCreate()` + `getType()`.
- [x] **Fase 2** — Tambah `IncomeFactory` dan `ExpenseFactory` (`@Component`, extends Creator).
- [x] **Fase 3** — Tambah `TransactionFactoryRegistry` (+ `defaultRegistry()` + `resolve()`).
- [x] **Fase 4** — Ubah `TransactionBuilder`: field registry, overload `create(registry)`, `build()` pakai `resolve`.
- [x] **Fase 5** — Tulis ulang `TransactionFactoryTest`; tambah 2–3 test baru.
- [x] **Fase 6** — Jalankan `.\\mvnw.cmd test`; pastikan semua hijau.
- [x] **Fase 7** — Update README, DIAGRAMS.md, PLAN.md, SKRIP_PRESENTASI.md.
- [x] **Fase 8** — Smoke test: `spring-boot:run`, tambah transaksi income & expense, cek saldo & JSON.
- [ ] **Fase 9** — Commit & merge ke `main` setelah hijau. **Belum dilakukan** — menunggu kamu commit (perubahan masih di working tree).

---

## 8. Risiko & mitigasi

| Risiko | Mitigasi |
|---|---|
| Lupa ada `new TransactionFactory()` di tempat lain | Sudah dilacak: hanya `TransactionBuilder` baris 30 dan `TransactionFactoryTest` baris 16 |
| `createTransaction("INCOME")` di test lama hilang | Diganti `resolve("INCOME")`; normalisasi huruf besar tetap di registry |
| Spring gagal inject `List<TransactionFactory>` | Kedua concrete creator ditandai `@Component`; abstract Creator **tidak** diberi `@Component` |
| Duplikat kunci `getType()` kalau ada creator baru | Tambah merge function di `Collectors.toMap` atau validasi unik saat register |
| Perubahan merusak 33 test | Opsi A dipilih: API `TransactionBuilder.create()` dan `FinanceFacade` tidak diubah |
| Dosen menganggap registry = "switch dipindah" | Jelaskan di slide: switch lama memutus *kelas*; sekarang lookup hanya memilih *creator*, kelas diputuskan subclass lewat `doCreate()` |

---

## 9. Acceptance criteria

1. `TransactionFactory` adalah `abstract class`, bukan class konkret.
2. `IncomeFactory` dan `ExpenseFactory` **extends** `TransactionFactory` dan **meng-override** `doCreate(...)`.
3. Tidak ada lagi `new Income(...)` / `new Expense(...)` di dalam method bertipe `switch` di satu class factory.
4. `TransactionBuilder.create()` (tanpa argumen) masih berfungsi, sehingga test lama tidak diubah.
5. Semua test lolos: 33 lama + 6 baru = **39 hijau** (terverifikasi dengan `.\mvnw.cmd test`).
6. Perilaku aplikasi identik: upper-case tipe diterima, tipe asing/kosong ditolak, JSON `type` tetap benar setelah restart.
7. Dokumentasi & skrip presentasi sudah memakai istilah Factory Method (Creator / ConcreteCreator) secara konsisten.

---

## 10. Estimasi

| Aktivitas | Waktu |
|---|---|
| Implementasi 4 file factory + Builder | 30–45 menit |
| Migrasi & tambah test | 20–30 menit |
| Update dokumentasi & skrip | 20–30 menit |
| Smoke test | 10 menit |
| **Total** | **±1,5 jam** |

> **Catatan untuk presentasi:** setelah refactor ini, narasi slide 4 berubah dari
> "factory memutuskan kelas lewat switch" menjadi
> "creator abstrak menetapkan alur, concrete creator yang memutuskan kelas, dan registry hanya memilih creator sesuai input form".
