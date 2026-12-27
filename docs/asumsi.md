# Asumsi dan Keputusan Desain

Isi bagian ini sendiri. Satu entri per keputusan. Dinilai dari kejelasan alasan dan konsistensi dengan kode dan tes Anda,
bukan dari jawaban "benar".

Format tiap entri:

```
## A-NN: judul singkat
- Pertanyaan: ...
- Keputusan: ...
- Alasan: ...
- Dampak ke kode: ... (kelas/metode)
- Tes yang membuktikan: ... (nama tes di folder mahasiswa/)
```

## Aturan ambigu dari docs/aturan-bisnis.md

Salin setiap pertanyaan ambigu (nomor 1 sampai 7) ke sini dan jawab. Contoh:

## A-01: batas waktu bentrok
- Pertanyaan: 09:00-11:00 dan 11:00-13:00 pada aset yang sama bentrok atau tidak?
- Keputusan: Tidak bentrok (interval setengah terbuka `[mulai, selesai)`).
- Alasan: Dalam peminjaman ruang atau alat kampus, jika sesi pertama selesai pukul 11:00 dan sesi berikutnya mulai pukul 11:00, pergantian pemakaian terjadi tepat di pergantian jam tanpa tumpang tindih durasi. Jika dianggap bentrok, slot jadwal berurutan seperti jam kuliah atau rapat per jam akan selalu terhalang.
- Dampak ke kode: `JadwalPeminjaman.bentrok(Peminjaman)` memeriksa irisan dengan kondisi ketat `ada.getMulai().isBefore(baru.getSelesai()) && baru.getMulai().isBefore(ada.getSelesai())` untuk kode aset yang sama.
- Tes yang membuktikan: `BatasBentrokTest.selesaiSamaDenganMulai` dan `BatasBentrokTest.mulaiSamaDenganSelesaiSebelumnya` di `core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/BatasBentrokTest.java`.

## A-02: pembulatan hari keterlambatan
- Pertanyaan: Bagaimana denda dihitung bila terlambat 1 menit atau 25 jam? (Sistem hanya mengenal hari bulat pada `hitungDenda`.)
- Keputusan: Pembulatan ke atas (*ceiling*) per 24 jam penuh; keterlambatan 1 menit hingga 24 jam dihitung 1 hari, sedangkan 25 jam dihitung 2 hari.
- Alasan: Keterlambatan melewati batas waktu selesai sudah mengganggu peminjam sesi berikutnya, sehingga keterlambatan sekecil apa pun tetap dihitung minimal 1 hari keterlambatan agar selaras dengan parameter `hariTerlambat` bertipe bilangan bulat pada `Aset.hitungDenda(int)`.
- Dampak ke kode: `PeminjamanService.hitungHariTerlambat(LocalDateTime, LocalDateTime)` menghitung selisih menit dan membulatkan ke atas dengan `(menitTerlambat + 1439) / 1440`.
- Tes yang membuktikan: `AturanMahasiswaTest.pembulatanHariTerlambatKeAtas` di `core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/AturanMahasiswaTest.java` dan `Minggu14PeminjamanApiTest.pengembalianTerlambatMenghitungDenda` di `api/src/test/java/id/ac/upb/asetpinjam/api/Minggu14PeminjamanApiTest.java`.

## A-03: meminjam aset yang sama dua kali pada hari yang sama
- Pertanyaan: Bolehkah satu peminjam meminjam aset yang sama dua kali pada hari yang sama?
- Keputusan: Boleh, selama rentang waktunya tidak tumpang tindih (tidak bentrok).
- Alasan: Satu peminjam bisa membutuhkan ruang atau alat yang sama untuk dua sesi kegiatan terpisah di hari yang sama (misalnya pagi dan siang) tanpa menghalangi peminjam lain di jeda waktu di antaranya.
- Dampak ke kode: `JadwalPeminjaman.ajukan(Peminjaman)` hanya menolak pengajuan jika `bentrok(baru)` bernilai `true` atau kuota laptop aktif terlampaui, tanpa membatasi frekuensi peminjaman per hari.
- Tes yang membuktikan: `AturanMahasiswaTest.pinjamAsetSamaDiHariSamaSlotTerpisahDiperbolehkan` di `core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/AturanMahasiswaTest.java`.

## A-04: kondisi aset memburuk saat pengembalian tanpa saksi
- Pertanyaan: Siapa menanggung biaya bila kondisi aset saat kembali lebih buruk dan tidak ada saksi?
- Keputusan: Peminjam terakhir yang mengembalikan aset bertanggung jawab atas penurunan kondisi, dan aset dengan kondisi `RUSAK_BERAT` langsung ditolak untuk peminjaman berikutnya.
- Alasan: Peminjam bertanggung jawab menjaga kondisi aset selama masa pinjam sesuai bukti serah terima awal; jika kondisi berubah menjadi `RUSAK_BERAT`, sistem harus mencegah aset dipinjamkan kembali.
- Dampak ke kode: `Aset.setKondisi(Kondisi)` memperbarui kondisi aset dan `Aset.bisaDipinjam()` menolak peminjaman jika `kondisi == Kondisi.RUSAK_BERAT`.
- Tes yang membuktikan: `AturanMahasiswaTest.asetRusakBeratAtauStatusRusakTidakBisaDipinjam` di `core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/AturanMahasiswaTest.java`.

