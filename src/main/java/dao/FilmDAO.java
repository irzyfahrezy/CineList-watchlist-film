package dao;

import config.HibernateUtil;
import java.util.List;
import java.util.function.Consumer;
import model.ModelFilm;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

// Lapisan akses data Hibernate untuk operasi CRUD entitas ModelFilm
public class FilmDAO {

    // Menyimpan data film baru ke database
    public void save(ModelFilm film) {
        executeInTransaction(session -> session.persist(film));
    }

    // Memperbarui data film yang sudah ada di database berdasarkan ID
    public void update(ModelFilm film) {
        executeInTransaction(session -> {
            ModelFilm existing = session.get(ModelFilm.class, film.getId());
            if (existing == null) {
                throw new IllegalArgumentException("Data film dengan ID " + film.getId() + " tidak ditemukan.");
            }
            existing.setJudul(film.getJudul());
            existing.setGenre(film.getGenre());
            existing.setTahunRilis(film.getTahunRilis());
            existing.setStatus(film.getStatus());
            existing.setRating(film.getRating());
            existing.setCatatan(film.getCatatan());
        });
    }

    // Menghapus data film berdasarkan ID
    public void delete(int id) {
        executeInTransaction(session -> {
            ModelFilm film = session.get(ModelFilm.class, id);
            if (film == null) {
                throw new IllegalArgumentException("Data film dengan ID " + id + " tidak ditemukan.");
            }
            session.remove(film);
        });
    }

    // Mengambil seluruh data film terurut dari ID terkecil
    public List<ModelFilm> getAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM ModelFilm f ORDER BY f.id ASC", ModelFilm.class)
                    .getResultList();
        }
    }

    // Mencari film berdasarkan kata kunci judul dan filter status secara aman dari injection
    public List<ModelFilm> searchAndFilter(String keyword, String status) {
        String kataKunci = keyword == null ? "" : keyword.trim();
        String filterStatus = status == null ? "" : status.trim();

        boolean adaKeyword = !kataKunci.isEmpty();
        boolean adaStatus = !filterStatus.isEmpty() && !"Semua".equalsIgnoreCase(filterStatus);

        StringBuilder hql = new StringBuilder("FROM ModelFilm f WHERE 1=1");
        if (adaKeyword) {
            hql.append(" AND LOWER(f.judul) LIKE LOWER(:keyword) ESCAPE '!'");
        }
        if (adaStatus) {
            hql.append(" AND f.status = :status");
        }
        hql.append(" ORDER BY f.id ASC");

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<ModelFilm> query = session.createQuery(hql.toString(), ModelFilm.class);
            if (adaKeyword) {
                query.setParameter("keyword", "%" + escapeLikeWildcard(kataKunci) + "%");
            }
            if (adaStatus) {
                query.setParameter("status", filterStatus);
            }
            return query.getResultList();
        }
    }

    // Menjalankan operasi tulis di dalam transaksi Hibernate dengan rollback aman saat gagal
    private void executeInTransaction(Consumer<Session> aksi) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            aksi.accept(session);
            tx.commit();
        } catch (RuntimeException ex) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    // Mengamankan karakter wildcard LIKE agar pencarian diperlakukan sebagai teks literal
    private String escapeLikeWildcard(String nilai) {
        return nilai
                .replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");
    }
}
