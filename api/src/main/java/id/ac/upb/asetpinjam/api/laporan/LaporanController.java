package id.ac.upb.asetpinjam.api.laporan;

import id.ac.upb.asetpinjam.api.aset.AsetRepository;
import id.ac.upb.asetpinjam.api.peminjaman.PeminjamanRepository;
import id.ac.upb.asetpinjam.api.peminjaman.PeminjamanResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller REST untuk laporan rekapitulasi aset dan peminjaman memakai Java Stream (FR-7).
 */
@RestController
@RequestMapping("/api/laporan")
@Tag(name = "Laporan", description = "Laporan jumlah aset per jenis dan riwayat peminjaman per periode")
public class LaporanController {

    private final AsetRepository asetRepository;
    private final PeminjamanRepository peminjamanRepository;

    public LaporanController(AsetRepository asetRepository, PeminjamanRepository peminjamanRepository) {
        this.asetRepository = asetRepository;
        this.peminjamanRepository = peminjamanRepository;
    }

    /**
     * Menghitung jumlah aset per jenis menggunakan Java Stream ({@code Collectors.groupingBy}).
     *
     * @return peta nama jenis aset ke jumlahnya
     */
    @GetMapping("/aset-per-jenis")
    @Operation(summary = "Laporan jumlah aset per jenis")
    public Map<String, Long> asetPerJenis() {
        return asetRepository.semua().stream()
                .collect(Collectors.groupingBy(
                        aset -> aset.getJenis().name(),
                        Collectors.counting()));
    }

    /**
     * Mengambil daftar peminjaman dalam rentang waktu tertentu.
     *
     * @param dari batas awal periode (ISO-8601 DateTime)
     * @param sampai batas akhir periode (ISO-8601 DateTime)
     * @return daftar peminjaman yang berada pada rentang waktu tersebut
     */
    @GetMapping("/peminjaman-per-periode")
    @Operation(summary = "Laporan peminjaman per periode")
    public List<PeminjamanResponse> peminjamanPerPeriode(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dari,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime sampai) {
        if (sampai.isBefore(dari)) {
            throw new IllegalArgumentException("tanggal sampai tidak boleh sebelum tanggal dari");
        }
        return peminjamanRepository.semua().stream()
                .filter(p -> !p.getMulai().isBefore(dari) && !p.getSelesai().isAfter(sampai))
                .map(PeminjamanResponse::dari)
                .toList();
    }
}
