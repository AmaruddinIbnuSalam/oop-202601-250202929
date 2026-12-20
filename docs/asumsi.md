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

## A-03: meminjam aset yang sama dua kali pada hari yang sama
- Pertanyaan: Bolehkah satu peminjam meminjam aset yang sama dua kali pada hari yang sama?
- Keputusan: Boleh, selama rentang waktunya tidak tumpang tindih (tidak bentrok).
- Alasan: Satu peminjam bisa membutuhkan ruang atau alat yang sama untuk dua sesi kegiatan terpisah di hari yang sama (misalnya pagi dan siang) tanpa menghalangi peminjam lain di jeda waktu di antaranya.
- Dampak ke kode: `JadwalPeminjaman.ajukan(Peminjaman)` hanya menolak pengajuan jika `bentrok(baru)` bernilai `true` atau kuota laptop aktif terlampaui, tanpa membatasi frekuensi peminjaman per hari.
- Tes yang membuktikan: `AturanMahasiswaTest.pinjamAsetSamaDiHariSamaSlotTerpisahDiperbolehkan` di `core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/AturanMahasiswaTest.java`.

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

Tambahkan di sini keputusan lain yang Anda ambil: rumus denda progresif, perubahan skema database, format error API, dan seterusnya.
