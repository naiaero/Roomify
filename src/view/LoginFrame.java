package view;

import DAO.UserDAO;
import model.User;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

/**
 * Halaman login modern aplikasi Roomify dengan layout split-panel (hero + form card).
 */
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
        setSize(880, 540);
        setMinimumSize(new Dimension(800, 500));
        setLocationRelativeTo(null);
        UiTheme.applyWindowIcons(this);

        initComponents();
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.BG_LIGHT);

        root.add(UiTheme.createHeroSidebar(
                "Selamat Datang Kembali",
                "Kelola reservasi kamar hotel, meja restoran, dan sesi kolam dalam satu platform modern."
        ), BorderLayout.WEST);

        JPanel formWrapper = new JPanel(new GridBagLayout());
        formWrapper.setBackground(UiTheme.BG_LIGHT);
        formWrapper.setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));

        JPanel card = UiTheme.createCardPanel(new GridBagLayout(), 24);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel lblFormTitle = new JLabel("Masuk ke Portal Roomify");
        lblFormTitle.setFont(UiTheme.FONT_TITLE);
        lblFormTitle.setForeground(UiTheme.TEXT_PRIMARY);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 2, 0);
        card.add(lblFormTitle, gbc);

        JLabel lblFormSub = new JLabel("Masukkan username dan password Anda untuk melanjutkan");
        lblFormSub.setFont(UiTheme.FONT_SMALL);
        lblFormSub.setForeground(UiTheme.TEXT_MUTED);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 18, 0);
        card.add(lblFormSub, gbc);

        JLabel lblUsername = new JLabel("Username");
        lblUsername.setFont(UiTheme.FONT_BODY_BOLD);
        lblUsername.setForeground(UiTheme.TEXT_PRIMARY);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 6, 0);
        card.add(lblUsername, gbc);

        txtUsername = new JTextField();
        UiTheme.styleTextField(txtUsername);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 14, 0);
        card.add(txtUsername, gbc);

        JLabel lblPassword = new JLabel("Password");
        lblPassword.setFont(UiTheme.FONT_BODY_BOLD);
        lblPassword.setForeground(UiTheme.TEXT_PRIMARY);
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 6, 0);
        card.add(lblPassword, gbc);

        txtPassword = new JPasswordField();
        UiTheme.styleTextField(txtPassword);
        defaultEchoChar = txtPassword.getEchoChar();
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 8, 0);
        card.add(txtPassword, gbc);

        chkTampilkanPassword = new JCheckBox("Tampilkan password");
        chkTampilkanPassword.setFont(UiTheme.FONT_SMALL);
        chkTampilkanPassword.setForeground(UiTheme.TEXT_MUTED);
        chkTampilkanPassword.setOpaque(false);
        chkTampilkanPassword.setFocusPainted(false);
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 18, 0);
        card.add(chkTampilkanPassword, gbc);

        btnLogin = UiTheme.createPrimaryButton("Masuk");
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 10, 0);
        card.add(btnLogin, gbc);

        btnKeRegister = UiTheme.createSecondaryButton("Belum punya akun? Daftar sekarang");
        gbc.gridy = 8;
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
                new AdminDashboardFrame(user).setVisible(true);
                dispose();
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

    protected void bukaRegister() {
        new RegisterFrame().setVisible(true);
        dispose();
    }

    public static void main(String[] args) {
        UiTheme.installLookAndFeel();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