## A-05: status aset rusak sebelum serah terima
- Pertanyaan: Apa yang terjadi jika aset dinyatakan rusak berat atau berstatus `RUSAK`?
- Keputusan: Aset dengan status `RUSAK` atau kondisi `RUSAK_BERAT` tidak dapat dipinjam (`bisaDipinjam()` bernilai `false`), sedangkan `RUSAK_RINGAN` dengan status `TERSEDIA` masih dapat dipinjam.
- Alasan: Kerusakan berat membahayakan pengguna atau membuat fungsi aset tidak berjalan, sedangkan kerusakan ringan yang tidak mengganggu fungsi utama tetap bisa digunakan selama status aset `TERSEDIA`.
- Dampak ke kode: `Aset.bisaDipinjam()` memeriksa `status == StatusAset.TERSEDIA && kondisi != Kondisi.RUSAK_BERAT`.
- Tes yang membuktikan: `AturanMahasiswaTest.asetRusakBeratAtauStatusRusakTidakBisaDipinjam` di `core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/AturanMahasiswaTest.java`.

## A-06: pembatalan langsung dari status diajukan
- Pertanyaan: Bolehkah peminjaman berstatus `DIAJUKAN` langsung diubah menjadi `DIBATALKAN`?
- Keputusan: Tidak boleh; `DIAJUKAN` hanya dapat berpindah ke `DISETUJUI` atau `DITOLAK`, sedangkan `DIBATALKAN` hanya sah dari status `DISETUJUI`.
- Alasan: Mengikuti tabel transisi status pasti di `docs/aturan-bisnis.md` agar alur persetujuan tetap konsisten dan seluruh pengajuan yang belum disetujui diproses lewat penolakan (`DITOLAK`).
- Dampak ke kode: `Peminjaman.PERPINDAHAN_SAH` hanya mengizinkan `DISETUJUI` dan `DITOLAK` dari `DIAJUKAN`, dan `Peminjaman.ubahStatus` melempar `StatusTidakSahException` bila dicoba langsung ke `DIBATALKAN`.
- Tes yang membuktikan: `AturanMahasiswaTest.diajukanTidakBisaLangsungDibatalkanHarusLewatDisetujui` di `core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/AturanMahasiswaTest.java`.

## A-07: status ditolak/dibatalkan pada jadwal dan status diajukan pada kuota
- Pertanyaan: Apakah peminjaman berstatus `DITOLAK` atau `DIBATALKAN` masih menempati jadwal? Apakah `DIAJUKAN` dihitung dalam kuota?
- Keputusan: `DITOLAK` dan `DIBATALKAN` tidak lagi menempati jadwal; `DIAJUKAN` tidak dihitung dalam kuota laptop.
- Alasan: Pengajuan yang ditolak atau dibatalkan tidak jadi memakai aset sehingga slot waktunya harus bisa dipakai peminjam lain. Sementara itu, kuota laptop hanya menghitung laptop yang benar-benar aktif dipegang/disetujui (`DISETUJUI` atau `DIPINJAM`), karena pengajuan berstatus `DIAJUKAN` belum disetujui petugas.
- Dampak ke kode: `JadwalPeminjaman.bentrok(Peminjaman)` melewati entri berstatus `DITOLAK` dan `DIBATALKAN`; `JadwalPeminjaman.hitungLaptopAktif(String)` hanya menghitung status `DISETUJUI` dan `DIPINJAM`.
- Tes yang membuktikan: `KeputusanJadwalStatusTest.diajukanTidakDihitungDalamKuotaLaptop`, `KeputusanJadwalStatusTest.ditolakTidakMenempatiJadwal`, dan `KeputusanJadwalStatusTest.dibatalkanTidakMenempatiJadwal` di `core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/KeputusanJadwalStatusTest.java`.

## Asumsi lain

- **Rumus `DendaProgresif`:** Menggunakan denda flat ditambah penalti kuadratik `hariTerlambat * hariTerlambat * 500` agar denda meningkat seiring lamanya keterlambatan dan tetap `0` jika `hariTerlambat <= 0`.
- **Profil Spring `jdbc` untuk integrasi PostgreSQL:** `JdbcAsetRepository` dan `JdbcPeminjamanRepository` diberi anotasi `@Profile("jdbc")` dan `@Primary` agar saat pengujian unit/API minggu 12–13 berjalan tanpa database (`InMemoryAsetRepository` & `InMemoryPeminjamanRepository`), seluruh tes tetap terisolasi dan hijau, sedangkan saat dijalankan lewat `docker compose up` (`SPRING_PROFILES_ACTIVE=jdbc`) sistem otomatis memakai PostgreSQL.
- **Batas durasi ruang (`Varian.aktif().batasDurasiJam`):** Pengajuan peminjaman jenis `RUANG` dengan durasi melebihi `batasDurasiJam` ditolak di `PeminjamanService.ajukan` dengan `IllegalArgumentException` (HTTP `400`).
- **Pembungkus generik `Halaman<T>`:** Disediakan pada paket `api.aset` untuk memfasilitasi paginasi hasil yang *type-safe* di lapisan API.
