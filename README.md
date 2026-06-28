# 🛒 Berkah Jaya POS — Point of Sale System

Sistem kasir modern untuk **Toko Berkah Jaya** — dibangun dengan Java Swing + MySQL.

---

## 📁 Struktur Project

```
BerkahJaya/
├── src/
│   └── berkahjaya/
│       ├── Main.java               ← Entry point
│       ├── model/                  ← Model / POJO
│       │   ├── User.java
│       │   ├── Barang.java
│       │   ├── Customer.java
│       │   ├── Penjualan.java
│       │   └── DetailPenjualan.java
│       ├── dao/                    ← Data Access Objects (SQL)
│       │   ├── UserDAO.java
│       │   ├── BarangDAO.java
│       │   ├── CustomerDAO.java
│       │   └── PenjualanDAO.java
│       ├── ui/                     ← UI Forms & Panels
│       │   ├── LoginForm.java
│       │   ├── MainFrame.java
│       │   ├── DashboardPanel.java
│       │   ├── TransaksiPanel.java
│       │   ├── BarangPanel.java
│       │   ├── CustomerPanel.java
│       │   ├── LaporanPanel.java
│       │   └── UserPanel.java
│       └── util/
│           ├── DBConnection.java   ← Koneksi MySQL
│           └── ThemeUtil.java      ← Tema & Komponen UI
├── lib/                            ← Library JAR (lihat bagian Setup)
│   └── mysql-connector-j-x.x.x.jar
├── database.sql                    ← Script SQL database
└── .vscode/
    ├── launch.json
    └── settings.json
```

---

## 🛠️ Cara Setup di VS Code

### 1. Prasyarat
- **JDK 11+** (Java Development Kit)
- **MySQL 8.x** berjalan di localhost
- **VS Code** + Extension **"Extension Pack for Java"**

### 2. Import Database
```sql
-- Buka MySQL Workbench atau Terminal MySQL, jalankan:
SOURCE /path/to/BerkahJaya/database.sql;
```
Atau copy-paste isi `database.sql` ke MySQL Workbench dan Execute.

### 3. Download MySQL Connector
1. Download dari: https://dev.mysql.com/downloads/connector/j/
2. Pilih **Platform Independent → ZIP**
3. Ekstrak dan ambil file `mysql-connector-j-x.x.x.jar`
4. Taruh di folder `BerkahJaya/lib/`

### 4. Buka di VS Code
```
File → Open Folder → pilih folder BerkahJaya
```

### 5. Tambahkan JAR ke Classpath
Di VS Code, buka **Java Projects** panel (ikon kopi di sidebar kiri):
- Klik **+** di bagian "Referenced Libraries"
- Pilih file `lib/mysql-connector-j-x.x.x.jar`

### 6. Sesuaikan Koneksi Database
Edit `src/berkahjaya/util/DBConnection.java`:
```java
private static final String USERNAME = "root";    // ← username MySQL kamu
private static final String PASSWORD = "";        // ← password MySQL kamu
private static final String DB_NAME  = "db_berkahjaya";
```

### 7. Jalankan
Tekan **F5** atau klik **Run → Start Debugging**
(Atau klik tombol ▶ di `Main.java`)

---

## 🔐 Akun Default

| Username | Password  | Level  |
|----------|-----------|--------|
| admin    | admin123  | Admin  |
| kasir1   | kasir123  | Kasir  |
| kasir2   | kasir123  | Kasir  |

---

## ✨ Fitur Utama

| Fitur | Deskripsi |
|-------|-----------|
| 🔐 **Login** | Kasir login dengan username & password |
| 🔄 **Ganti Kasir** | Logout & login ulang dengan akun kasir lain |
| 📦 **Data Barang** | CRUD barang + kategori + stok |
| 👤 **Data Customer** | CRUD customer tetap |
| 🛒 **Transaksi** | Form POS: pilih customer, tambah item ke keranjang |
| ⚡ **Auto Harga** | Harga muncul otomatis saat barang dipilih (ActionListener) |
| ⚠️ **Validasi Stok** | Cegah transaksi jika stok tidak cukup (JOptionPane) |
| 🔄 **Update Stok** | Stok otomatis berkurang setelah transaksi disimpan |
| 📊 **Laporan** | Riwayat transaksi + detail item per faktur |
| ⚙️ **Kelola User** | Tambah/edit/hapus user kasir (admin only) |

---

## 📐 Arsitektur

```
UI Layer (javax.swing)
    ↕
DAO Layer (JDBC / PreparedStatement)
    ↕
MySQL Database (db_berkahjaya)
```

Pola: **MVC sederhana** — Model (POJO) + DAO (data access) + UI (view/controller)

---

## 🧪 Alur Transaksi

1. Kasir login
2. Pilih menu **Transaksi**
3. Pilih **Customer** dari JComboBox
4. Pilih **Barang** → harga otomatis muncul
5. Isi **Jumlah Beli** → subtotal otomatis dihitung
6. Klik **Tambah ke Keranjang**
7. Ulangi untuk item berikutnya
8. Klik **Simpan Transaksi** → data masuk DB, stok berkurang
