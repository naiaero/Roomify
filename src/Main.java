import config.DatabaseConnection;
import view.LoginFrame;
import view.UiTheme;

import javax.swing.*;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Entry point utama aplikasi Roomify.
 */
public class Main {
    public static void main(String[] args) {
        UiTheme.installLookAndFeel();

        SwingUtilities.invokeLater(() -> {
            if (!periksaKoneksiDatabase()) {
                return;
            }
            new LoginFrame().setVisible(true);
        });
    }

    private static boolean periksaKoneksiDatabase() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (LinkageError | IllegalStateException ex) {
            JOptionPane.showMessageDialog(null,
                    "Driver MySQL Connector tidak dapat dimuat:\n" + ex.getMessage()
                            + "\n\nPastikan lib/mysql-connector-j-26.10.0.jar sudah terpasang di classpath.",
                    "Kesalahan Driver Database",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        } catch (SQLException ex) {
            int pilihan = JOptionPane.showConfirmDialog(null,
                    "Belum dapat terhubung ke database MySQL (roomify):\n" + ex.getMessage()
                            + "\n\nPastikan service MySQL aktif dan database 'roomify' dari roomify.sql sudah dibuat."
                            + "\nTetap buka halaman Login?",
                    "Peringatan Koneksi Database",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            return pilihan == JOptionPane.YES_OPTION;
        }
    }
}
