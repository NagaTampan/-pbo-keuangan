# Diagram Arsitektur & UML Design Pattern

Dokumen ini berisi dokumentasi diagram UML (Class Diagram & Sequence Diagram) untuk mempermudah pemahaman arsitektur dan bahan presentasi tugas kelompok.

Setiap pola perancangan (*Design Pattern*) diimplementasikan secara murni dengan *interface* dan *class* sendiri, bukan sekadar memanfaatkan anotasi framework.

---

## 1. Overview Arsitektur Aplikasi

```mermaid
graph TD
    User([Pengguna / Browser]) -->|HTTP GET/POST| TC[TransaksiController]
    TC -->|Delegasi Tunggal| FF[FinanceFacade]
    
    subgraph Creational Patterns
        FF -->|Membuat Object| TB[TransactionBuilder]
        TB -->|Pilih creator| TR[TransactionFactoryRegistry]
        TR -->|ConcreteCreator| IF[IncomeFactory]
        TR -->|ConcreteCreator| EF[ExpenseFactory]
        IF -->|doCreate| INC[Income]
        EF -->|doCreate| EXP[Expense]
    end
    
    subgraph Storage
        FF -->|Simpan & Ambil Data| TR[TransactionRepository]
        TR -->|Implementasi File| JTR[JsonFileTransactionRepository]
        JTR -->|Baca / Tulis| JSON[(data/transaksi.json)]
    end
    
    subgraph Behavioral Patterns
        FF -->|Hitung Laporan| RC[ReportContext]
        RC -->|Strategy Interface| RS[ReportStrategy]
        RS -.->|Implementasi| CR[CategoryReport]
        RS -.->|Implementasi| MR[MonthlyReport]
        
        FF -->|Kelola & Cek Budget| BS[BudgetService - Subject]
        BS -->|Notify Event| BL[BudgetListener - Observer]
        BL -.->|Implementasi| BAL[BudgetAlertListener]
    end

    subgraph Structural Pattern - Adapter
        FF -->|Ekspor Format| EX[Exporter - Target]
        EX -.->|Implementasi| CSV[CsvExporterAdapter]
        EX -.->|Implementasi| JS[JsonExporterAdapter]
    end
```

---

## 2. Factory Method Pattern (Creational)

### Fungsi
Memisahkan proses pembuatan objek transaksi (`Income` dan `Expense`) dari pemanggilnya. `TransactionFactory` adalah **Creator abstrak** dengan *template method* `createTransaction(...)`; subclass `IncomeFactory` dan `ExpenseFactory` meng-override `doCreate(...)` sehingga **subclass yang menentukan kelas produk**. `TransactionFactoryRegistry` hanya menerjemahkan string tipe dari form menjadi ConcreteCreator yang tepat — ia bukan bagian dari pola, melainkan *resolver*.

### Class Diagram
```mermaid
classDiagram
    class Transaction {
        <<abstract>>
        -String id
        -BigDecimal amount
        -String category
        -String note
        -LocalDate date
        -String type
        +getId() String
        +getAmount() BigDecimal
        +getCategory() String
        +getSignedAmount() BigDecimal
        +isIncome() boolean
        +isExpense() boolean
    }

    class Income {
        +TYPE: String = "income"
    }

    class Expense {
        +TYPE: String = "expense"
    }

    class TransactionFactory {
        <<abstract>>
        +createTransaction(String id, BigDecimal amount, String category, String note, LocalDate date) Transaction
        #doCreate(String id, BigDecimal amount, String category, String note, LocalDate date) Transaction
        +getType() String
    }

    class IncomeFactory {
        +getType() "income"
        #doCreate(...) Income
    }

    class ExpenseFactory {
        +getType() "expense"
        #doCreate(...) Expense
    }

    class TransactionFactoryRegistry {
        +resolve(String type) TransactionFactory
    }

    Transaction <|-- Income
    Transaction <|-- Expense
    TransactionFactory <|-- IncomeFactory
    TransactionFactory <|-- ExpenseFactory
    TransactionFactoryRegistry ..> TransactionFactory : resolves
    IncomeFactory ..> Income : creates
    ExpenseFactory ..> Expense : creates
```

---

## 3. Builder Pattern (Creational)

### Fungsi
Menyederhanakan pembuatan objek `Transaction` yang memiliki banyak atribut opsional maupun wajib (`id`, `type`, `amount`, `category`, `note`, `date`) dengan *fluent API*, sekaligus melakukan validasi data sebelum memilih ConcreteCreator lewat `TransactionFactoryRegistry`.

