package app;

import config.HibernateUtil;
import controller.FilmController;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.support.ClassPathXmlApplicationContext;

// Titik masuk utama aplikasi CineList
public class Main {

    private static final Logger LOGGER = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        ClassPathXmlApplicationContext context = new ClassPathXmlApplicationContext("applicationContext.xml");
        AtomicBoolean sudahDitutup = new AtomicBoolean(false);

        // Menutup SessionFactory Hibernate dan Spring context saat aplikasi berhenti
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            if (sudahDitutup.compareAndSet(false, true)) {
                HibernateUtil.shutdown();
                context.close();
            }
        }, "cinelist-shutdown-hook"));

        FilmController controller = context.getBean("filmController", FilmController.class);

        SwingUtilities.invokeLater(() -> {
            aturLookAndFeel();
            try {
                controller.tampilkanView();
            } catch (Exception ex) {
                LOGGER.error("Gagal menjalankan antarmuka CineList.", ex);
                JOptionPane.showMessageDialog(
                        null,
                        "Gagal membuka aplikasi CineList. Periksa koneksi database MySQL.",
                        "Kesalahan Startup",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }

    private static void aturLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ex) {
            LOGGER.warn("Menggunakan Look and Feel default Swing.", ex);
        }
    }
}
