# Sequence Diagram – Pengajuan Peminjaman

Diagram menggambarkan alur pemanggilan `JadwalPeminjaman.ajukan(baru)` untuk dua skenario:
- **Sukses**: aset tersedia, tidak ada bentrok, kuota cukup → peminjaman ditambahkan.
- **Bentrok**: aset sudah dipesan pada rentang waktu yang sama → `PeminjamanBentrokException` dilempar.

```mermaid
sequenceDiagram
    autonumber

    actor Klien

    participant JP as JadwalPeminjaman
    participant Pinjam as Peminjaman
    participant Aset as Aset
    participant Exc as PeminjamanBentrokException

    Klien ->> JP: ajukan(baru: Peminjaman)

    JP ->> Pinjam: getAset()
    Pinjam -->> JP: aset

    JP ->> Aset: bisaDipinjam()
    Aset -->> JP: boolean

    alt [SUKSES: tidak ada bentrok jadwal]
        loop setiap p dalam daftar
            JP ->> Pinjam: getAset().getKode()
            Pinjam -->> JP: kodeAset
            Note over JP: Bandingkan kode & cek tumpang-tindih waktu
        end

        JP ->> JP: tambah(baru)
        JP -->> Klien: (selesai normal)

    else [BENTROK: rentang waktu tumpang-tindih]
        JP ->> Exc: new PeminjamanBentrokException()
        Exc -->> JP: exception
        JP -->> Klien: throw PeminjamanBentrokException
    end
```

---

## Catatan desain

| Poin | Keterangan |
|---|---|
| **Fragmen `alt`** | Percabangan tunggal di dalam `ajukan()`; tidak dipecah menjadi beberapa `opt` agar tetap atomik. |
| **Kuota laptop** | Sebelum `tambah()`, `ajukan()` juga menghitung laptop aktif peminjam. Jika ≥ `kuotaLaptop`, dilempar `KuotaHabisException` (skenario ketiga, tidak digambar ulang agar diagram tetap terbaca). |
| **`tambah()` tanpa cek** | Metode `tambah()` sengaja tidak memeriksa apa pun (sesuai Javadoc). Pemeriksaan dilakukan di `ajukan()`. |
