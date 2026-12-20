# Catatan Minggu 10: Design Pattern (Factory & Strategy) dan Unit Test

## Yang saya kerjakan
Saya mengimplementasikan pola Factory pada metode `AsetFactory.buat` sebagai satu pintu pembuatan objek aset (`Ruang`, `Laptop`, dan `AlatLab`) beserta validasi input atributnya. Selanjutnya, saya melengkapi kelas `LayananDenda` dengan pola Strategy agar aturan perhitungan denda (`AturanDenda`) disuntikkan melalui konstruktor tanpa bergantung pada satu implementasi tertentu. Saya juga menambahkan enam unit test baru pada paket `mahasiswa` (`AturanMahasiswaTest`), melengkapi dokumentasi keputusan aturan bisnis `A-03`, `A-05`, dan `A-06` di `docs/asumsi.md`, serta menyusun laporan singkat di `docs/laporan-minggu-10.md`.

## Keputusan desain
1. **Validasi terpusat pada `AsetFactory.buat`:** Pembuatan tiap jenis aset dipisahkan ke metode pembantu internal agar pemeriksaan jumlah atribut dan konversi tipe data lebih rapi. Kesalahan format angka kapasitas maupun nama enum `TingkatRisiko` ditangkap lalu dilempar ulang sebagai `IllegalArgumentException` supaya pemanggil hanya berhadapan dengan satu jenis exception validasi input.
2. **Normalisasi input teks pada Factory:** Nilai kapasitas ruang dan `TingkatRisiko` dibersihkan dengan pemangkasan spasi serta penyesuaian huruf kapital sebelum diparsing, sehingga variasi penulisan ringan dari input teks atau basis data tetap diterima selama nilainya sah.
3. **Injeksi dependensi pada `LayananDenda`:** Field strategi disimpan sebagai `private final` agar tidak bisa diubah setelah objek dibuat, dan baik konstruktor maupun metode `hitung` menolak argumen `null` dengan `IllegalArgumentException`.
4. **Cakupan unit test mahasiswa:** Bersama tes minggu sebelumnya (`BatasBentrokTest` dan `KeputusanJadwalStatusTest`), total ada 13 tes mandiri yang mengawal aturan ambigu di `docs/asumsi.md`, kesesuaian tarif `Varian.aktif()`, serta kasus gagal pada `AsetFactory` dan `LayananDenda`.

## Kendala
Sempat ada keraguan apakah `AsetFactory` sebaiknya mengembalikan `null` atau melempar `IllegalArgumentException` ketika array `atribut` bernilai `null` atau jumlah elemennya tidak sesuai. Setelah mencocokkan dengan aturan pasti pada `docs/minggu-10.md` dan tes `Minggu10PatternTest`, seluruh kondisi input tidak valid tersebut harus seragam melempar `IllegalArgumentException`. Selain itu, saya juga memastikan keputusan `A-06` (penolakan pembatalan langsung dari status `DIAJUKAN`) konsisten dengan tabel transisi status yang sudah ditetapkan pada minggu ke-9.

## Penggunaan AI
- **Alat yang dipakai:** Antigravity (Google DeepMind)
- **Bagian yang dibantu AI:** Review rancangan validasi input pada `AsetFactory.buat`, pengecekan kontrak pola Strategy di `LayananDenda`, serta peninjauan skenario uji di `AturanMahasiswaTest` agar sesuai dengan butir `docs/asumsi.md`.
- **Prompt utama:**
  1. "Saya sudah merancang skenario tes untuk keputusan `A-03`, `A-05`, dan `A-06` di `docs/asumsi.md`. Tolong periksa apakah kasus uji pada `AturanMahasiswaTest` sudah menguji batas input yang tepat tanpa tumpang tindih dengan tes bawaan."
  2. "Untuk `AsetFactory.buat`, bagaimana cara terbaik membungkus `NumberFormatException` dan kesalahan `Enum.valueOf` menjadi `IllegalArgumentException` agar tetap bersih dan mudah dibaca?"
  3. "Apakah `LayananDenda.hitung` perlu memvalidasi parameter `aset` agar tidak `null`, atau cukup mengandalkan validasi di dalam implementasi `AturanDenda`?"
- **Yang saya ubah atau tolak dari saran AI, dan alasannya:** AI sempat menyarankan agar `AsetFactory` menerima `DIAJUKAN` menuju `DIBATALKAN` dalam salah satu skenario uji `A-06`. Saran tersebut saya tolak karena pada proyek ini saya memilih mempertahankan tabel transisi status ketat dari `docs/aturan-bisnis.md` di mana `DIAJUKAN` hanya bisa menuju `DISETUJUI` atau `DITOLAK`. Saya juga menambahkan normalisasi huruf kapital pada parsing `TingkatRisiko` agar lebih aman saat nanti dipakai membaca data string dari database di minggu ke-11.
- **Satu hal yang saya pahami lebih baik sekarang:** Pola Factory dan Strategy sama-sama memisahkan logika yang sering berubah (pembuatan objek berdasarkan jenis dan pemilihan rumus denda) dari kode pemanggilnya, sehingga perubahan atau penambahan aturan baru cukup dilakukan di satu tempat dan langsung bisa dibuktikan dengan unit test.

