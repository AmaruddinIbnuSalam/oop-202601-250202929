package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Minggu 11 & 14. Aturan sama dengan JdbcAsetDAO. Aset dimuat lewat AsetDAO yang diberikan,
 * peminjam dari tabel peminjam (join).
 */
public class JdbcPeminjamanDAO implements PeminjamanDAO {

    private static final String SELECT_PEMINJAMAN =
            "SELECT p.id, p.peminjam_id, pm.nama AS peminjam_nama, p.aset_kode, p.mulai, p.selesai, p.status "
                    + "FROM peminjaman p JOIN peminjam pm ON pm.id = p.peminjam_id";

    private final Supplier<Connection> sumberKoneksi;
    private final AsetDAO asetDao;

    public JdbcPeminjamanDAO(Supplier<Connection> sumberKoneksi, AsetDAO asetDao) {
        this.sumberKoneksi = sumberKoneksi;
        this.asetDao = asetDao;
    }

    @Override
    public void simpan(Peminjaman peminjaman) {
        String sql = "INSERT INTO peminjaman (id, peminjam_id, aset_kode, mulai, selesai, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = sumberKoneksi.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, peminjaman.getId());
            ps.setString(2, peminjaman.getPeminjam().id());
            ps.setString(3, peminjaman.getAset().getKode());
            ps.setTimestamp(4, Timestamp.valueOf(peminjaman.getMulai()));
            ps.setTimestamp(5, Timestamp.valueOf(peminjaman.getSelesai()));
            ps.setString(6, peminjaman.getStatus().name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan peminjaman: " + peminjaman.getId(), e);
        }
    }

    @Override
    public Optional<Peminjaman> cariById(String id) {
        String sql = SELECT_PEMINJAMAN + " WHERE p.id = ?";
        try (Connection c = sumberKoneksi.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(petakanPeminjaman(rs));
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari peminjaman: " + id, e);
        }
    }

    public List<Peminjaman> semua() {
        String sql = SELECT_PEMINJAMAN + " ORDER BY p.mulai";
        List<Peminjaman> hasil = new ArrayList<>();
        try (Connection c = sumberKoneksi.get();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(petakanPeminjaman(rs));
            }
            return hasil;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal memuat daftar peminjaman", e);
        }
    }

    @Override
    public boolean perbaruiStatus(String id, StatusPeminjaman status) {
        String sql = "UPDATE peminjaman SET status = ? WHERE id = ?";
        try (Connection c = sumberKoneksi.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setString(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal memperbarui status peminjaman: " + id, e);
        }
    }

    private Peminjaman petakanPeminjaman(ResultSet rs) throws SQLException {
        String asetKode = rs.getString("aset_kode");
        Aset aset = asetDao.cariByKode(asetKode)
                .orElseThrow(() -> new DataAksesException("Aset tidak ditemukan: " + asetKode, null));
        Peminjam peminjam = new Peminjam(rs.getString("peminjam_id"), rs.getString("peminjam_nama"));
        Peminjaman peminjaman = new Peminjaman(
                rs.getString("id"),
                peminjam,
                aset,
                rs.getTimestamp("mulai").toLocalDateTime(),
                rs.getTimestamp("selesai").toLocalDateTime());
        peminjaman.setStatusDariPenyimpanan(StatusPeminjaman.valueOf(rs.getString("status")));
        return peminjaman;
    }
}
