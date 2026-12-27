package id.ac.upb.asetpinjam.api.laporan;

import id.ac.upb.asetpinjam.api.aset.AsetRepository;
import id.ac.upb.asetpinjam.api.peminjaman.PeminjamanRepository;
import id.ac.upb.asetpinjam.api.peminjaman.PeminjamanResponse;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Minggu 13-14: laporan memakai stream (per jenis aset dan per periode peminjaman). */
@RestController
@RequestMapping("/api/laporan")
public class LaporanController {

    private final AsetRepository asetRepository;
    private final PeminjamanRepository peminjamanRepository;

    public LaporanController(AsetRepository asetRepository, PeminjamanRepository peminjamanRepository) {
        this.asetRepository = asetRepository;
        this.peminjamanRepository = peminjamanRepository;
    }

    /**
     * Jumlah aset per jenis, mis. {"RUANG":2,"LAPTOP":1}. Jenis yang belum punya aset
     * tidak muncul. Menggunakan stream dengan Collectors.groupingBy dan counting.
     */
    @GetMapping("/aset-per-jenis")
    public Map<String, Long> asetPerJenis() {
        return asetRepository.semua().stream()
                .collect(Collectors.groupingBy(
                        aset -> aset.getJenis().name(),
                        Collectors.counting()));
    }

    /**
     * Minggu 14 (FR-7): daftar peminjaman dalam rentang waktu tertentu.
     */
    @GetMapping("/peminjaman-per-periode")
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
