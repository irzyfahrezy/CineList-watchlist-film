# Daftar Tugas: CineList — WatchlistFilm

## Fase 1: Fondasi & Konfigurasi
- [x] Tugas 1: Konfigurasi `pom.xml` (Spring `6.2.19`, Hibernate `6.6.59.Final`, MySQL Connector/J `9.7.0`, SLF4J Simple `2.0.20`, compiler release 24, `exec.mainClass=app.Main`)
- [x] Tugas 2: Konfigurasi `src/main/resources/hibernate.cfg.xml` dan `config.HibernateUtil`
- [x] Tugas 3: Implementasi `model.ModelFilm` dan `model.ModelTabelFilm`

## Fase 2: Akses Data, Bisnis, & Wiring Spring
- [x] Tugas 4: Implementasi `dao.FilmDAO` (`save`, `update`, `delete`, `getAll`, `searchAndFilter`)
- [x] Tugas 5: Implementasi `service.FilmService` (validasi judul, genre, tahun `1900–2100`, status, rating `0.0–10.0`, catatan)
- [x] Tugas 6: Konfigurasi `src/main/resources/applicationContext.xml`

## Fase 3: Antarmuka, Kontroler, & Entrypoint
- [x] Tugas 7: Implementasi `view.FilmView` (`1050x650`, header ringkasan, form kiri, tabel & filter kanan)
- [x] Tugas 8: Implementasi `controller.FilmController` dan `app.Main` (termasuk shutdown hook)

## Checkpoint: Implementasi Awal & Cross-Check ke-1
- [x] Audit kesesuaian package, 7 kolom `@Column`, 17 genre alfabetis, Spring DI, dan kompatibilitas JDK 24
- [x] Jalankan `mvn clean compile` (BUILD SUCCESS)

## Fase 4: Refactoring & Verifikasi Final
- [x] Refactoring: sederhanakan method panjang, hilangkan duplikasi, hapus unused imports/kode mati, audit komentar Bahasa Indonesia
- [x] Cross-check ke-2 terhadap seluruh syarat Bagian 1–4
- [x] Jalankan `mvn clean compile` pasca-refactoring (BUILD SUCCESS)
- [x] Verifikasi runtime koneksi Hibernate, Spring wiring, validasi, CRUD, dan `FilmView`
