# Catatan Minggu 3: Inheritance


## Yang saya kerjakan
Saya mengimplementasikan tiga subclass (`Ruang`, `Laptop`, `AlatLab`) yang mewarisi dari kelas induk `Aset`. Setiap subclass memiliki field khusus, konstruktor yang memanggil `super(...)`, getter, dan mengoverride metode `getJenis()` sesuai tipe aset.

## Keputusan desain
- Memindahkan validasi umum (seperti nomor inventaris tidak boleh kosong) ke kelas induk `Aset` agar tidak duplikasi kode.
- Menambahkan validasi khusus di masing‑masing subclass (kapasitas > 0, spesifikasi tidak kosong, laboratorium tidak null).
- Memilih inheritance karena semua jenis aset berbagi sifat dasar yang sama; komposisi dipertimbangkan bila sebuah aset memiliki beberapa peran sekaligus.

## Kendala
- Kesulitan mengoverride `getJenis()` dengan tipe enum yang tepat; teratasi dengan menambahkan enum `JenisAset` dan mengimportnya di tiap file.
- Menentukan mana field yang harus berada di kelas induk vs subclass; akhirnya memutuskan hanya field `nama` dan `nomorInventaris` di induk.

## Penggunaan AI
- **Alat yang dipakai:** Chat GPT.
- **Bagian yang dibantu AI:** Penulisan konstruktor dan getter untuk masingmasing subclass, serta contoh implementasi `getJenis()`.
- **Prompt utama:** "Implementasikan subclass `Ruang`, `Laptop`, dan `AlatLab` dengan inheritance, pastikan validasi dan override method `getJenis()`."
- **Yang saya ubah atau tolak dari saran AI, dan alasannya:** AI menyarankan menggunakan anotasi Lombok untuk getter; saya menolak karena proyek belum mengkonfigurasi Lombok sehingga menulis getter manual lebih aman.
- **Satu hal yang saya pahami lebih baik sekarang:** Kapan inheritance lebih tepat dibanding komposisi, terutama ketika ada perilaku bersama yang kuat di seluruh subclass. 
