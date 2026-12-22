# Catatan Minggu 11: Persistensi Data: DAO dan JDBC

## Yang saya kerjakan
Saya mengimplementasikan akses data berbasis JDBC ke PostgreSQL pada kelas `JdbcAsetDAO` dan `JdbcPeminjamanDAO` agar lapisan logika bisnis terpisah dari detail kueri basis data. Seluruh operasi baca dan tulis menggunakan `PreparedStatement` dengan parameter terikat, manajemen sumber daya otomatis melalui try-with-resources, serta pembungkusan `SQLException` ke `DataAksesException`. Selain itu, saya menyiapkan berkas konfigurasi lingkungan lokal untuk koneksi PostgreSQL dan memverifikasi perilaku DAO terhadap basis data.

## Keputusan desain
1. **Pemetaan hierarki aset ke satu tabel:** Seluruh subkelas aset (`Ruang`, `Laptop`, dan `AlatLab`) disimpan pada satu tabel `aset` sesuai skema bawaan menggunakan pendekatan Single Table Inheritance. Kolom khusus milik jenis aset lain diisi nilai `NULL` melalui metode pembantu internal agar operasi simpan dan perbarui tetap konsisten.
2. **Rekonstruksi objek lewat `AsetFactory`:** Saat membaca baris hasil kueri pada `JdbcAsetDAO`, pembuatan objek aset selalu melewati `AsetFactory.buat`, kemudian status dan kondisi dipulihkan dari nilai kolom basis data masing-masing.
3. **Pengambilan data relasi pada `JdbcPeminjamanDAO`:** Metode `cariById` menggunakan kueri `JOIN` antara tabel `peminjaman` dan `peminjam` untuk mengambil identitas serta nama peminjam dalam satu kali kueri, sedangkan objek `Aset` tetap dimuat melalui `AsetDAO.cariByKode` agar pemetaan aset tetap terpusat. Status peminjaman dipulihkan memakai `setStatusDariPenyimpanan` agar tidak memicu validasi transisi status.

## Kendala
Saat mencoba menyalakan container PostgreSQL melalui Docker Compose, port bawaan `5432` sudah dipakai oleh container lain yang sedang aktif di mesin lokal sehingga container baru gagal melakukan binding port. Selain itu, pengujian `Minggu11DaoTest` akan otomatis dilewati oleh JUnit jika variabel lingkungan koneksi basis data belum diatur pada sesi terminal yang menjalankan Maven.

## Penggunaan AI
- **Alat yang dipakai:** Antigravity (Google DeepMind)
- **Bagian yang dibantu AI:** Review rancangan kueri `PreparedStatement` pada `JdbcAsetDAO` dan `JdbcPeminjamanDAO`, pemetaan kolom tipe spesifik aset, serta pengecekan penanganan `SQLException` menjadi `DataAksesException`.
- **Prompt utama:**
  1. "Tolong tinjau struktur `JdbcAsetDAO` agar seluruh operasi simpan, cari, perbarui, dan hapus memakai `PreparedStatement`, try-with-resources, dan `AsetFactory` tanpa duplikasi kode pemetaan."
  2. "Untuk `JdbcPeminjamanDAO.cariById`, lebih tepat mengambil data peminjam dengan `JOIN` atau kueri terpisah jika `Aset` tetap harus dimuat lewat `AsetDAO`?"
  3. "Bagaimana memastikan kode aset ganda dan input berbahaya seperti karakter kutip atau titik koma tertangani dengan aman di lapisan DAO?"
- **Yang saya ubah atau tolak dari saran AI, dan alasannya:** AI sempat menyarankan agar kueri `cariById` pada `JdbcPeminjamanDAO` langsung menggabungkan seluruh kolom tabel `aset` dalam satu `JOIN` besar. Saran tersebut saya tolak karena aturan proyek mewajibkan `Aset` dimuat melalui `AsetDAO` yang disuntikkan ke konstruktor, sehingga saya hanya melakukan `JOIN` ke tabel `peminjam` dan tetap mendelegasikan pemuatan aset ke `AsetDAO`.
- **Satu hal yang saya pahami lebih baik sekarang:** Penggunaan `PreparedStatement` dengan placeholder parameter tidak hanya mencegah SQL injection karena input diperlakukan murni sebagai nilai data, tetapi juga menjaga kode DAO tetap bersih saat berhadapan dengan tipe data khusus seperti `Timestamp` dan nilai `NULL` yang memiliki tipe SQL eksplisit.

