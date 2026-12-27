# Laporan Singkat Minggu 14: Integrasi Akhir dan Docker Compose

1. **Tujuan dan ruang lingkup**:
   Menyambungkan seluruh lapisan aplikasi Aset-Pinjam dari REST API Spring Boot (`api`), layanan bisnis (`Service`), lapisan repositori (`JdbcAsetRepository` dan `JdbcPeminjamanRepository`), DAO JDBC (`JdbcAsetDAO` dan `JdbcPeminjamanDAO`), hingga PostgreSQL 16 dalam satu orkestrasi Docker Compose yang dapat dijalankan dari nol. Fitur yang dicakup meliputi pengelolaan aset (FR-1), pengajuan peminjaman beserta validasi bentrok, kuota laptop, dan batas durasi ruang (FR-2, FR-3), persetujuan dan serah terima/pengembalian (FR-4, FR-5), perhitungan denda Strategy (FR-6), serta laporan per jenis dan per periode (FR-7).

2. **Desain**:
   - Lapisan API tetap menerapkan pemisahan tanggung jawab: `AsetController`, `PeminjamanController`, dan `LaporanController` hanya menangani HTTP dan validasi `@Valid`, sementara logika orkestrasi ditempatkan di `AsetService` dan `PeminjamanService`.
   - `JdbcAsetRepository` dan `JdbcPeminjamanRepository` menggunakan anotasi `@Profile("jdbc")` dan `@Primary` sehingga saat dijalankan dengan profil `jdbc` (di Docker Compose) langsung memakai PostgreSQL lewat DAO, sedangkan tes unit/API tanpa database (Minggu 12–14) tetap terisolasi memakai implementasi memori.
   - Diagram UML pada [class-diagram.md](uml/class-diagram.md) dan [sequence-pengajuan.md](uml/sequence-pengajuan.md) telah diselaraskan dengan penambahan lapisan `api`.

3. **Hasil**:
   - Seluruh pengujian otomatis pada modul `core` (non-DB, termasuk tes mahasiswa untuk `A-01` s.d. `A-07`) dan modul `api` (`Minggu12AsetApiTest`, `Minggu13LanjutanApiTest`, `Minggu14PeminjamanApiTest`) berjalan hijau.
   - Status pemenuhan kebutuhan fungsional:
     - FR-1 (Kelola aset: tambah, hapus, cari): terpenuhi (pembaruan atribut aset via API REST belum diekspos sebagai endpoint `PUT`, meski metode `perbarui` tersedia di `JdbcAsetDAO`).
     - FR-2 & FR-3 (Ajukan peminjaman + validasi bentrok, kuota laptop, batas durasi ruang): terpenuhi di `PeminjamanService.ajukan`.
     - FR-4 & FR-5 (Persetujuan, penolakan, serah terima, pengembalian): terpenuhi di `PeminjamanController` dan `PeminjamanService`.
     - FR-6 (Perhitungan denda Strategy `DendaFlat` / `DendaProgresif`): terpenuhi di `PeminjamanService.kembalikan` via `LayananDenda`.
     - FR-7 (Laporan per jenis & per periode): terpenuhi di `LaporanController`.

4. **Keputusan dan asumsi**:
   Seluruh 7 aturan ambigu (`A-01` sampai `A-07`) beserta asumsi integrasi (rumus `DendaProgresif`, profil Spring `jdbc`, batas durasi ruang, dan pembungkus `Halaman<T>`) telah didokumentasikan pada [asumsi.md](asumsi.md) dan dikawal dengan unit test di paket `mahasiswa/`.

5. **Kendala dan solusi**:
   1. **Bentrok bean `AsetRepository` dan isolasi tes lama:** Menambahkan `@Repository` pada `JdbcAsetRepository` menyebabkan konflik bean dengan `InMemoryAsetRepository` dan membuat tes Minggu 12–13 bergantung pada database. Solusinya adalah memberi `@Profile("jdbc")` dan `@Primary` pada repositori JDBC serta mengaktifkan `SPRING_PROFILES_ACTIVE=jdbc` di `docker-compose.yml`.
   2. **Koneksi database antar container di Docker Compose:** Di dalam container `api`, alamat `localhost` mengarah ke container `api` sendiri, bukan PostgreSQL, dan `depends_on` standar tidak menjamin PostgreSQL siap menerima koneksi. Solusinya adalah memakai host `db` pada `DB_URL`, menambahkan `healthcheck` (`pg_isready`) pada service `db`, serta `condition: service_healthy` pada `depends_on`.
   3. **Konflik port `5432` di lingkungan lokal:** Container PostgreSQL dari proyek lain sempat memakai port `5432` di mesin lokal sehingga container database proyek ini gagal melakukan binding port saat pengujian lokal. Solusinya adalah memastikan port `5432` bebas sebelum menjalankan `docker compose up --build` dan tetap menjaga konfigurasi standar di `docker-compose.yml`.

6. **Refleksi**:
   Jika mengulang dari awal, saya akan menambahkan endpoint `PUT /api/aset/{kode}` dan endpoint manajemen `Peminjam` sejak awal agar proses CRUD aset dan peminjam melalui REST API lebih lengkap tanpa bergantung pada data awal `seed.sql`.

