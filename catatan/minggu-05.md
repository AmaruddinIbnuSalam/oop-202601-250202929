# Catatan Minggu 05: Abstraction

## Yang saya kerjakan
Saya mengisi `bisaDipinjam()` di kelas `Aset` agar mengembalikan `true` hanya jika status `TERSEDIA` dan kondisi bukan `RUSAK_BERAT`. Saya juga memastikan kelas `Aset` sudah bersifat `abstract` dan method `hitungDenda(int)` dideklarasikan abstrak sehingga tiap subclass wajib mengimplementasikannya. Selanjutnya saya mengimplementasikan interface `AturanDenda` di dua kelas: `DendaFlat` yang mendelegasikan langsung ke `aset.hitungDenda(hari)`, dan `DendaProgresif` yang menambah penalti kuadratik agar semakin lama semakin mahal. Setelah menjalankan tes minggu 1 sampai 5, semua tes lolos tanpa ada yang gagal.

## Keputusan desain
Saya memilih `Aset` sebagai **abstract class** (bukan interface) karena ia sudah memiliki state (field `kode`, `nama`, `status`, `kondisi`) dan perilaku bersama yang nyata (`validasiTeks`, `hitungDendaDasar`). Interface hanya berisi kontrak tanpa implementasi, sehingga `DapatDipinjam` dan `AturanDenda` yang benar-benar hanya berupa kontrak dijadikan interface. Ini sesuai dengan panduan: pilih abstract class jika ada state atau implementasi bersama, pilih interface jika hanya kontrak.

Untuk `DendaProgresif`, rumus yang saya pilih adalah:
```
hitung = dasar + (hariTerlambat² × 500)
```
- `dasar` = `aset.hitungDenda(hariTerlambat)` (sama dengan flat)  
- Penalti kuadratik menjamin tidak pernah turun dan pada hari ke-30 pasti lebih mahal dari flat (penalti hari 30 = 900 × 500 = 450.000, selalu lebih besar dari 0).  
- Pada 0 hari: `dasar = 0`, penalti = 0, total = 0. ✓

Rumus ini saya catat juga di `docs/asumsi.md` (lihat Keputusan Anda, minggu 5).

## Kendala
Sempat bingung membedakan kapan pakai `abstract class` dan kapan pakai `interface`. Setelah menelusuri kode, saya sadar perbedaan utamanya ada di keberadaan state: `Aset` punya field, jadi abstract class; `DapatDipinjam` dan `AturanDenda` tidak punya field apapun, jadi interface sudah cukup. Kendala lain adalah memastikan tes minggu 2 (yang memakai `TestSupport.aset(...)`) masih jalan setelah `Aset` menjadi abstract — ternyata `TestSupport` sudah dipersiapkan dosen agar otomatis memakai `Ruang`, sehingga tidak ada yang perlu saya ubah.

## Penggunaan AI
- **Alat yang dipakai:** Antigravity (Google DeepMind)
- **Bagian yang dibantu AI:** pengecekan apakah logika `DendaProgresif` memenuhi semua syarat tes (tidak turun, tidak lebih murah dari flat, pada hari 30 lebih mahal dari flat, pada 0 hari hasilnya 0).
- **Prompt utama:**
  1. "cara - Memilih antara abstract class dan interface. - Mengimplementasikan interface.
  2. "apakah rumus `dasar + (hari² × 500)` memenuhi semua syarat tes DendaProgresif? jelaskan per syarat"
- **Yang saya ubah atau tolak dari saran AI, dan alasannya:** AI awalnya menyarankan konstanta penalti yang lebih kecil (100 per hari²). Saya ubah menjadi 500 agar lebih jelas membuktikan pada hari ke-30 nilainya jauh di atas flat, tidak sekadar sedikit lebih besar. Selain itu, narasi catatan saya tulis ulang dengan kata-kata saya sendiri agar lebih mencerminkan proses berpikir saya, bukan hanya mengikuti struktur yang dihasilkan AI.
- **Satu hal yang saya pahami lebih baik sekarang:** Perbedaan abstract class dan interface bukan soal "mana yang lebih canggih", melainkan soal apakah ada state dan implementasi bersama. Kalau ada, pakai abstract class; kalau hanya kontrak perilaku, pakai interface.
