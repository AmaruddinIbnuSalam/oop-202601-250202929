package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Minggu 12: logika aplikasi di antara controller dan repository.
 * Gunakan AsetFactory dari modul core untuk membuat objek aset (jangan membuat sendiri per jenis di sini).
 */
@Service
public class AsetService {

    private final AsetRepository repository;

    public AsetService(AsetRepository repository) {
        this.repository = repository;
    }

    /**
     * Minggu 12: buat aset dari permintaan lalu simpan.
     * Minggu 13: kode yang sudah ada melempar AsetSudahAdaException.
     */
    public AsetResponse buat(AsetRequest permintaan) {
        if (permintaan == null || permintaan.jenis() == null) {
            throw new IllegalArgumentException("permintaan dan jenis aset wajib diisi");
        }
        if (permintaan.kode() != null && repository.cariByKode(permintaan.kode()).isPresent()) {
            throw new AsetSudahAdaException(permintaan.kode());
        }
        Aset aset = buatAsetDariPermintaan(permintaan);
        repository.simpan(aset);
        return AsetResponse.dari(aset);
    }

    /** Tidak ketemu melempar AsetTidakDitemukanException. */
    public AsetResponse cari(String kode) {
        Aset aset = repository.cariByKode(kode)
                .orElseThrow(() -> new AsetTidakDitemukanException(kode));
        return AsetResponse.dari(aset);
    }

    public List<AsetResponse> semua() {
        return repository.semua().stream()
                .map(AsetResponse::dari)
                .toList();
    }

    /** Tidak ketemu melempar AsetTidakDitemukanException. */
    public void hapus(String kode) {
        if (!repository.hapus(kode)) {
            throw new AsetTidakDitemukanException(kode);
        }
    }

    private static Aset buatAsetDariPermintaan(AsetRequest permintaan) {
        JenisAset jenis = permintaan.jenis();
        return switch (jenis) {
            case RUANG -> AsetFactory.buat(
                    jenis,
                    permintaan.kode(),
                    permintaan.nama(),
                    permintaan.kapasitas() == null ? null : String.valueOf(permintaan.kapasitas()));
            case LAPTOP -> AsetFactory.buat(
                    jenis,
                    permintaan.kode(),
                    permintaan.nama(),
                    permintaan.spesifikasi(),
                    permintaan.nomorInventaris());
            case ALAT_LAB -> AsetFactory.buat(
                    jenis,
                    permintaan.kode(),
                    permintaan.nama(),
                    permintaan.laboratorium(),
                    permintaan.tingkatRisiko());
        };
    }
}
