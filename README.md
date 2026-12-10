# CineList — Sistem Manajemen Watchlist Film
Aplikasi desktop lokal berbasis Java Swing untuk mengelola daftar tontonan film pribadi secara terstruktur. 
Proyek ini menerapkan arsitektur berlapis (layered architecture) menggunakan Spring Framework (IoC/XML), Hibernate ORM, dan basis data relasional MySQL.

## Fitur Utama
- CRUD Lengkap: Menambah, melihat, mengubah, dan menghapus data film.
- Pencarian & Filter Real-Time: Pencarian judul (case-insensitive) dan penyaringan berdasarkan status tontonan (Plan to Watch, Watching, Completed).
- Ringkasan Otomatis: Menampilkan jumlah Total, Completed, Watching, dan Plan to Watch secara dinamis di bagian header.
- Validasi Input: Memastikan judul wajib diisi (maks. 150 karakter), 17 pilihan genre baku, rentang tahun rilis `1900–2100`, rentang rating `0.0–10.0`, serta catatan opsional (maks. 255 karakter).

## Teknologi yang Digunakan
- Java Development Kit (JDK): 24
- IDE: Apache NetBeans 25
- Build Tool: Apache Maven
- GUI: Java Swing (`JFrame Form`)
- IoC Container: Spring Framework `6.2.19`
- ORM: Hibernate Core `6.6.59.Final`
- Database Driver: MySQL Connector/J `9.7.0`
- Logging: SLF4J Simple `2.0.20`
- Database Server: XAMPP (MySQL / MariaDB, port `3306`)

## Struktur Proyek
src/main/
    java/
        app/          # Main.java (Entry point aplikasi)
        config/       # HibernateUtil.java (Singleton SessionFactory)
        controller/   # FilmController.java (Event listener & alur CRUD)
        dao/          # FilmDAO.java (Akses data Hibernate & kueri HQL)
        model/        # ModelFilm.java (Entitas JPA) & ModelTabelFilm.java
        service/      # FilmService.java (Validasi bisnis & ringkasan)
        view/         # FilmView.java & FilmView.form (Antarmuka Swing)
        resources/
            applicationContext.xml  # Konfigurasi Bean Spring IoC
            hibernate.cfg.xml       # Konfigurasi koneksi Hibernate ke MySQL
