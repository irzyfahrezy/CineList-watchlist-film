# Rencana Implementasi: CineList — Sistem Manajemen Watchlist Film

## Ringkasan
Membangun aplikasi desktop CRUD Java Swing **CineList — Sistem Manajemen Watchlist Film** pada proyek Maven NetBeans (`WatchlistFilm`, JDK 24) menggunakan Java Swing, Spring Framework XML IoC (`6.2.19`), Hibernate ORM (`6.6.59.Final` dengan `jakarta.persistence.*`), MySQL Connector/J (`9.7.0`), dan SLF4J Simple (`2.0.20`).

## Keputusan Arsitektur (Sesuai Skill `.antigravity`)
1. **Struktur Package & Layering (`api-and-interface-design`)**:
   - Seluruh kelas ditempatkan langsung di bawah `app`, `config`, `controller`, `dao`, `model`, `service`, `view` tanpa awalan `com.watchlist`.
   - Kontrak antar lapisan: `FilmView` (presentasi Swing) <-> `FilmController` (orkestrasi event & dialog) -> `FilmService` (validasi batas & aturan bisnis) -> `FilmDAO` (akses data berparameter & transaksi aman) -> `HibernateUtil` (`SessionFactory` singleton).
   - `applicationContext.xml` melakukan wiring `FilmDAO` -> `FilmService` -> `FilmController`; `FilmView` diinisialisasi di dalam `SwingUtilities.invokeLater` agar konstruksi komponen Swing selalu berjalan pada Event Dispatch Thread (EDT).
2. **Keamanan & Validasi (`security-and-hardening`)**:
   - Seluruh query HQL (`searchAndFilter`) menggunakan parameter binding (`:keyword`, `:status`) serta escaping karakter wildcard `LIKE` (`!`, `%`, `_` dengan `ESCAPE '!'`), tanpa konkatenasi input pengguna.
   - Validasi input terpusat di batas layanan (`FilmService`): judul tidak kosong (maks 150 karakter), genre termasuk 17 genre valid, tahun rilis `1900–2100`, status valid, rating `0.0–10.0`, catatan maksimal 255 karakter.
   - Pesan error ke pengguna melalui `JOptionPane` bersifat ramah tanpa membocorkan stack trace internal.
3. **Antarmuka Desktop (`frontend-ui-engineering`)**:
   - `FilmView` (`1050x650`, terpusat) memakai palet netral profesional (latar `#F6F7F9`, kartu `#FFFFFF`, aksen graphite `#1F2937`, garis batas `#DCE1E7`), jarak konsisten, label berasosiasi (`setLabelFor`), dan status kosong tabel yang jelas.
4. **Kualitas & Komentar (`code-simplification`, `code-review-and-quality`)**:
   - Helper transaksi terpusat di `FilmDAO`, helper komponen & kolom tabel di `FilmView`, helper mutasi CRUD di `FilmController`, tanpa kode mati/unused imports, dan komentar Bahasa Indonesia yang ringkas dan jelas.

## Daftar Tugas
### Fase 1: Fondasi & Konfigurasi
- [x] Tugas 1: Perbarui `pom.xml` dengan dependensi JDK 24 dan plugin build/exec
- [x] Tugas 2: Buat `hibernate.cfg.xml` dan `config.HibernateUtil`
- [x] Tugas 3: Buat `model.ModelFilm` dan `model.ModelTabelFilm`

### Checkpoint: Fondasi & Konfigurasi
- [x] File konfigurasi valid, pemetaan ORM sesuai `tbl_film` (7 kolom)

### Fase 2: Akses Data, Bisnis, & Wiring Spring
- [x] Tugas 4: Buat `dao.FilmDAO` dengan transaksi aman dan `searchAndFilter` berparameter
- [x] Tugas 5: Buat `service.FilmService` dengan validasi lengkap
- [x] Tugas 6: Buat `applicationContext.xml` untuk DI Spring

### Fase 3: Antarmuka, Kontroler, & Entrypoint
- [x] Tugas 7: Buat `view.FilmView` dengan desain Swing bersih dan 17 genre alfabetis
- [x] Tugas 8: Buat `controller.FilmController` dan `app.Main`

### Fase 4: Cross-Check, Refactoring, & Verifikasi Akhir
- [x] Tugas 9: Cross-check ke-1 dan jalankan `mvn clean compile`
- [x] Tugas 10: Refactoring kode, hapus duplikasi/unused imports, rapikan komentar Bahasa Indonesia
- [x] Tugas 11: Cross-check ke-2 dan jalankan `mvn clean compile` final serta verifikasi koneksi/runtime

## Risiko & Mitigasi
| Risiko | Dampak | Mitigasi |
|---|---|---|
| Ketidakcocokan ByteBuddy/Hibernate pada JDK 24 | Gagal kompilasi atau proxy runtime | Gunakan Hibernate `6.6.59.Final` (mendukung JDK 24 sejak 6.6.40+) dan Spring `6.2.19` |
| Database lokal menggunakan MariaDB 10.11 melalui driver MySQL | Warning/mismatch dialek | Biarkan Hibernate 6.6 melakukan deteksi dialek otomatis dari metadata JDBC (tidak memaksakan dialek usang) |
| Konstruksi Swing di luar EDT | Potensi race condition UI | Inisialisasi `FilmView` di `SwingUtilities.invokeLater` |
