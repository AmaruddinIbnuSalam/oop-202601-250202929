package id.ac.upb.asetpinjam.jadwal;

import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Jadwal peminjaman di memori.
 *
 * <p>Minggu 7: bentrok, semuaUrutMulai, perAset, hapus. Minggu 9: ajukan (melempar exception).
 * tambah() DISEDIAKAN dan sengaja TIDAK memeriksa apa pun.
 */
public class JadwalPeminjaman {

    private final List<Peminjaman> daftar = new ArrayList<>();
    private final int kuotaLaptop;

    public JadwalPeminjaman(int kuotaLaptop) {
        this.kuotaLaptop = kuotaLaptop;
    }

    protected int kuotaLaptop() {
        return kuotaLaptop;
    }

    protected List<Peminjaman> daftarMutable() {
        return daftar;
    }

    /** Menambah apa adanya tanpa pemeriksaan. */
    public void tambah(Peminjaman p) {
        daftar.add(p);
    }

    /**
     * True jika {@code baru} bentrok dengan peminjaman yang sudah ada untuk aset yang sama.
     * Batas waktu selesai sama dengan mulai (misal 09:00-11:00 dan 11:00-13:00) tidak dianggap bentrok.
     */
    public boolean bentrok(Peminjaman baru) {
        if (baru == null) {
            throw new IllegalArgumentException("peminjaman tidak boleh null");
        }
        String kodeAset = baru.getAset().getKode();
        for (Peminjaman ada : daftar) {
            if (ada.getStatus() == StatusPeminjaman.DITOLAK || ada.getStatus() == StatusPeminjaman.DIBATALKAN) {
                continue;
            }
            if (!ada.getAset().getKode().equals(kodeAset)) {
                continue;
            }
            if (ada.getMulai().isBefore(baru.getSelesai()) && baru.getMulai().isBefore(ada.getSelesai())) {
                return true;
            }
        }
        return false;
    }

    /** Semua peminjaman diurutkan menaik menurut waktu mulai. */
    public List<Peminjaman> semuaUrutMulai() {
        List<Peminjaman> salinan = new ArrayList<>(daftar);
        salinan.sort(Comparator.comparing(Peminjaman::getMulai));
        return List.copyOf(salinan);
    }

    /** Mengelompokkan peminjaman berdasarkan kode aset. */
    public Map<String, List<Peminjaman>> perAset() {
        Map<String, List<Peminjaman>> hasil = new HashMap<>();
        for (Peminjaman p : daftar) {
            String kodeAset = p.getAset().getKode();
            hasil.computeIfAbsent(kodeAset, k -> new ArrayList<>()).add(p);
        }
        return hasil;
    }

    /** Menghapus peminjaman berdasarkan id. Mengembalikan true jika ada yang terhapus. */
    public boolean hapus(String id) {
        if (id == null) {
            return false;
        }
        return daftar.removeIf(p -> p.getId().equals(id));
    }

    /**
     * Memeriksa bentrok jadwal dan kuota laptop aktif peminjam sebelum menambahkan ke jadwal.
     * Jika tidak lolos, melempar exception domain dan jadwal tidak berubah.
     */
    public void ajukan(Peminjaman baru) {
        if (baru == null) {
            throw new IllegalArgumentException("peminjaman tidak boleh null");
        }
        if (bentrok(baru)) {
            throw new PeminjamanBentrokException(baru.getAset().getKode());
        }
        if (baru.getAset().getJenis() == JenisAset.LAPTOP) {
            int laptopAktif = hitungLaptopAktif(baru.getPeminjam().id());
            if (laptopAktif >= kuotaLaptop) {
                throw new KuotaHabisException(baru.getPeminjam().id(), kuotaLaptop);
            }
        }
        daftar.add(baru);
    }

    private int hitungLaptopAktif(String idPeminjam) {
        int jumlah = 0;
        for (Peminjaman p : daftar) {
            boolean peminjamSama = p.getPeminjam().id().equals(idPeminjam);
            boolean adalahLaptop = p.getAset().getJenis() == JenisAset.LAPTOP;
            boolean statusAktif = p.getStatus() == StatusPeminjaman.DISETUJUI
                    || p.getStatus() == StatusPeminjaman.DIPINJAM;
            if (peminjamSama && adalahLaptop && statusAktif) {
                jumlah++;
            }
        }
        return jumlah;
    }
}
