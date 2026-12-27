package id.ac.upb.asetpinjam.api.aset;

import java.util.List;

/**
 * Minggu 13: pembungkus generik type-safe untuk hasil daftar/halaman data API.
 */
public record Halaman<T>(List<T> isi, int halaman, int ukuran, long total) {

    public Halaman {
        isi = isi == null ? List.of() : List.copyOf(isi);
        if (halaman < 0 || ukuran <= 0 || total < 0) {
            throw new IllegalArgumentException("parameter halaman tidak valid");
        }
    }

    public static <T> Halaman<T> dari(List<T> semuaData, int halaman, int ukuran) {
        if (semuaData == null) {
            return new Halaman<>(List.of(), halaman, ukuran, 0);
        }
        int awal = Math.min(halaman * ukuran, semuaData.size());
        int akhir = Math.min(awal + ukuran, semuaData.size());
        return new Halaman<>(semuaData.subList(awal, akhir), halaman, ukuran, semuaData.size());
    }
}

