# Catatan Minggu 12: REST API Dasar dengan Spring Boot

## Yang saya kerjakan
Saya mengimplementasikan endpoint REST dasar untuk pengelolaan aset pada `AsetController` dan logika aplikasinya pada `AsetService` menggunakan Spring Boot. Seluruh permintaan pembuatan aset diarahkan ke `AsetFactory` dari modul inti sebelum disimpan ke `InMemoryAsetRepository` dan dikembalikan sebagai `AsetResponse`. Saya juga menambahkan penanganan pengecualian terpusat di `GlobalExceptionHandler` agar kasus aset tidak ditemukan, kode aset ganda, dan argumen tidak sah mengembalikan kode status HTTP yang sesuai.

## Keputusan desain
1. **Pemisahan tanggung jawab controller dan service:** `AsetController` hanya menangani pemetaan rute HTTP, pengambilan parameter jalur maupun badan permintaan, serta penentuan kode status respons seperti dibuat dan tanpa konten. Seluruh alur pembuatan, pencarian, dan penghapusan data ditempatkan di `AsetService`.
2. **Pemetaan `AsetRequest` ke `AsetFactory` secara aman terhadap nilai kosong:** Karena atribut khusus pada `AsetRequest` bersifat opsional bergantung jenis asetnya, pemetaan dilakukan berdasarkan nilai `JenisAset`. Untuk jenis ruang, nilai kapasitas bertipe bilangan bulat dikonversi menjadi teks hanya jika tidak bernilai kosong agar validasi tetap ditangani secara seragam oleh `AsetFactory`.
3. **Penanganan error terpusat:** `GlobalExceptionHandler` memetakan `AsetTidakDitemukanException` ke status tidak ditemukan, `AsetSudahAdaException` ke status konflik, dan `IllegalArgumentException` ke status permintaan tidak sah dalam format seragam `KesalahanApi`.

## Kendala
Pada awalnya sempat muncul kebingungan mengenai cara menangani atribut khusus yang tidak relevan atau bernilai kosong saat `AsetRequest` diteruskan ke `AsetFactory`, karena konversi langsung dari bilangan kosong ke teks dapat memicu kesalahan pembacaan angka atau referensi kosong. Masalah ini diselesaikan dengan melakukan pemeriksaan nilai kosong sebelum konversi dan membiarkan `AsetFactory` memvalidasi kelengkapan atribut per jenis aset. Selain itu, saat menjalankan modul API secara terpisah, modul inti perlu dipasang terlebih dahulu ke repositori Maven lokal agar perubahan terbaru terbaca.

## Penggunaan AI
- **Alat yang dipakai:** Antigravity (Google DeepMind)
- **Bagian yang dibantu AI:** Review pemisahan lapisan antara `AsetController` dan `AsetService`, penataan pemetaan `AsetRequest` ke `AsetFactory`, serta penyusunan handler pengecualian pada `GlobalExceptionHandler`.
- **Prompt utama:**
  1. "Bagaimana cara memetakan field opsional pada `AsetRequest` ke `AsetFactory.buat` di `AsetService` agar aman jika ada field bertipe `Integer` atau teks yang bernilai kosong?"
  2. "Untuk `DELETE /api/aset/{kode}`, apakah lebih baik mengembalikan status tidak ditemukan melalui pengecualian di `AsetService` yang ditangkap `GlobalExceptionHandler` atau langsung di `AsetController`?"
  3. "Apakah `AsetService.buat` sudah aman mengecek kode ganda sebelum memanggil `AsetFactory`?"
- **Yang saya ubah atau tolak dari saran AI, dan alasannya:** AI sempat menyarankan untuk menambahkan validasi anotasi Jakarta langsung pada `AsetRequest` di minggu ini. Saran tersebut saya tunda karena sesuai panduan modul, penambahan anotasi validasi pada `AsetRequest` merupakan bagian dari tugas minggu ke-13, sehingga di minggu ini fokus tetap pada alur dasar controller, service, dan pemetaan respons HTTP.
- **Satu hal yang saya pahami lebih baik sekarang:** Arsitektur berlapis pada Spring Boot membuat controller tetap ringkas dan bebas dari logika bisnis, sementara `RestControllerAdvice` memungkinkan penanganan error seperti status tidak ditemukan atau permintaan tidak sah dikelola di satu tempat untuk semua endpoint.

