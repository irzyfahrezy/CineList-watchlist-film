package service;

import dao.FilmDAO;
import java.util.List;
import model.ModelFilm;

// Lapisan layanan bisnis untuk validasi input dan koordinasi operasi film
public class FilmService {

    public static final int TAHUN_MIN = 1900;
    public static final int TAHUN_MAX = 2100;
    public static final double RATING_MIN = 0.0;
    public static final double RATING_MAX = 10.0;

    // Daftar 17 genre resmi dalam urutan alfabetis
    public static final List<String> DAFTAR_GENRE = List.of(
            "Action", "Adventure", "Animation", "Comedy", "Crime",
            "Documentary", "Drama", "Family", "Fantasy", "History",
            "Horror", "Music", "Mystery", "Romance", "Sci-Fi",
            "Thriller", "War"
    );

    // Daftar status tontonan resmi
    public static final List<String> DAFTAR_STATUS = List.of(
            "Plan to Watch", "Watching", "Completed"
    );

    // Struktur ringkasan jumlah film berdasarkan status
    public record RingkasanFilm(int total, int completed, int watching, int planToWatch) {
    }

    private FilmDAO filmDAO;

    public FilmService() {
    }

    public FilmService(FilmDAO filmDAO) {
        this.filmDAO = filmDAO;
    }

    // Menerima injeksi FilmDAO dari Spring XML
    public void setFilmDAO(FilmDAO filmDAO) {
        this.filmDAO = filmDAO;
    }

    // Memvalidasi input mentah dari antarmuka lalu menyusun objek ModelFilm
    public ModelFilm validasiDanSusunFilm(
            Integer id,
            String judul,
            String genre,
            String tahunTeks,
            String status,
            String ratingTeks,
            String catatan) {
        String judulBersih = wajibTeks(judul, "Judul film tidak boleh kosong.", 150, "Judul film maksimal 150 karakter.");
        String genreBersih = validasiPilihan(genre, DAFTAR_GENRE, "Genre film tidak valid.");
        int tahunRilis = parseTahunRilis(tahunTeks);
        String statusBersih = validasiPilihan(status, DAFTAR_STATUS, "Status tontonan tidak valid.");
        double rating = parseRating(ratingTeks);
        String catatanBersih = normalisasiCatatan(catatan);

        ModelFilm film = new ModelFilm(judulBersih, genreBersih, tahunRilis, statusBersih, rating, catatanBersih);
        if (id != null && id > 0) {
            film.setId(id);
        }
        return film;
    }

    // Menyimpan film baru setelah seluruh aturan validasi terpenuhi
    public void save(ModelFilm film) {
        validasiEntitas(film);
        pastikanDaoSiap().save(film);
    }

    // Memperbarui data film yang sudah ada setelah validasi ID dan atribut
    public void update(ModelFilm film) {
        if (film == null || film.getId() <= 0) {
            throw new IllegalArgumentException("Pilih film dari tabel terlebih dahulu sebelum mengubah data.");
        }
        validasiEntitas(film);
        pastikanDaoSiap().update(film);
    }

