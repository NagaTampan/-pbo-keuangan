# Skrip Presentasi — Aplikasi Pencatatan Keuangan (Design Pattern)

> Durasi total: **±15–18 menit** + tanya jawab.
> Fokus: **penjelasan design system / design pattern**, bukan baris kode per baris.
> Cara pakai: baca bagian **Narasi** dengan pelan, sambil tunjukkan file di bagian **Tunjukkan**.

---

## Slide 1 — Pembukaan (≈1 menit)

**Tunjukkan:** halaman utama aplikasi di `http://localhost:8080` (atau screenshot).

**Narasi:**

> "Selamat pagi/siang, teman-teman. Hari ini kami mempresentasikan aplikasi pencatatan keuangan yang kami bangun dengan Java OOP dan Spring Boot.
>
> Aplikasinya sederhana secara fungsi: mencatat pemasukan dan pengeluaran, melihat saldo, membuat laporan, memantau anggaran, dan mengekspor data.
>
> Namun yang ingin kami tekankan hari ini bukan fiturnya — melainkan **bagaimana kode disusun**. Kami sengaja mengimplementasikan enam *design pattern* secara manual, bukan sekadar memakai anotasi dari framework. Tujuannya: arsitektur yang mudah dikembangkan, mudah diuji, dan setiap bagian punya satu tanggung jawab yang jelas."

---

## Slide 2 — Gambaran besar sistem (≈2 menit)

**Tunjukkan:** diagram alur di `README.md` baris 88–97, atau diagram Mermaid di `docs/uml/DIAGRAMS.md` bagian 1.

**Narasi:**

> "Sebelum masuk ke pattern satu per satu, mari lihat peta besarnya.
>
> Alurnya: **Browser → TransaksiController → FinanceFacade**. Dari facade, permintaan dibagi ke lima subsistem:
>
> - **Builder + Factory** untuk membuat objek transaksi,
> - **Repository** untuk menyimpan ke `data/transaksi.json`,
> - **ReportContext + Strategy** untuk laporan,
> - **BudgetService + Observer** untuk pemantauan anggaran,
> - dan **Exporter / Adapter** untuk unduh CSV dan JSON.
>
> Perhatikan: controller **hanya** berbicara dengan facade. Ia tidak tahu ada JSON, tidak tahu ada strategi laporan, tidak tahu cara budget dihitung. Itu adalah kunci *decoupling* yang kami jaga dari awal.
>
> Teknologinya: Java 17 sebagai target kompilasi — meski di sini berjalan di JDK 25 — Spring Boot 3.5, Thymeleaf untuk tampilan, Jackson untuk JSON, Bootstrap 5 lewat CDN, dan Maven Wrapper. Tidak ada database eksternal; data disimpan di file lokal."

---

## Slide 3 — Kenapa repot-repot pakai design pattern? (≈1,5 menit)

**Tunjukkan:** tabel pattern di `README.md` baris 36–47.

**Narasi:**

> "Kami bisa saja menulis semua logika di controller. Tapi kalau besok ada permintaan: 'tambahkan laporan per minggu', atau 'ekspor ke Excel', kami harus mengubah controller — dan itu berisiko merusak fitur lama.
>
> Dengan pattern, perubahan cukup ditambahkan sebagai **class baru**, bukan dengan mengubah kode yang sudah ada. Ini prinsip **Open/Closed**: terbuka untuk perluasan, tertutup untuk modifikasi.
>
> Ringkasannya: ada tiga pattern *creational* — Factory dan Builder; dua pattern *structural* — Facade dan Adapter; dan dua pattern *behavioral* — Strategy dan Observer. Mari kita bahas satu per satu."

---

## Slide 4 — Factory Method (≈2 menit)

**Tunjukkan:** `src/main/java/com/keuangan/factory/TransactionFactory.java`, lalu `IncomeFactory.java`, `ExpenseFactory.java`, `TransactionFactoryRegistry.java`, dan `model/Income.java` & `Expense.java`.

**Narasi:**

