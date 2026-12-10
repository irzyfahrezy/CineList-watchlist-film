package controller;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import model.ModelFilm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import service.FilmService;
import service.FilmService.RingkasanFilm;
import view.FilmView;

// Controller penghubung antara antarmuka FilmView dan layanan FilmService
public class FilmController {

    private static final Logger LOGGER = LoggerFactory.getLogger(FilmController.class);

    private FilmService filmService;
    private FilmView view;

    public FilmController() {
    }

    public FilmController(FilmService filmService) {
        this.filmService = filmService;
    }

    // Menerima injeksi FilmService dari Spring XML
    public void setFilmService(FilmService filmService) {
        this.filmService = filmService;
    }

    // Membuat tampilan pada EDT, mendaftarkan listener, lalu memuat data awal
    public void tampilkanView() {
        if (filmService == null) {
            throw new IllegalStateException("FilmService belum diinjeksi ke FilmController.");
        }
        if (view == null) {
            view = new FilmView();
            pasangListener();
        }
        muatData();
        view.setVisible(true);
    }

    // Memuat seluruh daftar film ke tabel sekaligus memperbarui ringkasan header
    public void muatData() {
        try {
            List<ModelFilm> semuaFilm = filmService.getAll();
            perbaruiTabel(semuaFilm);
            perbaruiRingkasan(semuaFilm);
        } catch (Exception ex) {
            tanganiKesalahan("Gagal memuat data film.", ex);
        }
    }

    // Memuat ulang tabel sesuai kata kunci pencarian dan filter status aktif
    public void filterData() {
        try {
            List<ModelFilm> hasilFilter = filmService.searchAndFilter(
                    view.getKeywordCari(),
                    view.getFilterStatus()
            );
            perbaruiTabel(hasilFilter);
        } catch (Exception ex) {
            tanganiKesalahan("Gagal memfilter daftar film.", ex);
        }
    }

    private void pasangListener() {
        view.getBtnSimpan().addActionListener(e -> simpanFilm());
        view.getBtnUbah().addActionListener(e -> ubahFilm());
        view.getBtnHapus().addActionListener(e -> hapusFilm());
        view.getBtnReset().addActionListener(e -> resetForm());
        pasangListenerFilterDanTabel();
    }

    private void pasangListenerFilterDanTabel() {
        view.getCmbFilterStatus().addActionListener(e -> filterData());
        view.getTxtCari().getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filterData();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filterData();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filterData();
            }
        });

        view.getTblFilm().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });
        // Mendukung klik ulang pada baris yang sudah terpilih agar form tetap sinkron
        view.getTblFilm().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                isiFormDariTabel();
            }
        });
    }

    private void simpanFilm() {
        try {
            ModelFilm filmBaru = ambilModelDariForm(null);
            filmService.save(filmBaru);
            selesaikanMutasiCrud("Film berhasil ditambahkan ke watchlist.");
        } catch (IllegalArgumentException ex) {
            tampilkanPeringatan(ex.getMessage());
        } catch (Exception ex) {
            tanganiKesalahan("Gagal menyimpan data film.", ex);
        }
    }

    private void ubahFilm() {
        Integer id = view.getSelectedId();
        if (id == null) {
            tampilkanPeringatan("Pilih film dari tabel terlebih dahulu sebelum mengubah data.");
            return;
        }
        try {
            ModelFilm filmUbah = ambilModelDariForm(id);
            filmService.update(filmUbah);
            selesaikanMutasiCrud("Data film berhasil diperbarui.");
        } catch (IllegalArgumentException ex) {
            tampilkanPeringatan(ex.getMessage());
        } catch (Exception ex) {
            tanganiKesalahan("Gagal memperbarui data film.", ex);
        }
    }

    private void hapusFilm() {
        Integer id = view.getSelectedId();
        if (id == null) {
            tampilkanPeringatan("Pilih film dari tabel terlebih dahulu sebelum menghapus data.");
            return;
        }
        String judul = view.getJudulInput().trim();
        String pesanKonfirmasi = judul.isEmpty()
                ? "Apakah Anda yakin ingin menghapus film terpilih?"
                : "Apakah Anda yakin ingin menghapus film \"" + judul + "\"?";

        int konfirmasi = JOptionPane.showConfirmDialog(
                view,
                pesanKonfirmasi,
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            filmService.delete(id);
            selesaikanMutasiCrud("Film berhasil dihapus dari watchlist.");
        } catch (IllegalArgumentException ex) {
            tampilkanPeringatan(ex.getMessage());
        } catch (Exception ex) {
            tanganiKesalahan("Gagal menghapus data film.", ex);
        }
    }

    // Menyegarkan tabel, memperbarui ringkasan header, mereset form, dan memberi umpan balik
    private void selesaikanMutasiCrud(String pesanBerhasil) {
        filterData();
        perbaruiRingkasan(filmService.getAll());
        view.resetForm();
        JOptionPane.showMessageDialog(view, pesanBerhasil, "Berhasil", JOptionPane.INFORMATION_MESSAGE);
    }

    private void resetForm() {
        view.resetForm();
    }

    private void isiFormDariTabel() {
        int barisTerpilih = view.getTblFilm().getSelectedRow();
        if (barisTerpilih < 0) {
            return;
        }
        ModelFilm film = view.getModelTabelFilm().getFilmAt(barisTerpilih);
        view.isiForm(film);
    }

    private ModelFilm ambilModelDariForm(Integer id) {
        return filmService.validasiDanSusunFilm(
                id,
                view.getJudulInput(),
                view.getGenreInput(),
                view.getTahunRilisInput(),
                view.getStatusInput(),
                view.getRatingInput(),
                view.getCatatanInput()
        );
    }

    private void perbaruiTabel(List<ModelFilm> daftarFilm) {
        view.getModelTabelFilm().setDaftarFilm(daftarFilm);
        view.setInfoTabel(daftarFilm == null ? 0 : daftarFilm.size());
    }

    private void perbaruiRingkasan(List<ModelFilm> semuaFilm) {
        RingkasanFilm ringkasan = filmService.hitungRingkasan(semuaFilm);
        view.setRingkasan(
                ringkasan.total(),
                ringkasan.completed(),
                ringkasan.watching(),
                ringkasan.planToWatch()
        );
    }

    private void tampilkanPeringatan(String pesan) {
        JOptionPane.showMessageDialog(view, pesan, "Validasi Input", JOptionPane.WARNING_MESSAGE);
    }

    private void tanganiKesalahan(String konteks, Exception ex) {
        LOGGER.error(konteks, ex);
        JOptionPane.showMessageDialog(
                view,
                konteks + " Pastikan database MySQL XAMPP berjalan dan dapat diakses.",
                "Kesalahan Database",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
