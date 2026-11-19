# Prinsip SOLID di Kode Aset-Pinjam

Dokumen ini menjelaskan **empat** prinsip SOLID yang terlihat (atau diperkuat dengan refactor kecil) di
kode proyek `aset-pinjam`. Minimal dua prinsip wajib; empat disertakan agar analisis lebih lengkap.

---

## 1. Single Responsibility Principle (SRP)

> *Sebuah kelas hanya boleh memiliki satu alasan untuk berubah.*

### Kelas terkait

| Kelas | Paket | Tanggung jawab tunggal |
|---|---|---|
| `Peminjaman` | `model` | Menyimpan data satu transaksi peminjaman dan memvalidasi perpindahan status. |
| `JadwalPeminjaman` | `jadwal` | Mengelola koleksi peminjaman di memori (tambah, cari bentrok, hapus, ajukan). |
| `KatalogAset` | `katalog` | Mengelola koleksi aset di memori (tambah, semua, cari). |

### Alasan

Kelas `Peminjaman` **tidak** mengelola koleksi, tidak tahu cara menyimpan ke database, dan tidak
menghitung denda. Ketiga hal itu masing-masing ditangani oleh `JadwalPeminjaman`, `JdbcPeminjamanDAO`,
dan `LayananDenda`. Jika aturan perpindahan status berubah, hanya `Peminjaman` yang perlu disentuh;
jika logika penjadwalan berubah, hanya `JadwalPeminjaman` yang berubah.

---

## 2. Open/Closed Principle (OCP)

> *Kelas terbuka untuk perluasan, tertutup untuk modifikasi.*

### Kelas terkait

| Kelas / Antarmuka | Paket | Peran |
|---|---|---|
| `Aset` | `model` | Kelas abstrak; mendefinisikan `hitungDenda()` sebagai template. |
| `Laptop`, `AlatLab`, `Ruang` | `model` | Masing-masing meng-override `hitungDenda()` dengan multiplier berbeda (2×, 4×, 1×). |

### Alasan

Ketika jenis aset baru ditambahkan (mis. `Proyektor`), cukup buat subkelas baru yang meng-override
`hitungDenda()` dan `getJenis()`. Kelas `Aset`, `KatalogAset`, dan `LayananDenda` **tidak perlu
dimodifikasi** sama sekali. Ini adalah OCP berbasis inheritance: hierarki terbuka untuk diperluas,
kelas inti tertutup dari modifikasi.

Prinsip yang sama juga terlihat pada antarmuka `AturanDenda`: menambahkan strategi denda baru
(mis. `DendaMingguan`) cukup dengan membuat kelas baru yang mengimplementasikan `AturanDenda` —
`LayananDenda` tidak perlu disentuh.

---

## 3. Liskov Substitution Principle (LSP)

> *Objek subkelas harus dapat menggantikan objek superkelas tanpa merusak perilaku program.*

### Kelas terkait

| Hierarki | Kelas |
|---|---|
| `Aset` → `Laptop`, `AlatLab`, `Ruang` | Semua subkelas memenuhi kontrak `bisaDipinjam()` dan `hitungDenda()`. |

### Alasan

`KatalogAset` menyimpan `List<Aset>` dan memanggil `bisaDipinjam()` tanpa peduli apakah objeknya
`Laptop`, `AlatLab`, atau `Ruang`. Semua subkelas:
- Tidak memperkecil precondition (konstruktor masing-masing memvalidasi argumennya sendiri).
- Tidak memperluas postcondition (`hitungDenda()` selalu mengembalikan nilai ≥ 0 untuk hari ≥ 0).
- Tidak melanggar invariant (`status` dan `kondisi` tetap valid berkat setter di `Aset`).

Karena itu, kode seperti `for (Aset a : katalog.semua()) { a.bisaDipinjam(); }` bekerja benar
untuk seluruh jenis aset tanpa `instanceof` atau cast.

---

## 4. Dependency Inversion Principle (DIP)

> *Modul tingkat tinggi tidak boleh bergantung pada modul tingkat rendah. Keduanya harus bergantung
> pada abstraksi.*

### Kelas terkait

| Kelas | Bergantung pada | Bukan pada |
|---|---|---|
| `LayananDenda` | `AturanDenda` *(interface)* | `DendaFlat` atau `DendaProgresif` secara langsung |
| `JdbcPeminjamanDAO` | `AsetDAO` *(interface)* | `JdbcAsetDAO` secara langsung |

### Alasan

`LayananDenda` menerima `AturanDenda` lewat konstruktor (dependency injection). Pemilihan strategi
(`DendaFlat` vs `DendaProgresif`) dilakukan oleh pemanggil, bukan oleh `LayananDenda` itu sendiri.
Ini memudahkan:
- **Pengujian**: tinggal inject `AturanDenda` palsu (mock/stub).
- **Perluasan**: tambah `DendaMingguan` tanpa menyentuh `LayananDenda`.

Pola yang sama ada di `JdbcPeminjamanDAO`: bergantung pada antarmuka `AsetDAO`, bukan pada
`JdbcAsetDAO` secara konkret, sehingga implementasi DAO dapat diganti (mis. in-memory untuk tes)
tanpa mengubah `JdbcPeminjamanDAO`.

---

## Ringkasan

| Prinsip | Kelas Utama | Bukti dalam kode |
|---|---|---|
| **SRP** | `Peminjaman`, `JadwalPeminjaman`, `KatalogAset` | Tiap kelas punya satu tanggung jawab yang berbeda |
| **OCP** | `Aset` + subkelas; `AturanDenda` + implementor | Jenis/strategi baru ditambah tanpa ubah kelas inti |
| **LSP** | `Laptop`, `AlatLab`, `Ruang` | Dapat dipakai polimorfis via `List<Aset>` tanpa `instanceof` |
| **DIP** | `LayananDenda`, `JdbcPeminjamanDAO` | Bergantung pada interface, bukan kelas konkret |
