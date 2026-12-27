package id.ac.upb.asetpinjam.api.peminjaman;

/** Respons pengembalian aset beserta perhitungan keterlambatan dan denda. */
public record KembalikanResponse(
        PeminjamanResponse peminjaman,
        int hariTerlambat,
        long denda) {
}

