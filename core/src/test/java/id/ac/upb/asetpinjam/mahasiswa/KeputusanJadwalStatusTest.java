package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.laptop;
import static id.ac.upb.asetpinjam.TestSupport.peminjam;
import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static id.ac.upb.asetpinjam.TestSupport.ruang;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.StatusTidakSahException;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Tes keputusan A-07 dan konsistensi status/jadwal pada minggu 9:
 * - DIAJUKAN belum dihitung ke dalam kuota laptop aktif.
 * - DITOLAK dan DIBATALKAN tidak lagi menempati jadwal.
 */
@Tag("week9")
class KeputusanJadwalStatusTest {

    @Test
    void diajukanTidakDihitungDalamKuotaLaptop() {
        int kuota = Varian.aktif().kuotaLaptop;
        JadwalPeminjaman jadwal = new JadwalPeminjaman(kuota);
        Peminjam peminjam = peminjam("P-1");

        for (int i = 1; i <= kuota; i++) {
            jadwal.ajukan(pinjam("a" + i, peminjam, laptop("L-" + i), 8, 10));
        }

        Peminjaman tambahan = pinjam("ekstra", peminjam, laptop("L-EXTRA"), 8, 10);
        assertThatCode(() -> jadwal.ajukan(tambahan)).doesNotThrowAnyException();
        assertThat(jadwal.semuaUrutMulai()).hasSize(kuota + 1);
    }

    @Test
    void ditolakTidakMenempatiJadwal() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        Peminjaman ditolak = pinjam("1", peminjam("P-1"), ruang("R-1"), 9, 11);
        ditolak.ubahStatus(StatusPeminjaman.DITOLAK);
        jadwal.tambah(ditolak);

        Peminjaman baru = pinjam("2", peminjam("P-2"), ruang("R-1"), 9, 11);
        assertThat(jadwal.bentrok(baru)).isFalse();
        assertThatCode(() -> jadwal.ajukan(baru)).doesNotThrowAnyException();
    }

    @Test
    void dibatalkanTidakMenempatiJadwal() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        Peminjaman batal = pinjam("1", peminjam("P-1"), ruang("R-1"), 9, 11);
        batal.ubahStatus(StatusPeminjaman.DISETUJUI);
        batal.ubahStatus(StatusPeminjaman.DIBATALKAN);
        jadwal.tambah(batal);

        Peminjaman baru = pinjam("2", peminjam("P-2"), ruang("R-1"), 9, 11);
        assertThat(jadwal.bentrok(baru)).isFalse();
        assertThatCode(() -> jadwal.ajukan(baru)).doesNotThrowAnyException();
    }

    @Test
    void kuotaHabisTidakMenambahkanKeJadwal() {
        int kuota = Varian.aktif().kuotaLaptop;
        JadwalPeminjaman jadwal = new JadwalPeminjaman(kuota);
        Peminjam peminjam = peminjam("P-1");

        for (int i = 1; i <= kuota; i++) {
            Peminjaman aktif = pinjam("k" + i, peminjam, laptop("L-" + i), 8, 10);
            aktif.ubahStatus(StatusPeminjaman.DISETUJUI);
            if (i == 1) {
                aktif.ubahStatus(StatusPeminjaman.DIPINJAM);
            }
            jadwal.tambah(aktif);
        }

        Peminjaman ditolak = pinjam("lebih", peminjam, laptop("L-BARU"), 8, 10);
        assertThatThrownBy(() -> jadwal.ajukan(ditolak))
                .isInstanceOf(KuotaHabisException.class)
                .hasMessageContaining("P-1")
                .hasMessageContaining(String.valueOf(kuota));
        assertThat(jadwal.semuaUrutMulai()).hasSize(kuota);
    }

    @Test
    void ubahStatusNullDitolakTanpaMengubahStatus() {
        Peminjaman p = pinjam("1", peminjam("P-1"), ruang("R-1"), 8, 9);
        assertThatThrownBy(() -> p.ubahStatus(null))
                .isInstanceOf(StatusTidakSahException.class)
                .hasMessageContaining("DIAJUKAN");
        assertThat(p.getStatus()).isEqualTo(StatusPeminjaman.DIAJUKAN);
    }
}
