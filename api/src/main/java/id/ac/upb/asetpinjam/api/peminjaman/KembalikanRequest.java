package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.model.Kondisi;
import java.time.LocalDateTime;

/** Badan permintaan opsional saat mengembalikan aset. */
public record KembalikanRequest(
        LocalDateTime waktuKembali,
        Kondisi kondisiKembali,
        String jenisDenda) {
}

