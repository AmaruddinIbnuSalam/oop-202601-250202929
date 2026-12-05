# Catatan Minggu 9: Exception Handling

## Yang saya kerjakan
Saya memperbarui konstruktor tiga kelas exception domain (`PeminjamanBentrokException`, `KuotaHabisException`, dan `StatusTidakSahException`) agar menyertakan konteks masalah tanpa pesan `TODO`. Selanjutnya saya mengimplementasikan `Peminjaman.ubahStatus(StatusPeminjaman)` sesuai tabel transisi status di `docs/aturan-bisnis.md` dan `JadwalPeminjaman.ajukan(Peminjaman)` untuk memvalidasi bentrok jadwal serta kuota laptop sebelum menambah data. Saya juga mencatat keputusan aturan ambigu `A-07` di `docs/asumsi.md` dan menambahkan tesnya di `mahasiswa/KeputusanJadwalStatusTest.java`.

## Keputusan desain
1. **Konstruktor exception domain:** Masing-masing exception menerima data konteks yang relevan (`kodeAset` pada `PeminjamanBentrokException`, `idPeminjam` dan `kuota` pada `KuotaHabisException`, serta status `asal` dan `tujuan` pada `StatusTidakSahException`) sehingga pesan error langsung informatif bagi pemanggil maupun tes.
2. **Tabel transisi pada `ubahStatus`:** Saya menggunakan `Map<StatusPeminjaman, Set<StatusPeminjaman>>` (`EnumSet`) untuk mendefinisikan perpindahan yang sah. Validasi dilakukan terlebih dahulu sebelum `this.status` diubah; jika tujuan `null` atau tidak terdaftar, `StatusTidakSahException` dilempar dan state objek `Peminjaman` tetap tidak berubah.
3. **Konsistensi state pada `ajukan` dan keputusan `A-07`:** `ajukan` memvalidasi `bentrok(baru)` dan kuota laptop aktif terlebih dahulu, baru memanggil `daftar.add(baru)` di baris terakhir sehingga jadwal tetap utuh bila terjadi kegagalan. Sesuai keputusan `A-07`, `DIAJUKAN` belum dihitung ke dalam kuota (hanya `DISETUJUI` dan `DIPINJAM`), dan `bentrok()` mengabaikan peminjaman berstatus `DITOLAK` atau `DIBATALKAN` agar slot yang batal bisa diajukan lagi.

## Kendala
Awalnya saya hampir membandingkan peminjam di `hitungLaptopAktif` dengan `p.getPeminjam().equals(...)`, padahal yang dibutuhkan tes dan lebih aman adalah membandingkan `id()` peminjam agar tetap konsisten jika ada objek `Peminjam` berbeda dengan ID sama. Selain itu, saya perlu memastikan `bentrok()` juga melewati status `DITOLAK` dan `DIBATALKAN` supaya aturan jadwal antara `bentrok()` dan `ajukan()` sinkron.

## Penggunaan AI
- **Alat yang dipakai:** Antigravity (Google DeepMind)
- **Bagian yang dibantu AI:** Review rancangan tabel transisi status pada `Peminjaman.ubahStatus`, pengecekan pesan konstruktor pada ketiga exception domain, serta peninjauan *edge case* pada `JadwalPeminjaman.ajukan` dan `KeputusanJadwalStatusTest`.
- **Prompt utama:**
  1. "Saya sudah merancang aturan transisi status dari `docs/aturan-bisnis.md` menggunakan `Map<StatusPeminjaman, EnumSet>` untuk `ubahStatus`. Tolong cek apakah ada transisi yang terlewat dan pastikan status tidak berubah saat melempar `StatusTidakSahException`."
  2. "Apakah pada `JadwalPeminjaman.ajukan`, peminjaman berstatus `DITOLAK` dan `DIBATALKAN` sebaiknya difilter di `ajukan` saja atau langsung di `bentrok`? Jelaskan dampaknya."
- **Yang saya ubah atau tolak dari saran AI, dan alasannya:** AI sempat memberi opsi mengembalikan `IllegalArgumentException` jika parameter `ubahStatus` bernilai `null`. Saya ubah agar tetap melempar `StatusTidakSahException(status, null)` supaya seluruh kegagalan perpindahan status konsisten memakai exception domain. Selain itu, saya memilih meletakkan filter `DITOLAK`/`DIBATALKAN` langsung di `bentrok()` alih-alih hanya di `ajukan()` agar kedua method tetap konsisten.
- **Satu hal yang saya pahami lebih baik sekarang:** Exception domain bukan sekadar penanda error, tetapi kontrak agar objek tidak pernah berakhir dalam state setengah jadi (*atomic failure*): semua pemeriksaan diselesaikan lebih dulu sebelum mutasi `status` atau `daftar` dijalankan.
