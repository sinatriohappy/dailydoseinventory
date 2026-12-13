# DailyDose Inventory

Desktop **Inventory Management & Point-of-Sale (POS)** application built with **Java 21**, **JavaFX 21**, **SQLite**, and **Maven**. Designed around clean OOP principles, MVC + DAO separation, Singleton database management, and role-based access control.

![Java 21](https://img.shields.io/badge/Java-21-18181B?style=flat-square&logo=openjdk&logoColor=white)
![JavaFX 21](https://img.shields.io/badge/JavaFX-21.0.3-18181B?style=flat-square&logo=openjdk&logoColor=white)
![SQLite](https://img.shields.io/badge/SQLite-JDBC-18181B?style=flat-square&logo=sqlite&logoColor=white)
![Maven](https://img.shields.io/badge/Build-Maven-18181B?style=flat-square&logo=apachemaven&logoColor=white)
![License: MIT](https://img.shields.io/badge/License-MIT-18181B?style=flat-square)

---

## Features

### Role-Based Access Control (`SessionManager`)
- **Admin / Owner:** Full access to master inventory management, supplier restocking (`Pembelian`), purchase history, user management, and total profit analytics.
- **Staf:** Scoped to POS cashier checkout (`Kasir`) and sales history (`Riwayat Penjualan`). Profit figures, master inventory edits, and supplier purchase records remain protected.

### Inventory & OOP Domain Modeling
- **Polymorphic Product Hierarchy:** Abstract `Barang` base class extended by:
  - `BarangKonsumsi` — tracks expiration dates (`tgl_kadaluarsa`).
  - `BarangPecahBelah` — tracks material attributes (`material`).
- **Transaction-Driven Stock Control:** Stock quantities are modified exclusively through validated business methods (`tambahStok` during supplier restocking and `kurangiStok` during POS sales with insufficient-stock exception checks).

### Operational Modules
- **Dashboard:** Displays role-aware welcome status, real-time low-stock alerts (`stok <= 5`), and net profit totals (Admin-only).
- **POS Cashier (`Kasir`):** Processes customer sales, automatically deducts inventory, records line-item profits, and logs transaction history.
- **Supplier Restock (`Pembelian`):** Records incoming supplier restocks with purchase cost (`harga_beli`) and supplier store tracking (`nama_toko`).
- **Zero-Config Database Initialization:** `DatabaseHelper` automatically creates `InventoryDB.db`, enforces foreign keys (`PRAGMA foreign_keys = ON`), applies idempotent column migrations, and seeds a default admin account on first launch.

---

## Architecture

```mermaid
flowchart LR
    V["FXML Views"] --> C["JavaFX Controllers"]
    C --> S["SessionManager (RBAC)"]
    C --> D["DAO Layer"]
    D --> M["OOP Models (Barang)"]
    D --> DB["DatabaseHelper (Singleton)"]
    DB --> SQL[("SQLite · InventoryDB.db")]
```

### Project Structure

```text
dailydoseinventory/
├── pom.xml
├── InventoryDB.db
└── src/main/
    ├── java/com/dailydose/
    │   ├── Launcher.java                # Non-Application entry point for IDE runs
    │   ├── MainApp.java                 # JavaFX Application bootstrap
    │   ├── controller/                  # Dashboard, Inventory, Kasir, Pembelian, Riwayat, User, Login
    │   ├── dao/                         # BarangDAO, PenjualanDAO, PembelianDAO, UserDAO
    │   ├── model/                       # Abstract Barang, BarangKonsumsi, BarangPecahBelah, Transactions, User
    │   └── util/                        # DatabaseHelper (Singleton), SessionManager
    └── resources/com/dailydose/view/    # FXML layouts (dashboard, inventory, kasir, login, pembelian, riwayat, user)
```

---

## Database Schema

`DatabaseHelper` initializes six relational tables inside `InventoryDB.db`:

| Table | Purpose |
| :--- | :--- |
| `users` | Stores account credentials and roles (`Admin`, `Staf`). |
| `barang` | Master product catalog supporting `Konsumsi` and `PecahBelah` attributes, sell price, buy cost, and stock. |
| `penjualan` | Sales transaction headers with total payment, calculated profit, and cashier user reference. |
| `detail_penjualan` | Line items per sale linking products, quantities, subtotals, and item profits. |
| `pembelian` | Supplier restock headers with total cost, supplier store name, and responsible Admin. |
| `detail_pembelian` | Line items per restock recording restocked quantities and purchase prices. |

---

## Getting Started

### Prerequisites
- **JDK 21** or newer
- **Apache Maven 3.8+**

### Run via Maven CLI

```bash
git clone https://github.com/sinatriohappy/dailydoseinventory.git
cd dailydoseinventory
mvn test         # Run JUnit 5 unit tests
mvn javafx:run   # Launch the desktop application
```

### Run via IntelliJ IDEA
1. Open the repository as a Maven project and allow dependencies to sync.
2. Create a Run Configuration with **`com.dailydose.Launcher`** as the Main Class (wraps `MainApp.main()` to avoid JavaFX runtime module issues when launched directly from an IDE).
3. Run the configuration.

### Default Seed Account

When the `users` table is empty on first startup, a default Admin account is automatically created:

| Username | Password | Role |
| :--- | :--- | :--- |
| `admin` | `admin123` | `Admin` |