### Class Diagram
```mermaid
classDiagram
    class TransactionBuilder {
        -String id
        -String type
        -BigDecimal amount
        -String category
        -String note
        -LocalDate date
        +create()$ TransactionBuilder
        +id(String id) TransactionBuilder
        +type(String type) TransactionBuilder
        +amount(BigDecimal amount) TransactionBuilder
        +category(String category) TransactionBuilder
        +note(String note) TransactionBuilder
        +date(LocalDate date) TransactionBuilder
        +build() Transaction
    }

    class TransactionFactoryRegistry {
        +resolve(String type)$ TransactionFactory
    }

    class TransactionFactory {
        <<abstract>>
        +createTransaction(...) Transaction
        #doCreate(...) Transaction
        +getType() String
    }

    class IncomeFactory {
        +getType() "income"
        #doCreate(...) Income
    }

    class ExpenseFactory {
        +getType() "expense"
        #doCreate(...) Expense
    }

    class Transaction {
        <<abstract>>
    }

    TransactionFactory <|-- IncomeFactory
    TransactionFactory <|-- ExpenseFactory
    TransactionBuilder ..> TransactionFactoryRegistry : delegates selection
    TransactionFactoryRegistry ..> TransactionFactory : resolves
    TransactionBuilder ..> Transaction : returns built instance
```

---

## 4. Facade Pattern (Structural)

### Fungsi
Menyediakan antarmuka satu pintu (*single entry point*) yang sederhana bagi `TransaksiController`. Controller tidak perlu mengetahui kompleksitas internal antara Repository, Factory, Builder, Observer (BudgetService), Strategy (ReportContext), maupun Adapter (Exporter).

### Class Diagram
```mermaid
classDiagram
    class TransaksiController {
        -FinanceFacade facade
        +index(String strategy, Model model) String
        +add(TransaksiForm form, ...) String
        +delete(String id, ...) String
        +saveBudget(String category, BigDecimal limit, Model model) String
        +deleteBudget(String category, Model model) String
        +export(String format) ResponseEntity
    }

    class FinanceFacade {
        -TransactionRepository repository
        -ReportContext reportContext
        -BudgetService budgetService
        -BudgetAlertListener alertListener
        -Map~String, Exporter~ exporters
        +addTransaction(...) Transaction
        +deleteTransaction(String id) boolean
        +listTransactions() List~Transaction~
        +getSummary() BalanceSummary
        +getReport() Map~String, ReportEntry~
        +setReportStrategy(String name) void
        +setBudget(String category, BigDecimal limit) void
        +deleteBudget(String category) boolean
        +getBudgetStatuses() List~BudgetStatus~
        +export(String format) String
        +getAlerts() List~BudgetAlertEvent~
    }

    TransaksiController --> FinanceFacade
    FinanceFacade --> TransactionRepository
    FinanceFacade --> ReportContext
    FinanceFacade --> BudgetService
    FinanceFacade --> Exporter
```

---

## 5. Strategy Pattern (Behavioral)

### Fungsi
Memungkinkan algoritma pengelompokan dan kalkulasi laporan keuangan (berdasarkan kategori atau berdasarkan bulan) dapat diganti-ganti saat runtime tanpa memodifikasi kode pemanggil (`FinanceFacade` atau `TransaksiController`).

### Class Diagram
```mermaid
classDiagram
    class ReportContext {
        -Map~String, ReportStrategy~ strategies
        -ReportStrategy activeStrategy
        +setStrategy(String name) void
        +getActiveStrategy() ReportStrategy
        +generate(Collection~Transaction~ transactions) Map~String, ReportEntry~
    }

    class ReportStrategy {
        <<interface>>
        +getName() String
        +getDisplayName() String
        +generate(Collection~Transaction~ transactions) Map~String, ReportEntry~
    }

    class CategoryReport {
        +getName() "category"
        +getDisplayName() "Per Kategori"
        +generate(...) Map~String, ReportEntry~
    }

    class MonthlyReport {
        +getName() "monthly"
        +getDisplayName() "Per Bulan"
        +generate(...) Map~String, ReportEntry~
    }

    ReportContext o--> ReportStrategy : uses
    ReportStrategy <|.. CategoryReport : implements
    ReportStrategy <|.. MonthlyReport : implements
```

---

## 6. Observer Pattern (Behavioral)

