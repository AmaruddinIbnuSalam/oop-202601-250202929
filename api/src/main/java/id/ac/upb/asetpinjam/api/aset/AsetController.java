package id.ac.upb.asetpinjam.api.aset;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller REST untuk pengelolaan master data aset (FR-1).
 * Mendelegasikan seluruh logika aplikasi ke {@link AsetService}.
 */
@RestController
@RequestMapping("/api/aset")
@Tag(name = "Aset", description = "Pengelolaan master data aset kampus (Ruang, Laptop, Alat Lab)")
public class AsetController {

    private final AsetService service;

    public AsetController(AsetService service) {
        this.service = service;
    }

    /**
     * Membuat aset baru berdasarkan jenis dan atributnya.
     *
     * @param permintaan data aset yang akan dibuat
     * @return respons HTTP 201 beserta detail aset yang tersimpan
     */
    @PostMapping
    @Operation(summary = "Tambah aset baru", description = "Membuat aset RUANG, LAPTOP, atau ALAT_LAB lewat AsetFactory")
    public ResponseEntity<AsetResponse> buat(@Valid @RequestBody AsetRequest permintaan) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.buat(permintaan));
    }

    /**
     * Mengambil seluruh daftar aset yang tersedia di penyimpanan.
     *
     * @return daftar {@link AsetResponse}
     */
    @GetMapping
    @Operation(summary = "Daftar semua aset")
    public List<AsetResponse> semua() {
        return service.semua();
    }

    /**
     * Mencari satu aset berdasarkan kode uniknya.
     *
     * @param kode kode unik aset
     * @return detail aset jika ditemukan
     */
    @GetMapping("/{kode}")
    @Operation(summary = "Cari aset berdasarkan kode")
    public AsetResponse cari(@PathVariable String kode) {
        return service.cari(kode);
    }

    /**
     * Menghapus aset berdasarkan kode uniknya.
     *
     * @param kode kode unik aset yang akan dihapus
     * @return respons HTTP 204 jika berhasil dihapus
     */
    @DeleteMapping("/{kode}")
    @Operation(summary = "Hapus aset berdasarkan kode")
    public ResponseEntity<Void> hapus(@PathVariable String kode) {
        service.hapus(kode);
        return ResponseEntity.noContent().build();
    }
}
