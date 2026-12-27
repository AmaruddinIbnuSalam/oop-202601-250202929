# Class Diagram – Aset-Pinjam

```mermaid
classDiagram
    direction TB

    %% ─── Paket: kontrak ───────────────────────────────────────────────
    namespace kontrak {
        class DapatDipinjam {
            <<interface>>
            +bisaDipinjam() boolean
        }
        class AturanDenda {
            <<interface>>
            +hitung(aset Aset, hariTerlambat int) long
        }
    }

    %% ─── Paket: model ─────────────────────────────────────────────────
    namespace model {
        class Aset {
            <<abstract>>
            -kode String
            -nama String
            -status StatusAset
            -kondisi Kondisi
            +Aset(kode String, nama String)
            +getKode() String
            +getNama() String
            +getStatus() StatusAset
            +getKondisi() Kondisi
            +setNama(nama String) void
            +setStatus(status StatusAset) void
            +setKondisi(kondisi Kondisi) void
            +bisaDipinjam() boolean
            +getJenis() JenisAset
            +hitungDenda(hariTerlambat int) long
            #hitungDendaDasar(hariTerlambat int, multiplier int) long$
            #validasiTeks(nilai String, label String) String$
        }
        class Laptop {
            -spesifikasi String
            -nomorInventaris String
            +Laptop(kode String, nama String, spesifikasi String, nomorInventaris String)
            +getSpesifikasi() String
            +getNomorInventaris() String
            +getJenis() JenisAset
            +hitungDenda(hariTerlambat int) long
        }
        class AlatLab {
            -laboratorium String
            -tingkatRisiko TingkatRisiko
            +AlatLab(kode String, nama String, laboratorium String, tingkatRisiko TingkatRisiko)
            +getLaboratorium() String
            +getTingkatRisiko() TingkatRisiko
            +getJenis() JenisAset
            +hitungDenda(hariTerlambat int) long
        }
        class Ruang {
            -kapasitas int
            +Ruang(kode String, nama String, kapasitas int)
            +getKapasitas() int
            +getJenis() JenisAset
            +hitungDenda(hariTerlambat int) long
        }
        class Peminjam {
            <<record>>
            +id String
            +nama String
        }
        class Peminjaman {
            -id String
            -peminjam Peminjam
            -aset Aset
            -mulai LocalDateTime
            -selesai LocalDateTime
            -status StatusPeminjaman
            +Peminjaman(id String, peminjam Peminjam, aset Aset, mulai LocalDateTime, selesai LocalDateTime)
            +getId() String
            +getPeminjam() Peminjam
            +getAset() Aset
            +getMulai() LocalDateTime
            +getSelesai() LocalDateTime
            +getStatus() StatusPeminjaman
            +setStatusDariPenyimpanan(status StatusPeminjaman) void
            +ubahStatus(baru StatusPeminjaman) void
        }
        class StatusAset {
            <<enumeration>>
            TERSEDIA
            DIPINJAM
            RUSAK
        }
        class StatusPeminjaman {
            <<enumeration>>
            DIAJUKAN
            DISETUJUI
            DITOLAK
            DIBATALKAN
            DIPINJAM
            TERLAMBAT
            DIKEMBALIKAN
        }
        class JenisAset {
            <<enumeration>>
            RUANG
            LAPTOP
            ALAT_LAB
        }
        class Kondisi {
            <<enumeration>>
            BAIK
            RUSAK_RINGAN
            RUSAK_BERAT
        }
        class TingkatRisiko {
            <<enumeration>>
            RENDAH
            SEDANG
            TINGGI
        }
    }

    %% ─── Paket: jadwal ────────────────────────────────────────────────
    namespace jadwal {
        class JadwalPeminjaman {
            -daftar List~Peminjaman~
            -kuotaLaptop int
            +JadwalPeminjaman(kuotaLaptop int)
            #kuotaLaptop() int
            #daftarMutable() List~Peminjaman~
            +tambah(p Peminjaman) void
            +bentrok(baru Peminjaman) boolean
            +semuaUrutMulai() List~Peminjaman~
            +perAset() Map~String_List~Peminjaman~~
            +hapus(id String) boolean
            +ajukan(baru Peminjaman) void
        }
    }

    %% ─── Paket: katalog ───────────────────────────────────────────────
    namespace katalog {
        class KatalogAset {
            -daftar List~Aset~
            +tambah(aset Aset) void
            +semua() List~Aset~
            +cari(kata String) List~Aset~
            +cari(kata String, jenis JenisAset) List~Aset~
        }
    }

    %% ─── Paket: denda ─────────────────────────────────────────────────
    namespace denda {
        class DendaFlat {
            +hitung(aset Aset, hariTerlambat int) long
        }
        class DendaProgresif {
            +hitung(aset Aset, hariTerlambat int) long
        }
        class LayananDenda {
            -aturan AturanDenda
            +LayananDenda(aturan AturanDenda)
            +hitung(aset Aset, hariTerlambat int) long
        }
    }

    %% ─── Paket: exception ─────────────────────────────────────────────
    namespace exception {
        class AsetPinjamException {
            +AsetPinjamException(pesan String)
            +AsetPinjamException(pesan String, sebab Throwable)
        }
        class PeminjamanBentrokException {
            +PeminjamanBentrokException()
        }
        class KuotaHabisException {
            +KuotaHabisException()
        }
        class StatusTidakSahException {
            +StatusTidakSahException()
        }
        class DataAksesException {
            +DataAksesException(pesan String, sebab Throwable)
        }
    }

    %% ─── Paket: dao ───────────────────────────────────────────────────
    namespace dao {
        class AsetDAO {
            <<interface>>
            +simpan(aset Aset) void
            +cariByKode(kode String) Optional~Aset~
            +semua() List~Aset~
            +perbarui(aset Aset) void
            +hapus(kode String) boolean
        }
        class PeminjamanDAO {
            <<interface>>
            +simpan(peminjaman Peminjaman) void
            +cariById(id String) Optional~Peminjaman~
            +perbaruiStatus(id String, status StatusPeminjaman) boolean
        }
        class JdbcAsetDAO {
            -sumberKoneksi Supplier~Connection~
            +JdbcAsetDAO(sumberKoneksi Supplier~Connection~)
            +simpan(aset Aset) void
            +cariByKode(kode String) Optional~Aset~
            +semua() List~Aset~
            +perbarui(aset Aset) void
            +hapus(kode String) boolean
        }
        class JdbcPeminjamanDAO {
            -sumberKoneksi Supplier~Connection~
            -asetDao AsetDAO
            +JdbcPeminjamanDAO(sumberKoneksi Supplier~Connection~, asetDao AsetDAO)
            +simpan(peminjaman Peminjaman) void
            +cariById(id String) Optional~Peminjaman~
            +semua() List~Peminjaman~
            +perbaruiStatus(id String, status StatusPeminjaman) boolean
        }
    }

    %% ─── Paket: api ───────────────────────────────────────────────────
    namespace api {
        class AsetRepository {
            <<interface>>
            +simpan(aset Aset) void
            +cariByKode(kode String) Optional~Aset~
            +semua() List~Aset~
            +hapus(kode String) boolean
        }
        class JdbcAsetRepository {
            -dao JdbcAsetDAO
            +simpan(aset Aset) void
            +cariByKode(kode String) Optional~Aset~
            +semua() List~Aset~
            +hapus(kode String) boolean
        }
        class AsetService {
            -repository AsetRepository
            +buat(permintaan AsetRequest) AsetResponse
            +cari(kode String) AsetResponse
            +semua() List~AsetResponse~
            +hapus(kode String) void
        }
        class AsetController {
            -service AsetService
            +buat(permintaan AsetRequest) ResponseEntity~AsetResponse~
            +semua() List~AsetResponse~
            +cari(kode String) AsetResponse
            +hapus(kode String) ResponseEntity~Void~
        }
        class PeminjamanRepository {
            <<interface>>
            +simpan(peminjaman Peminjaman) void
            +cariById(id String) Optional~Peminjaman~
            +semua() List~Peminjaman~
            +perbaruiStatus(id String, status StatusPeminjaman) boolean
        }
        class JdbcPeminjamanRepository {
            -dao JdbcPeminjamanDAO
        }
        class PeminjamanService {
            -peminjamanRepository PeminjamanRepository
            -asetRepository AsetRepository
            +ajukan(permintaan PeminjamanRequest) PeminjamanResponse
            +setujui(id String) PeminjamanResponse
            +tolak(id String) PeminjamanResponse
            +pinjam(id String) PeminjamanResponse
            +kembalikan(id String, permintaan KembalikanRequest) KembalikanResponse
        }
        class PeminjamanController {
            -service PeminjamanService
        }
        class LaporanController {
            -asetRepository AsetRepository
            -peminjamanRepository PeminjamanRepository
            +asetPerJenis() Map~String_Long~
            +peminjamanPerPeriode(dari LocalDateTime, sampai LocalDateTime) List~PeminjamanResponse~
        }
    }

    %% ─── Paket: factory ───────────────────────────────────────────────
    namespace factory {
        class AsetFactory {
            <<utility>>
            -AsetFactory()
            +buat(jenis JenisAset, kode String, nama String, atribut String[]) Aset$
        }
    }

    %% ─── Paket: config ────────────────────────────────────────────────
    namespace config {
        class Varian {
            +nim String
            +nama String
            +dendaPerHari int
            +batasDurasiJam int
            +kuotaLaptop int
            +aktif() Varian$
            +dariNim(nim String, nama String) Varian$
        }
    }

    %% ─── Relasi inheritance & implementasi ────────────────────────────
    Aset        ..|> DapatDipinjam      : implements
    Laptop      --|> Aset               : extends
    AlatLab     --|> Aset               : extends
    Ruang       --|> Aset               : extends

    DendaFlat       ..|> AturanDenda    : implements
    DendaProgresif  ..|> AturanDenda    : implements

    JdbcAsetDAO     ..|> AsetDAO        : implements
    JdbcPeminjamanDAO ..|> PeminjamanDAO : implements

    PeminjamanBentrokException  --|> AsetPinjamException : extends
    KuotaHabisException         --|> AsetPinjamException : extends
    StatusTidakSahException     --|> AsetPinjamException : extends
    DataAksesException          --|> AsetPinjamException : extends

    %% ─── Relasi asosiasi / dependensi ─────────────────────────────────
    Peminjaman  "1" --> "1" Peminjam        : peminjam
    Peminjaman  "1" --> "1" Aset            : aset
    Peminjaman  "1" --> "1" StatusPeminjaman: status
    Aset        "1" --> "1" StatusAset      : status
    Aset        "1" --> "1" Kondisi         : kondisi
    AlatLab     "1" --> "1" TingkatRisiko   : tingkatRisiko

    JadwalPeminjaman "1" o-- "0..*" Peminjaman : daftar

    KatalogAset "1" o-- "0..*" Aset           : daftar

    LayananDenda "1" --> "1" AturanDenda      : aturan
    JdbcPeminjamanDAO "1" --> "1" AsetDAO     : asetDao

    AsetFactory ..> Aset                       : «creates»
    AsetFactory ..> JenisAset                  : «uses»

    JdbcAsetRepository ..|> AsetRepository         : implements
    JdbcAsetRepository --> JdbcAsetDAO             : wraps
    AsetService --> AsetRepository                 : uses
    AsetController --> AsetService                 : calls

    JdbcPeminjamanRepository ..|> PeminjamanRepository : implements
    JdbcPeminjamanRepository --> JdbcPeminjamanDAO : wraps
    PeminjamanService --> PeminjamanRepository     : uses
    PeminjamanService --> AsetRepository           : uses
    PeminjamanService ..> JadwalPeminjaman         : uses
    PeminjamanService ..> LayananDenda             : uses
    PeminjamanController --> PeminjamanService     : calls
    LaporanController --> AsetRepository           : uses
    LaporanController --> PeminjamanRepository     : uses
```