> "Pattern pertama: **Factory Method** sesuai definisi GoF. Masalahnya: kami punya transaksi bertipe pemasukan dan pengeluaran. Kalau pembuatan objek ini tersebar di banyak tempat, tiap tempat harus tahu detail kelas `Income` dan `Expense`.
>
> Solusinya kami pisahkan peran. `TransactionFactory` adalah **Creator abstrak**: method `createTransaction(...)`-nya bersifat `final`, jadi alurnya tetap, lalu ia memanggil `doCreate(...)` yang diimplementasikan oleh subclass.
>
> Subclass-nya adalah `IncomeFactory` dan `ExpenseFactory` — ini **ConcreteCreator**. Merekalah yang memutuskan objek apa yang dibuat: `new Income(...)` atau `new Expense(...)`. Jadi sesuai definisi GoF, **subclass yang menentukan kelas**, bukan class pusat dengan `switch`.
>
> Lalu ada `TransactionFactoryRegistry`. Tugasnya hanya satu: menerjemahkan string `\"income\"` atau `\"expense\"` dari form menjadi creator yang tepat. Perlu ditekankan: registry **bukan** bagian dari pattern — dia cuma pemilih creator. Keputusan kelas produk tetap di `doCreate()` milik subclass. Kalau tipe tidak dikenal atau kosong, registry melempar `IllegalArgumentException`.
>
> `Income` dan `Expense` adalah *ConcreteProduct*: keduanya extends `Transaction`, dengan konstanta `TYPE` yang juga dipakai Jackson.
>
> **Manfaatnya:** kalau besok ada tipe transaksi baru, kami buat satu ConcreteCreator baru dan mendaftarkannya — Builder, Facade, dan Controller tidak berubah sama sekali."

> **Catatan presenter (kalau dosen menanya soal `switch` lama):** dulu factory kami memakai `switch` di satu class — itu secara ketat disebut *Simple Factory*, bukan Factory Method GoF. Setelah refactor, `switch` berubah menjadi pencarian `Map` di registry, dan keputusan kelas pindah ke subclass. Itu perbedaan mendasarnya.

---

## Slide 5 — Builder (≈2 menit)

**Tunjukkan:** `src/main/java/com/keuangan/model/TransactionBuilder.java` baris 29–75.

**Narasi:**

> "Pattern kedua: **Builder**. Objek transaksi punya enam field: id, tipe, jumlah, kategori, catatan, dan tanggal. Kalau dibuat dengan konstruktor panjang, mudah sekali tertukar argumen.
>
> Builder memberi *fluent API*: `TransactionBuilder.create().type(...).amount(...).category(...).build()`. Mudah dibaca seperti kalimat.
>
> Yang penting, Builder juga jadi **tempat validasi**: jumlah harus lebih dari nol, kategori tidak boleh kosong. Lalu ada nilai default — kalau id tidak diisi, dibuat `UUID`; kalau tanggal kosong, pakai `LocalDate.now()`; catatan kosong diubah jadi string kosong.
>
> Di baris terakhir `build()`, Builder meminta `TransactionFactoryRegistry` memilih creator, lalu memanggil `createTransaction(...)` creator tersebut. Jadi dua pattern ini berkolaborasi, bukan berdiri sendiri: Builder mengurus *data dan validasi*, Factory Method di creator yang memutuskan *kelas*.
>
> Pemisahan ini membuat kode lebih rapi dan lebih mudah diuji."

---

## Slide 6 — Facade (≈2 menit)

**Tunjukkan:** `src/main/java/com/keuangan/facade/FinanceFacade.java`, terutama baris 34–56; lalu `controller/TransaksiController.java` baris 28–32.

**Narasi:**

> "Pattern ketiga: **Facade** — ini yang paling terasa manfaatnya di controller.
>
> `FinanceFacade` adalah **satu pintu masuk** bagi seluruh operasi keuangan. Di konstruktornya, Spring menyuntikkan repository, report context, budget service, budget listener, dan semua exporter. Semua kompleksitas itu tersembunyi di balik facade.
>
> Bandingkan dengan controller: hanya ada satu field, `private final FinanceFacade facade`. Tidak ada import repository, tidak ada import JSON, tidak ada logika budget. Controller tinggal memanggil `facade.addTransaction(...)`, lalu menyiapkan model untuk Thymeleaf.
>
> Contoh di `addTransaction`: facade menyusun transaksi lewat Builder, menyimpan lewat Repository, lalu langsung memanggil `budgetService.check(...)` agar alert budget diperbarui. Satu method, tiga subsistem terkoordinasi.
>
> **Manfaatnya:** controller tetap tipis dan bersih. Kalau implementasi penyimpanan diganti dari file ke database, controller tidak perlu disentuh sama sekali."

