# Catatan Minggu 7: Koleksi

## Yang saya kerjakan
Saya melengkapi empat method pada `JadwalPeminjaman.java`, yaitu `bentrok`, `semuaUrutMulai`, `perAset`, dan `hapus`. Selain itu, saya memutuskan aturan batas waktu bentrok di `docs/asumsi.md` (entri `A-01`) lalu menuliskan pengujiannya pada `mahasiswa/BatasBentrokTest.java` dengan menghapus `@Disabled`.

## Keputusan desain
1. **Struktur data internal:** Saya tetap memakai `List<Peminjaman>` (`ArrayList`) sebagai penyimpanan utama di `JadwalPeminjaman`, tanpa menambah field `Map` atau `Set` permanen. Alasannya, `daftar` sudah dipakai oleh `daftarMutable()`, jumlah data jadwal di memori relatif kecil, dan struktur `Map<String, List<Peminjaman>>` cukup dibentuk saat `perAset()` dipanggil sehingga tidak perlu menjaga sinkronisasi dua koleksi setiap kali `tambah()` atau `hapus()` dijalankan.
2. **Perbandingan aset dan batas waktu di `bentrok`:** Pengecekan aset yang sama memakai `getAset().getKode().equals(...)` karena dua objek `Aset` dengan kode yang sama bisa dibuat dari instance yang berbeda. Untuk batas waktu (`09:00-11:00` dan `11:00-13:00`), saya memutuskan **tidak bentrok** menggunakan logika interval setengah terbuka (`ada.getMulai().isBefore(baru.getSelesai()) && baru.getMulai().isBefore(ada.getSelesai())`).
3. **Pengurutan dan pengelompokan:** `semuaUrutMulai()` menyalin `daftar` terlebih dahulu agar urutan internal tidak berubah lalu mengurutkannya dengan `Comparator.comparing(Peminjaman::getMulai)` dan mengembalikan `List.copyOf(...)`. `perAset()` memakai `HashMap` dengan `computeIfAbsent` untuk mengelompokkan berdasarkan kode aset, sedangkan `hapus(id)` memakai `removeIf` agar aman saat menghapus elemen dari `List`.

## Kendala
Awalnya saya sempat ragu apakah dua peminjaman dengan aset sama bisa dibandingkan langsung dengan `equals` pada objek `Aset`. Setelah melihat `TestSupport` dan kelas `Aset` yang belum meng-override `equals`, saya sadar pembandingan harus lewat `getKode()`. Selain itu, saya memastikan `semuaUrutMulai()` menyalin list dulu supaya list asli di `JadwalPeminjaman` tidak ikut teracak atau bisa diubah dari luar.

## Penggunaan AI
- Alat yang dipakai: tidak memakai
- Bagian yang dibantu AI: -
- Prompt utama: -
- Yang saya ubah atau tolak dari saran AI, dan alasannya: -
- Satu hal yang saya pahami lebih baik sekarang: Pemilihan koleksi bergantung pada kebutuhan akses dan mutasi; `List` cocok untuk menyimpan urutan peminjaman utama, `Comparator.comparing` mempermudah pengurutan tanpa mengubah struktur asli (pakai salinan), dan `Map` sangat membantu saat data perlu dikelompokkan berdasarkan key tertentu seperti kode aset.
