package model;

import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

// Model tabel Swing untuk menampilkan daftar film pada JTable
public class ModelTabelFilm extends AbstractTableModel {

    private static final String[] NAMA_KOLOM = {
        "ID", "Judul", "Genre", "Tahun Rilis", "Status", "Rating", "Catatan"
    };

    private List<ModelFilm> daftarFilm = new ArrayList<>();

    // Memperbarui isi tabel dan memberitahu JTable agar merender ulang
    public void setDaftarFilm(List<ModelFilm> daftarFilm) {
        this.daftarFilm = daftarFilm == null ? new ArrayList<>() : new ArrayList<>(daftarFilm);
        fireTableDataChanged();
    }

    // Mengambil objek ModelFilm berdasarkan indeks baris terpilih
    public ModelFilm getFilmAt(int rowIndex) {
        if (rowIndex < 0 || rowIndex >= daftarFilm.size()) {
            return null;
        }
        return daftarFilm.get(rowIndex);
    }

    @Override
    public int getRowCount() {
        return daftarFilm.size();
    }

    @Override
    public int getColumnCount() {
        return NAMA_KOLOM.length;
    }

    @Override
    public String getColumnName(int column) {
        return NAMA_KOLOM[column];
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return switch (columnIndex) {
            case 0, 3 -> Integer.class;
            case 5 -> Double.class;
            default -> String.class;
        };
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        ModelFilm film = daftarFilm.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> film.getId();
            case 1 -> film.getJudul();
            case 2 -> film.getGenre();
            case 3 -> film.getTahunRilis();
            case 4 -> film.getStatus();
            case 5 -> film.getRating();
            case 6 -> film.getCatatan() == null ? "" : film.getCatatan();
            default -> "";
        };
    }
}