---

## Slide 7 — Strategy (≈2,5 menit)

**Tunjukkan:** `strategy/ReportStrategy.java`, `ReportContext.java`, `CategoryReport.java`, `MonthlyReport.java`, `ReportEntry.java`.

**Narasi:**

> "Pattern keempat: **Strategy**. Kami ingin laporan bisa diganti antara 'per kategori' dan 'per bulan' tanpa mengubah controller.
>
> Kontraknya ada di interface `ReportStrategy`: ada `getName()` untuk identitas, `getDisplayName()` untuk label di dropdown, dan `generate(...)` yang mengubah kumpulan transaksi menjadi peta laporan.
>
> Ada dua implementasi. `CategoryReport` mengelompokkan berdasarkan `transaction.getCategory()`. `MonthlyReport` mengelompokkan berdasarkan tanggal yang diformat `yyyy-MM`. Keduanya memakai `TreeMap`, jadi hasilnya otomatis terurut.
>
> `ReportContext` adalah pengaturnya. Menariknya, ia menerima `List<ReportStrategy>` lewat constructor — **Spring otomatis mengumpulkan semua class yang mengimplementasikan interface itu**, karena keduanya ditandai `@Component`. Jadi untuk menambah strategi baru, cukup buat class baru; context tidak diubah.
>
> `setStrategy(name)` mengganti strategi aktif **saat runtime**. Di UI, dropdown memanggil `/laporan?strategy=...`, controller meneruskan ke facade, lalu facade ke context. Controller sama sekali tidak tahu detail perhitungannya.
>
> Terakhir, `ReportEntry` adalah `record` dengan tiga nilai: pemasukan, pengeluaran, dan selisih. Method `add(...)` mengembalikan objek baru — jadi agregasi laporan bersifat **immutable**, aman dipakai bersama."

---

## Slide 8 — Observer (≈2,5 menit)

**Tunjukkan:** `observer/BudgetService.java` baris 109–126, `BudgetAlertListener.java`, dan `model/BudgetAlertEvent.java`. Tampilkan juga progress bar di halaman web.

**Narasi:**

> "Pattern kelima: **Observer**. Ini bagian yang paling 'hidup' di aplikasi kami.
>
> `BudgetService` berperan sebagai **Subject**. Ia menyimpan batas anggaran per kategori dalam `ConcurrentHashMap`, dan daftar listener dalam `CopyOnWriteArrayList`. Keduanya dipilih karena aplikasi web bisa diakses banyak request bersamaan.
>
> Saat transaksi ditambah, dihapus, atau budget diubah, facade memanggil `check(...)`. Method ini menjumlahkan pengeluaran per kategori, lalu untuk tiap budget membandingkan: kalau **pengeluaran lebih besar dari batas** — bukan greater-or-equal, tapi benar-benar lebih besar — ia membuat `BudgetAlertEvent` dan mengirimkannya ke semua listener lewat `onBudgetExceeded(...)`.
>
> `BudgetAlertListener` adalah **ConcreteObserver**. Tugasnya sederhana: menyimpan event ke daftar dan mencatat log peringatan. Di controller, alert ini diambil, ditampilkan sebagai kotak kuning di halaman, lalu dikosongkan — jadi peringatan muncul tepat setelah aksi yang memicunya.
>
> Selain alert, ada juga `BudgetStatus`: ini yang dipakai untuk **progress bar** persentase pemakaian dan sisa anggaran di tabel.
>
> Batas budget bisa diatur langsung lewat form, tersimpan di `data/budget.json`, dan ada nilai default dari `application.properties` lewat `BudgetConfig`.
>
> **Manfaat Observer:** kalau besok kami ingin notifikasi email atau Telegram, kami tinggal membuat listener baru dan mendaftarkannya. `BudgetService` tidak perlu diubah."

---

## Slide 9 — Adapter: nilai tambah (≈1,5 menit)

**Tunjukkan:** `exporter/Exporter.java`, `CsvExporterAdapter.java`, `JsonExporterAdapter.java`, dan method `export` di controller baris 55–67.