### Fungsi
Mekanisme *publish-subscribe* untuk memantau pengeluaran pengguna secara *real-time*. Pengguna dapat menambah, memperbarui, atau menghapus batas budget per kategori. Ketika transaksi disimpan, dihapus, atau budget diperbarui, `BudgetService` (Subject) menghitung akumulasi pengeluaran per kategori dan secara otomatis mengirim notifikasi kepada seluruh `BudgetListener` (Observer) jika pengeluaran melebihi batas anggaran yang ditentukan.

### Class Diagram
```mermaid
classDiagram
    class BudgetAlertEvent {
        -String category
        -BigDecimal limit
        -BigDecimal spent
        -LocalDateTime occurredAt
        +getMessage() String
    }

    class BudgetStatus {
        -String category
        -BigDecimal limit
        -BigDecimal spent
        -BigDecimal remaining
        -int percentage
        -boolean exceeded
        +of(String category, BigDecimal limit, BigDecimal spent)$ BudgetStatus
    }

    class BudgetListener {
        <<interface>>
        +onBudgetExceeded(BudgetAlertEvent event) void
    }

    class BudgetAlertListener {
        -List~BudgetAlertEvent~ alerts
        +onBudgetExceeded(BudgetAlertEvent event) void
        +getAlerts() List~BudgetAlertEvent~
        +clear() void
    }

    class BudgetService {
        -Map~String, BigDecimal~ budgets
        -List~BudgetListener~ listeners
        +setBudget(String category, BigDecimal limit) void
        +deleteBudget(String category) boolean
        +getBudgets() Map~String, BigDecimal~
        +registerListener(BudgetListener listener) void
        +removeListener(BudgetListener listener) void
        +check(Collection~Transaction~ transactions) List~BudgetAlertEvent~
    }

    BudgetService o--> BudgetListener : notifies
    BudgetListener <|.. BudgetAlertListener : implements
    BudgetListener ..> BudgetAlertEvent : receives
    BudgetService ..> BudgetAlertEvent : creates
```

---

## 7. Adapter Pattern (Structural - Nilai Tambah)

### Fungsi
Menyatukan antarmuka ekspor data transaksi ke berbagai format file yang berbeda (`CSV` dan `JSON`). Melalui antarmuka seragam `Exporter`, sistem dapat menambah format baru (misal Excel/PDF) di masa depan tanpa mengubah kode `FinanceFacade` maupun `TransaksiController`.

### Class Diagram
```mermaid
classDiagram
    class Exporter {
        <<interface>>
        +getFormat() String
        +getContentType() String
        +getFileName() String
        +export(List~Transaction~ transactions) String
    }

    class CsvExporterAdapter {
        +getFormat() "csv"
        +getContentType() "text/csv; charset=UTF-8"
        +getFileName() "transaksi.csv"
        +export(List~Transaction~ transactions) String
        -toRow(Transaction transaction) String
        -escape(String value) String
    }

    class JsonExporterAdapter {
        -JsonMapper mapper
        +getFormat() "json"
        +getContentType() "application/json; charset=UTF-8"
        +getFileName() "transaksi.json"
        +export(List~Transaction~ transactions) String
    }

    FinanceFacade --> Exporter : uses
    Exporter <|.. CsvExporterAdapter : adapts to CSV
    Exporter <|.. JsonExporterAdapter : adapts to JSON
```

---

## 8. Alur Eksekusi (Sequence Diagram: Tambah Transaksi & Pengecekan Budget)

```mermaid
sequenceDiagram
    autonumber
    actor User as Pengguna (Browser)
    participant C as TransaksiController
    participant F as FinanceFacade
    participant B as TransactionBuilder
    participant Reg as TransactionFactoryRegistry
    participant TFac as ConcreteFactory
    participant R as TransactionRepository
    participant BS as BudgetService
    participant O as BudgetAlertListener

    User->>C: POST /transaksi (form data)
    C->>F: addTransaction(type, amount, category, note, date)
    F->>B: TransactionBuilder.create()...build()
    B->>Reg: resolve(type)
    Reg-->>B: IncomeFactory / ExpenseFactory
    B->>TFac: createTransaction(...)
    TFac-->>B: instance Income / Expense
    B-->>F: Transaction instance
    F->>R: save(transaction)
    R-->>R: tulis ke data/transaksi.json
    F->>BS: check(allTransactions)
    alt Pengeluaran > Batas Budget
        BS->>O: onBudgetExceeded(alertEvent)
        O-->>O: simpan alert di list
    end
    F-->>C: return Transaction
    C->>F: getAlerts()
    F-->>C: list alerts
    C-->>User: render index.html (tabel terupdate, progress bar, & alert muncul)
```
