package id.ac.upb.asetpinjam.api.peminjaman;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller REST untuk alur hidup peminjaman aset (FR-2 sampai FR-6).
 * Menangani pengajuan, persetujuan, penolakan, serah terima, dan pengembalian beserta denda.
 */
@RestController
@RequestMapping("/api/peminjaman")
@Tag(name = "Peminjaman", description = "Alur pengajuan, persetujuan, serah terima, dan pengembalian aset")
public class PeminjamanController {

    private final PeminjamanService service;

    public PeminjamanController(PeminjamanService service) {
        this.service = service;
    }

    /**
     * Mengajukan peminjaman aset baru dengan validasi bentrok, kuota, dan batas durasi.
     *
     * @param permintaan data pengajuan peminjaman
     * @return respons HTTP 201 beserta data peminjaman berstatus DIAJUKAN
     */
    @PostMapping
    @Operation(summary = "Ajukan peminjaman aset baru")
    public ResponseEntity<PeminjamanResponse> ajukan(@Valid @RequestBody PeminjamanRequest permintaan) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.ajukan(permintaan));
    }

    /**
     * Mengambil seluruh daftar peminjaman.
     *
     * @return daftar {@link PeminjamanResponse}
     */
    @GetMapping
    @Operation(summary = "Daftar semua peminjaman")
    public List<PeminjamanResponse> semua() {
        return service.semua();
    }

    /**
     * Mencari detail peminjaman berdasarkan ID.
     *
     * @param id ID peminjaman
     * @return detail peminjaman
     */
    @GetMapping("/{id}")
    @Operation(summary = "Cari peminjaman berdasarkan ID")
    public PeminjamanResponse cari(@PathVariable String id) {
        return service.cari(id);
    }

    /**
     * Menyetujui pengajuan peminjaman (DIAJUKAN -> DISETUJUI).
     *
     * @param id ID peminjaman
     * @return peminjaman dengan status terbaru
     */
    @PostMapping("/{id}/setujui")
    @Operation(summary = "Setujui pengajuan peminjaman")
    public PeminjamanResponse setujui(@PathVariable String id) {
        return service.setujui(id);
    }

    /**
     * Menolak pengajuan peminjaman (DIAJUKAN -> DITOLAK).
     *
     * @param id ID peminjaman
     * @return peminjaman dengan status terbaru
     */
    @PostMapping("/{id}/tolak")
    @Operation(summary = "Tolak pengajuan peminjaman")
    public PeminjamanResponse tolak(@PathVariable String id) {
        return service.tolak(id);
    }

    /**
     * Mencatat serah terima aset kepada peminjam (DISETUJUI -> DIPINJAM).
     *
     * @param id ID peminjaman
     * @return peminjaman dengan status terbaru
     */
    @PostMapping("/{id}/pinjam")
    @Operation(summary = "Serah terima aset (pinjam)")
    public PeminjamanResponse pinjam(@PathVariable String id) {
        return service.pinjam(id);
    }

    /**
     * Mencatat pengembalian aset dan menghitung denda keterlambatan jika ada.
     *
     * @param id ID peminjaman
     * @param permintaan informasi opsional waktu kembali, kondisi, dan jenis aturan denda
     * @return ringkasan pengembalian beserta jumlah hari terlambat dan nominal denda
     */
    @PostMapping("/{id}/kembalikan")
    @Operation(summary = "Kembalikan aset dan hitung denda")
    public KembalikanResponse kembalikan(
            @PathVariable String id, @RequestBody(required = false) KembalikanRequest permintaan) {
        return service.kembalikan(id, permintaan);
    }
}
