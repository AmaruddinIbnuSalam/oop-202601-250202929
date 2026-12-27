package id.ac.upb.asetpinjam.api.peminjaman;

import id.ac.upb.asetpinjam.api.aset.AsetRepository;
import id.ac.upb.asetpinjam.api.aset.AsetTidakDitemukanException;
import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.kontrak.AturanDenda;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

/** Minggu 14: orkestrasi alur hidup peminjaman, validasi jadwal/kuota/durasi, dan denda. */
@Service
public class PeminjamanService {

    private final PeminjamanRepository peminjamanRepository;
    private final AsetRepository asetRepository;

    public PeminjamanService(PeminjamanRepository peminjamanRepository, AsetRepository asetRepository) {
        this.peminjamanRepository = peminjamanRepository;
        this.asetRepository = asetRepository;
    }

    public PeminjamanResponse ajukan(PeminjamanRequest permintaan) {
        Aset aset = asetRepository.cariByKode(permintaan.kodeAset())
                .orElseThrow(() -> new AsetTidakDitemukanException(permintaan.kodeAset()));
        if (!aset.bisaDipinjam()) {
            throw new IllegalArgumentException("Aset sedang tidak dapat dipinjam: " + aset.getKode());
        }
        int batasJam = Varian.aktif().batasDurasiJam;
        if (aset.getJenis() == JenisAset.RUANG && permintaan.mulai().plusHours(batasJam).isBefore(permintaan.selesai())) {
            throw new IllegalArgumentException("Durasi peminjaman ruang melebihi batas " + batasJam + " jam");
        }

        Peminjam peminjam = new Peminjam(permintaan.peminjamId(), permintaan.peminjamNama());
        String id = "PJ-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Peminjaman baru = new Peminjaman(id, peminjam, aset, permintaan.mulai(), permintaan.selesai());

        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        for (Peminjaman ada : peminjamanRepository.semua()) {
            jadwal.tambah(ada);
        }
        jadwal.ajukan(baru);

        peminjamanRepository.simpan(baru);
        return PeminjamanResponse.dari(baru);
    }

    public List<PeminjamanResponse> semua() {
        return peminjamanRepository.semua().stream()
                .map(PeminjamanResponse::dari)
                .toList();
    }

    public PeminjamanResponse cari(String id) {
        return PeminjamanResponse.dari(ambilPeminjaman(id));
    }

    public PeminjamanResponse setujui(String id) {
        Peminjaman p = ambilPeminjaman(id);
        p.ubahStatus(StatusPeminjaman.DISETUJUI);
        peminjamanRepository.perbaruiStatus(id, p.getStatus());
        return PeminjamanResponse.dari(p);
    }

    public PeminjamanResponse tolak(String id) {
        Peminjaman p = ambilPeminjaman(id);
        p.ubahStatus(StatusPeminjaman.DITOLAK);
        peminjamanRepository.perbaruiStatus(id, p.getStatus());
        return PeminjamanResponse.dari(p);
    }

    public PeminjamanResponse pinjam(String id) {
        Peminjaman p = ambilPeminjaman(id);
        if (!p.getAset().bisaDipinjam()) {
            throw new IllegalArgumentException("Aset sedang tidak dapat dipinjam: " + p.getAset().getKode());
        }
        p.ubahStatus(StatusPeminjaman.DIPINJAM);
        peminjamanRepository.perbaruiStatus(id, p.getStatus());
        return PeminjamanResponse.dari(p);
    }

    public KembalikanResponse kembalikan(String id, KembalikanRequest permintaan) {
        Peminjaman p = ambilPeminjaman(id);
        LocalDateTime waktuKembali = (permintaan != null && permintaan.waktuKembali() != null)
                ? permintaan.waktuKembali()
                : LocalDateTime.now();
        int hariTerlambat = hitungHariTerlambat(p.getSelesai(), waktuKembali);

        if (hariTerlambat > 0 && p.getStatus() == StatusPeminjaman.DIPINJAM) {
            p.ubahStatus(StatusPeminjaman.TERLAMBAT);
        }
        p.ubahStatus(StatusPeminjaman.DIKEMBALIKAN);
        peminjamanRepository.perbaruiStatus(id, p.getStatus());

        String jenisDenda = permintaan != null ? permintaan.jenisDenda() : null;
        AturanDenda aturan = "PROGRESIF".equalsIgnoreCase(jenisDenda) ? new DendaProgresif() : new DendaFlat();
        long denda = new LayananDenda(aturan).hitung(p.getAset(), hariTerlambat);

        return new KembalikanResponse(PeminjamanResponse.dari(p), hariTerlambat, denda);
    }

    private Peminjaman ambilPeminjaman(String id) {
        return peminjamanRepository.cariById(id)
                .orElseThrow(() -> new AsetTidakDitemukanException("Peminjaman " + id));
    }

    private static int hitungHariTerlambat(LocalDateTime batasSelesai, LocalDateTime waktuKembali) {
        long menitTerlambat = Duration.between(batasSelesai, waktuKembali).toMinutes();
        if (menitTerlambat <= 0) {
            return 0;
        }
        return (int) ((menitTerlambat + 1439) / 1440);
    }
}