    // Menghapus data film berdasarkan ID
    public void delete(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Pilih film dari tabel terlebih dahulu sebelum menghapus data.");
        }
        pastikanDaoSiap().delete(id);
    }

    // Mengambil seluruh daftar film
    public List<ModelFilm> getAll() {
        return pastikanDaoSiap().getAll();
    }

    // Mencari dan memfilter daftar film berdasarkan judul dan status
    public List<ModelFilm> searchAndFilter(String keyword, String status) {
        return pastikanDaoSiap().searchAndFilter(keyword, status);
    }

    // Menghitung ringkasan jumlah film untuk tampilan header
    public RingkasanFilm hitungRingkasan(List<ModelFilm> daftarFilm) {
        if (daftarFilm == null || daftarFilm.isEmpty()) {
            return new RingkasanFilm(0, 0, 0, 0);
        }
        int completed = 0;
        int watching = 0;
        int planToWatch = 0;

        for (ModelFilm film : daftarFilm) {
            String status = film.getStatus();
            if (status == null) {
                continue;
            }
            switch (status) {
                case "Completed" -> completed++;
                case "Watching" -> watching++;
                case "Plan to Watch" -> planToWatch++;
                default -> {
                }
            }
        }
        return new RingkasanFilm(daftarFilm.size(), completed, watching, planToWatch);
    }

    private FilmDAO pastikanDaoSiap() {
        if (filmDAO == null) {
            throw new IllegalStateException("FilmDAO belum diinjeksi ke FilmService.");
        }
        return filmDAO;
    }

    private void validasiEntitas(ModelFilm film) {
        if (film == null) {
            throw new IllegalArgumentException("Data film tidak boleh null.");
        }
        film.setJudul(wajibTeks(film.getJudul(), "Judul film tidak boleh kosong.", 150, "Judul film maksimal 150 karakter."));
        film.setGenre(validasiPilihan(film.getGenre(), DAFTAR_GENRE, "Genre film tidak valid."));
        validasiTahun(film.getTahunRilis());
        film.setStatus(validasiPilihan(film.getStatus(), DAFTAR_STATUS, "Status tontonan tidak valid."));
        validasiRating(film.getRating());
        film.setCatatan(normalisasiCatatan(film.getCatatan()));
    }

    private String wajibTeks(String nilai, String pesanKosong, int maksPanjang, String pesanPanjang) {
        String bersih = nilai == null ? "" : nilai.trim();
        if (bersih.isEmpty()) {
            throw new IllegalArgumentException(pesanKosong);
        }
        if (bersih.length() > maksPanjang) {
            throw new IllegalArgumentException(pesanPanjang);
        }
        return bersih;
    }

    private String validasiPilihan(String nilai, List<String> daftarValid, String pesanError) {
        String bersih = nilai == null ? "" : nilai.trim();
        if (!daftarValid.contains(bersih)) {
            throw new IllegalArgumentException(pesanError);
        }
        return bersih;
    }

    private int parseTahunRilis(String tahunTeks) {
        String bersih = tahunTeks == null ? "" : tahunTeks.trim();
        if (bersih.isEmpty()) {
            throw new IllegalArgumentException("Tahun rilis wajib diisi.");
        }
        int tahun;
        try {
            tahun = Integer.parseInt(bersih);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Tahun rilis harus berupa angka bulat.");
        }
        validasiTahun(tahun);
        return tahun;
    }

    private void validasiTahun(int tahun) {
        if (tahun < TAHUN_MIN || tahun > TAHUN_MAX) {
            throw new IllegalArgumentException("Tahun rilis harus berada di rentang " + TAHUN_MIN + "–" + TAHUN_MAX + ".");
        }
    }

    private double parseRating(String ratingTeks) {
        String bersih = ratingTeks == null ? "" : ratingTeks.trim().replace(',', '.');
        if (bersih.isEmpty()) {
            return 0.0;
        }
        double rating;
        try {
            rating = Double.parseDouble(bersih);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Rating harus berupa angka desimal (contoh: 8.5).");
        }
        validasiRating(rating);
        return rating;
    }

    private void validasiRating(double rating) {
        if (Double.isNaN(rating) || Double.isInfinite(rating) || rating < RATING_MIN || rating > RATING_MAX) {
            throw new IllegalArgumentException("Rating harus berada di rentang 0.0–10.0.");
        }
    }

    private String normalisasiCatatan(String catatan) {
        if (catatan == null) {
            return null;
        }
        String bersih = catatan.trim();
        if (bersih.isEmpty()) {
            return null;
        }
        if (bersih.length() > 255) {
            throw new IllegalArgumentException("Catatan maksimal 255 karakter.");
        }
        return bersih;
    }
}
