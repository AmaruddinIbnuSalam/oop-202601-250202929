package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.peminjam;
import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static id.ac.upb.asetpinjam.TestSupport.ruang;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.exception.StatusTidakSahException;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusAset;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import id.ac.upb.asetpinjam.model.TingkatRisiko;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Tes buatan mahasiswa untuk mengawal keputusan desain pada docs/asumsi.md,
 * pola Factory (AsetFactory), dan pola Strategy (LayananDenda) di minggu 10.
 */
@Tag("week10")
class AturanMahasiswaTest {

    @Test
    void pinjamAsetSamaDiHariSamaSlotTerpisahDiperbolehkan() {
        // Arrange (A-03): satu peminjam mengajukan dua slot terpisah pada hari dan aset yang sama
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        Peminjam peminjam = peminjam("P-101");
        Aset aset = ruang("R-201");
        Peminjaman sesiPagi = pinjam("P1", peminjam, aset, 8, 10);
        Peminjaman sesiSiang = pinjam("P2", peminjam, aset, 13, 15);

        // Act & Assert
        assertThatCode(() -> {
            jadwal.ajukan(sesiPagi);
            jadwal.ajukan(sesiSiang);
        }).doesNotThrowAnyException();
        assertThat(jadwal.semuaUrutMulai()).hasSize(2);
    }

    @Test
    void asetRusakBeratAtauStatusRusakTidakBisaDipinjam() {
        // Arrange (A-04/A-05)
        Aset ruangRusakBerat = ruang("R-301");
        ruangRusakBerat.setKondisi(Kondisi.RUSAK_BERAT);

        Aset ruangStatusRusak = ruang("R-302");
        ruangStatusRusak.setStatus(StatusAset.RUSAK);

        Aset ruangRusakRingan = ruang("R-303");
        ruangRusakRingan.setKondisi(Kondisi.RUSAK_RINGAN);

        // Act & Assert
        assertThat(ruangRusakBerat.bisaDipinjam()).isFalse();
        assertThat(ruangStatusRusak.bisaDipinjam()).isFalse();
        assertThat(ruangRusakRingan.bisaDipinjam()).isTrue();
    }

    @Test
    void diajukanTidakBisaLangsungDibatalkanHarusLewatDisetujui() {
        // Arrange (A-06): mengikuti tabel transisi ketat pada Peminjaman.ubahStatus
        Peminjaman p = pinjam("P-BATAL", peminjam("P-102"), ruang("R-102"), 9, 11);

        // Act & Assert: DIAJUKAN -> DIBATALKAN ditolak
        assertThatThrownBy(() -> p.ubahStatus(StatusPeminjaman.DIBATALKAN))
                .isInstanceOf(StatusTidakSahException.class)
                .hasMessageContaining("DIAJUKAN")
                .hasMessageContaining("DIBATALKAN");
        assertThat(p.getStatus()).isEqualTo(StatusPeminjaman.DIAJUKAN);

        // Act & Assert: DISETUJUI -> DIBATALKAN sah
        p.ubahStatus(StatusPeminjaman.DISETUJUI);
        p.ubahStatus(StatusPeminjaman.DIBATALKAN);
        assertThat(p.getStatus()).isEqualTo(StatusPeminjaman.DIBATALKAN);
    }

    @Test
    void strategiDendaProgresifLebihBesarDariFlatDanBisaDitukar() {
        // Arrange
        Aset laptop = AsetFactory.buat(JenisAset.LAPTOP, "L-10", "Laptop Lab", "i7/16GB", "INV-10");
        LayananDenda layananFlat = new LayananDenda(new DendaFlat());
        LayananDenda layananProgresif = new LayananDenda(new DendaProgresif());

        // Act
        long dendaFlatHari30 = layananFlat.hitung(laptop, 30);
        long dendaProgresifHari30 = layananProgresif.hitung(laptop, 30);

        // Assert
        assertThat(layananFlat.hitung(laptop, 0)).isZero();
        assertThat(layananProgresif.hitung(laptop, 0)).isZero();
        assertThat(dendaProgresifHari30).isGreaterThan(dendaFlatHari30);
    }

    @Test
    void factoryDanTarifDendaSesuaiVarianAktif() {
        // Arrange
        long tarifDasar = Varian.aktif().dendaPerHari;
        Aset alatLab = AsetFactory.buat(JenisAset.ALAT_LAB, "A-10", "Mikroskop", "Lab Biologi", " sedang ");
        Aset ruang = AsetFactory.buat(JenisAset.RUANG, "R-10", "Ruang Rapat", " 30 ");

        // Act
        long dendaAlatLab2Hari = new LayananDenda(new DendaFlat()).hitung(alatLab, 2);
        long dendaRuang2Hari = new LayananDenda(new DendaFlat()).hitung(ruang, 2);

        // Assert
        assertThat(alatLab).isInstanceOf(AlatLab.class);
        assertThat(((AlatLab) alatLab).getTingkatRisiko()).isEqualTo(TingkatRisiko.SEDANG);
        assertThat(dendaAlatLab2Hari).isEqualTo(2L * 4L * tarifDasar);
        assertThat(dendaRuang2Hari).isEqualTo(2L * 1L * tarifDasar);
    }

    @Test
    void factoryMenolakAtributSalahJumlahAtauFormatTidakValid() {
        // Arrange & Act & Assert
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "0"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "bukan-angka"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.LAPTOP, "L-1", "Laptop", "i5"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.ALAT_LAB, "A-1", "Alat", "Lab Kimia", "EKSTREM"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new LayananDenda(new DendaFlat()).hitung(null, 1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void pembulatanHariTerlambatKeAtas() {
        // Arrange (A-02): 1 menit -> 1 hari, 25 jam -> 2 hari
        long tarifDasar = Varian.aktif().dendaPerHari;
        Aset ruang = ruang("R-401");
        LayananDenda denda = new LayananDenda(new DendaFlat());

        int hari1Menit = (int) ((1 + 1439) / 1440);
        int hari25Jam = (int) ((25L * 60 + 1439) / 1440);

        // Act & Assert
        assertThat(hari1Menit).isEqualTo(1);
        assertThat(hari25Jam).isEqualTo(2);
        assertThat(denda.hitung(ruang, hari1Menit)).isEqualTo(tarifDasar);
        assertThat(denda.hitung(ruang, hari25Jam)).isEqualTo(2L * tarifDasar);
    }
}

