package view;

import DAO.UserDAO;
import model.User;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

/**
 * Dialog pengaturan profil user (nama lengkap, nomor HP, dan perubahan password).
 * Username ditampilkan hanya-baca karena hanya dibuat satu kali saat registrasi.
 */
public class ProfileDialog extends JDialog {
    private final User currentUser;
    private final UserDAO userDAO;
    private final Runnable onSaved;

    private JTextField txtUsername;
    private JTextField txtNama;
    private JTextField txtNoHp;
    private JPasswordField txtPasswordLama;
    private JPasswordField txtPasswordBaru;
    private JPasswordField txtKonfirmasiPassword;
    private JCheckBox chkTampilPassword;
    private JButton btnSimpan;
    private JButton btnTutup;

    public ProfileDialog(Frame owner, User user, UserDAO userDAO, Runnable onSaved) {
        super(owner, "Pengaturan Profil - Roomify", true);
        this.currentUser = user;
        this.userDAO = userDAO != null ? userDAO : new UserDAO();
        this.onSaved = onSaved;

        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setSize(520, 670);
        setMinimumSize(new Dimension(480, 600));
        setLocationRelativeTo(owner);
        UiTheme.applyWindowIcons(this);

        initComponents();
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.BG_LIGHT);

        JPanel header = UiTheme.createGradientHeader();
        header.setLayout(new BorderLayout(12, 0));
        header.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 3));
        titleBox.setOpaque(false);
        JLabel lblTitle = new JLabel("Pengaturan Profil Akun");
        lblTitle.setFont(UiTheme.FONT_TITLE);
        lblTitle.setForeground(Color.WHITE);
        JLabel lblSub = new JLabel("Perbarui data pribadi dan kata sandi Anda");
        lblSub.setFont(UiTheme.FONT_SMALL);
        lblSub.setForeground(new Color(203, 213, 225));
        titleBox.add(lblTitle);
        titleBox.add(lblSub);

        JLabel rolePill = createRolePill(currentUser.getRole());
        JPanel pillWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        pillWrap.setOpaque(false);
        pillWrap.add(rolePill);

        header.add(titleBox, BorderLayout.CENTER);
        header.add(pillWrap, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        JPanel card = UiTheme.createCardPanel(new GridBagLayout(), 20);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        txtUsername = new JTextField(currentUser.getUsername());
        UiTheme.styleTextField(txtUsername);
        txtUsername.setEditable(false);
        txtUsername.setBackground(UiTheme.SURFACE_ALT);
        txtUsername.setForeground(UiTheme.TEXT_MUTED);
        txtUsername.setToolTipText("Username hanya dibuat sekali saat registrasi dan tidak dapat diubah");

        txtNama = new JTextField(currentUser.getNama() != null ? currentUser.getNama() : "");
        UiTheme.styleTextField(txtNama);

        String hpAwal = currentUser.getNoHp() != null && !"-".equals(currentUser.getNoHp())
                ? currentUser.getNoHp() : "";
        txtNoHp = new JTextField(hpAwal);
        UiTheme.styleTextField(txtNoHp);

        txtPasswordLama = new JPasswordField();
        txtPasswordBaru = new JPasswordField();
        txtKonfirmasiPassword = new JPasswordField();
        UiTheme.styleTextField(txtPasswordLama);
        UiTheme.styleTextField(txtPasswordBaru);
        UiTheme.styleTextField(txtKonfirmasiPassword);

        int row = 0;
        row = addField(card, gbc, row, "Username (Permanen)", txtUsername);
        JLabel lblUsernameNote = new JLabel("Username hanya dapat dibuat sekali saat registrasi.");
        lblUsernameNote.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblUsernameNote.setForeground(UiTheme.TEXT_MUTED);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 2, 10, 0);
        card.add(lblUsernameNote, gbc);

        row = addField(card, gbc, row, "Nama Lengkap", txtNama);
        row = addField(card, gbc, row, "No. HP / WhatsApp", txtNoHp);

        JSeparator sep = new JSeparator();
        sep.setForeground(UiTheme.BORDER);
        gbc.gridy = row++;
        gbc.insets = new Insets(4, 0, 10, 0);
        card.add(sep, gbc);

        JLabel lblSecTitle = new JLabel("Ubah Password (Opsional — kosongkan jika tidak ingin mengubah)");
        lblSecTitle.setFont(UiTheme.FONT_SMALL_BOLD);
        lblSecTitle.setForeground(UiTheme.TEXT_PRIMARY);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 8, 0);
        card.add(lblSecTitle, gbc);

        row = addField(card, gbc, row, "Password Lama", txtPasswordLama);
        row = addField(card, gbc, row, "Password Baru (min. 6 karakter)", txtPasswordBaru);
        row = addField(card, gbc, row, "Konfirmasi Password Baru", txtKonfirmasiPassword);

        chkTampilPassword = new JCheckBox("Tampilkan password");
        chkTampilPassword.setFont(UiTheme.FONT_SMALL);
        chkTampilPassword.setForeground(UiTheme.TEXT_MUTED);
        chkTampilPassword.setBackground(Color.WHITE);
        gbc.gridy = row;
        gbc.insets = new Insets(0, 0, 4, 0);
        card.add(chkTampilPassword, gbc);

        JPanel bodyWrap = new JPanel(new BorderLayout());
        bodyWrap.setBackground(UiTheme.BG_LIGHT);
        bodyWrap.setBorder(BorderFactory.createEmptyBorder(16, 20, 10, 20));
        bodyWrap.add(card, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(bodyWrap);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(UiTheme.BG_LIGHT);
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        root.add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        footer.setBackground(Color.WHITE);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.BORDER));

        btnTutup = UiTheme.createSecondaryButton("Batal");
        btnSimpan = UiTheme.createAccentButton("Simpan Perubahan");
        UiTheme.setButtonIcon(btnSimpan, "icons/icon-save.png");
        footer.add(btnTutup);
        footer.add(btnSimpan);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
        initListeners();
    }

    private JLabel createRolePill(String role) {
        if ("MEMBER".equals(role)) {
            return UiTheme.createWebPill("MEMBER (Diskon 15%)", UiTheme.SUCCESS_BG, UiTheme.SUCCESS);
        }
        if ("ADMIN".equals(role)) {
            return UiTheme.createWebPill("ADMIN", UiTheme.INFO_BG, UiTheme.INFO);
        }
        return UiTheme.createWebPill("REGULER", UiTheme.ACCENT_SOFT, UiTheme.ACCENT_HOVER);
    }

    private int addField(JPanel card, GridBagConstraints gbc, int row, String labelText, JTextField field) {
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(UiTheme.FONT_SMALL_BOLD);
        lbl.setForeground(UiTheme.TEXT_PRIMARY);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 4, 0);
        card.add(lbl, gbc);

        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 8, 0);
        card.add(field, gbc);
        return row;
    }

    private void initListeners() {
        char defaultEcho = txtPasswordBaru.getEchoChar();
        chkTampilPassword.addActionListener(e -> {
            char c = chkTampilPassword.isSelected() ? (char) 0 : defaultEcho;
            txtPasswordLama.setEchoChar(c);
            txtPasswordBaru.setEchoChar(c);
            txtKonfirmasiPassword.setEchoChar(c);
        });

        btnTutup.addActionListener(e -> dispose());
        btnSimpan.addActionListener(e -> simpanPerubahan());
    }

    private void simpanPerubahan() {
        String nama = txtNama.getText().trim();
        String noHp = txtNoHp.getText().trim();
        String passLama = new String(txtPasswordLama.getPassword());
        String passBaru = new String(txtPasswordBaru.getPassword());
        String konfirmasi = new String(txtKonfirmasiPassword.getPassword());

        if (nama.isEmpty() || noHp.isEmpty()) {
            peringatan("Nama lengkap dan nomor HP wajib diisi.");
            return;
        }
        if (nama.length() > 100) {
            peringatan("Nama lengkap maksimal 100 karakter.");
            return;
        }
        if (!noHp.matches("^[0-9+\\-\\s]{8,20}$")) {
            peringatan("No. HP harus terdiri dari 8-20 karakter angka.");
            return;
        }

        boolean inginUbahPassword = !passLama.isEmpty() || !passBaru.isEmpty() || !konfirmasi.isEmpty();
        if (inginUbahPassword) {
            if (passLama.isEmpty()) {
                peringatan("Masukkan password lama untuk mengubah password.");
                return;
            }
            if (passBaru.length() < 6) {
                peringatan("Password baru minimal 6 karakter.");
                return;
            }
            if (!passBaru.equals(konfirmasi)) {
                peringatan("Konfirmasi password baru tidak cocok.");
                return;
            }
        }

        try {
            if (currentUser.getId() > 0) {
                if (inginUbahPassword && !userDAO.ubahPassword(currentUser.getId(), passLama, passBaru)) {
                    peringatan("Password lama tidak sesuai.");
                    return;
                }
                userDAO.updateProfile(currentUser.getId(), nama, noHp);
            }

            currentUser.setNama(nama);
            currentUser.setNoHp(noHp);
            if (onSaved != null) {
                onSaved.run();
            }
            JOptionPane.showMessageDialog(this,
                    inginUbahPassword
                            ? "Profil dan password berhasil diperbarui."
                            : "Profil akun berhasil diperbarui.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memperbarui profil: " + ex.getMessage(),
                    "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Validasi Profil", JOptionPane.WARNING_MESSAGE);
    }
}
