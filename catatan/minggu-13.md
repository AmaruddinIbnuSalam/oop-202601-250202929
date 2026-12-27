# Catatan Minggu 13: REST API Lanjutan dan Modern OOP

## Yang saya kerjakan
Saya menambahkan validasi input berbasis anotasi Jakarta pada `AsetRequest` serta mengaktifkan pemeriksaan `@Valid` di `AsetController`. Pada `GlobalExceptionHandler`, saya melengkapi pemetaan pengecualian termasuk kesalahan validasi per field ke bentuk respons seragam `KesalahanApi`. Selain itu, saya mengimplementasikan endpoint laporan `asetPerJenis` di `LaporanController` menggunakan Java Stream serta membuat kelas pembungkus generik `Halaman` untuk membuktikan penerapan generics yang type-safe.

## Keputusan desain
1. **Validasi umum di `AsetRequest`, validasi spesifik jenis di `AsetFactory`:** Anotasi `@NotNull` dan `@NotBlank` hanya dipasang pada field yang selalu wajib untuk semua jenis aset (`jenis`, `kode`, dan `nama`). Field yang bergantung pada jenis seperti `kapasitas`, `spesifikasi`, `nomorInventaris`, `laboratorium`, dan `tingkatRisiko` sengaja tidak diberi anotasi wajib di level DTO agar tidak memblokir jenis aset lain, melainkan tetap divalidasi secara khusus oleh `AsetFactory`.
2. **Pemetaan kesalahan terstruktur pada `GlobalExceptionHandler`:** Kesalahan validasi `MethodArgumentNotValidException` diekstrak dari daftar `FieldError` menjadi peta pasangan nama field dan pesan kesalahannya pada properti `kesalahan` di `KesalahanApi`, sedangkan pelanggaran domain (`IllegalArgumentException`), data tidak ditemukan (`AsetTidakDitemukanException`), dan kode ganda (`AsetSudahAdaException`) dikembalikan dengan kode status HTTP `400`, `404`, dan `409`.
3. **Agregasi laporan dengan Java Stream:** Metode `asetPerJenis` di `LaporanController` memproses daftar aset dari `AsetRepository` menggunakan stream dengan `Collectors.groupingBy` berdasarkan nama jenis aset dan `Collectors.counting` untuk menghasilkan peta jumlah per jenis secara deklaratif.
4. **Penerapan Generics melalui `Halaman<T>`:** Kelas record generik `Halaman` dibuat dengan parameter tipe `T` untuk membungkus potongan daftar data beserta metadata halaman, ukuran, dan total elemen. Penggunaan generics menjamin *compile-time type safety* tanpa perlu melakukan *casting* manual dan memungkinkan satu struktur pembungkus yang sama dipakai ulang untuk `AsetResponse`, `Peminjaman`, maupun entitas lain di masa depan.

## Kendala
Sempat muncul keraguan apakah field khusus seperti kapasitas ruang perlu diberi anotasi angka minimal di `AsetRequest`. Jika anotasi tersebut dipasang, validasi akan tetap berjalan atau memengaruhi skenario ketika field tersebut sengaja dikosongkan untuk jenis aset lain seperti laptop atau alat lab. Oleh karena itu, pemeriksaan kapasitas negatif dan kelengkapan atribut jenis tetap didelegasikan ke `AsetFactory` yang melempar `IllegalArgumentException`, lalu dipetakan oleh `GlobalExceptionHandler` menjadi respons `400` dengan pesan yang jelas.

## Penggunaan AI
- **Alat yang dipakai:** Antigravity (Google DeepMind)
- **Bagian yang dibantu AI:** Review strategi validasi DTO pada `AsetRequest`, penyusunan handler `MethodArgumentNotValidException` di `GlobalExceptionHandler`, perancangan agregasi stream di `LaporanController`, serta ide desain pembungkus generik `Halaman`.
- **Prompt utama:**
  1. "Bagaimana cara membatasi validasi Jakarta di `AsetRequest` agar hanya mengecek field wajib umum tanpa memblokir field opsional milik jenis aset lain?"
  2. "Di `GlobalExceptionHandler`, bagaimana cara mengubah daftar `FieldError` dari `MethodArgumentNotValidException` menjadi map `kesalahan` pada `KesalahanApi` secara rapi jika ada lebih dari satu error pada field yang sama?"
  3. "Berikan contoh kelas generik yang relevan untuk modul API Aset-Pinjam dan jelaskan manfaat type-safety-nya dibanding memakai tipe `Object`."
- **Yang saya ubah atau tolak dari saran AI, dan alasannya:** AI sempat menyarankan untuk membuat anotasi validasi kustom tingkat kelas pada `AsetRequest` guna memeriksa seluruh atribut per jenis sebelum masuk ke service. Saran tersebut saya tolak karena terlalu kompleks dan menduplikasi logika validasi yang sudah ada dan teruji pada `AsetFactory` di modul inti, sehingga lebih bersih jika aturan spesifik jenis tetap dipusatkan di satu tempat.
- **Satu hal yang saya pahami lebih baik sekarang:** Kombinasi `@Valid`, `RestControllerAdvice`, Java Stream, dan Generics membuat kode API jauh lebih deklaratif—validasi dan format error terpisah dari logika bisnis, agregasi data ringkas tanpa perulangan manual, dan struktur respons generik tetap aman secara tipe saat kompilasi.