**Narasi:**

> "Pattern keenam, sebagai nilai tambah: **Adapter**. Fitur ekspor CSV dan JSON punya format berbeda, tapi kami ingin satu cara panggil.
>
> Interface `Exporter` menyatukan empat hal: format, content type, nama file, dan method `export(...)`.
>
> `CsvExporterAdapter` membuat header dan baris, dengan escaping tanda kutip ganda agar data tidak rusak. `JsonExporterAdapter` memakai Jackson dengan pretty-print. Keduanya ditandai `@Component`, jadi Spring mengumpulkan keduanya sebagai `List<Exporter>` di facade, lalu disimpan dalam peta berdasarkan format.
>
> Di controller, endpoint `/export/csv` atau `/export/json` tinggal meminta exporter yang sesuai, lalu mengirim byte dengan header `Content-Disposition` supaya browser mengunduh file.
>
> **Manfaatnya:** menambah ekspor Excel atau PDF cukup dengan membuat adapter baru — facade dan controller tetap tidak berubah."

---

## Slide 10 — Semua pattern bekerja bersama (≈2 menit)

**Tunjukkan:** sequence diagram di `docs/uml/DIAGRAMS.md` bagian 8.

**Narasi:**

> "Mari kita satukan dengan satu skenario: pengguna menambah transaksi 'makan' sebesar seratus ribu.
>
> Pertama, browser mengirim POST ke controller. Kedua, controller memanggil `facade.addTransaction`. Ketiga, facade menyusun objek lewat **Builder**, yang memvalidasi lalu menyerahkan ke **Factory** — menghasilkan `Expense`. Keempat, **Repository** menulis ke `data/transaksi.json` memakai *atomic write*. Kelima, facade memanggil `budgetService.check`, dan kalau budget 'makan' terlampaui, **Observer** mengirim alert ke listener. Terakhir, controller mengambil daftar alert dan merender ulang halaman: tabel terupdate, progress bar berubah, dan peringatan muncul.
>
> Satu alur, lima pattern, tapi controller tetap hanya mengenal facade. Di situlah arsitektur ini terasa kekuatannya."

---

## Slide 11 — Keputusan desain yang penting (≈2 menit)

**Tunjukkan:** `Transaction.java` baris 20–31, `JsonFileTransactionRepository.java` baris 86–111, dan `application.properties`.

**Narasi:**

> "Ada beberapa keputusan teknis yang ingin kami soroti.
>
> **Pertama, uang memakai `BigDecimal`, bukan `double`.** Perhitungan keuangan tidak bisa ditoleransi untuk pembulatan biner.
>
> **Kedua, Jackson polymorphism.** Karena `Transaction` itu abstrak, kami pakai `@JsonTypeInfo` dengan `EXISTING_PROPERTY` dan field `type` sebagai diskriminator. Akibatnya, setelah data dibaca ulang dari file, tipe tetap terbaca sebagai `Income` atau `Expense`, dan tidak ada duplikat field `type`. Tanpa ini, aplikasi akan gagal memuat data setelah restart.
>
> **Ketiga, penyimpanan atomik.** Repository menulis ke file temporary dulu, lalu memindahkannya dengan `ATOMIC_MOVE`. Kalau sistem tidak mendukung, ada fallback ke move biasa. Ini mencegah file JSON rusak kalau proses terhenti di tengah tulis. Ada juga `ReentrantReadWriteLock` agar baca-tulis aman saat bersamaan.
>
> **Keempat, dependency injection.** Semua ketergantungan disuntikkan lewat constructor. Tidak ada `new` dari kelas layanan di dalam kelas lain — inilah yang membuat unit test mudah dan pattern bisa dipasang-pasang.
>
> **Kelima, pattern ditulis manual** sebagai interface dan class Java murni, supaya jelas mekanismenya, bukan sekadar anotasi framework."

---

## Slide 12 — Pengujian & demo singkat (≈1 menit)

**Tunjukkan:** `.\mvnw.cmd test` atau hasil 39 test yang lulus.

**Narasi:**

