package view;

import DAO.KamarDAO;
import DAO.RestoranDAO;
import DAO.ReservasiDAO;
import DAO.KolamDAO;
import DAO.UserDAO;
import model.*;
import util.FormatUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class AdminDashboardFrame extends JFrame {
    private final User currentUser;

    // DAO (dikelola Anggota 1) - GUI tidak boleh menulis SQL sendiri
    private final UserDAO userDAO = new UserDAO();
    private final KamarDAO kamarDAO = new KamarDAO();
    private final RestoranDAO mejaDAO = new RestoranDAO();
    private final KolamDAO kolamDAO = new KolamDAO();
    private final ReservasiDAO reservasiDAO = new ReservasiDAO();

    // Data yang sedang tampil: indeks baris tabel = indeks list
    private List<Reservasi> daftarReservasi = new ArrayList<>();
    private List<Kamar> daftarKamar = new ArrayList<>();
    private List<MejaRestoran> daftarMeja = new ArrayList<>();
    private List<SesiKolam> daftarKolam = new ArrayList<>();
    private List<User> daftarCustomer = new ArrayList<>();

    // Header & Web Sidebar
    private JLabel lblUserInfo;
    private JLabel lblPageTitle;
    private JLabel lblPageSubtitle;
    private UiTheme.WebNavButton btnProfil;
    private JButton btnLogout;
    private UiTheme.WebNavButton[] sidebarButtons;

    // Tab utama (disembunyikan tab barnya agar bergaya SaaS Web Portal)
    private JTabbedPane tabPane;

    // Tab Validasi
    private JComboBox<String> cmbFilterJenis;
    private JComboBox<String> cmbFilterStatus;
    private JButton btnRefreshReservasi;
    private JTable tblReservasi;
    private DefaultTableModel modelReservasi;
    private JButton btnVerifikasiQR;
    private JButton btnPelunasan;
    private JButton btnCheckIn;
    private JButton btnCheckOut;
    private JButton btnCetakPass;

    // Tab Master Data
    private JTabbedPane masterTabs;
    private JTable tblMasterKamar;
    private DefaultTableModel modelMasterKamar;
    private JTable tblMasterMeja;
    private DefaultTableModel modelMasterMeja;
    private JTable tblMasterKolam;
    private DefaultTableModel modelMasterKolam;
    private JTextField txtKamarNomor, txtKamarTanggal, txtKamarTipe, txtKamarHarga;
    private JSpinner spnKamarKapasitas;
    private JButton btnKamarTambah, btnKamarUbah, btnKamarHapus, btnKamarKosong;
    private JTextField txtMejaNomor, txtMejaTanggal, txtMejaBiaya;
    private JSpinner spnMejaKapasitas;
    private JButton btnMejaTambah, btnMejaUbah, btnMejaHapus, btnMejaKosong;
    private JTextField txtKolamNama, txtKolamTanggal, txtKolamMulai, txtKolamSelesai, txtKolamHarga;
    private JSpinner spnKolamKuota;
    private JButton btnKolamTambah, btnKolamUbah, btnKolamHapus, btnKolamKosong;

    // Tab Member
    private JTable tblCustomer;
    private DefaultTableModel modelCustomer;
    private JButton btnJadikanMember;
    private JButton btnJadikanReguler;
    private JButton btnRefreshCustomer;

    // Tab Laporan
    private JTextField txtLaporanDari;
    private JTextField txtLaporanSampai;
    private JComboBox<String> cmbLaporanJenis;
    private JButton btnTampilLaporan;
    private JTable tblLaporan;
    private DefaultTableModel modelLaporan;
    private JLabel lblTotalPendapatan;
    private JLabel lblRincianLaporan;
    private JButton btnResetLaporan;

    public AdminDashboardFrame() {
        this(new Admin(0, "admin", "Admin Preview", "-"));
    }

    public AdminDashboardFrame(User user) {
        this.currentUser = user != null ? user : new Admin(0, "admin", "Admin Preview", "-");
        setTitle("Roomify - Dashboard Admin");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 740);
        setMinimumSize(new Dimension(980, 620));
        setLocationRelativeTo(null);
        UiTheme.applyWindowIcons(this);

        initComponents();
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.BG_LIGHT);

        root.add(createSidebarPanel(), BorderLayout.WEST);

        JPanel mainArea = new JPanel(new BorderLayout());
        mainArea.setBackground(UiTheme.BG_LIGHT);
        mainArea.add(createTopBreadcrumbBar(), BorderLayout.NORTH);

        tabPane = new JTabbedPane();
        tabPane.setFont(UiTheme.FONT_BODY_BOLD);
        tabPane.setBackground(UiTheme.BG_LIGHT);
        tabPane.setBorder(BorderFactory.createEmptyBorder(16, 20, 18, 20));

        tabPane.addTab("Validasi", UiTheme.loadIcon("tabs/tab-validasi.png"), createValidasiTab());
        tabPane.addTab("Master Data", UiTheme.loadIcon("tabs/tab-master.png"), createMasterTab());
        tabPane.addTab("Member", UiTheme.loadIcon("tabs/tab-member.png"), createMemberTab());
        tabPane.addTab("Laporan", UiTheme.loadIcon("tabs/tab-laporan.png"), createLaporanTab());
        UiTheme.makeTabbedPaneFrameless(tabPane);

        mainArea.add(tabPane, BorderLayout.CENTER);
        root.add(mainArea, BorderLayout.CENTER);
        setContentPane(root);
        updateSidebarNav(0);
        initListeners();
        if (currentUser.getId() > 0) {
            SwingUtilities.invokeLater(this::muatReservasi);
        }
    }

    // Sidebar & Top Bar bergaya Web SaaS Portal

    private JPanel createSidebarPanel() {
        JPanel sidebar = new JPanel(new BorderLayout(0, 14));
        sidebar.setBackground(UiTheme.PRIMARY_DARK);
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 14, 18, 14));

        JPanel topBrand = new JPanel();
        topBrand.setLayout(new BoxLayout(topBrand, BoxLayout.Y_AXIS));
        topBrand.setOpaque(false);

        JLabel lblBrand = UiTheme.createBrandLogoLabel(false, 154, 39);
        JLabel lblPortal = new JLabel("ADMIN WEB PORTAL");
        lblPortal.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblPortal.setForeground(new Color(148, 163, 184));
        lblPortal.setBorder(BorderFactory.createEmptyBorder(4, 2, 0, 0));
        lblPortal.setAlignmentX(Component.LEFT_ALIGNMENT);

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(30, 41, 59));
        sep.setBackground(new Color(30, 41, 59));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        JLabel lblMenuCap = new JLabel("MENU UTAMA");
        lblMenuCap.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblMenuCap.setForeground(new Color(100, 116, 139));
        lblMenuCap.setBorder(BorderFactory.createEmptyBorder(10, 6, 4, 0));
        lblMenuCap.setAlignmentX(Component.LEFT_ALIGNMENT);

        topBrand.add(lblBrand);
        topBrand.add(lblPortal);
        topBrand.add(Box.createVerticalStrut(14));
        topBrand.add(sep);
        topBrand.add(lblMenuCap);

        JPanel navList = new JPanel();
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        navList.setOpaque(false);

        sidebarButtons = new UiTheme.WebNavButton[]{
                UiTheme.createSidebarNavButton("Validasi Reservasi", "icons/icon-verify.png"),
                UiTheme.createSidebarNavButton("Master Data", "icons/icon-add.png"),
                UiTheme.createSidebarNavButton("Data Member", "icons/icon-crown.png"),
                UiTheme.createSidebarNavButton("Laporan Pendapatan", "icons/icon-checkin.png")
        };

        for (int i = 0; i < sidebarButtons.length; i++) {
            final int tabIdx = i;
            sidebarButtons[i].setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            sidebarButtons[i].setAlignmentX(Component.LEFT_ALIGNMENT);
            sidebarButtons[i].addActionListener(e -> tabPane.setSelectedIndex(tabIdx));
            navList.add(sidebarButtons[i]);
            navList.add(Box.createVerticalStrut(6));
        }

        JPanel centerHolder = new JPanel(new BorderLayout());
        centerHolder.setOpaque(false);
        centerHolder.add(navList, BorderLayout.NORTH);

        JPanel footer = new JPanel();
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(30, 41, 59)),
                BorderFactory.createEmptyBorder(10, 0, 0, 0)
        ));
        btnProfil = UiTheme.createSidebarNavButton("Pengaturan Profil", "icons/icon-edit.png");
        btnProfil.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnProfil.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogout = UiTheme.createDangerButton("Keluar Akun");
        UiTheme.setButtonIcon(btnLogout, "icons/icon-logout-white.png");
        btnLogout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnLogout.setAlignmentX(Component.LEFT_ALIGNMENT);
        footer.add(btnProfil);
        footer.add(Box.createVerticalStrut(8));
        footer.add(btnLogout);

        sidebar.add(topBrand, BorderLayout.NORTH);
        sidebar.add(centerHolder, BorderLayout.CENTER);
        sidebar.add(footer, BorderLayout.SOUTH);
        return sidebar;
    }

    private JPanel createTopBreadcrumbBar() {
        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.BORDER),
                BorderFactory.createEmptyBorder(14, 24, 14, 24)
        ));

        JPanel titleStack = new JPanel(new GridLayout(2, 1, 0, 2));
        titleStack.setOpaque(false);

        lblPageTitle = new JLabel("Validasi & Operasional Reservasi");
        lblPageTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblPageTitle.setForeground(UiTheme.TEXT_PRIMARY);
        lblPageTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));

        lblPageSubtitle = new JLabel("Verifikasi pembayaran QR, pelunasan di tempat, check-in, dan check-out tamu");
        lblPageSubtitle.setFont(UiTheme.FONT_SMALL);
        lblPageSubtitle.setForeground(UiTheme.TEXT_MUTED);
        lblPageSubtitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));

        titleStack.add(lblPageTitle);
        titleStack.add(lblPageSubtitle);

        JPanel rightBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        rightBox.setOpaque(false);
        lblUserInfo = new JLabel(currentUser.getNama() + " (@" + currentUser.getUsername() + ")");
        lblUserInfo.setFont(UiTheme.FONT_BODY_BOLD);
        lblUserInfo.setForeground(UiTheme.TEXT_PRIMARY);
        JLabel rolePill = UiTheme.createWebPill("ADMIN / RESEPSIONIS", UiTheme.INFO_BG, UiTheme.INFO);
        rightBox.add(lblUserInfo);
        rightBox.add(rolePill);

        topBar.add(titleStack, BorderLayout.CENTER);
        topBar.add(rightBox, BorderLayout.EAST);
        return topBar;
    }

    private void updateSidebarNav(int idx) {
        if (sidebarButtons != null) {
            for (int i = 0; i < sidebarButtons.length; i++) {
                sidebarButtons[i].setActive(i == idx);
            }
        }
        if (lblPageTitle == null || lblPageSubtitle == null) return;
        switch (idx) {
            case 0:
                lblPageTitle.setText("Validasi & Operasional Reservasi");
                lblPageSubtitle.setText("Verifikasi pembayaran QR, pelunasan di tempat, check-in, dan check-out tamu");
                break;
            case 1:
                lblPageTitle.setText("Manajemen Master Data Layanan");
                lblPageSubtitle.setText("Kelola inventaris kamar hotel, meja restoran, dan sesi kolam renang");
                break;
            case 2:
                lblPageTitle.setText("Manajemen Akun & Member");
                lblPageSubtitle.setText("Atur status keanggotaan customer Reguler dan Member (diskon 15%)");
                break;
            case 3:
                lblPageTitle.setText("Laporan Pendapatan Lunas");
                lblPageSubtitle.setText("Rekapitulasi transaksi terbayar berdasarkan periode dan jenis layanan");
                break;
            default:
                break;
        }
    }

    //Tab Validasi

    private JPanel createValidasiTab() {
        JPanel panel = UiTheme.createCardPanel(new BorderLayout(0, 12), 18);

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 2));
        filter.setOpaque(false);
        cmbFilterJenis = new JComboBox<>(new String[]{"Semua", "KAMAR", "RESTO", "KOLAM"});
        UiTheme.styleComboBox(cmbFilterJenis, 155, 38);
        cmbFilterStatus = new JComboBox<>(new String[]{"Semua", "MENUNGGU", "DIKONFIRMASI",
                "CHECK_IN", "CHECK_OUT", "EXPIRED", "BATAL"});
        UiTheme.styleComboBox(cmbFilterStatus, 175, 38);
        btnRefreshReservasi = UiTheme.createSecondaryButton("Refresh");
        UiTheme.setButtonIcon(btnRefreshReservasi, "icons/icon-refresh-dark.png");
        filter.add(UiTheme.createLabeledFilterControl("Layanan", cmbFilterJenis));
        filter.add(UiTheme.createLabeledFilterControl("Status Reservasi", cmbFilterStatus));
        filter.add(UiTheme.createFilterButtonSlot(btnRefreshReservasi, 125, 38));
        panel.add(filter, BorderLayout.NORTH);

        modelReservasi = buatModel("Kode", "Customer", "Layanan", "Tanggal", "Total",
                "Metode", "Status", "Pembayaran");
        tblReservasi = new JTable(modelReservasi);
        UiTheme.styleTable(tblReservasi);
        tblReservasi.getColumnModel().getColumn(4).setCellRenderer(UiTheme.createRightCellRenderer());
        tblReservasi.getColumnModel().getColumn(6).setCellRenderer(UiTheme.createStatusCellRenderer());
        tblReservasi.getColumnModel().getColumn(7).setCellRenderer(UiTheme.createStatusCellRenderer());
        panel.add(new JScrollPane(tblReservasi), BorderLayout.CENTER);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        aksi.setOpaque(false);
        btnVerifikasiQR = UiTheme.createPrimaryButton("Verifikasi Bayar QR");
        UiTheme.setButtonIcon(btnVerifikasiQR, "icons/icon-verify.png");
        btnPelunasan = UiTheme.createAccentButton("Pelunasan Bayar di Tempat");
        UiTheme.setButtonIcon(btnPelunasan, "icons/icon-verify.png");
        btnCheckIn = UiTheme.createPrimaryButton("Check-In");
        UiTheme.setButtonIcon(btnCheckIn, "icons/icon-checkin.png");
        btnCheckOut = UiTheme.createPrimaryButton("Check-Out");
        UiTheme.setButtonIcon(btnCheckOut, "icons/icon-checkout.png");
        btnCetakPass = UiTheme.createSecondaryButton("Cetak Booking Pass");
        UiTheme.setButtonIcon(btnCetakPass, "icons/icon-print.png");
        aksi.add(btnVerifikasiQR);
        aksi.add(btnPelunasan);
        aksi.add(btnCheckIn);
        aksi.add(btnCheckOut);
        aksi.add(btnCetakPass);
        panel.add(aksi, BorderLayout.SOUTH);
        return panel;
    }

    //Tab Master Data

    private JPanel createMasterTab() {
        JPanel panel = UiTheme.createCardPanel(new BorderLayout(), 14);

        masterTabs = new JTabbedPane();
        masterTabs.setFont(UiTheme.FONT_BODY_BOLD);
        masterTabs.addTab("Kamar", UiTheme.loadIcon("tabs/tab-kamar.png"), createKamarPanel());
        masterTabs.addTab("Meja Restoran", UiTheme.loadIcon("tabs/tab-resto.png"), createMejaPanel());
        masterTabs.addTab("Sesi Kolam", UiTheme.loadIcon("tabs/tab-kolam.png"), createKolamPanel());

        panel.add(masterTabs, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createKamarPanel() {
        modelMasterKamar = buatModel("Nomor", "Tanggal", "Tipe", "Harga / Malam", "Kapasitas");
        tblMasterKamar = new JTable(modelMasterKamar);
        UiTheme.styleTable(tblMasterKamar);
        tblMasterKamar.getColumnModel().getColumn(3).setCellRenderer(UiTheme.createRightCellRenderer());

        txtKamarNomor = new JTextField();
        txtKamarTanggal = new JTextField(LocalDate.now().toString());
        txtKamarTipe = new JTextField();
        txtKamarHarga = new JTextField();
        spnKamarKapasitas = new JSpinner(new SpinnerNumberModel(2, 1, 20, 1));
        UiTheme.styleTextField(txtKamarNomor);
        UiTheme.styleTextField(txtKamarTanggal);
        UiTheme.styleTextField(txtKamarTipe);
        UiTheme.styleTextField(txtKamarHarga);

        JPanel form = buatForm();
        tambahField(form, 0, "Nomor Kamar", txtKamarNomor);
        tambahField(form, 1, "Tanggal (yyyy-MM-dd)", txtKamarTanggal);
        tambahField(form, 2, "Tipe", txtKamarTipe);
        tambahField(form, 3, "Harga / Malam", txtKamarHarga);
        tambahField(form, 4, "Kapasitas", spnKamarKapasitas);

        btnKamarTambah = UiTheme.createPrimaryButton("Tambah");
        UiTheme.setButtonIcon(btnKamarTambah, "icons/icon-add.png");
        btnKamarUbah = UiTheme.createAccentButton("Ubah");
        UiTheme.setButtonIcon(btnKamarUbah, "icons/icon-edit.png");
        btnKamarHapus = UiTheme.createDangerButton("Hapus");
        UiTheme.setButtonIcon(btnKamarHapus, "icons/icon-delete.png");
        btnKamarKosong = UiTheme.createSecondaryButton("Kosongkan Form");
        return buatPanelMaster(tblMasterKamar, form, btnKamarTambah, btnKamarUbah, btnKamarHapus, btnKamarKosong);
    }

    private JPanel createMejaPanel() {
        modelMasterMeja = buatModel("Nomor Meja", "Tanggal", "Kapasitas", "Biaya");
        tblMasterMeja = new JTable(modelMasterMeja);
        UiTheme.styleTable(tblMasterMeja);
        tblMasterMeja.getColumnModel().getColumn(3).setCellRenderer(UiTheme.createRightCellRenderer());

        txtMejaNomor = new JTextField();
        txtMejaTanggal = new JTextField(LocalDate.now().toString());
        txtMejaBiaya = new JTextField();
        spnMejaKapasitas = new JSpinner(new SpinnerNumberModel(4, 1, 30, 1));
        UiTheme.styleTextField(txtMejaNomor);
        UiTheme.styleTextField(txtMejaTanggal);
        UiTheme.styleTextField(txtMejaBiaya);

        JPanel form = buatForm();
        tambahField(form, 0, "Nomor Meja", txtMejaNomor);
        tambahField(form, 1, "Tanggal (yyyy-MM-dd)", txtMejaTanggal);
        tambahField(form, 2, "Kapasitas", spnMejaKapasitas);
        tambahField(form, 3, "Biaya", txtMejaBiaya);

        btnMejaTambah = UiTheme.createPrimaryButton("Tambah");
        UiTheme.setButtonIcon(btnMejaTambah, "icons/icon-add.png");
        btnMejaUbah = UiTheme.createAccentButton("Ubah");
        UiTheme.setButtonIcon(btnMejaUbah, "icons/icon-edit.png");
        btnMejaHapus = UiTheme.createDangerButton("Hapus");
        UiTheme.setButtonIcon(btnMejaHapus, "icons/icon-delete.png");
        btnMejaKosong = UiTheme.createSecondaryButton("Kosongkan Form");
        return buatPanelMaster(tblMasterMeja, form, btnMejaTambah, btnMejaUbah, btnMejaHapus, btnMejaKosong);
    }

    private JPanel createKolamPanel() {
        modelMasterKolam = buatModel("Nama Sesi", "Tanggal", "Jam Mulai", "Jam Selesai", "Harga", "Kuota");
        tblMasterKolam = new JTable(modelMasterKolam);
        UiTheme.styleTable(tblMasterKolam);
        tblMasterKolam.getColumnModel().getColumn(4).setCellRenderer(UiTheme.createRightCellRenderer());

        txtKolamNama = new JTextField();
        txtKolamTanggal = new JTextField(LocalDate.now().toString());
        txtKolamMulai = new JTextField();
        txtKolamSelesai = new JTextField();
        txtKolamHarga = new JTextField();
        spnKolamKuota = new JSpinner(new SpinnerNumberModel(20, 1, 500, 1));
        UiTheme.styleTextField(txtKolamNama);
        UiTheme.styleTextField(txtKolamTanggal);
        UiTheme.styleTextField(txtKolamMulai);
        UiTheme.styleTextField(txtKolamSelesai);
        UiTheme.styleTextField(txtKolamHarga);

        JPanel form = buatForm();
        tambahField(form, 0, "Nama Sesi", txtKolamNama);
        tambahField(form, 1, "Tanggal (yyyy-MM-dd)", txtKolamTanggal);
        tambahField(form, 2, "Jam Mulai (HH:mm)", txtKolamMulai);
        tambahField(form, 3, "Jam Selesai (HH:mm)", txtKolamSelesai);
        tambahField(form, 4, "Harga Tiket", txtKolamHarga);
        tambahField(form, 5, "Kuota", spnKolamKuota);

        btnKolamTambah = UiTheme.createPrimaryButton("Tambah");
        UiTheme.setButtonIcon(btnKolamTambah, "icons/icon-add.png");
        btnKolamUbah = UiTheme.createAccentButton("Ubah");
        UiTheme.setButtonIcon(btnKolamUbah, "icons/icon-edit.png");
        btnKolamHapus = UiTheme.createDangerButton("Hapus");
        UiTheme.setButtonIcon(btnKolamHapus, "icons/icon-delete.png");
        btnKolamKosong = UiTheme.createSecondaryButton("Kosongkan Form");
        return buatPanelMaster(tblMasterKolam, form, btnKolamTambah, btnKolamUbah, btnKolamHapus, btnKolamKosong);
    }

    private JPanel buatForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        return form;
    }

    private void tambahField(JPanel form, int baris, String label, JComponent input) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = baris * 2;
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(0, 0, 4, 0);
        JLabel l = new JLabel(label);
        l.setFont(UiTheme.FONT_BODY_BOLD);
        l.setForeground(UiTheme.TEXT_PRIMARY);
        form.add(l, g);

        g.gridy = baris * 2 + 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0;
        g.insets = new Insets(0, 0, 6, 0);
        input.setPreferredSize(new Dimension(240, 32));
        form.add(input, g);
    }

    private JPanel buatPanelMaster(JTable tabel, JPanel form, JButton tambah, JButton ubah,
                                   JButton hapus, JButton kosong) {
        JPanel panel = new JPanel(new BorderLayout(12, 0));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(new JScrollPane(tabel), BorderLayout.CENTER);

        JPanel tombol = new JPanel(new GridLayout(0, 1, 0, 5));
        tombol.setOpaque(false);
        for (JButton b : new JButton[]{tambah, ubah, hapus, kosong}) {
            b.setFont(new Font("SansSerif", Font.BOLD, 12));
            b.setPreferredSize(new Dimension(0, 30));   // tombol lebih pendek
            tombol.add(b);
        }

        JPanel isi = new JPanel(new BorderLayout(0, 8));
        isi.setBackground(Color.WHITE);
        isi.setBorder(UiTheme.createCardBorder());
        isi.add(form, BorderLayout.NORTH);
        JPanel bawah = new JPanel(new BorderLayout());   // agar tombol tidak melar mengisi sisa tinggi
        bawah.setOpaque(false);
        bawah.add(tombol, BorderLayout.NORTH);
        isi.add(bawah, BorderLayout.CENTER);

        // Dibungkus scroll agar form tidak saling menimpa saat tinggi jendela terbatas
        JScrollPane sisi = new JScrollPane(isi, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sisi.setBorder(BorderFactory.createEmptyBorder());
        sisi.getVerticalScrollBar().setUnitIncrement(16);
        sisi.setPreferredSize(new Dimension(330, 0));
        panel.add(sisi, BorderLayout.EAST);
        return panel;
    }

    //Tab Member

    private JPanel createMemberTab() {
        JPanel panel = UiTheme.createCardPanel(new BorderLayout(0, 12), 18);

        modelCustomer = buatModel("Username", "Nama", "No. HP", "Status");
        tblCustomer = new JTable(modelCustomer);
        UiTheme.styleTable(tblCustomer);
        tblCustomer.getColumnModel().getColumn(3).setCellRenderer(UiTheme.createStatusCellRenderer());
        panel.add(new JScrollPane(tblCustomer), BorderLayout.CENTER);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        aksi.setOpaque(false);
        btnJadikanMember = UiTheme.createAccentButton("Jadikan Member");
        UiTheme.setButtonIcon(btnJadikanMember, "icons/icon-crown.png");
        btnJadikanReguler = UiTheme.createSecondaryButton("Jadikan Reguler");
        btnRefreshCustomer = UiTheme.createSecondaryButton("Refresh");
        UiTheme.setButtonIcon(btnRefreshCustomer, "icons/icon-refresh-dark.png");
        aksi.add(btnJadikanMember);
        aksi.add(btnJadikanReguler);
        aksi.add(btnRefreshCustomer);
        panel.add(aksi, BorderLayout.SOUTH);
        return panel;
    }

    //Tab Laporan

    private JPanel createLaporanTab() {
        JPanel panel = UiTheme.createCardPanel(new BorderLayout(0, 12), 18);

        JPanel atas = new JPanel();
        atas.setLayout(new BoxLayout(atas, BoxLayout.Y_AXIS));
        atas.setOpaque(false);

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 2));
        filter.setOpaque(false);
        filter.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtLaporanDari = new JTextField(10);
        txtLaporanSampai = new JTextField(10);
        UiTheme.styleTextField(txtLaporanDari);
        UiTheme.styleTextField(txtLaporanSampai);
        txtLaporanDari.setPreferredSize(new Dimension(145, 38));
        txtLaporanSampai.setPreferredSize(new Dimension(145, 38));
        txtLaporanDari.setToolTipText("Format yyyy-MM-dd, contoh 2026-12-15. Kosongkan untuk semua periode.");
        txtLaporanSampai.setToolTipText("Format yyyy-MM-dd, contoh 2026-12-17. Kosongkan untuk semua periode.");
        cmbLaporanJenis = new JComboBox<>(new String[]{"Semua", "KAMAR", "RESTO", "KOLAM"});
        UiTheme.styleComboBox(cmbLaporanJenis, 145, 38);
        btnTampilLaporan = UiTheme.createPrimaryButton("Tampilkan");
        btnResetLaporan = UiTheme.createSecondaryButton("Reset");
        filter.add(UiTheme.createLabeledFilterControl("Dari (YYYY-MM-DD)", txtLaporanDari));
        filter.add(UiTheme.createLabeledFilterControl("Sampai (YYYY-MM-DD)", txtLaporanSampai));
        filter.add(UiTheme.createLabeledFilterControl("Layanan", cmbLaporanJenis));
        filter.add(UiTheme.createFilterButtonSlot(btnTampilLaporan, 125, 38));
        filter.add(UiTheme.createFilterButtonSlot(btnResetLaporan, 100, 38));
        atas.add(filter);

        JLabel catatan = new JLabel("Hanya transaksi LUNAS (tidak termasuk batal/kedaluwarsa), "
                + "berdasarkan tanggal layanan. Kosongkan tanggal untuk semua periode.");
        catatan.setFont(UiTheme.FONT_SMALL);
        catatan.setForeground(UiTheme.TEXT_MUTED);
        catatan.setBorder(BorderFactory.createEmptyBorder(6, 2, 0, 0));
        catatan.setAlignmentX(Component.LEFT_ALIGNMENT);
        atas.add(catatan);
        panel.add(atas, BorderLayout.NORTH);

        modelLaporan = buatModel("Kode", "Tanggal", "Layanan", "Customer", "Metode", "Total");
        tblLaporan = new JTable(modelLaporan);
        UiTheme.styleTable(tblLaporan);
        tblLaporan.getColumnModel().getColumn(5).setCellRenderer(UiTheme.createRightCellRenderer());
        panel.add(new JScrollPane(tblLaporan), BorderLayout.CENTER);

        JPanel ringkasan = new JPanel(new GridLayout(2, 1, 0, 2));
        ringkasan.setOpaque(false);
        lblTotalPendapatan = new JLabel("Total Pendapatan: -");
        lblTotalPendapatan.setFont(UiTheme.FONT_SECTION);
        lblTotalPendapatan.setForeground(UiTheme.TEXT_PRIMARY);
        lblRincianLaporan = new JLabel(" ");
        lblRincianLaporan.setFont(UiTheme.FONT_BODY);
        lblRincianLaporan.setForeground(UiTheme.TEXT_MUTED);
        ringkasan.add(lblTotalPendapatan);
        ringkasan.add(lblRincianLaporan);
        panel.add(ringkasan, BorderLayout.SOUTH);
        return panel;
    }

    //Helper

    private DefaultTableModel buatModel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    //Helper umum

    private void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Validasi", JOptionPane.WARNING_MESSAGE);
    }

    private void info(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Info", JOptionPane.INFORMATION_MESSAGE);
    }

    private void tampilkanErrorDb(SQLException ex) {
        JOptionPane.showMessageDialog(this, "Gagal mengakses database:\n" + ex.getMessage(),
                "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
    }

    private boolean konfirmasi(String pesan) {
        return JOptionPane.showConfirmDialog(this, pesan, "Konfirmasi",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    // Mengembalikan -1 jika bukan angka atau tidak lebih dari 0
    private double bacaAngka(String teks) {
        try {
            double nilai = Double.parseDouble(teks.trim());
            return nilai > 0 ? nilai : -1;
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    //Master Kamar

    private void muatKamar() {
        try {
            daftarKamar = kamarDAO.getAll();
            modelMasterKamar.setRowCount(0);
            for (Kamar k : daftarKamar) {
                modelMasterKamar.addRow(new Object[]{k.getNomor(), FormatUtil.tanggal(k.getTanggal()),
                        k.getTipe(), FormatUtil.rupiah(k.getHarga()), k.getKapasitas()});
            }
        } catch (SQLException ex) {
            tampilkanErrorDb(ex);
        }
    }

    private void isiFormKamar() {
        int baris = tblMasterKamar.getSelectedRow();
        if (baris < 0 || baris >= daftarKamar.size()) return;
        Kamar k = daftarKamar.get(baris);
        txtKamarNomor.setText(k.getNomor());
        txtKamarTanggal.setText(k.getTanggal().toString());
        txtKamarTipe.setText(k.getTipe());
        txtKamarHarga.setText(String.valueOf((long) k.getHarga()));
        spnKamarKapasitas.setValue(k.getKapasitas());
    }

    private void kosongkanFormKamar() {
        tblMasterKamar.clearSelection();
        txtKamarNomor.setText("");
        txtKamarTanggal.setText(LocalDate.now().toString());
        txtKamarTipe.setText("");
        txtKamarHarga.setText("");
        spnKamarKapasitas.setValue(2);
    }

    private Kamar bacaFormKamar(int id) {
        String nomor = txtKamarNomor.getText().trim();
        String tipe = txtKamarTipe.getText().trim();
        if (nomor.isEmpty() || tipe.isEmpty()) {
            peringatan("Nomor kamar dan tipe wajib diisi.");
            return null;
        }
        LocalDate tanggal;
        try {
            tanggal = LocalDate.parse(txtKamarTanggal.getText().trim());
        } catch (DateTimeParseException ex) {
            peringatan("Format tanggal harus yyyy-MM-dd, contoh 2026-12-20.");
            return null;
        }
        double harga = bacaAngka(txtKamarHarga.getText());
        if (harga < 0) {
            peringatan("Harga harus berupa angka lebih dari 0.");
            return null;
        }
        return new Kamar(id, nomor, tanggal, tipe, harga, (int) spnKamarKapasitas.getValue());
    }

    private void simpanKamar(boolean baru) {
        int baris = tblMasterKamar.getSelectedRow();
        if (!baru && baris < 0) {
            peringatan("Pilih kamar yang akan diubah.");
            return;
        }
        Kamar k = bacaFormKamar(baru ? 0 : daftarKamar.get(baris).getId());
        if (k == null) return;
        try {
            if (baru) kamarDAO.tambah(k); else kamarDAO.ubah(k);
            muatKamar();
            kosongkanFormKamar();
        } catch (SQLIntegrityConstraintViolationException ex) {
            peringatan("Nomor kamar pada tanggal tersebut sudah dipakai.");
        } catch (SQLException ex) {
            tampilkanErrorDb(ex);
        }
    }

    private void hapusKamar() {
        int baris = tblMasterKamar.getSelectedRow();
        if (baris < 0) {
            peringatan("Pilih kamar yang akan dihapus.");
            return;
        }
        Kamar k = daftarKamar.get(baris);
        if (!konfirmasi("Nonaktifkan kamar " + k.getNomor() + "?")) return;
        try {
            kamarDAO.hapus(k.getId());
            muatKamar();
            kosongkanFormKamar();
        } catch (SQLException ex) {
            tampilkanErrorDb(ex);
        }
    }

    //Master Meja

    private void muatMeja() {
        try {
            daftarMeja = mejaDAO.getAll();
            modelMasterMeja.setRowCount(0);
            for (MejaRestoran m : daftarMeja) {
                modelMasterMeja.addRow(new Object[]{m.getNomor(), FormatUtil.tanggal(m.getTanggal()),
                        m.getKapasitas(), FormatUtil.rupiah(m.getBiaya())});
            }
        } catch (SQLException ex) {
            tampilkanErrorDb(ex);
        }
    }

    private void isiFormMeja() {
        int baris = tblMasterMeja.getSelectedRow();
        if (baris < 0 || baris >= daftarMeja.size()) return;
        MejaRestoran m = daftarMeja.get(baris);
        txtMejaNomor.setText(m.getNomor());
        txtMejaTanggal.setText(m.getTanggal().toString());
        spnMejaKapasitas.setValue(m.getKapasitas());
        txtMejaBiaya.setText(String.valueOf((long) m.getBiaya()));
    }

    private void kosongkanFormMeja() {
        tblMasterMeja.clearSelection();
        txtMejaNomor.setText("");
        txtMejaTanggal.setText(LocalDate.now().toString());
        txtMejaBiaya.setText("");
        spnMejaKapasitas.setValue(4);
    }

    private MejaRestoran bacaFormMeja(int id) {
        String nomor = txtMejaNomor.getText().trim();
        if (nomor.isEmpty()) {
            peringatan("Nomor meja wajib diisi.");
            return null;
        }
        LocalDate tanggal;
        try {
            tanggal = LocalDate.parse(txtMejaTanggal.getText().trim());
        } catch (DateTimeParseException ex) {
            peringatan("Format tanggal harus yyyy-MM-dd, contoh 2026-12-20.");
            return null;
        }
        double biaya = bacaAngka(txtMejaBiaya.getText());
        if (biaya < 0) {
            peringatan("Biaya harus berupa angka lebih dari 0.");
            return null;
        }
        return new MejaRestoran(id, nomor, tanggal, (int) spnMejaKapasitas.getValue(), biaya);
    }

    private void simpanMeja(boolean baru) {
        int baris = tblMasterMeja.getSelectedRow();
        if (!baru && baris < 0) {
            peringatan("Pilih meja yang akan diubah.");
            return;
        }
        MejaRestoran m = bacaFormMeja(baru ? 0 : daftarMeja.get(baris).getId());
        if (m == null) return;
        try {
            if (baru) mejaDAO.tambah(m); else mejaDAO.ubah(m);
            muatMeja();
            kosongkanFormMeja();
        } catch (SQLIntegrityConstraintViolationException ex) {
            peringatan("Nomor meja pada tanggal tersebut sudah dipakai.");
        } catch (SQLException ex) {
            tampilkanErrorDb(ex);
        }
    }

    private void hapusMeja() {
        int baris = tblMasterMeja.getSelectedRow();
        if (baris < 0) {
            peringatan("Pilih meja yang akan dihapus.");
            return;
        }
        MejaRestoran m = daftarMeja.get(baris);
        if (!konfirmasi("Nonaktifkan meja " + m.getNomor() + "?")) return;
        try {
            mejaDAO.hapus(m.getId());
            muatMeja();
            kosongkanFormMeja();
        } catch (SQLException ex) {
            tampilkanErrorDb(ex);
        }
    }

    //Master Sesi Kolam

    private void muatKolam() {
        try {
            daftarKolam = kolamDAO.getAll();
            modelMasterKolam.setRowCount(0);
            for (SesiKolam s : daftarKolam) {
                modelMasterKolam.addRow(new Object[]{s.getNama(), FormatUtil.tanggal(s.getTanggal()),
                        s.getJamMulai(), s.getJamSelesai(), FormatUtil.rupiah(s.getHarga()), s.getKuota()});
            }
        } catch (SQLException ex) {
            tampilkanErrorDb(ex);
        }
    }

    private void isiFormKolam() {
        int baris = tblMasterKolam.getSelectedRow();
        if (baris < 0 || baris >= daftarKolam.size()) return;
        SesiKolam s = daftarKolam.get(baris);
        txtKolamNama.setText(s.getNama());
        txtKolamTanggal.setText(s.getTanggal().toString());
        txtKolamMulai.setText(s.getJamMulai().toString());
        txtKolamSelesai.setText(s.getJamSelesai().toString());
        txtKolamHarga.setText(String.valueOf((long) s.getHarga()));
        spnKolamKuota.setValue(s.getKuota());
    }

    private void kosongkanFormKolam() {
        tblMasterKolam.clearSelection();
        txtKolamNama.setText("");
        txtKolamTanggal.setText(LocalDate.now().toString());
        txtKolamMulai.setText("");
        txtKolamSelesai.setText("");
        txtKolamHarga.setText("");
        spnKolamKuota.setValue(20);
    }

    private SesiKolam bacaFormKolam(int id) {
        String nama = txtKolamNama.getText().trim();
        if (nama.isEmpty()) {
            peringatan("Nama sesi wajib diisi.");
            return null;
        }
        LocalDate tanggal;
        try {
            tanggal = LocalDate.parse(txtKolamTanggal.getText().trim());
        } catch (DateTimeParseException ex) {
            peringatan("Format tanggal harus yyyy-MM-dd, contoh 2026-12-20.");
            return null;
        }
        LocalTime mulai, selesai;
        try {
            mulai = LocalTime.parse(txtKolamMulai.getText().trim());
            selesai = LocalTime.parse(txtKolamSelesai.getText().trim());
        } catch (DateTimeParseException ex) {
            peringatan("Format jam harus HH:mm, contoh 08:00.");
            return null;
        }
        if (!selesai.isAfter(mulai)) {
            peringatan("Jam selesai harus setelah jam mulai.");
            return null;
        }
        double harga = bacaAngka(txtKolamHarga.getText());
        if (harga < 0) {
            peringatan("Harga harus berupa angka lebih dari 0.");
            return null;
        }
        return new SesiKolam(id, nama, tanggal, mulai, selesai, harga, (int) spnKolamKuota.getValue());
    }

    private void simpanKolam(boolean baru) {
        int baris = tblMasterKolam.getSelectedRow();
        if (!baru && baris < 0) {
            peringatan("Pilih sesi yang akan diubah.");
            return;
        }
        SesiKolam s = bacaFormKolam(baru ? 0 : daftarKolam.get(baris).getId());
        if (s == null) return;
        try {
            if (baru) kolamDAO.tambah(s); else kolamDAO.ubah(s);
            muatKolam();
            kosongkanFormKolam();
        } catch (SQLException ex) {
            tampilkanErrorDb(ex);
        }
    }

    private void hapusKolam() {
        int baris = tblMasterKolam.getSelectedRow();
        if (baris < 0) {
            peringatan("Pilih sesi yang akan dihapus.");
            return;
        }
        SesiKolam s = daftarKolam.get(baris);
        if (!konfirmasi("Nonaktifkan sesi " + s.getNama() + "?")) return;
        try {
            kolamDAO.hapus(s.getId());
            muatKolam();
            kosongkanFormKolam();
        } catch (SQLException ex) {
            tampilkanErrorDb(ex);
        }
    }

    //Manajemen Customer

    private void muatCustomer() {
        try {
            daftarCustomer = userDAO.getAllCustomer();
            modelCustomer.setRowCount(0);
            for (User u : daftarCustomer) {
                modelCustomer.addRow(new Object[]{u.getUsername(), u.getNama(), u.getNoHp(), u.getRole()});
            }
        } catch (SQLException ex) {
            tampilkanErrorDb(ex);
        }
    }

    private void ubahStatusCustomer(boolean jadiMember) {
        int baris = tblCustomer.getSelectedRow();
        if (baris < 0) {
            peringatan("Pilih customer terlebih dahulu.");
            return;
        }
        User u = daftarCustomer.get(baris);
        if (jadiMember == "MEMBER".equals(u.getRole())) {
            peringatan(u.getNama() + " sudah berstatus " + u.getRole() + ".");
            return;
        }
        try {
            if (userDAO.ubahStatusMember(u.getId(), jadiMember)) {
                muatCustomer();
            }
        } catch (SQLException ex) {
            tampilkanErrorDb(ex);
        }
    }

    //Operasional Resepsionis

    private interface AksiDb {
        boolean jalankan(int idReservasi) throws SQLException;
    }

    private void muatReservasi() {
        String jenis = (String) cmbFilterJenis.getSelectedItem();
        String status = (String) cmbFilterStatus.getSelectedItem();
        try {
            reservasiDAO.expireKadaluarsa();
            List<Reservasi> hasil = new ArrayList<>();
            for (Reservasi r : reservasiDAO.findAll()) {
                boolean cocokJenis = "Semua".equals(jenis) || r.getJenis().equals(jenis);
                boolean cocokStatus = "Semua".equals(status) || r.getStatus().name().equals(status);
                if (cocokJenis && cocokStatus) hasil.add(r);
            }
            daftarReservasi = hasil;
            modelReservasi.setRowCount(0);
            for (Reservasi r : daftarReservasi) {
                modelReservasi.addRow(new Object[]{
                        r.getKodeBooking(), r.getCustomer().getNama(), r.getJenis(),
                        FormatUtil.tanggal(r.getTanggalMulai()), FormatUtil.rupiah(r.hitungTotal()),
                        r.getMetode(), r.getStatus(), r.getStatusBayar()});
            }
        } catch (SQLException ex) {
            tampilkanErrorDb(ex);
        }
        perbaruiTombolAksi();
    }

    private Reservasi reservasiTerpilih() {
        int baris = tblReservasi.getSelectedRow();
        return baris < 0 || baris >= daftarReservasi.size() ? null : daftarReservasi.get(baris);
    }

    // Tombol hanya aktif jika aksinya memang valid untuk status reservasi terpilih
    private void perbaruiTombolAksi() {
        Reservasi r = reservasiTerpilih();
        boolean ada = r != null;
        btnVerifikasiQR.setEnabled(ada && r.getMetode() == MetodeBayar.QR
                && r.getStatus() == StatusReservasi.MENUNGGU
                && r.getStatusBayar() == StatusPembayaran.MENUNGGU_VERIFIKASI);
        btnPelunasan.setEnabled(ada && r.getMetode() == MetodeBayar.ON_SITE
                && r.getStatus() == StatusReservasi.DIKONFIRMASI
                && r.getStatusBayar() != StatusPembayaran.LUNAS);
        btnCheckIn.setEnabled(ada && r.getStatus() == StatusReservasi.DIKONFIRMASI
                && r.getStatusBayar() == StatusPembayaran.LUNAS);
        btnCheckOut.setEnabled(ada && r.getStatus() == StatusReservasi.CHECK_IN);
        btnCetakPass.setEnabled(ada);
    }

    private void prosesReservasi(AksiDb aksi, String pesanSukses) {
        Reservasi r = reservasiTerpilih();
        if (r == null) {
            peringatan("Pilih reservasi terlebih dahulu.");
            return;
        }
        try {
            if (aksi.jalankan(r.getId())) {
                info(pesanSukses + "\nKode: " + r.getKodeBooking());
            } else {
                peringatan("Status reservasi sudah berubah (mungkin kedaluwarsa). Data dimuat ulang.");
            }
            muatReservasi();
        } catch (SQLException ex) {
            tampilkanErrorDb(ex);
        }
    }

    private void bukaBookingPass() {
        Reservasi r = reservasiTerpilih();
        if (r == null) {
            peringatan("Pilih reservasi terlebih dahulu.");
            return;
        }
        new BookingPassDialog(this, r).setVisible(true);
    }

    //Laporan Rekap Pendapatan

    private void muatLaporan() {
        LocalDate dari = null;
        LocalDate sampai = null;
        try {
            String teksDari = txtLaporanDari.getText().trim();
            String teksSampai = txtLaporanSampai.getText().trim();
            if (!teksDari.isEmpty()) dari = LocalDate.parse(teksDari);
            if (!teksSampai.isEmpty()) sampai = LocalDate.parse(teksSampai);
        } catch (DateTimeParseException ex) {
            peringatan("Format tanggal harus yyyy-MM-dd, contoh 2026-12-15.");
            return;
        }
        if (dari != null && sampai != null && sampai.isBefore(dari)) {
            peringatan("Tanggal 'Sampai' tidak boleh sebelum tanggal 'Dari'.");
            return;
        }

        String jenis = (String) cmbLaporanJenis.getSelectedItem();
        try {
            List<Reservasi> hasil = new ArrayList<>();
            for (Reservasi r : reservasiDAO.findAll()) {
                boolean lunas = r.getStatusBayar() == StatusPembayaran.LUNAS
                        && r.getStatus() != StatusReservasi.BATAL
                        && r.getStatus() != StatusReservasi.EXPIRED;
                boolean cocokJenis = "Semua".equals(jenis) || r.getJenis().equals(jenis);
                boolean mulaiOk = dari == null || !r.getTanggalMulai().isBefore(dari);
                boolean sampaiOk = sampai == null || !r.getTanggalMulai().isAfter(sampai);
                if (lunas && cocokJenis && mulaiOk && sampaiOk) hasil.add(r);
            }
            hasil.sort(Comparator.comparing(Reservasi::getTanggalMulai));

            modelLaporan.setRowCount(0);
            double total = 0, kamar = 0, resto = 0, kolam = 0;
            for (Reservasi r : hasil) {
                double nilai = r.hitungTotal();
                total += nilai;
                switch (r.getJenis()) {
                    case "KAMAR": kamar += nilai; break;
                    case "RESTO": resto += nilai; break;
                    default: kolam += nilai;
                }
                modelLaporan.addRow(new Object[]{r.getKodeBooking(), FormatUtil.tanggal(r.getTanggalMulai()),
                        r.getJenis(), r.getCustomer().getNama(), r.getMetode(), FormatUtil.rupiah(nilai)});
            }
            lblTotalPendapatan.setText("Total Pendapatan: " + FormatUtil.rupiah(total)
                    + "  (" + hasil.size() + " transaksi)");
            lblRincianLaporan.setText(hasil.isEmpty()
                    ? "Tidak ada transaksi pada filter ini."
                    : "Kamar: " + FormatUtil.rupiah(kamar) + "   |   Resto: " + FormatUtil.rupiah(resto)
                            + "   |   Kolam: " + FormatUtil.rupiah(kolam));
        } catch (SQLException ex) {
            tampilkanErrorDb(ex);
        }
    }

    private void resetLaporan() {
        txtLaporanDari.setText("");
        txtLaporanSampai.setText("");
        cmbLaporanJenis.setSelectedIndex(0);
        muatLaporan();
    }

    //Listener

    private void muatTabAktif() {
        switch (tabPane.getSelectedIndex()) {
            case 0: muatReservasi(); break;
            case 1: muatKamar(); muatMeja(); muatKolam(); break;
            case 2: muatCustomer(); break;
            case 3: muatLaporan(); break;
            default: break;
        }
    }

    private void initListeners() {
        tabPane.addChangeListener(e -> {
            updateSidebarNav(tabPane.getSelectedIndex());
            if (currentUser.getId() > 0) {
                muatTabAktif();
            }
        });
        btnProfil.addActionListener(e -> new ProfileDialog(
                this,
                currentUser,
                userDAO,
                () -> lblUserInfo.setText(currentUser.getNama() + " (@" + currentUser.getUsername() + ")")
        ).setVisible(true));
        btnLogout.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        // Validasi
        btnRefreshReservasi.addActionListener(e -> muatReservasi());
        tblReservasi.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) perbaruiTombolAksi();
        });
        btnVerifikasiQR.addActionListener(e ->
                prosesReservasi(reservasiDAO::verifikasiBayarQR, "Pembayaran QR terverifikasi."));
        btnPelunasan.addActionListener(e ->
                prosesReservasi(reservasiDAO::lunasiDiTempat, "Pembayaran di tempat dilunasi."));
        btnCheckIn.addActionListener(e ->
                prosesReservasi(reservasiDAO::checkIn, "Check-In berhasil."));
        btnCheckOut.addActionListener(e ->
                prosesReservasi(reservasiDAO::checkOut, "Check-Out berhasil."));
        btnCetakPass.addActionListener(e -> bukaBookingPass());

        // Master Kamar
        tblMasterKamar.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) isiFormKamar();
        });
        btnKamarTambah.addActionListener(e -> simpanKamar(true));
        btnKamarUbah.addActionListener(e -> simpanKamar(false));
        btnKamarHapus.addActionListener(e -> hapusKamar());
        btnKamarKosong.addActionListener(e -> kosongkanFormKamar());

        // Master Meja
        tblMasterMeja.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) isiFormMeja();
        });
        btnMejaTambah.addActionListener(e -> simpanMeja(true));
        btnMejaUbah.addActionListener(e -> simpanMeja(false));
        btnMejaHapus.addActionListener(e -> hapusMeja());
        btnMejaKosong.addActionListener(e -> kosongkanFormMeja());

        // Master Kolam
        tblMasterKolam.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) isiFormKolam();
        });
        btnKolamTambah.addActionListener(e -> simpanKolam(true));
        btnKolamUbah.addActionListener(e -> simpanKolam(false));
        btnKolamHapus.addActionListener(e -> hapusKolam());
        btnKolamKosong.addActionListener(e -> kosongkanFormKolam());

        // Member
        btnRefreshCustomer.addActionListener(e -> muatCustomer());
        btnJadikanMember.addActionListener(e -> ubahStatusCustomer(true));
        btnJadikanReguler.addActionListener(e -> ubahStatusCustomer(false));

        // Laporan
        btnTampilLaporan.addActionListener(e -> muatLaporan());
        btnResetLaporan.addActionListener(e -> resetLaporan());
        txtLaporanDari.addActionListener(e -> muatLaporan());
        txtLaporanSampai.addActionListener(e -> muatLaporan());
    }

    public static void main(String[] args) {
        UiTheme.installLookAndFeel();
        SwingUtilities.invokeLater(() -> new AdminDashboardFrame().setVisible(true));
    }
}