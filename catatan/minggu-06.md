# Catatan Minggu 06: UML dan SOLID

## Yang saya kerjakan
Saya membuat Class Diagram dan Sequence Diagram untuk sistem Aset-Pinjam menggunakan format Mermaid, serta mendokumentasikan penerapan prinsip-prinsip SOLID pada berkas `docs/uml/solid.md`. Class Diagram memetakan struktur kelas, antarmuka, atribut, metode, tipe, visibility, relasi (inheritance, realisasi, asosiasi, agregasi, dependensi), multiplicity, dan paket (`namespace`) yang konsisten dengan seluruh kode Java yang ada. Sequence Diagram memodelkan skenario pengajuan peminjaman pada `JadwalPeminjaman.ajukan()` menggunakan fragmen `alt` untuk memisahkan skenario sukses dan skenario bentrok jadwal yang melempar `PeminjamanBentrokException`. Di berkas `solid.md`, saya mendokumentasikan empat prinsip SOLID (SRP, OCP, LSP, DIP) lengkap dengan nama kelas terkait dan alasan logisnya.

## Keputusan desain
1. **Format Diagram Mermaid:** Saya memilih Mermaid yang disematkan langsung dalam Markdown (`docs/uml/class-diagram.md` dan `docs/uml/sequence-pengajuan.md`). Format ini memenuhi syarat nama berkas awalan `class*` dan `sequence*`, menyertakan kode sumber diagram, sekaligus dapat langsung dirender di Markdown viewer / GitHub tanpa perlu ekspor gambar manual.
2. **Konsistensi dengan Kode:** Diagram dibuat berdasarkan kode sumber aktual (bukan sketsa konseptual), termasuk pemisahan namespace paket (`model`, `jadwal`, `katalog`, `denda`, `dao`, `factory`, `exception`, `config`).
3. **Cakupan SOLID:** Dari syarat minimal dua prinsip, saya menganalisis dan mendokumentasikan empat prinsip (SRP pada pemisahan `Peminjaman`/`JadwalPeminjaman`/`KatalogAset`, OCP pada hierarki `Aset` dan `AturanDenda`, LSP pada polimorfisme subkelas aset tanpa instanceof, dan DIP pada injeksi interface di `LayananDenda` dan `JdbcPeminjamanDAO`). Struktur kode yang sudah ada sejak minggu 1–5 sudah menerapkan prinsip-prinsip ini dengan sangat baik sehingga tidak diperlukan refactor destruktif.

## Kendala
- Menyusun sintaks Mermaid untuk class diagram yang cukup besar dengan banyak paket dan relasi agar tetap rapi dan tidak saling tumpang tindih secara visual.
- Memastikan pemetaan relasi antar kelas tepat sesuai maknanya di kode, misalnya relasi agregasi (`o--`) antara `JadwalPeminjaman` dengan `Peminjaman` dan `KatalogAset` dengan `Aset`, serta relasi implementasi (`..|>`) untuk antarmuka.

## Penggunaan AI
- **Alat yang dipakai:** Antigravity (Google DeepMind)
- **Bagian yang dibantu AI:** Penyusunan sintaks Mermaid untuk Class Diagram lengkap dan Sequence Diagram pengajuan peminjaman, serta penyusunan draf uraian prinsip SOLID di `docs/uml/solid.md`.
- **Prompt utama:**
  1. "Bagaimana  membuat Class Diagram dan Sequence Diagram pengajuan peminjaman (fragmen alt untuk skenario sukses dan bentrok) dengan Mermaid yang konsisten dengan seluruh kode Java Aset-Pinjam."
- **Yang saya ubah atau tolak dari saran AI, dan alasannya:** Memastikan penamaan file diagram diawali persis dengan `class` dan `sequence` agar otomatis valid terhadap assertion tes unit di `Minggu06DokumenTest.java`, serta memutuskan tidak mengubah kode inti Java yang sudah stabil karena kode existing sudah memperlihatkan prinsip SOLID dengan jelas tanpa perlu refactor paksaan.
- **Satu hal yang saya pahami lebih baik sekarang:** UML bukan sekadar gambar dokumentasi formalitas, melainkan cerminan langsung dari kontrak kode. Prinsip OCP dan DIP di Java secara nyata terwujud lewat pemanfaatan abstract class dan interface yang memungkinkan sistem diperluas tanpa harus memodifikasi kode pemanggil atau modul inti.
