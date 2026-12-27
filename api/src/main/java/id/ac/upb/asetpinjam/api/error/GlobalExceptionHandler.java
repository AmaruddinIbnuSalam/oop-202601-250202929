package id.ac.upb.asetpinjam.api.error;

import id.ac.upb.asetpinjam.api.aset.AsetSudahAdaException;
import id.ac.upb.asetpinjam.api.aset.AsetTidakDitemukanException;
import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.exception.StatusTidakSahException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Minggu 12-14: satu tempat memetakan exception ke respons HTTP berbentuk KesalahanApi.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AsetTidakDitemukanException.class)
    public ResponseEntity<KesalahanApi> tanganiTidakDitemukan(AsetTidakDitemukanException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new KesalahanApi(HttpStatus.NOT_FOUND.value(), ex.getMessage(), Map.of()));
    }

    @ExceptionHandler({AsetSudahAdaException.class, PeminjamanBentrokException.class})
    public ResponseEntity<KesalahanApi> tanganiKonflik(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new KesalahanApi(HttpStatus.CONFLICT.value(), ex.getMessage(), Map.of()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<KesalahanApi> tanganiValidasi(MethodArgumentNotValidException ex) {
        Map<String, String> kesalahan = new LinkedHashMap<>();
        for (FieldError err : ex.getBindingResult().getFieldErrors()) {
            kesalahan.putIfAbsent(err.getField(), err.getDefaultMessage());
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new KesalahanApi(HttpStatus.BAD_REQUEST.value(), "Validasi input gagal", kesalahan));
    }

    @ExceptionHandler({
        IllegalArgumentException.class,
        KuotaHabisException.class,
        StatusTidakSahException.class
    })
    public ResponseEntity<KesalahanApi> tanganiPermintaanTidakSah(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new KesalahanApi(HttpStatus.BAD_REQUEST.value(), ex.getMessage(), Map.of()));
    }

    @ExceptionHandler(DataAksesException.class)
    public ResponseEntity<KesalahanApi> tanganiDataAkses(DataAksesException ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new KesalahanApi(HttpStatus.INTERNAL_SERVER_ERROR.value(), ex.getMessage(), Map.of()));
    }
}
