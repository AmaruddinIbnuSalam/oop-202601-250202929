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

## Asumsi lain

Tambahkan di sini keputusan lain yang Anda ambil: rumus denda progresif, perubahan skema database, format error API, dan seterusnya.