> "Untuk memastikan semua pattern bekerja, kami punya **39 unit test** di sebelas kelas pengujian: empat kelas factory, builder, repository, strategy, observer, facade, exporter, dan controller. Semuanya hijau.
>
> Kalau waktu masih ada, kami bisa demo singkat: tambah transaksi, lihat saldo berubah, ganti mode laporan, set budget lalu lewati batas supaya alert muncul, terakhir unduh CSV."

> **Catatan presenter:** angka di `README.md` dan `PLAN.md` sudah diselaraskan ke **39 test** setelah refactor Factory Method (33 lama + 6 baru).

---

## Slide 13 — Penutup (≈0,5 menit)

**Narasi:**

> "Sebagai penutup: aplikasi ini menunjukkan bahwa design pattern bukan teori yang berdiri sendiri. Factory dan Builder menyusun objek dengan aman, Facade menjaga controller tetap sederhana, Strategy membuat laporan bisa diganti kapan saja, Observer menghadirkan peringatan real-time, dan Adapter menyatukan ekspor data.
>
> Hasilnya: kode yang mudah dikembangkan, mudah diuji, dan siap menerima fitur baru tanpa merombak yang lama.
>
> Terima kasih. Silakan ada pertanyaan."

---

## Lampiran — Prediksi pertanyaan & jawaban singkat

**Q: Kenapa tidak pakai Spring Data JPA / database?**
> A: Tugas ini fokus ke penerapan design pattern OOP murni. File JSON lokal sudah cukup untuk mendemonstrasikan persistensi, dan repository dibuat sebagai interface agar bisa ditukar ke implementasi lain kapan saja.

**Q: Apa beda Factory dan Builder di sini?**
> A: ConcreteCreator memutuskan *kelas apa* yang dibuat (Income vs Expense lewat `doCreate()`). Builder mengurus *bagaimana field disusun* dan divalidasi. Builder memilih creator lewat registry lalu memanggil `createTransaction(...)` di akhir `build()`.

**Q: Kenapa ada `TransactionFactoryRegistry`? Bukannya cuma memindah `switch`?**
> A: `switch` lama memutus **kelas produk** di satu tempat. Sekarang registry hanya memilih **creator** berdasarkan string dari form; kelas produk diputuskan oleh subclass lewat `doCreate()`. Registry adalah *resolver* dari input ke creator, bukan bagian dari pola Factory Method. Ini juga membuat penambahan tipe baru cukup dengan mendaftarkan creator baru.

**Q: Ini benar-benar Factory Method atau Simple Factory?**
> A: Sekarang benar-benar Factory Method versi GoF: ada Creator abstrak, `doCreate()` yang di-override, dan ConcreteCreator yang menentukan objek. Sebelum refactor, kode kami adalah Simple Factory — satu class konkret dengan `switch`. Kami sengaja diperbaiki supaya sesuai definisi.

**Q: Kalau ada strategi laporan baru, apa yang diubah?**
> A: Cukup buat satu class baru yang implements `ReportStrategy` dan beri `@Component`. Spring otomatis mendaftarkannya ke `ReportContext`; controller dan facade tidak disentuh.

**Q: Kenapa alert budget pakai `>` bukan `>=`?**
> A: Sesuai definisi "terlampaui" — pengeluaran harus benar-benar melebihi batas. Kalau sama persis dengan batas, itu masih within budget. Ini juga yang kami uji di `BudgetServiceTest`.

**Q: Apakah Observer di sini benar-benar publish-subscribe?**
> A: Ya. `BudgetService` tidak tahu siapa listener-nya; ia hanya mengirim event. Bisa ada banyak listener sekaligus, dan listener baru bisa ditambahkan tanpa mengubah subject.

**Q: Kenapa `ReportEntry`, `BalanceSummary`, dan `BudgetStatus` pakai `record`?**
> A: Karena ini murni pembawa data immutable. `record` menghemat boilerplate getter, constructor, `equals`, `hashCode`, dan `toString`, sekaligus menjamin nilai tidak berubah setelah dibuat.

**Q: Di mana validasi input dilakukan?**
> A: Dua lapis: di `TransaksiForm` dengan anotasi Jakarta Validation (`@NotBlank`, `@DecimalMin`, `@NotNull`), lalu lapis kedua di Builder (`amount > 0`, kategori wajib). Registry memvalidasi tipe, dan Creator hanya menjalankan `doCreate()` tanpa validasi tambahan.
