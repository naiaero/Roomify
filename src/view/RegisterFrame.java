package view;

import DAO.UserDAO;
import java.awt.*;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import javax.swing.*;

public class RegisterFrame extends JFrame {
    private final UserDAO userDAO = new UserDAO();

    private JTextField txtNama;
    private JTextField txtUsername;
    private JTextField txtNoHp;
    private JPasswordField txtPassword;
    private JPasswordField txtKonfirmasiPassword;
    private JButton btnDaftar;
    private JButton btnKembaliLogin;

    public RegisterFrame() {
        setTitle("Roomify - Daftar Akun");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(480, 640);
        setMinimumSize(new Dimension(440, 600));
        setLocationRelativeTo(null);
        UiTheme.applyWindowIcons(this);

        initComponents();
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.BG_LIGHT);

        root.add(UiTheme.createAuthHeader(
                "Buat Akun Customer",
                "Daftar sebagai customer reguler untuk mulai memesan layanan"
        ), BorderLayout.NORTH);

        JPanel formWrapper = new JPanel(new GridBagLayout());
        formWrapper.setBackground(UiTheme.BG_LIGHT);
        formWrapper.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(UiTheme.CARD_BG);
        card.setBorder(UiTheme.createCardBorder());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        txtNama = new JTextField();
        txtUsername = new JTextField();
        txtNoHp = new JTextField();
        txtPassword = new JPasswordField();
        txtKonfirmasiPassword = new JPasswordField();

        int row = 0;
        row = addField(card, gbc, row, "Nama Lengkap", txtNama);
        row = addField(card, gbc, row, "Username", txtUsername);
        row = addField(card, gbc, row, "No. HP / WhatsApp", txtNoHp);
        row = addField(card, gbc, row, "Password (min. 6 karakter)", txtPassword);
        row = addField(card, gbc, row, "Konfirmasi Password", txtKonfirmasiPassword);

        btnDaftar = UiTheme.createAccentButton("Daftar Sekarang");
        gbc.gridy = row++;
        gbc.insets = new Insets(6, 0, 10, 0);
        card.add(btnDaftar, gbc);

        btnKembaliLogin = UiTheme.createSecondaryButton("Sudah punya akun? Kembali ke Login");
        gbc.gridy = row;
        gbc.insets = new Insets(0, 0, 0, 0);
        card.add(btnKembaliLogin, gbc);

        GridBagConstraints wrapGbc = new GridBagConstraints();
        wrapGbc.fill = GridBagConstraints.HORIZONTAL;
        wrapGbc.weightx = 1.0;
        formWrapper.add(card, wrapGbc);

        JScrollPane scrollPane = new JScrollPane(formWrapper);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(14);
        root.add(scrollPane, BorderLayout.CENTER);

        setContentPane(root);
        initListeners();
    }

    private int addField(JPanel card, GridBagConstraints gbc, int row, String labelText, JTextField field) {
        JLabel label = new JLabel(labelText);
        label.setFont(UiTheme.FONT_BODY_BOLD);
        label.setForeground(UiTheme.TEXT_PRIMARY);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 5, 0);
        card.add(label, gbc);

        UiTheme.styleTextField(field);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 12, 0);
        card.add(field, gbc);
        return row;
    }

    private void initListeners() {
        txtKonfirmasiPassword.addActionListener(e -> prosesRegister());
        btnDaftar.addActionListener(e -> prosesRegister());
        btnKembaliLogin.addActionListener(e -> kembaliKeLogin());
    }

    protected void prosesRegister() {
        String nama = txtNama.getText().trim();
        String username = txtUsername.getText().trim();
        String noHp = txtNoHp.getText().trim();
        String password = new String(txtPassword.getPassword());
        String konfirmasi = new String(txtKonfirmasiPassword.getPassword());

        if (nama.isEmpty() || username.isEmpty() || noHp.isEmpty() || password.isEmpty()) {
            peringatan("Semua field wajib diisi.");
            return;
        }
        if (nama.length() > 100) {
            peringatan("Nama lengkap maksimal 100 karakter.");
            return;
        }
        if (username.contains(" ") || username.length() > 50) {
            peringatan("Username tidak boleh mengandung spasi dan maksimal 50 karakter.");
            return;
        }
        if (!noHp.matches("^[0-9+\\-\\s]{8,20}$")) {
            peringatan("No. HP harus terdiri dari 8-20 karakter angka.");
            return;
        }
        if (password.length() < 6) {
            peringatan("Password minimal 6 karakter.");
            return;
        }
        if (!password.equals(konfirmasi)) {
            peringatan("Konfirmasi password tidak cocok.");
            return;
        }

        btnDaftar.setEnabled(false);
        try {
            boolean berhasil = userDAO.register(username, password, nama, noHp);
            if (berhasil) {
                JOptionPane.showMessageDialog(this,
                        "Registrasi berhasil! Silakan masuk dengan akun Anda.",
                        "Registrasi Berhasil",
                        JOptionPane.INFORMATION_MESSAGE);
                kembaliKeLogin();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Registrasi gagal diproses. Silakan coba lagi.",
                        "Registrasi Gagal",
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLIntegrityConstraintViolationException ex) {
            JOptionPane.showMessageDialog(this,
                    "Username '" + username + "' sudah digunakan. Silakan pilih username lain.",
                    "Registrasi Gagal",
                    JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            String msg = "23000".equals(ex.getSQLState())
                    ? "Username '" + username + "' sudah digunakan. Silakan pilih username lain."
                    : "Gagal mendaftarkan akun:\n" + ex.getMessage();
            JOptionPane.showMessageDialog(this,
                    msg,
                    "Registrasi Gagal",
                    JOptionPane.ERROR_MESSAGE);
        } finally {
            btnDaftar.setEnabled(true);
        }
    }

    private void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Validasi Registrasi", JOptionPane.WARNING_MESSAGE);
    }

    protected void kembaliKeLogin() {
        new LoginFrame().setVisible(true);
        dispose();
    }

    public static void main(String[] args) {
        UiTheme.installLookAndFeel();
        SwingUtilities.invokeLater(() -> new RegisterFrame().setVisible(true));
    }
}
