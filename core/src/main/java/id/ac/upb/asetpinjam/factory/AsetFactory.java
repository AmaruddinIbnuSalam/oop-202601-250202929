package id.ac.upb.asetpinjam.factory;

import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;

/** Minggu 10: pola Factory. Satu pintu untuk membuat aset dari jenisnya. */
public final class AsetFactory {

    private AsetFactory() {
    }

    /**
     * Membuat instance {@link Aset} sesuai jenis dan urutan atribut:
     * RUANG    : [kapasitas]
     * LAPTOP   : [spesifikasi, nomorInventaris]
     * ALAT_LAB : [laboratorium, tingkatRisiko (nama enum TingkatRisiko)]
     */
    public static Aset buat(JenisAset jenis, String kode, String nama, String... atribut) {
        if (jenis == null || atribut == null) {
            throw new IllegalArgumentException("jenis aset dan atribut tidak boleh null");
        }
        return switch (jenis) {
            case RUANG -> buatRuang(kode, nama, atribut);
            case LAPTOP -> buatLaptop(kode, nama, atribut);
            case ALAT_LAB -> buatAlatLab(kode, nama, atribut);
        };
    }

    private static Ruang buatRuang(String kode, String nama, String[] atribut) {
        if (atribut.length != 1 || atribut[0] == null) {
            throw new IllegalArgumentException("RUANG membutuhkan tepat 1 atribut: [kapasitas]");
        }
        try {
            int kapasitas = Integer.parseInt(atribut[0].trim());
            return new Ruang(kode, nama, kapasitas);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("kapasitas ruang harus berupa bilangan bulat valid: " + atribut[0], e);
        }
    }

    private static Laptop buatLaptop(String kode, String nama, String[] atribut) {
        if (atribut.length != 2) {
            throw new IllegalArgumentException("LAPTOP membutuhkan tepat 2 atribut: [spesifikasi, nomorInventaris]");
        }
        return new Laptop(kode, nama, atribut[0], atribut[1]);
    }

    private static AlatLab buatAlatLab(String kode, String nama, String[] atribut) {
        if (atribut.length != 2 || atribut[1] == null) {
            throw new IllegalArgumentException("ALAT_LAB membutuhkan tepat 2 atribut: [laboratorium, tingkatRisiko]");
        }
        try {
            TingkatRisiko risiko = TingkatRisiko.valueOf(atribut[1].trim().toUpperCase());
            return new AlatLab(kode, nama, atribut[0], risiko);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("tingkat risiko tidak valid: " + atribut[1], e);
        }
    }
}
