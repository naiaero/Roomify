package view;

import DAO.UserDAO;
import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import model.User;

public class LoginFrame extends JFrame {
    private final UserDAO userDAO = new UserDAO();

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JCheckBox chkTampilkanPassword;
    private JButton btnLogin;
    private JButton btnKeRegister;
    private char defaultEchoChar;

    public LoginFrame() {
        setTitle("Roomify - Masuk");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(460, 470);
        setMinimumSize(new Dimension(420, 440));
        setLocationRelativeTo(null);

        initComponents();
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.BG_LIGHT);

        root.add(UiTheme.createAuthHeader(
                "Selamat Datang Kembali",
                "Masuk untuk mengakses reservasi kamar, resto, dan kolam"
        ), BorderLayout.NORTH);

        JPanel formWrapper = new JPanel(new GridBagLayout());
        formWrapper.setBackground(UiTheme.BG_LIGHT);
        formWrapper.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(UiTheme.CARD_BG);
        card.setBorder(UiTheme.createCardBorder());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel lblUsername = new JLabel("Username");
        lblUsername.setFont(UiTheme.FONT_BODY_BOLD);
        lblUsername.setForeground(UiTheme.TEXT_PRIMARY);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 6, 0);
        card.add(lblUsername, gbc);

        txtUsername = new JTextField();
        UiTheme.styleTextField(txtUsername);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 14, 0);
        card.add(txtUsername, gbc);

        JLabel lblPassword = new JLabel("Password");
        lblPassword.setFont(UiTheme.FONT_BODY_BOLD);
        lblPassword.setForeground(UiTheme.TEXT_PRIMARY);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 6, 0);
        card.add(lblPassword, gbc);

        txtPassword = new JPasswordField();
        UiTheme.styleTextField(txtPassword);
        defaultEchoChar = txtPassword.getEchoChar();
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 8, 0);
        card.add(txtPassword, gbc);

        chkTampilkanPassword = new JCheckBox("Tampilkan password");
        chkTampilkanPassword.setFont(UiTheme.FONT_SMALL);
        chkTampilkanPassword.setForeground(UiTheme.TEXT_MUTED);
        chkTampilkanPassword.setBackground(UiTheme.CARD_BG);
        chkTampilkanPassword.setFocusPainted(false);
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 16, 0);
        card.add(chkTampilkanPassword, gbc);

        btnLogin = UiTheme.createPrimaryButton("Masuk");
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 10, 0);
        card.add(btnLogin, gbc);

        btnKeRegister = UiTheme.createSecondaryButton("Belum punya akun? Daftar sekarang");
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 0, 0);
        card.add(btnKeRegister, gbc);

        GridBagConstraints wrapGbc = new GridBagConstraints();
        wrapGbc.fill = GridBagConstraints.HORIZONTAL;
        wrapGbc.weightx = 1.0;
        formWrapper.add(card, wrapGbc);

        root.add(formWrapper, BorderLayout.CENTER);
        setContentPane(root);

        initListeners();
    }

    private void initListeners() {
        chkTampilkanPassword.addActionListener(e ->
                txtPassword.setEchoChar(chkTampilkanPassword.isSelected() ? (char) 0 : defaultEchoChar)
        );
        txtUsername.addActionListener(e -> txtPassword.requestFocusInWindow());
        txtPassword.addActionListener(e -> prosesLogin());
        btnLogin.addActionListener(e -> prosesLogin());
        btnKeRegister.addActionListener(e -> bukaRegister());
    }

    protected void prosesLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Username dan password wajib diisi.",
                    "Validasi Login",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        btnLogin.setEnabled(false);
        try {
            User user = userDAO.login(username, password);
            if (user == null) {
                JOptionPane.showMessageDialog(this,
                        "Username atau password salah.",
                        "Login Gagal",
                        JOptionPane.ERROR_MESSAGE);
                txtPassword.setText("");
                txtPassword.requestFocusInWindow();
                return;
            }

            if ("ADMIN".equals(user.getRole())) {
                bukaDashboardAdmin(user);
                return;
            }

            new CustomerDashboardFrame(user).setVisible(true);
            dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal terhubung ke database:\n" + ex.getMessage(),
                    "Kesalahan Database",
                    JOptionPane.ERROR_MESSAGE);
        } finally {
            btnLogin.setEnabled(true);
        }
    }

    private void bukaDashboardAdmin(User user) {
        try {
            // Muat dinamis agar LoginFrame tetap bisa dikompilasi/dijalankan sebelum DAO Admin lengkap
            Class<?> cls = Class.forName("view.AdminDashboardFrame");
            JFrame adminFrame = (JFrame) cls.getConstructor(User.class).newInstance(user);
            adminFrame.setVisible(true);
            dispose();
        } catch (ReflectiveOperationException | LinkageError ex) {
            JOptionPane.showMessageDialog(this,
                    "Login Admin berhasil (" + user.getNama() + "), namun AdminDashboardFrame belum bisa dimuat:\n"
                            + ex.getMessage(),
                    "Info Admin",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    protected void bukaRegister() {
        new RegisterFrame().setVisible(true);
        dispose();
    }

    public static void main(String[] args) {
        UiTheme.installLookAndFeel();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
