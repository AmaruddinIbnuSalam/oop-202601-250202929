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

## A-07: status ditolak/dibatalkan pada jadwal dan status diajukan pada kuota
- Pertanyaan: Apakah peminjaman berstatus `DITOLAK` atau `DIBATALKAN` masih menempati jadwal? Apakah `DIAJUKAN` dihitung dalam kuota?
- Keputusan: `DITOLAK` dan `DIBATALKAN` tidak lagi menempati jadwal; `DIAJUKAN` tidak dihitung dalam kuota laptop.
- Alasan: Pengajuan yang ditolak atau dibatalkan tidak jadi memakai aset sehingga slot waktunya harus bisa dipakai peminjam lain. Sementara itu, kuota laptop hanya menghitung laptop yang benar-benar aktif dipegang/disetujui (`DISETUJUI` atau `DIPINJAM`), karena pengajuan berstatus `DIAJUKAN` belum disetujui petugas.
- Dampak ke kode: `JadwalPeminjaman.bentrok(Peminjaman)` melewati entri berstatus `DITOLAK` dan `DIBATALKAN`; `JadwalPeminjaman.hitungLaptopAktif(String)` hanya menghitung status `DISETUJUI` dan `DIPINJAM`.
- Tes yang membuktikan: `KeputusanJadwalStatusTest.diajukanTidakDihitungDalamKuotaLaptop`, `KeputusanJadwalStatusTest.ditolakTidakMenempatiJadwal`, dan `KeputusanJadwalStatusTest.dibatalkanTidakMenempatiJadwal` di `core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/KeputusanJadwalStatusTest.java`.

## Asumsi lain

Tambahkan di sini keputusan lain yang Anda ambil: rumus denda progresif, perubahan skema database, format error API, dan seterusnya.
