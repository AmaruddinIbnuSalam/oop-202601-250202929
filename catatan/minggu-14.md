# Catatan Minggu 14: Integrasi Individu

## Yang saya kerjakan
Saya menyambungkan seluruh lapisan aplikasi dari REST API Spring Boot hingga basis data PostgreSQL dengan menambahkan `JdbcAsetRepository` dan `JdbcPeminjamanRepository` yang membungkus kelas DAO dari modul inti. Saya juga membangun fitur peminjaman lengkap pada `PeminjamanController` dan `PeminjamanService` yang mencakup pengajuan, persetujuan, penolakan, serah terima, pengembalian beserta perhitungan denda, serta laporan peminjaman per periode di `LaporanController`. Selain itu, saya menyiapkan `Dockerfile`, `.dockerignore`, memperluas `docker-compose.yml`, menuntaskan seluruh tujuh butir keputusan aturan ambigu di `docs/asumsi.md` beserta tesnya, memperbarui diagram UML, dan menyusun laporan akhir di `docs/laporan-minggu-14.md`.

## Keputusan desain
1. **Pemisahan profil `jdbc` untuk repositori database:** `JdbcAsetRepository` dan `JdbcPeminjamanRepository` diberi anotasi `@Profile("jdbc")` dan `@Primary`. Langkah ini mencegah bentrok bean dengan implementasi memori bawaan serta menjaga tes Minggu 12 hingga 14 yang berjalan tanpa database tetap terisolasi dan hijau, sementara saat dijalankan lewat Docker Compose profil `jdbc` otomatis diaktifkan.
2. **Orkestrasi aturan bisnis di `PeminjamanService`:** Seluruh pemeriksaan ketersediaan aset, batas durasi peminjaman ruang sesuai `Varian`, deteksi bentrok jadwal dan kuota laptop lewat `JadwalPeminjaman`, transisi status lewat `Peminjaman.ubahStatus`, serta perhitungan denda melalui `LayananDenda` dipusatkan di `PeminjamanService` agar controller bebas dari logika bisnis maupun SQL.
3. **Konfigurasi Docker Compose yang tangguh:** `Dockerfile` memakai build multi-tahap agar image akhir hanya berisi JRE dan berkas JAR, sedangkan `docker-compose.yml` menambahkan pemeriksaan kesehatan basis data agar layanan API baru dijalankan setelah PostgreSQL siap menerima koneksi melalui nama host `db`.

## Kendala
Sempat terjadi konflik bean saat menyambungkan `JdbcAsetRepository` karena `InMemoryAsetRepository` sudah terdaftar sebagai komponen repositori bawaan, yang teratasi dengan penggunaan profil `jdbc`. Selain itu, di lingkungan lokal sempat muncul kendala port `5432` yang sudah terpakai oleh container lain sehingga pengujian penuh Docker Compose bergantung pada ketersediaan port tersebut, dan pada container API alamat koneksi basis data harus diarahkan ke nama layanan `db` bukan `localhost`.

## Penggunaan AI
- **Alat yang dipakai:** Antigravity (Google DeepMind)
- **Bagian yang dibantu AI:** Review arsitektur pemisahan profil repositori memori dan JDBC, perancangan alur layanan peminjaman serta penanganan pengecualian di `GlobalExceptionHandler`, pengecekan struktur `Dockerfile` dan `docker-compose.yml`, serta peninjauan kelengkapan `docs/asumsi.md` dan `docs/laporan-minggu-14.md`.
- **Prompt utama:**
  1. "Bagaimana cara menyambungkan `JdbcAsetRepository` ke `AsetService` tanpa menyebabkan konflik bean dengan `InMemoryAsetRepository` dan tanpa merusak tes Minggu 12 dan 13?"
  2. "Pada `PeminjamanService`, bagaimana urutan validasi yang tepat saat pengajuan dan pengembalian agar aturan batas durasi ruang, bentrok jadwal, kuota laptop, dan strategi denda dari modul inti terpakai seluruhnya?"
  3. "Apa saja hal penting yang perlu diperhatikan pada `Dockerfile` multi-stage dan `docker-compose.yml` agar Spring Boot baru menyala setelah PostgreSQL benar-benar siap?"
- **Yang saya ubah atau tolak dari saran AI, dan alasannya:** AI sempat menyarankan untuk menghapus `InMemoryAsetRepository` dan mengganti langsung kontrak `AsetRepository` agar hanya memakai JDBC. Saran tersebut saya tolak karena `InMemoryAsetRepository` ditandai sebagai berkas bawaan dosen dan pengujian unit API minggu 12–13 mengasumsikan penyimpanan memori yang bersih di tiap kasus uji, sehingga solusi memakai profil `jdbc` jauh lebih aman.
- **Satu hal yang saya pahami lebih baik sekarang:** Prinsip Dependency Inversion memungkinkan lapisan service dan controller tetap tidak berubah ketika implementasi penyimpanan berganti dari memori ke PostgreSQL, sedangkan orkestrasi container membutuhkan pemeriksaan kesehatan layanan agar ketergantungan antar layanan berjalan andal dari nol.

