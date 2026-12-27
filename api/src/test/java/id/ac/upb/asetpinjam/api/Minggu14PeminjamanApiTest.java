package id.ac.upb.asetpinjam.api;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import id.ac.upb.asetpinjam.config.Varian;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

/** Minggu 14: menguji alur hidup peminjaman (ajukan, setujui, pinjam, kembalikan), validasi durasi, dan laporan periode. */
@Tag("week14")
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class Minggu14PeminjamanApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper mapper;

    private void buatRuang(String kode) throws Exception {
        mvc.perform(post("/api/aset")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"jenis":"RUANG","kode":"%s","nama":"Ruang %s","kapasitas":30}
                                """.formatted(kode, kode)))
                .andExpect(status().isCreated());
    }

    @Test
    void alurLengkapPeminjamanDanPengembalianTerlambat() throws Exception {
        buatRuang("R-14A");

        MvcResult hasilAjukan = mvc.perform(post("/api/peminjaman")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "peminjamId":"P-01",
                                  "peminjamNama":"Peminjam Contoh",
                                  "kodeAset":"R-14A",
                                  "mulai":"2026-12-28T09:00:00",
                                  "selesai":"2026-12-28T11:00:00"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("DIAJUKAN"))
                .andReturn();

        JsonNode node = mapper.readTree(hasilAjukan.getResponse().getContentAsString());
        String id = node.get("id").asText();

        mvc.perform(post("/api/peminjaman/" + id + "/setujui"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DISETUJUI"));

        mvc.perform(post("/api/peminjaman/" + id + "/pinjam"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DIPINJAM"));

        long tarifDasar = Varian.aktif().dendaPerHari;
        mvc.perform(post("/api/peminjaman/" + id + "/kembalikan")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"waktuKembali":"2026-12-29T12:00:00","jenisDenda":"FLAT"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.peminjaman.status").value("DIKEMBALIKAN"))
                .andExpect(jsonPath("$.hariTerlambat").value(2))
                .andExpect(jsonPath("$.denda").value(2L * tarifDasar));

        mvc.perform(get("/api/laporan/peminjaman-per-periode")
                        .param("dari", "2026-12-28T00:00:00")
                        .param("sampai", "2026-12-28T23:59:59"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void pengajuanBentrokMengembalikan409() throws Exception {
        buatRuang("R-14B");
        String body = """
                {
                  "peminjamId":"P-01",
                  "peminjamNama":"Peminjam Contoh",
                  "kodeAset":"R-14B",
                  "mulai":"2026-12-28T09:00:00",
                  "selesai":"2026-12-28T11:00:00"
                }
                """;
        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/peminjaman").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void durasiRuangMelebihiBatasDitolak400() throws Exception {
        buatRuang("R-14C");
        int melebihi = Varian.aktif().batasDurasiJam + 2;
        String selesai = String.format("2026-12-28T%02d:00:00", 8 + melebihi);
        mvc.perform(post("/api/peminjaman")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "peminjamId":"P-01",
                                  "peminjamNama":"Peminjam Contoh",
                                  "kodeAset":"R-14C",
                                  "mulai":"2026-12-28T08:00:00",
                                  "selesai":"%s"
                                }
                                """.formatted(selesai)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}

