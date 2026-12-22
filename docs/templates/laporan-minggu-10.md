# Laporan Singkat Minggu 10: Design Pattern (Factory & Strategy) dan Unit Test

1. **Tujuan dan ruang lingkup**  
   Pada minggu ke-10, pekerjaan berfokus pada penerapan dua design pattern di modul `core/`: pola **Factory** melalui `AsetFactory.buat(...)` sebagai satu pintu pembuatan objek `Aset`, serta pola **Strategy** melalui `LayananDenda` yang menerima implementasi `AturanDenda` lewat konstruktor. Selain itu, saya menambahkan rangkaian unit test buatan sendiri di paket `id.ac.upb.asetpinjam.mahasiswa` untuk menguji keputusan desain pada `docs/asumsi.md` dan perilaku kedua pattern tersebut.

2. **Desain**  
   - **`AsetFactory` (`factory/AsetFactory.java`):** Menyediakan metode statis `buat(JenisAset, String, String, String...)` dengan validasi awal untuk `jenis` atau `atribut` yang `null`, lalu memetakan pembuatan ke `Ruang`, `Laptop`, atau `AlatLab` melalui helper privat per jenis. Kesalahan jumlah atribut, kegagalan parsing angka kapasitas ruang, maupun nilai enum `TingkatRisiko` yang tidak dikenal dibungkus menjadi `IllegalArgumentException` agar kontrak kesalahannya seragam.
   - **`LayananDenda` (`denda/LayananDenda.java`):** Menyimpan `AturanDenda` dalam field `private final` yang disuntikkan melalui konstruktor (menolak `null` dengan `IllegalArgumentException`). Metode `hitung(Aset, int)` memvalidasi `aset` tidak `null` lalu mendelegasikan perhitungan ke strategi yang terpasang (`DendaFlat` atau `DendaProgresif`) tanpa perlu mengubah kode `LayananDenda`.
   - **Unit Test Mahasiswa (`mahasiswa/AturanMahasiswaTest.java`):** Ditulis dengan struktur Arrange–Act–Assert (AAA) untuk memverifikasi aturan asumsi `A-03`, `A-05`, `A-06`, pertukaran strategi denda, kesesuaian tarif `Varian.aktif()`, serta penanganan input tidak valid pada `AsetFactory`.

3. **Hasil**  
   Seluruh tes dosen (`Minggu01Test` sampai `Minggu10PatternTest`) dan tes buatan sendiri di folder `mahasiswa/` (total 13 metode `@Test` pada `BatasBentrokTest`, `KeputusanJadwalStatusTest`, dan `AturanMahasiswaTest`) berhasil dijalankan dan lulus hijau melalui skrip `.\scripts\uji.ps1 -Minggu 10`.

4. **Keputusan dan asumsi**  
   Keputusan yang dikawal pada tes minggu ini merujuk pada [docs/asumsi.md](asumsi.md):
   - **A-01 & A-03:** Slot berurutan di batas jam tidak bentrok, dan satu peminjam boleh meminjam aset yang sama dua kali pada hari yang sama selama slot waktunya terpisah.
   - **A-05:** Aset berstatus `RUSAK` atau kondisi `RUSAK_BERAT` tidak bisa dipinjam, sedangkan `RUSAK_RINGAN` yang `TERSEDIA` masih boleh dipinjam.
   - **A-06:** Status `DIAJUKAN` tidak bisa langsung ke `DIBATALKAN` dan tetap harus mengikuti tabel transisi ketat pada `Peminjaman.ubahStatus`.
   - **A-07:** Status `DITOLAK`/`DIBATALKAN` tidak menempati jadwal dan `DIAJUKAN` tidak mengurangi kuota laptop aktif.

   Tes yang paling penting menurut saya adalah tes pertukaran strategi `LayananDenda` dan tes batas input `AsetFactory`, karena kedua komponen ini akan menjadi pondasi saat memuat data dari database di minggu ke-11 dan memproses transaksi di lapisan service pada minggu ke-12.

5. **Kendala dan solusi**  
   Kendala utama adalah memastikan input teks pada `AsetFactory` tetap toleran terhadap spasi atau huruf kecil (misalnya `" sedang "` untuk `TingkatRisiko`) tanpa melonggarkan validasi terhadap nilai yang salah. Solusinya adalah menerapkan `.trim()` saat parsing kapasitas dan `.trim().toUpperCase()` sebelum `TingkatRisiko.valueOf(...)`, lalu membungkus pengecualian parsing ke dalam `IllegalArgumentException`.

6. **Refleksi**  
   Manfaat testing yang paling terasa adalah rasa aman saat mengubah atau menambah validasi: ketika terjadi perubahan pada aturan atau pesan kesalahan, tes langsung memberi umpan balik dalam hitungan detik. Bila mengulang dari awal, saya akan menulis daftar skenario uji di kertas terlebih dahulu sebelum menulis kode implementasi agar kasus batas seperti input kosong atau `null` langsung terpikirkan sejak awal.

