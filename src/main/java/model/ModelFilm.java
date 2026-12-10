package model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Entitas ORM yang memetakan data film ke tabel tbl_film
@Entity
@Table(name = "tbl_film")
public class ModelFilm {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @Column(name = "judul", nullable = false, length = 150)
    private String judul;

    @Column(name = "genre", nullable = false, length = 50)
    private String genre;

    @Column(name = "tahun_rilis", nullable = false)
    private int tahunRilis;

    @Column(name = "status", nullable = false, length = 30)
    private String status;

    @Column(name = "rating", nullable = false)
    private double rating = 0.0;

    @Column(name = "catatan", length = 255)
    private String catatan;

    // Constructor kosong wajib untuk kebutuhan Hibernate
    public ModelFilm() {
    }

    // Constructor berparameter tanpa ID untuk penambahan data baru
    public ModelFilm(String judul, String genre, int tahunRilis, String status, double rating, String catatan) {
        this.judul = judul;
        this.genre = genre;
        this.tahunRilis = tahunRilis;
        this.status = status;
        this.rating = rating;
        this.catatan = catatan;
    }

    // Constructor berparameter lengkap termasuk ID untuk pembaruan data
    public ModelFilm(int id, String judul, String genre, int tahunRilis, String status, double rating, String catatan) {
        this.id = id;
        this.judul = judul;
        this.genre = genre;
        this.tahunRilis = tahunRilis;
        this.status = status;
        this.rating = rating;
        this.catatan = catatan;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) {
        this.judul = judul;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public int getTahunRilis() {
        return tahunRilis;
    }

    public void setTahunRilis(int tahunRilis) {
        this.tahunRilis = tahunRilis;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }
}

