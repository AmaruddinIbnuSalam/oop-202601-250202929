package id.ac.upb.asetpinjam.api.peminjaman;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/** Badan permintaan untuk mengajukan peminjaman aset. */
public record PeminjamanRequest(
        @NotBlank(message = "id peminjam wajib diisi")
        String peminjamId,
        @NotBlank(message = "nama peminjam wajib diisi")
        String peminjamNama,
        @NotBlank(message = "kode aset wajib diisi")
        String kodeAset,
        @NotNull(message = "waktu mulai wajib diisi")
        LocalDateTime mulai,
        @NotNull(message = "waktu selesai wajib diisi")
        LocalDateTime selesai) {
}

