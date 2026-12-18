package view;

import DAO.KamarDAO;
import DAO.KolamDAO;
import DAO.ReservasiDAO;
import DAO.RestoranDAO;
import DAO.UserDAO;
import model.*;
import thread.ReservationCleanupThread;
import util.FormatUtil;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;

/**
 * Dashboard utama customer Roomify dengan kalkulasi harga otomatis
 * (Dasar + Add-On - Diskon Member 15%), integrasi ReservasiDAO (jalur QR 2 menit
 * & Bayar Check-In), serta tombol Upgrade Member pada profil.
 */
public class CustomerDashboardFrame extends JFrame {
    private final UserDAO userDAO = new UserDAO();
    private final KamarDAO kamarDAO = new KamarDAO();
    private final RestoranDAO mejaDAO = new RestoranDAO();
    private final KolamDAO kolamDAO = new KolamDAO();
    private final ReservasiDAO reservasiDAO = new ReservasiDAO();

    private User currentUser;
    private ReservationCleanupThread cleanupThread;

    // Data tampilan (indeks baris tabel = indeks list tampil)
    private List<Kamar> semuaKamarPreview = new ArrayList<>();
    private List<Kamar> kamarTampil = new ArrayList<>();
    private List<MejaRestoran> semuaMejaPreview = new ArrayList<>();
    private List<MejaRestoran> mejaTampil = new ArrayList<>();
    private List<SesiKolam> semuaKolamPreview = new ArrayList<>();
    private List<SesiKolam> kolamTampil = new ArrayList<>();
    private List<Integer> kuotaKolamTampil = new ArrayList<>();
    private List<Reservasi> daftarRiwayat = new ArrayList<>();
    private List<Reservasi> riwayatTampil = new ArrayList<>();
    private final Map<Integer, String> namaKamarMap = new HashMap<>();
    private final Map<Integer, String> namaMejaMap = new HashMap<>();
    private final Map<Integer, String> namaKolamMap = new HashMap<>();

    // Header / Profil
    private JLabel lblUserInfo;
    private JLabel lblRoleBadge;
    private JButton btnProfil;
    private JButton btnUpgradeMember;
    private JButton btnLogout;

    // Web Navigation & Card Grid
    private JTabbedPane tabPane;
    private UiTheme.WebNavButton[] navButtons;
    private JLabel lblNavStatusPill;
    private JPanel cardsKamarGrid;
    private JPanel cardsRestoGrid;
    private JPanel cardsKolamGrid;
    private JLabel lblCountKamar;
    private JLabel lblCountResto;
    private JLabel lblCountKolam;

    // Tab Kamar
    private JTextField txtCheckIn;
    private JTextField txtCheckOut;
    private JSpinner spnTamuKamar;
    private JTable tblKamar;
    private DefaultTableModel modelKamar;
    private JLabel lblPilihanKamar;
    private JCheckBox chkExtraBed;
    private JSpinner spnExtraBed;
    private JCheckBox chkSarapan;
    private JSpinner spnSarapan;
    private JComboBox<MetodeBayar> cmbMetodeKamar;
    private JLabel lblDasarKamar, lblAddOnKamar, lblJudulDiskonKamar, lblDiskonKamar, lblTotalKamar;
    private JButton btnPesanKamar;

    // Tab Resto
    private JTextField txtTglResto;
    private JComboBox<String> cmbJamResto;
    private JSpinner spnTamuResto;
    private JTable tblResto;
    private DefaultTableModel modelResto;
    private JLabel lblPilihanResto;
    private JComboBox<MetodeBayar> cmbMetodeResto;
    private JLabel lblDasarResto, lblAddOnResto, lblJudulDiskonResto, lblDiskonResto, lblTotalResto;
    private JButton btnPesanResto;

    // Tab Kolam
    private JTextField txtTglKolam;
    private JSpinner spnTamuKolam;
    private JTable tblKolam;
    private DefaultTableModel modelKolam;
    private JLabel lblPilihanKolam;
    private JCheckBox chkHanduk;
    private JSpinner spnHanduk;
    private JComboBox<MetodeBayar> cmbMetodeKolam;
    private JLabel lblDasarKolam, lblAddOnKolam, lblJudulDiskonKolam, lblDiskonKolam, lblTotalKolam;
    private JButton btnPesanKolam;

    // Tab Riwayat
    private JComboBox<String> cmbFilterJenis;
    private JComboBox<String> cmbFilterStatus;
    private JButton btnRefreshRiwayat;
    private JTable tblRiwayat;
    private DefaultTableModel modelRiwayat;
    private JButton btnLihatBukti;
    private JButton btnBayarQR;
    private JButton btnBatalkan;

    public CustomerDashboardFrame() {
        this(new CustomerReguler(0, "tamu", "Tamu Preview", "-"));
    }

    public CustomerDashboardFrame(User user) {
        this.currentUser = user != null ? user : new CustomerReguler(0, "tamu", "Tamu Preview", "-");
        setTitle("Roomify - Dashboard Customer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1160, 790);
        setMinimumSize(new Dimension(980, 700));
        setLocationRelativeTo(null);
        UiTheme.applyWindowIcons(this);

        initComponents();
        muatDataAwal();
        mulaiCleanupThread();
    }

    private boolean isModeDatabase() {
        return currentUser.getId() > 0;
    }

    private void mulaiCleanupThread() {
        if (!isModeDatabase()) return;
        cleanupThread = new ReservationCleanupThread(() -> SwingUtilities.invokeLater(this::muatRiwayat));
        cleanupThread.start();
    }

    private void hentikanCleanupThread() {
        if (cleanupThread != null) {
            cleanupThread.interrupt();
        }
    }

    @Override
    public void dispose() {
        hentikanCleanupThread();
        super.dispose();
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.BG_LIGHT);

        root.add(createHeaderPanel(), BorderLayout.NORTH);

        tabPane = new JTabbedPane();
        tabPane.setFont(UiTheme.FONT_BODY_BOLD);
        tabPane.setBackground(UiTheme.BG_LIGHT);

        tabPane.addTab("Kamar", UiTheme.loadIcon("tabs/tab-kamar.png"), createKamarTab());
        tabPane.addTab("Resto", UiTheme.loadIcon("tabs/tab-resto.png"), createRestoTab());
        tabPane.addTab("Kolam", UiTheme.loadIcon("tabs/tab-kolam.png"), createKolamTab());
        tabPane.addTab("Riwayat", UiTheme.loadIcon("tabs/tab-riwayat.png"), createRiwayatTab());
        UiTheme.makeTabbedPaneFrameless(tabPane);

        root.add(tabPane, BorderLayout.CENTER);
        setContentPane(root);
        perbaruiHeaderProfil();
        updateActiveNav(0);
        initListeners();
    }

    private JPanel createHeaderPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);

        JPanel header = UiTheme.createGradientHeader();
        header.setLayout(new BorderLayout(16, 0));
        header.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));

        JPanel brandBox = new JPanel();
        brandBox.setLayout(new BoxLayout(brandBox, BoxLayout.Y_AXIS));
        brandBox.setOpaque(false);

        JLabel lblBrand = UiTheme.createBrandLogoLabel(false, 168, 42);

        JLabel lblSubtitle = new JLabel("Portal Booking & Layanan Hospitality");
        lblSubtitle.setFont(UiTheme.FONT_SMALL);
        lblSubtitle.setForeground(new Color(203, 213, 225));
        lblSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        brandBox.add(lblBrand);
        brandBox.add(lblSubtitle);

        JPanel rightBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        rightBox.setOpaque(false);

        String hp = currentUser.getNoHp() != null && !currentUser.getNoHp().isEmpty()
                ? " • " + currentUser.getNoHp() : "";
        lblUserInfo = new JLabel(currentUser.getNama() + " (@" + currentUser.getUsername() + ")" + hp);
        lblUserInfo.setFont(UiTheme.FONT_BODY_BOLD);
        lblUserInfo.setForeground(Color.WHITE);

        lblRoleBadge = new JLabel();
        lblRoleBadge.setFont(UiTheme.FONT_SMALL);
        lblRoleBadge.setOpaque(true);
        lblRoleBadge.setForeground(Color.WHITE);
        lblRoleBadge.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        btnUpgradeMember = UiTheme.createAccentButton("Upgrade Member");
        UiTheme.setButtonIcon(btnUpgradeMember, "icons/icon-crown.png");
        btnUpgradeMember.setToolTipText("Upgrade ke Member untuk menikmati diskon 15% di seluruh layanan");
        btnLogout = UiTheme.createSecondaryButton("Keluar");
        UiTheme.setButtonIcon(btnLogout, "icons/icon-logout.png");

        rightBox.add(lblUserInfo);
        rightBox.add(lblRoleBadge);
        rightBox.add(btnUpgradeMember);
        rightBox.add(btnLogout);

        header.add(brandBox, BorderLayout.WEST);
        header.add(rightBox, BorderLayout.EAST);

        // Tier 2: Horizontal Website Navbar
        JPanel navBar = new JPanel(new BorderLayout(12, 0));
        navBar.setBackground(Color.WHITE);
        navBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.BORDER),
                BorderFactory.createEmptyBorder(0, 24, 0, 24)
        ));

        JPanel navLinks = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        navLinks.setOpaque(false);

        navButtons = new UiTheme.WebNavButton[]{
                UiTheme.createWebNavButton("Kamar Hotel", "tabs/tab-kamar.png"),
                UiTheme.createWebNavButton("Meja Restoran", "tabs/tab-resto.png"),
                UiTheme.createWebNavButton("Kolam Renang", "tabs/tab-kolam.png"),
                UiTheme.createWebNavButton("Riwayat Saya", "tabs/tab-riwayat.png")
        };
        for (int i = 0; i < navButtons.length; i++) {
            final int tabIndex = i;
            navButtons[i].addActionListener(e -> tabPane.setSelectedIndex(tabIndex));
            navLinks.add(navButtons[i]);
        }

        JPanel navRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        navRight.setOpaque(false);
        lblNavStatusPill = UiTheme.createWebPill("Portal Booking Resmi", UiTheme.INFO_BG, UiTheme.INFO);
        btnProfil = UiTheme.createSecondaryButton("Pengaturan Profil");
        btnProfil.setFont(UiTheme.FONT_SMALL_BOLD);
        btnProfil.setMargin(new Insets(5, 12, 5, 12));
        btnProfil.setToolTipText("Ubah nama, nomor HP, atau password akun Anda");
        navRight.add(lblNavStatusPill);
        navRight.add(btnProfil);

        navBar.add(navLinks, BorderLayout.WEST);
        navBar.add(navRight, BorderLayout.EAST);

        wrapper.add(header, BorderLayout.NORTH);
        wrapper.add(navBar, BorderLayout.CENTER);
        return wrapper;
    }

    private void updateActiveNav(int activeIndex) {
        if (navButtons == null) return;
        for (int i = 0; i < navButtons.length; i++) {
            navButtons[i].setActive(i == activeIndex);
        }
    }

    private void perbaruiHeaderProfil() {
        String hp = currentUser.getNoHp() != null && !currentUser.getNoHp().isEmpty()
                ? " • " + currentUser.getNoHp() : "";
        lblUserInfo.setText(currentUser.getNama() + " (@" + currentUser.getUsername() + ")" + hp);

        boolean isMember = "MEMBER".equals(currentUser.getRole());
        ImageIcon badgeMember = isMember ? UiTheme.loadScaledIcon("badges/badge-member.png", 146, 30) : null;
        if (badgeMember != null) {
            lblRoleBadge.setIcon(badgeMember);
            lblRoleBadge.setText("");
            lblRoleBadge.setOpaque(false);
            lblRoleBadge.setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 2));
            lblRoleBadge.setToolTipText("Akun Member aktif — Diskon otomatis 15% di seluruh layanan");
        } else {
            lblRoleBadge.setIcon(null);
            lblRoleBadge.setText(isMember ? "MEMBER (Diskon 15%)" : "REGULER");
            lblRoleBadge.setOpaque(true);
            lblRoleBadge.setBackground(isMember ? UiTheme.ACCENT : new Color(51, 65, 85));
            lblRoleBadge.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(148, 163, 184), 1),
                    BorderFactory.createEmptyBorder(4, 10, 4, 10)
            ));
            lblRoleBadge.setToolTipText(isMember
                    ? "Akun Member aktif — Diskon 15%"
                    : "Akun Reguler — Klik Upgrade Member untuk mendapatkan diskon 15%");
        }
        btnUpgradeMember.setVisible(!isMember);

        if (lblNavStatusPill != null) {
            if (isMember) {
                lblNavStatusPill.setText("Member Aktif • Hemat 15%");
                lblNavStatusPill.setBackground(UiTheme.SUCCESS_BG);
                lblNavStatusPill.setForeground(UiTheme.SUCCESS);
            } else {
                lblNavStatusPill.setText("Upgrade Member untuk Diskon 15%");
                lblNavStatusPill.setBackground(UiTheme.ACCENT_SOFT);
                lblNavStatusPill.setForeground(UiTheme.ACCENT_HOVER);
            }
        }

        String judulDiskon = isMember ? "Diskon Member (15%)" : "Diskon (0%)";
        if (lblJudulDiskonKamar != null) lblJudulDiskonKamar.setText(judulDiskon);
        if (lblJudulDiskonResto != null) lblJudulDiskonResto.setText(judulDiskon);
        if (lblJudulDiskonKolam != null) lblJudulDiskonKolam.setText(judulDiskon);
    }

    private JPanel createKamarTab() {
        JPanel panel = new JPanel(new BorderLayout(14, 14));
        panel.setBackground(UiTheme.BG_LIGHT);
        panel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel filterBar = createFilterBar();
        txtCheckIn = createDateField(LocalDate.now());
        txtCheckOut = createDateField(LocalDate.now().plusDays(1));
        spnTamuKamar = buatSpinnerPositif(2, 1, 10);
        UiTheme.styleSpinner(spnTamuKamar, 115, 38);

        filterBar.add(createLabeledInput("Check-in (YYYY-MM-DD)", txtCheckIn));
        filterBar.add(createLabeledInput("Check-out (YYYY-MM-DD)", txtCheckOut));
        filterBar.add(createLabeledInput("Jumlah Tamu", spnTamuKamar));
        panel.add(filterBar, BorderLayout.NORTH);

        modelKamar = createReadOnlyTableModel("ID", "No. Kamar", "Tanggal", "Tipe", "Kapasitas", "Harga / Malam", "Status");
        tblKamar = new JTable(modelKamar);
        UiTheme.styleTable(tblKamar);
        ratakanKananKolom(tblKamar, 5);
        tblKamar.getColumnModel().getColumn(6).setCellRenderer(UiTheme.createStatusCellRenderer());
        cardsKamarGrid = new JPanel(new GridLayout(0, 2, 12, 12));
        cardsKamarGrid.setBackground(UiTheme.SURFACE_ALT);
        lblCountKamar = UiTheme.createWebPill("0 tersedia", UiTheme.INFO_BG, UiTheme.INFO);
        panel.add(createListingContainer("Katalog Kamar Tersedia", lblCountKamar, cardsKamarGrid), BorderLayout.CENTER);

        JPanel addOnPanel = new JPanel();
        addOnPanel.setLayout(new BoxLayout(addOnPanel, BoxLayout.Y_AXIS));
        addOnPanel.setBackground(UiTheme.CARD_BG);
        addOnPanel.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));

        chkExtraBed = new JCheckBox("Extra Bed (" + FormatUtil.rupiah(150000) + ")");
        chkExtraBed.setBackground(UiTheme.CARD_BG);
        chkExtraBed.setFont(UiTheme.FONT_SMALL);
        spnExtraBed = buatSpinnerPositif(1, 1, 5);
        spnExtraBed.setEnabled(false);

        chkSarapan = new JCheckBox("Sarapan (" + FormatUtil.rupiah(75000) + ")");
        chkSarapan.setBackground(UiTheme.CARD_BG);
        chkSarapan.setFont(UiTheme.FONT_SMALL);
        spnSarapan = buatSpinnerPositif(1, 1, 10);
        spnSarapan.setEnabled(false);

        addOnPanel.add(createAddOnRow(chkExtraBed, spnExtraBed));
        addOnPanel.add(Box.createVerticalStrut(6));
        addOnPanel.add(createAddOnRow(chkSarapan, spnSarapan));

        lblPilihanKamar = new JLabel("Belum ada kamar dipilih");
        cmbMetodeKamar = new JComboBox<>(MetodeBayar.values());
        lblDasarKamar = new JLabel(FormatUtil.rupiah(0));
        lblAddOnKamar = new JLabel(FormatUtil.rupiah(0));
        lblJudulDiskonKamar = new JLabel();
        lblDiskonKamar = new JLabel(FormatUtil.rupiah(0));
        lblTotalKamar = new JLabel(FormatUtil.rupiah(0));
        btnPesanKamar = UiTheme.createAccentButton("Pesan Kamar");

        panel.add(createOrderSummaryCard(
                "Ringkasan Reservasi Kamar",
                "services/service-kamar.png",
                lblPilihanKamar,
                addOnPanel,
                cmbMetodeKamar,
                lblDasarKamar,
                lblAddOnKamar,
                lblJudulDiskonKamar,
                lblDiskonKamar,
                lblTotalKamar,
                btnPesanKamar
        ), BorderLayout.EAST);

        return panel;
    }

    private JPanel createRestoTab() {
        JPanel panel = new JPanel(new BorderLayout(14, 14));
        panel.setBackground(UiTheme.BG_LIGHT);
        panel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel filterBar = createFilterBar();
        txtTglResto = createDateField(LocalDate.now());
        cmbJamResto = new JComboBox<>(new String[]{"12:00", "15:00", "18:00", "20:00"});
        UiTheme.styleComboBox(cmbJamResto, 155, 38);
        spnTamuResto = buatSpinnerPositif(2, 1, 12);
        UiTheme.styleSpinner(spnTamuResto, 115, 38);

        filterBar.add(createLabeledInput("Tanggal (YYYY-MM-DD)", txtTglResto));
        filterBar.add(createLabeledInput("Jam Kedatangan", cmbJamResto));
        filterBar.add(createLabeledInput("Jumlah Orang", spnTamuResto));
        panel.add(filterBar, BorderLayout.NORTH);

        modelResto = createReadOnlyTableModel("ID", "No. Meja", "Tanggal", "Kapasitas", "Biaya Reservasi", "Status");
        tblResto = new JTable(modelResto);
        UiTheme.styleTable(tblResto);
        ratakanKananKolom(tblResto, 4);
        tblResto.getColumnModel().getColumn(5).setCellRenderer(UiTheme.createStatusCellRenderer());
        cardsRestoGrid = new JPanel(new GridLayout(0, 2, 12, 12));
        cardsRestoGrid.setBackground(UiTheme.SURFACE_ALT);
        lblCountResto = UiTheme.createWebPill("0 tersedia", UiTheme.INFO_BG, UiTheme.INFO);
        panel.add(createListingContainer("Pilihan Meja Restoran", lblCountResto, cardsRestoGrid), BorderLayout.CENTER);

        lblPilihanResto = new JLabel("Belum ada meja dipilih");
        cmbMetodeResto = new JComboBox<>(MetodeBayar.values());
        lblDasarResto = new JLabel(FormatUtil.rupiah(0));
        lblAddOnResto = new JLabel(FormatUtil.rupiah(0));
        lblJudulDiskonResto = new JLabel();
        lblDiskonResto = new JLabel(FormatUtil.rupiah(0));
        lblTotalResto = new JLabel(FormatUtil.rupiah(0));
        btnPesanResto = UiTheme.createAccentButton("Pesan Meja Resto");

        panel.add(createOrderSummaryCard(
                "Ringkasan Reservasi Resto",
                "services/service-resto.png",
                lblPilihanResto,
                null,
                cmbMetodeResto,
                lblDasarResto,
                lblAddOnResto,
                lblJudulDiskonResto,
                lblDiskonResto,
                lblTotalResto,
                btnPesanResto
        ), BorderLayout.EAST);

        return panel;
    }

    private JPanel createKolamTab() {
        JPanel panel = new JPanel(new BorderLayout(14, 14));
        panel.setBackground(UiTheme.BG_LIGHT);
        panel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel filterBar = createFilterBar();
        txtTglKolam = createDateField(LocalDate.now());
        spnTamuKolam = buatSpinnerPositif(1, 1, 20);
        UiTheme.styleSpinner(spnTamuKolam, 115, 38);

        filterBar.add(createLabeledInput("Tanggal (YYYY-MM-DD)", txtTglKolam));
        filterBar.add(createLabeledInput("Jumlah Orang", spnTamuKolam));
        panel.add(filterBar, BorderLayout.NORTH);

        modelKolam = createReadOnlyTableModel("ID", "Nama Sesi", "Tanggal", "Jam Mulai", "Jam Selesai", "Sisa Kuota", "Harga Tiket");
        tblKolam = new JTable(modelKolam);
        UiTheme.styleTable(tblKolam);
        ratakanKananKolom(tblKolam, 6);
        cardsKolamGrid = new JPanel(new GridLayout(0, 2, 12, 12));
        cardsKolamGrid.setBackground(UiTheme.SURFACE_ALT);
        lblCountKolam = UiTheme.createWebPill("0 tersedia", UiTheme.INFO_BG, UiTheme.INFO);
        panel.add(createListingContainer("Jadwal Sesi Kolam Renang", lblCountKolam, cardsKolamGrid), BorderLayout.CENTER);

        JPanel addOnPanel = new JPanel();
        addOnPanel.setLayout(new BoxLayout(addOnPanel, BoxLayout.Y_AXIS));
        addOnPanel.setBackground(UiTheme.CARD_BG);
        addOnPanel.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));

        chkHanduk = new JCheckBox("Sewa Handuk (" + FormatUtil.rupiah(20000) + ")");
        chkHanduk.setBackground(UiTheme.CARD_BG);
        chkHanduk.setFont(UiTheme.FONT_SMALL);
        spnHanduk = buatSpinnerPositif(1, 1, 20);
        spnHanduk.setEnabled(false);
        addOnPanel.add(createAddOnRow(chkHanduk, spnHanduk));

        lblPilihanKolam = new JLabel("Belum ada sesi dipilih");
        cmbMetodeKolam = new JComboBox<>(MetodeBayar.values());
        lblDasarKolam = new JLabel(FormatUtil.rupiah(0));
        lblAddOnKolam = new JLabel(FormatUtil.rupiah(0));
        lblJudulDiskonKolam = new JLabel();
        lblDiskonKolam = new JLabel(FormatUtil.rupiah(0));
        lblTotalKolam = new JLabel(FormatUtil.rupiah(0));
        btnPesanKolam = UiTheme.createAccentButton("Pesan Sesi Kolam");

        panel.add(createOrderSummaryCard(
                "Ringkasan Reservasi Kolam",
                "services/service-kolam.png",
                lblPilihanKolam,
                addOnPanel,
                cmbMetodeKolam,
                lblDasarKolam,
                lblAddOnKolam,
                lblJudulDiskonKolam,
                lblDiskonKolam,
                lblTotalKolam,
                btnPesanKolam
        ), BorderLayout.EAST);

        return panel;
    }

    private JPanel createRiwayatTab() {
        JPanel panel = new JPanel(new BorderLayout(14, 14));
        panel.setBackground(UiTheme.BG_LIGHT);
        panel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel filterBar = createFilterBar();
        cmbFilterJenis = new JComboBox<>(new String[]{"Semua", "KAMAR", "RESTO", "KOLAM"});
        UiTheme.styleComboBox(cmbFilterJenis, 165, 38);

        String[] statusItems = new String[StatusReservasi.values().length + 1];
        statusItems[0] = "Semua";
        for (int i = 0; i < StatusReservasi.values().length; i++) {
            statusItems[i + 1] = StatusReservasi.values()[i].name();
        }
        cmbFilterStatus = new JComboBox<>(statusItems);
        UiTheme.styleComboBox(cmbFilterStatus, 185, 38);

        btnRefreshRiwayat = UiTheme.createPrimaryButton("Refresh");
        UiTheme.setButtonIcon(btnRefreshRiwayat, "icons/icon-refresh.png");

        filterBar.add(createLabeledInput("Jenis Layanan", cmbFilterJenis));
        filterBar.add(createLabeledInput("Status Reservasi", cmbFilterStatus));
        filterBar.add(UiTheme.createFilterButtonSlot(btnRefreshRiwayat, 150, 38));
        panel.add(filterBar, BorderLayout.NORTH);

        modelRiwayat = createReadOnlyTableModel(
                "Kode Booking", "Jenis", "Layanan", "Tanggal", "Total", "Metode", "Status", "Pembayaran"
        );
        tblRiwayat = new JTable(modelRiwayat);
        UiTheme.styleTable(tblRiwayat);
        ratakanKananKolom(tblRiwayat, 4);
        tblRiwayat.getColumnModel().getColumn(6).setCellRenderer(UiTheme.createStatusCellRenderer());
        tblRiwayat.getColumnModel().getColumn(7).setCellRenderer(UiTheme.createStatusCellRenderer());
        panel.add(wrapTableCard("Riwayat Reservasi Anda", tblRiwayat), BorderLayout.CENTER);

        JPanel actionBar = UiTheme.createCardPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4), 10);

        btnLihatBukti = UiTheme.createSecondaryButton("Lihat E-Receipt / Booking Pass");
        UiTheme.setButtonIcon(btnLihatBukti, "icons/icon-print.png");
        btnBayarQR = UiTheme.createAccentButton("Bayar QR (2 Menit)");
        UiTheme.setButtonIcon(btnBayarQR, "icons/icon-qr.png");
        btnBatalkan = UiTheme.createDangerButton("Batalkan Reservasi");
        UiTheme.setButtonIcon(btnBatalkan, "icons/icon-delete.png");

        actionBar.add(btnLihatBukti);
        actionBar.add(btnBayarQR);
        actionBar.add(btnBatalkan);
        panel.add(actionBar, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createFilterBar() {
        return UiTheme.createCardPanel(new FlowLayout(FlowLayout.LEFT, 14, 4), 12);
    }

    private JPanel createLabeledInput(String labelText, JComponent input) {
        return UiTheme.createLabeledFilterControl(labelText, input);
    }

    private JTextField createDateField(LocalDate date) {
        JTextField field = new JTextField(date.toString(), 11);
        UiTheme.styleTextField(field);
        field.setPreferredSize(new Dimension(155, 38));
        return field;
    }

    private JPanel createListingContainer(String title, JLabel countPill, JPanel cardsGrid) {
        JPanel card = UiTheme.createCardPanel(new BorderLayout(0, 12), 16);

        JPanel topBar = new JPanel(new BorderLayout(8, 0));
        topBar.setOpaque(false);

        JPanel titleGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        titleGroup.setOpaque(false);
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(UiTheme.FONT_SECTION);
        lblTitle.setForeground(UiTheme.TEXT_PRIMARY);
        titleGroup.add(lblTitle);
        titleGroup.add(countPill);

        JLabel lblHint = new JLabel("Klik kartu untuk memilih");
        lblHint.setFont(UiTheme.FONT_SMALL);
        lblHint.setForeground(UiTheme.TEXT_MUTED);

        topBar.add(titleGroup, BorderLayout.WEST);
        topBar.add(lblHint, BorderLayout.EAST);
        card.add(topBar, BorderLayout.NORTH);

        JPanel cardsHolder = new JPanel(new BorderLayout());
        cardsHolder.setBackground(UiTheme.SURFACE_ALT);
        cardsHolder.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        cardsHolder.add(cardsGrid, BorderLayout.NORTH);

        JScrollPane cardsScroll = new JScrollPane(cardsHolder,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        cardsScroll.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER));
        cardsScroll.getViewport().setBackground(UiTheme.SURFACE_ALT);
        cardsScroll.getVerticalScrollBar().setUnitIncrement(16);

        card.add(cardsScroll, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildWebServiceCard(
            String categoryBadge,
            String statusBadge,
            String title,
            String subtitle,
            String priceText,
            String priceUnit,
            boolean selected,
            Runnable onSelect
    ) {
        Color bg = selected ? new Color(239, 246, 255) : Color.WHITE;
        Color stroke = selected ? UiTheme.PRIMARY : UiTheme.BORDER;
        JPanel itemCard = UiTheme.createFlatCard(new BorderLayout(0, 10), 14, bg, stroke, 12);
        itemCard.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel badgeRow = new JPanel(new BorderLayout(6, 0));
        badgeRow.setOpaque(false);
        badgeRow.add(UiTheme.createWebPill(categoryBadge, UiTheme.INFO_BG, UiTheme.INFO), BorderLayout.WEST);
        badgeRow.add(UiTheme.createWebPill(statusBadge, UiTheme.SUCCESS_BG, UiTheme.SUCCESS), BorderLayout.EAST);

        JPanel centerBox = new JPanel();
        centerBox.setLayout(new BoxLayout(centerBox, BoxLayout.Y_AXIS));
        centerBox.setOpaque(false);
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTitle.setForeground(UiTheme.TEXT_PRIMARY);
        JLabel lblSub = new JLabel(subtitle);
        lblSub.setFont(UiTheme.FONT_SMALL);
        lblSub.setForeground(UiTheme.TEXT_MUTED);
        centerBox.add(lblTitle);
        centerBox.add(Box.createVerticalStrut(3));
        centerBox.add(lblSub);

        JPanel footerRow = new JPanel(new BorderLayout(8, 0));
        footerRow.setOpaque(false);
        JPanel priceBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        priceBox.setOpaque(false);
        JLabel lblPrice = new JLabel(priceText);
        lblPrice.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblPrice.setForeground(UiTheme.PRIMARY_DARK);
        JLabel lblUnit = new JLabel(priceUnit);
        lblUnit.setFont(UiTheme.FONT_SMALL);
        lblUnit.setForeground(UiTheme.TEXT_MUTED);
        priceBox.add(lblPrice);
        priceBox.add(lblUnit);

        JLabel lblAction = UiTheme.createWebPill(
                selected ? "Terpilih" : "Pilih",
                selected ? UiTheme.PRIMARY : UiTheme.SURFACE_ALT,
                selected ? Color.WHITE : UiTheme.TEXT_MUTED
        );
        footerRow.add(priceBox, BorderLayout.WEST);
        footerRow.add(lblAction, BorderLayout.EAST);

        itemCard.add(badgeRow, BorderLayout.NORTH);
        itemCard.add(centerBox, BorderLayout.CENTER);
        itemCard.add(footerRow, BorderLayout.SOUTH);

        itemCard.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                onSelect.run();
            }
        });
        return itemCard;
    }

    private void renderKamarCards() {
        if (cardsKamarGrid == null) return;
        cardsKamarGrid.removeAll();
        int selected = tblKamar.getSelectedRow();
        lblCountKamar.setText(kamarTampil.size() + " tersedia");
        if (kamarTampil.isEmpty()) {
            cardsKamarGrid.add(new JLabel("Tidak ada kamar tersedia sesuai filter."));
        } else {
            for (int i = 0; i < kamarTampil.size(); i++) {
                final int row = i;
                Kamar k = kamarTampil.get(i);
                cardsKamarGrid.add(buildWebServiceCard(
                        k.getTipe().toUpperCase(),
                        "Tersedia",
                        "Kamar " + k.getNomor() + " • " + k.getTipe(),
                        FormatUtil.tanggal(k.getTanggal()) + " • Maks. " + k.getKapasitas() + " tamu • Wi-Fi & AC",
                        FormatUtil.rupiah(k.getHarga()),
                        "/ malam",
                        i == selected,
                        () -> tblKamar.setRowSelectionInterval(row, row)
                ));
            }
        }
        cardsKamarGrid.revalidate();
        cardsKamarGrid.repaint();
    }

    private void renderRestoCards() {
        if (cardsRestoGrid == null) return;
        cardsRestoGrid.removeAll();
        int selected = tblResto.getSelectedRow();
        lblCountResto.setText(mejaTampil.size() + " tersedia");
        if (mejaTampil.isEmpty()) {
            cardsRestoGrid.add(new JLabel("Tidak ada meja restoran sesuai filter."));
        } else {
            for (int i = 0; i < mejaTampil.size(); i++) {
                final int row = i;
                MejaRestoran m = mejaTampil.get(i);
                cardsRestoGrid.add(buildWebServiceCard(
                        "DINING",
                        "Tersedia",
                        "Meja " + m.getNomor(),
                        FormatUtil.tanggal(m.getTanggal()) + " • Kapasitas " + m.getKapasitas() + " orang",
                        FormatUtil.rupiah(m.getBiaya()),
                        "/ booking",
                        i == selected,
                        () -> tblResto.setRowSelectionInterval(row, row)
                ));
            }
        }
        cardsRestoGrid.revalidate();
        cardsRestoGrid.repaint();
    }

    private void renderKolamCards() {
        if (cardsKolamGrid == null) return;
        cardsKolamGrid.removeAll();
        int selected = tblKolam.getSelectedRow();
        lblCountKolam.setText(kolamTampil.size() + " sesi");
        if (kolamTampil.isEmpty()) {
            cardsKolamGrid.add(new JLabel("Tidak ada sesi kolam sesuai filter."));
        } else {
            for (int i = 0; i < kolamTampil.size(); i++) {
                final int row = i;
                SesiKolam s = kolamTampil.get(i);
                int sisa = i < kuotaKolamTampil.size() ? kuotaKolamTampil.get(i) : s.getKuota();
                cardsKolamGrid.add(buildWebServiceCard(
                        "POOL ACCESS",
                        "Sisa " + sisa + " kuota",
                        s.getNama(),
                        FormatUtil.tanggal(s.getTanggal()) + " • " + s.getJamMulai() + " – " + s.getJamSelesai() + " WIB",
                        FormatUtil.rupiah(s.getHarga()),
                        "/ orang",
                        i == selected,
                        () -> tblKolam.setRowSelectionInterval(row, row)
                ));
            }
        }
        cardsKolamGrid.revalidate();
        cardsKolamGrid.repaint();
    }

    private JPanel wrapTableCard(String title, JTable table) {
        JPanel card = UiTheme.createCardPanel(new BorderLayout(0, 10), 16);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(UiTheme.FONT_SECTION);
        lblTitle.setForeground(UiTheme.TEXT_PRIMARY);
        card.add(lblTitle, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER));
        scrollPane.getViewport().setBackground(Color.WHITE);
        card.add(scrollPane, BorderLayout.CENTER);
        return card;
    }

    private JPanel createAddOnRow(JCheckBox checkBox, JSpinner spinner) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setBackground(UiTheme.CARD_BG);
        spinner.setPreferredSize(new Dimension(60, 26));
        row.add(checkBox, BorderLayout.CENTER);
        row.add(spinner, BorderLayout.EAST);
        return row;
    }

    private JPanel createOrderSummaryCard(
            String title,
            String serviceImagePath,
            JLabel lblSelectedItem,
            JPanel extraSection,
            JComboBox<MetodeBayar> cmbMetode,
            JLabel lblDasar,
            JLabel lblAddOn,
            JLabel lblJudulDiskon,
            JLabel lblDiskon,
            JLabel lblTotal,
            JButton btnSubmit
    ) {
        JPanel card = UiTheme.createCardPanel(new BorderLayout(0, 10), 14);
        card.setPreferredSize(new Dimension(384, 0));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(UiTheme.FONT_SECTION);
        lblTitle.setForeground(UiTheme.TEXT_PRIMARY);
        card.add(lblTitle, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(UiTheme.CARD_BG);

        ImageIcon serviceBanner = UiTheme.loadScaledIcon(serviceImagePath, 200, 82);
        if (serviceBanner != null) {
            JLabel lblBanner = new JLabel(serviceBanner);
            lblBanner.setAlignmentX(Component.LEFT_ALIGNMENT);
            lblBanner.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER));
            body.add(lblBanner);
            body.add(Box.createVerticalStrut(5));
        }

        lblSelectedItem.setFont(UiTheme.FONT_BODY_BOLD);
        lblSelectedItem.setForeground(UiTheme.PRIMARY);
        lblSelectedItem.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(lblSelectedItem);
        body.add(Box.createVerticalStrut(6));

        if (extraSection != null) {
            JLabel lblAddOnTitle = new JLabel("Layanan Tambahan (Add-On)");
            lblAddOnTitle.setFont(UiTheme.FONT_SMALL);
            lblAddOnTitle.setForeground(UiTheme.TEXT_MUTED);
            lblAddOnTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
            extraSection.setAlignmentX(Component.LEFT_ALIGNMENT);
            body.add(lblAddOnTitle);
            body.add(extraSection);
            body.add(Box.createVerticalStrut(6));
        }

        JLabel lblMetode = new JLabel("Metode Pembayaran (QR / Bayar Check-In)");
        lblMetode.setFont(UiTheme.FONT_SMALL);
        lblMetode.setForeground(UiTheme.TEXT_MUTED);
        lblMetode.setAlignmentX(Component.LEFT_ALIGNMENT);
        cmbMetode.setFont(UiTheme.FONT_BODY);
        cmbMetode.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        cmbMetode.setAlignmentX(Component.LEFT_ALIGNMENT);

        body.add(lblMetode);
        body.add(Box.createVerticalStrut(4));
        body.add(cmbMetode);
        body.add(Box.createVerticalStrut(8));

        JPanel priceGrid = UiTheme.createFlatCard(new GridLayout(4, 2, 6, 5), 10, UiTheme.SURFACE_ALT, UiTheme.BORDER, 10);
        priceGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        priceGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 118));

        addPriceRow(priceGrid, new JLabel("Harga Dasar"), lblDasar, UiTheme.FONT_BODY, UiTheme.TEXT_PRIMARY);
        addPriceRow(priceGrid, new JLabel("Add-On"), lblAddOn, UiTheme.FONT_BODY, UiTheme.TEXT_PRIMARY);
        addPriceRow(priceGrid, lblJudulDiskon, lblDiskon, UiTheme.FONT_BODY, UiTheme.SUCCESS);
        addPriceRow(priceGrid, new JLabel("Total"), lblTotal, UiTheme.FONT_SECTION, UiTheme.PRIMARY);

        body.add(priceGrid);

        JScrollPane bodyScroll = new JScrollPane(body,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        bodyScroll.setBorder(null);
        bodyScroll.getViewport().setBackground(UiTheme.CARD_BG);
        bodyScroll.getVerticalScrollBar().setUnitIncrement(14);
        card.add(bodyScroll, BorderLayout.CENTER);
        card.add(btnSubmit, BorderLayout.SOUTH);
        return card;
    }

    private void addPriceRow(JPanel grid, JLabel keyLabel, JLabel valueLabel, Font font, Color color) {
        keyLabel.setFont(font);
        keyLabel.setForeground(UiTheme.TEXT_MUTED);
        keyLabel.setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 0));

        valueLabel.setFont(font);
        valueLabel.setForeground(color);
        valueLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        valueLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 6));

        grid.add(keyLabel);
        grid.add(valueLabel);
    }

    private JSpinner buatSpinnerPositif(int awal, int min, int max) {
        JSpinner spn = new JSpinner(new SpinnerNumberModel(awal, min, max, 1));
        spn.setFont(UiTheme.FONT_BODY);
        spn.setPreferredSize(new Dimension(82, 36));
        JComponent editor = spn.getEditor();
        if (editor instanceof JSpinner.NumberEditor) {
            JFormattedTextField tf = ((JSpinner.NumberEditor) editor).getTextField();
            if (tf.getFormatter() instanceof javax.swing.text.NumberFormatter) {
                javax.swing.text.NumberFormatter nf = (javax.swing.text.NumberFormatter) tf.getFormatter();
                nf.setAllowsInvalid(false);
                nf.setCommitsOnValidEdit(true);
            }
        }
        return spn;
    }

    private void ratakanKananKolom(JTable table, int colIndex) {
        table.getColumnModel().getColumn(colIndex).setCellRenderer(UiTheme.createRightCellRenderer());
    }

    private DefaultTableModel createReadOnlyTableModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    // ---------- Muat Data Awal (DAO vs Mode Preview) ----------

    private void muatDataAwal() {
        isiDataPreview();
        muatPetaNamaLayanan();
        if (isModeDatabase()) {
            filterKamar(false);
            filterMeja(false);
            filterKolam(false);
            muatRiwayat();
        } else {
            terapkanFilterKamarPreview();
            terapkanFilterMejaPreview();
            terapkanFilterKolamPreview();
            tampilkanRiwayatKeTabel();
            perbaruiTombolRiwayat();
        }
    }

    private void muatPetaNamaLayanan() {
        namaKamarMap.clear();
        namaMejaMap.clear();
        namaKolamMap.clear();

        List<Kamar> sumberKamar = semuaKamarPreview;
        List<MejaRestoran> sumberMeja = semuaMejaPreview;
        List<SesiKolam> sumberKolam = semuaKolamPreview;

        if (isModeDatabase()) {
            try {
                sumberKamar = kamarDAO.getAll();
                sumberMeja = mejaDAO.getAll();
                sumberKolam = kolamDAO.getAll();
            } catch (SQLException ignored) {
                // Fallback ke daftar preview jika gagal memuat master layanan
            }
        }

        for (Kamar k : sumberKamar) {
            namaKamarMap.put(k.getId(), "Kamar " + k.toString());
        }
        for (MejaRestoran m : sumberMeja) {
            namaMejaMap.put(m.getId(), "Meja " + m.getNomor());
        }
        for (SesiKolam s : sumberKolam) {
            namaKolamMap.put(s.getId(), s.getNama());
        }
    }

    private void isiDataPreview() {
        LocalDate hariIni = LocalDate.now();
        semuaKamarPreview = new ArrayList<>();
        semuaKamarPreview.add(new Kamar(1, "101", hariIni, "Standard", 350000, 2));
        semuaKamarPreview.add(new Kamar(2, "102", hariIni, "Standard", 350000, 2));
        semuaKamarPreview.add(new Kamar(3, "201", hariIni, "Deluxe", 550000, 3));
        semuaKamarPreview.add(new Kamar(4, "202", hariIni, "Deluxe", 550000, 3));
        semuaKamarPreview.add(new Kamar(5, "301", hariIni, "Suite", 950000, 4));
        semuaKamarPreview.add(new Kamar(6, "302", hariIni, "Family Suite", 1250000, 6));
        semuaKamarPreview.add(new Kamar(7, "101", hariIni.plusDays(1), "Standard", 375000, 2));
        semuaKamarPreview.add(new Kamar(8, "201", hariIni.plusDays(1), "Deluxe", 580000, 3));
        semuaKamarPreview.add(new Kamar(9, "301", hariIni.plusDays(1), "Suite", 980000, 4));

        semuaMejaPreview = new ArrayList<>();
        semuaMejaPreview.add(new MejaRestoran(1, "M-01", hariIni, 2, 50000));
        semuaMejaPreview.add(new MejaRestoran(2, "M-02", hariIni, 4, 75000));
        semuaMejaPreview.add(new MejaRestoran(3, "M-03", hariIni, 4, 75000));
        semuaMejaPreview.add(new MejaRestoran(4, "M-04", hariIni, 6, 100000));
        semuaMejaPreview.add(new MejaRestoran(5, "M-05", hariIni, 8, 150000));
        semuaMejaPreview.add(new MejaRestoran(6, "M-01", hariIni.plusDays(1), 2, 55000));
        semuaMejaPreview.add(new MejaRestoran(7, "M-02", hariIni.plusDays(1), 4, 80000));
        semuaMejaPreview.add(new MejaRestoran(8, "M-04", hariIni.plusDays(1), 6, 110000));

        semuaKolamPreview = new ArrayList<>();
        semuaKolamPreview.add(new SesiKolam(1, "Sesi Pagi", hariIni, LocalTime.of(7, 0), LocalTime.of(10, 0), 50000, 25));
        semuaKolamPreview.add(new SesiKolam(2, "Sesi Siang", hariIni, LocalTime.of(11, 0), LocalTime.of(14, 0), 60000, 25));
        semuaKolamPreview.add(new SesiKolam(3, "Sesi Sore", hariIni, LocalTime.of(15, 0), LocalTime.of(18, 0), 75000, 30));
        semuaKolamPreview.add(new SesiKolam(4, "Sesi Pagi", hariIni.plusDays(1), LocalTime.of(7, 0), LocalTime.of(10, 0), 55000, 20));
        semuaKolamPreview.add(new SesiKolam(5, "Sesi Sore", hariIni.plusDays(1), LocalTime.of(15, 0), LocalTime.of(18, 0), 80000, 25));
    }

    public void setDaftarKamar(List<Kamar> daftar) {
        semuaKamarPreview = daftar != null ? new ArrayList<>(daftar) : new ArrayList<>();
        terapkanFilterKamarPreview();
    }

    public void setDaftarMeja(List<MejaRestoran> daftar) {
        semuaMejaPreview = daftar != null ? new ArrayList<>(daftar) : new ArrayList<>();
        terapkanFilterMejaPreview();
    }

    public void setDaftarKolam(List<SesiKolam> daftar) {
        semuaKolamPreview = daftar != null ? new ArrayList<>(daftar) : new ArrayList<>();
        terapkanFilterKolamPreview();
    }

    public void setDaftarRiwayat(List<Reservasi> daftar) {
        daftarRiwayat = daftar != null ? new ArrayList<>(daftar) : new ArrayList<>();
        tampilkanRiwayatKeTabel();
    }

    // ---------- Filter Layanan ----------

    private void filterKamar(boolean validasiPesan) {
        LocalDate checkIn = validasiTanggalInput(txtCheckIn, "Tanggal check-in", validasiPesan);
        LocalDate checkOut = validasiTanggalInput(txtCheckOut, "Tanggal check-out", validasiPesan);
        if (checkIn == null || checkOut == null) {
            kamarTampil.clear();
            modelKamar.setRowCount(0);
            hitungRingkasanKamar();
            renderKamarCards();
            return;
        }
        if (!checkOut.isAfter(checkIn)) {
            if (validasiPesan) {
                peringatan("Tanggal check-out harus setelah tanggal check-in.");
            }
            kamarTampil.clear();
            modelKamar.setRowCount(0);
            hitungRingkasanKamar();
            renderKamarCards();
            return;
        }
        int tamu = bacaSpinnerPositif(spnTamuKamar, "Jumlah tamu", validasiPesan);
        if (tamu <= 0) {
            hitungRingkasanKamar();
            return;
        }

        if (!isModeDatabase()) {
            terapkanFilterKamarPreview();
            return;
        }

        try {
            List<Kamar> tersedia = kamarDAO.getTersedia(checkIn, checkOut);
            kamarTampil.clear();
            modelKamar.setRowCount(0);
            for (Kamar k : tersedia) {
                if (k.getKapasitas() >= tamu) {
                    kamarTampil.add(k);
                    modelKamar.addRow(new Object[]{
                            k.getId(), k.getNomor(), FormatUtil.tanggal(k.getTanggal()),
                            k.getTipe(), k.getKapasitas() + " orang", FormatUtil.rupiah(k.getHarga()), "Tersedia"
                    });
                }
            }
            hitungRingkasanKamar();
            renderKamarCards();
        } catch (SQLException ex) {
            tampilkanErrorDb(ex);
        }
    }

    private void terapkanFilterKamarPreview() {
        LocalDate checkIn = validasiTanggalInput(txtCheckIn, "Tanggal check-in", false);
        LocalDate checkOut = validasiTanggalInput(txtCheckOut, "Tanggal check-out", false);
        int tamu = bacaSpinnerPositif(spnTamuKamar, "Jumlah tamu", false);
        kamarTampil.clear();
        modelKamar.setRowCount(0);
        if (checkIn != null && checkOut != null && checkOut.isAfter(checkIn) && tamu > 0) {
            for (Kamar k : semuaKamarPreview) {
                if (checkIn.equals(k.getTanggal()) && k.getKapasitas() >= tamu) {
                    kamarTampil.add(k);
                    modelKamar.addRow(new Object[]{
                            k.getId(), k.getNomor(), FormatUtil.tanggal(k.getTanggal()),
                            k.getTipe(), k.getKapasitas() + " orang", FormatUtil.rupiah(k.getHarga()), "Tersedia"
                    });
                }
            }
        }
        hitungRingkasanKamar();
        renderKamarCards();
    }

    private void filterMeja(boolean validasiPesan) {
        LocalDate tanggal = validasiTanggalInput(txtTglResto, "Tanggal resto", validasiPesan);
        if (tanggal == null) {
            mejaTampil.clear();
            modelResto.setRowCount(0);
            hitungRingkasanResto();
            renderRestoCards();
            return;
        }
        int tamu = bacaSpinnerPositif(spnTamuResto, "Jumlah orang", validasiPesan);
        if (tamu <= 0) {
            hitungRingkasanResto();
            return;
        }

        if (!isModeDatabase()) {
            terapkanFilterMejaPreview();
            return;
        }

        try {
            LocalTime jam = LocalTime.parse((String) cmbJamResto.getSelectedItem());
            List<MejaRestoran> tersedia = mejaDAO.getTersedia(tanggal, jam);
            mejaTampil.clear();
            modelResto.setRowCount(0);
            for (MejaRestoran m : tersedia) {
                if (m.getKapasitas() >= tamu) {
                    mejaTampil.add(m);
                    modelResto.addRow(new Object[]{
                            m.getId(), m.getNomor(), FormatUtil.tanggal(m.getTanggal()),
                            m.getKapasitas() + " orang", FormatUtil.rupiah(m.getBiaya()), "Tersedia"
                    });
                }
            }
            hitungRingkasanResto();
            renderRestoCards();
        } catch (SQLException ex) {
            tampilkanErrorDb(ex);
        }
    }

    private void terapkanFilterMejaPreview() {
        LocalDate tanggal = validasiTanggalInput(txtTglResto, "Tanggal resto", false);
        int tamu = bacaSpinnerPositif(spnTamuResto, "Jumlah orang", false);
        mejaTampil.clear();
        modelResto.setRowCount(0);
        if (tanggal != null && tamu > 0) {
            for (MejaRestoran m : semuaMejaPreview) {
                if (tanggal.equals(m.getTanggal()) && m.getKapasitas() >= tamu) {
                    mejaTampil.add(m);
                    modelResto.addRow(new Object[]{
                            m.getId(), m.getNomor(), FormatUtil.tanggal(m.getTanggal()),
                            m.getKapasitas() + " orang", FormatUtil.rupiah(m.getBiaya()), "Tersedia"
                    });
                }
            }
        }
        hitungRingkasanResto();
        renderRestoCards();
    }

    private void filterKolam(boolean validasiPesan) {
        LocalDate tanggal = validasiTanggalInput(txtTglKolam, "Tanggal kolam", validasiPesan);
        if (tanggal == null) {
            kolamTampil.clear();
            kuotaKolamTampil.clear();
            modelKolam.setRowCount(0);
            hitungRingkasanKolam();
            renderKolamCards();
            return;
        }
        int tamu = bacaSpinnerPositif(spnTamuKolam, "Jumlah orang", validasiPesan);
        if (tamu <= 0) {
            hitungRingkasanKolam();
            return;
        }

        if (!isModeDatabase()) {
            terapkanFilterKolamPreview();
            return;
        }

        try {
            List<SesiKolam> semua = kolamDAO.getByTanggal(tanggal);
            kolamTampil.clear();
            kuotaKolamTampil.clear();
            modelKolam.setRowCount(0);
            for (SesiKolam s : semua) {
                int sisaKuota = kolamDAO.getSisaKuota(s.getId(), tanggal);
                if (sisaKuota >= tamu) {
                    kolamTampil.add(s);
                    kuotaKolamTampil.add(sisaKuota);
                    modelKolam.addRow(new Object[]{
                            s.getId(), s.getNama(), FormatUtil.tanggal(s.getTanggal()),
                            s.getJamMulai(), s.getJamSelesai(),
                            sisaKuota + " orang", FormatUtil.rupiah(s.getHarga())
                    });
                }
            }
            hitungRingkasanKolam();
            renderKolamCards();
        } catch (SQLException ex) {
            tampilkanErrorDb(ex);
        }
    }

    private void terapkanFilterKolamPreview() {
        LocalDate tanggal = validasiTanggalInput(txtTglKolam, "Tanggal kolam", false);
        int tamu = bacaSpinnerPositif(spnTamuKolam, "Jumlah orang", false);
        kolamTampil.clear();
        kuotaKolamTampil.clear();
        modelKolam.setRowCount(0);
        if (tanggal != null && tamu > 0) {
            for (SesiKolam s : semuaKolamPreview) {
                if (tanggal.equals(s.getTanggal()) && s.getKuota() >= tamu) {
                    kolamTampil.add(s);
                    kuotaKolamTampil.add(s.getKuota());
                    modelKolam.addRow(new Object[]{
                            s.getId(), s.getNama(), FormatUtil.tanggal(s.getTanggal()),
                            s.getJamMulai(), s.getJamSelesai(),
                            s.getKuota() + " orang", FormatUtil.rupiah(s.getHarga())
                    });
                }
            }
        }
        hitungRingkasanKolam();
        renderKolamCards();
    }

    // ---------- Kalkulasi Otomatis (Dasar + Add-On - Diskon Member 15%) ----------

    private Kamar getKamarTerpilih() {
        int row = tblKamar.getSelectedRow();
        return row < 0 || row >= kamarTampil.size() ? null : kamarTampil.get(row);
    }

    private MejaRestoran getMejaTerpilih() {
        int row = tblResto.getSelectedRow();
        return row < 0 || row >= mejaTampil.size() ? null : mejaTampil.get(row);
    }

    private SesiKolam getKolamTerpilih() {
        int row = tblKolam.getSelectedRow();
        return row < 0 || row >= kolamTampil.size() ? null : kolamTampil.get(row);
    }

    private ReservasiKamar buatReservasiKamar(boolean validasiKetat) {
        Kamar kamar = getKamarTerpilih();
        if (kamar == null) {
            if (validasiKetat) peringatan("Pilih kamar dari tabel terlebih dahulu.");
            return null;
        }

        LocalDate checkIn = validasiTanggalInput(txtCheckIn, "Tanggal check-in", validasiKetat);
        LocalDate checkOut = validasiTanggalInput(txtCheckOut, "Tanggal check-out", validasiKetat);
        if (checkIn == null || checkOut == null) return null;
        if (!checkOut.isAfter(checkIn)) {
            if (validasiKetat) peringatan("Tanggal check-out harus setelah tanggal check-in.");
            return null;
        }

        int tamu = bacaSpinnerPositif(spnTamuKamar, "Jumlah tamu", validasiKetat);
        if (tamu <= 0) return null;
        if (validasiKetat && tamu > kamar.getKapasitas()) {
            peringatan("Jumlah tamu melebihi kapasitas kamar (" + kamar.getKapasitas() + " orang).");
            return null;
        }

        ReservasiKamar r = new ReservasiKamar(currentUser, kamar.getId(), checkIn, checkOut, tamu, kamar.getHarga());
        if (chkExtraBed.isSelected()) {
            int jmlBed = bacaSpinnerPositif(spnExtraBed, "Jumlah Extra Bed", validasiKetat);
            if (jmlBed <= 0) return null;
            r.tambahAddOn(AddOnItem.extraBed(jmlBed));
        }
        if (chkSarapan.isSelected()) {
            int jmlSarapan = bacaSpinnerPositif(spnSarapan, "Jumlah Sarapan", validasiKetat);
            if (jmlSarapan <= 0) return null;
            r.tambahAddOn(AddOnItem.sarapan(jmlSarapan));
        }
        r.pilihMetodeBayar((MetodeBayar) cmbMetodeKamar.getSelectedItem());
        return r;
    }

    private ReservasiResto buatReservasiResto(boolean validasiKetat) {
        MejaRestoran meja = getMejaTerpilih();
        if (meja == null) {
            if (validasiKetat) peringatan("Pilih meja restoran dari tabel terlebih dahulu.");
            return null;
        }

        LocalDate tanggal = validasiTanggalInput(txtTglResto, "Tanggal reservasi resto", validasiKetat);
        if (tanggal == null) return null;

        int tamu = bacaSpinnerPositif(spnTamuResto, "Jumlah orang", validasiKetat);
        if (tamu <= 0) return null;
        if (validasiKetat && tamu > meja.getKapasitas()) {
            peringatan("Jumlah orang melebihi kapasitas meja (" + meja.getKapasitas() + " orang).");
            return null;
        }

        LocalTime jam = LocalTime.parse((String) cmbJamResto.getSelectedItem());
        ReservasiResto r = new ReservasiResto(currentUser, meja.getId(), tanggal, jam, tamu, meja.getBiaya());
        r.pilihMetodeBayar((MetodeBayar) cmbMetodeResto.getSelectedItem());
        return r;
    }

    private ReservasiKolam buatReservasiKolam(boolean validasiKetat) {
        int row = tblKolam.getSelectedRow();
        SesiKolam sesi = getKolamTerpilih();
        if (sesi == null) {
            if (validasiKetat) peringatan("Pilih sesi kolam dari tabel terlebih dahulu.");
            return null;
        }

        LocalDate tanggal = validasiTanggalInput(txtTglKolam, "Tanggal kunjungan kolam", validasiKetat);
        if (tanggal == null) return null;

        int tamu = bacaSpinnerPositif(spnTamuKolam, "Jumlah orang", validasiKetat);
        if (tamu <= 0) return null;
        int sisaKuota = row >= 0 && row < kuotaKolamTampil.size() ? kuotaKolamTampil.get(row) : sesi.getKuota();
        if (validasiKetat && tamu > sisaKuota) {
            peringatan("Jumlah orang melebihi sisa kuota sesi (" + sisaKuota + " orang).");
            return null;
        }

        ReservasiKolam r = new ReservasiKolam(currentUser, sesi.getId(), tanggal, tamu, sesi.getHarga());
        if (chkHanduk.isSelected()) {
            int jmlHanduk = bacaSpinnerPositif(spnHanduk, "Jumlah Sewa Handuk", validasiKetat);
            if (jmlHanduk <= 0) return null;
            r.tambahAddOn(AddOnItem.handuk(jmlHanduk));
        }
        r.pilihMetodeBayar((MetodeBayar) cmbMetodeKolam.getSelectedItem());
        return r;
    }

    private void hitungRingkasanKamar() {
        Kamar kamar = getKamarTerpilih();
        ReservasiKamar r = buatReservasiKamar(false);
        if (kamar == null || r == null) {
            lblPilihanKamar.setText(kamar == null ? "Belum ada kamar dipilih" : kamar.toString());
            perbaruiLabelHarga(null, lblDasarKamar, lblAddOnKamar, lblDiskonKamar, lblTotalKamar);
            return;
        }
        long malam = ChronoUnit.DAYS.between(r.getTanggalMulai(), r.getTanggalSelesai());
        lblPilihanKamar.setText("Kamar " + kamar + " (" + malam + " malam)");
        perbaruiLabelHarga(r, lblDasarKamar, lblAddOnKamar, lblDiskonKamar, lblTotalKamar);
    }

    private void hitungRingkasanResto() {
        MejaRestoran meja = getMejaTerpilih();
        ReservasiResto r = buatReservasiResto(false);
        if (meja == null || r == null) {
            lblPilihanResto.setText(meja == null ? "Belum ada meja dipilih" : "Meja " + meja);
            perbaruiLabelHarga(null, lblDasarResto, lblAddOnResto, lblDiskonResto, lblTotalResto);
            return;
        }
        lblPilihanResto.setText("Meja " + meja + " @ " + r.getJam());
        perbaruiLabelHarga(r, lblDasarResto, lblAddOnResto, lblDiskonResto, lblTotalResto);
    }

    private void hitungRingkasanKolam() {
        SesiKolam sesi = getKolamTerpilih();
        ReservasiKolam r = buatReservasiKolam(false);
        if (sesi == null || r == null) {
            lblPilihanKolam.setText(sesi == null ? "Belum ada sesi dipilih" : sesi.getNama());
            perbaruiLabelHarga(null, lblDasarKolam, lblAddOnKolam, lblDiskonKolam, lblTotalKolam);
            return;
        }
        lblPilihanKolam.setText(sesi.getNama() + " (" + r.getJumlahOrang() + " orang)");
        perbaruiLabelHarga(r, lblDasarKolam, lblAddOnKolam, lblDiskonKolam, lblTotalKolam);
    }

    private void hitungUlangSemua() {
        hitungRingkasanKamar();
        hitungRingkasanResto();
        hitungRingkasanKolam();
    }

    private void perbaruiLabelHarga(Reservasi r, JLabel lblDasar, JLabel lblAddOn, JLabel lblDiskon, JLabel lblTotal) {
        if (r == null) {
            lblDasar.setText(FormatUtil.rupiah(0));
            lblAddOn.setText(FormatUtil.rupiah(0));
            lblDiskon.setText(FormatUtil.rupiah(0));
            lblDiskon.setForeground(UiTheme.TEXT_MUTED);
            lblTotal.setText(FormatUtil.rupiah(0));
            return;
        }
        double dasar = r.hitungHargaDasar();
        double addOn = r.hitungSubtotal() - dasar;
        double diskon = r.hitungDiskon();
        lblDasar.setText(FormatUtil.rupiah(dasar));
        lblAddOn.setText(FormatUtil.rupiah(addOn));
        lblDiskon.setText(diskon > 0 ? "- " + FormatUtil.rupiah(diskon) : FormatUtil.rupiah(0));
        lblDiskon.setForeground(diskon > 0 ? UiTheme.SUCCESS : UiTheme.TEXT_MUTED);
        lblTotal.setText(FormatUtil.rupiah(r.hitungTotal()));
    }

    // ---------- Submit Pemesanan (Jalur QR 2 Menit & Bayar Check-In) ----------

    private void prosesPesan(Reservasi r, String namaPilihan) {
        if (r == null) return;

        String infoJalur = r.getMetode() == MetodeBayar.QR
                ? "QRIS (batas waktu pembayaran 2 menit)"
                : "Bayar di Tempat saat Check-In";

        StringBuilder pesan = new StringBuilder();
        pesan.append("Konfirmasi Pemesanan ").append(r.getJenis()).append("\n")
                .append("Layanan : ").append(namaPilihan).append("\n")
                .append("Tanggal : ").append(FormatUtil.tanggal(r.getTanggalMulai()));
        if (!r.getTanggalMulai().equals(r.getTanggalSelesai())) {
            pesan.append(" - ").append(FormatUtil.tanggal(r.getTanggalSelesai()));
        }
        if (r.getJam() != null) {
            pesan.append(" ").append(r.getJam());
        }
        if (!r.getAddOns().isEmpty()) {
            pesan.append("\nAdd-On  : ");
            for (int i = 0; i < r.getAddOns().size(); i++) {
                AddOnItem a = r.getAddOns().get(i);
                if (i > 0) pesan.append(", ");
                pesan.append(a.getNama()).append(" x").append(a.getJumlah());
            }
        }
        pesan.append("\nMetode  : ").append(infoJalur)
                .append("\nTotal   : ").append(FormatUtil.rupiah(r.hitungTotal()));

        int ok = JOptionPane.showConfirmDialog(this, pesan.toString(),
                "Konfirmasi Reservasi", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;

        try {
            if (isModeDatabase()) {
                reservasiDAO.simpan(r);
                muatRiwayat();
                segarkanKetersediaanTab(r.getJenis());
            } else {
                daftarRiwayat.add(0, r);
                tampilkanRiwayatKeTabel();
            }

            if (r.getMetode() == MetodeBayar.QR) {
                QRPaymentDialog qrDialog = new QRPaymentDialog(
                        this, r, isModeDatabase() ? reservasiDAO : null, this::muatRiwayat);
                qrDialog.setVisible(true);
                if (qrDialog.isPembayaranTerkonfirmasi()) {
                    new BookingPassDialog(this, r).setVisible(true);
                }
            } else {
                new BookingPassDialog(this, r).setVisible(true);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Reservasi gagal disimpan:\n" + ex.getMessage(),
                    "Pemesanan Gagal",
                    JOptionPane.ERROR_MESSAGE);
            segarkanKetersediaanTab(r.getJenis());
        }
    }

    private void segarkanKetersediaanTab(String jenis) {
        if ("KAMAR".equals(jenis)) filterKamar(false);
        else if ("RESTO".equals(jenis)) filterMeja(false);
        else if ("KOLAM".equals(jenis)) filterKolam(false);
    }

    // ---------- Riwayat & Aksi Customer ----------

    private void muatRiwayat() {
        if (isModeDatabase()) {
            try {
                reservasiDAO.expireKadaluarsa();
                daftarRiwayat = reservasiDAO.findByCustomer(currentUser.getId());
            } catch (SQLException ex) {
                tampilkanErrorDb(ex);
                return;
            }
        }
        tampilkanRiwayatKeTabel();
        perbaruiTombolRiwayat();
    }

    private void tampilkanRiwayatKeTabel() {
        String filterJenis = (String) cmbFilterJenis.getSelectedItem();
        String filterStatus = (String) cmbFilterStatus.getSelectedItem();
        riwayatTampil.clear();
        modelRiwayat.setRowCount(0);

        for (Reservasi r : daftarRiwayat) {
            boolean cocokJenis = "Semua".equals(filterJenis) || r.getJenis().equals(filterJenis);
            boolean cocokStatus = "Semua".equals(filterStatus) || r.getStatus().name().equals(filterStatus);
            if (!cocokJenis || !cocokStatus) continue;

            riwayatTampil.add(r);
            modelRiwayat.addRow(new Object[]{
                    r.getKodeBooking(),
                    r.getJenis(),
                    formatNamaLayanan(r),
                    formatTanggalRiwayat(r),
                    FormatUtil.rupiah(r.hitungTotal()),
                    r.getMetode(),
                    r.getStatus(),
                    r.getStatusBayar()
            });
        }
    }

    private String formatNamaLayanan(Reservasi r) {
        switch (r.getJenis()) {
            case "KAMAR":
                return namaKamarMap.getOrDefault(r.getIdLayanan(), "Kamar #" + r.getIdLayanan());
            case "RESTO":
                return namaMejaMap.getOrDefault(r.getIdLayanan(), "Meja #" + r.getIdLayanan());
            default:
                return namaKolamMap.getOrDefault(r.getIdLayanan(), "Sesi #" + r.getIdLayanan());
        }
    }

    private String formatTanggalRiwayat(Reservasi r) {
        if ("KAMAR".equals(r.getJenis()) && !r.getTanggalMulai().equals(r.getTanggalSelesai())) {
            return FormatUtil.tanggal(r.getTanggalMulai()) + " - " + FormatUtil.tanggal(r.getTanggalSelesai());
        }
        if ("RESTO".equals(r.getJenis()) && r.getJam() != null) {
            return FormatUtil.tanggal(r.getTanggalMulai()) + " " + r.getJam();
        }
        return FormatUtil.tanggal(r.getTanggalMulai());
    }

    private void bukaBookingPassRiwayat() {
        Reservasi r = getRiwayatTerpilih();
        if (r != null) {
            new BookingPassDialog(this, r).setVisible(true);
        } else {
            peringatan("Pilih reservasi pada tabel riwayat terlebih dahulu.");
        }
    }

    private Reservasi getRiwayatTerpilih() {
        int row = tblRiwayat.getSelectedRow();
        return row < 0 || row >= riwayatTampil.size() ? null : riwayatTampil.get(row);
    }

    private void perbaruiTombolRiwayat() {
        Reservasi r = getRiwayatTerpilih();
        boolean ada = r != null;
        btnLihatBukti.setEnabled(ada);
        btnBayarQR.setEnabled(ada && r.getMetode() == MetodeBayar.QR
                && r.getStatus() == StatusReservasi.MENUNGGU
                && r.getStatusBayar() == StatusPembayaran.BELUM_BAYAR);
        btnBatalkan.setEnabled(ada && (r.getStatus() == StatusReservasi.MENUNGGU
                || r.getStatus() == StatusReservasi.DIKONFIRMASI));
    }

    private void bukaPembayaranQR() {
        Reservasi r = getRiwayatTerpilih();
        if (r == null) {
            peringatan("Pilih reservasi pada tabel riwayat terlebih dahulu.");
            return;
        }
        if (r.getMetode() != MetodeBayar.QR || r.getStatus() != StatusReservasi.MENUNGGU
                || r.getStatusBayar() != StatusPembayaran.BELUM_BAYAR) {
            peringatan("Pembayaran QR hanya tersedia untuk reservasi QR berstatus MENUNGGU dan BELUM_BAYAR.");
            return;
        }
        QRPaymentDialog qrDialog = new QRPaymentDialog(
                this, r, isModeDatabase() ? reservasiDAO : null, this::muatRiwayat);
        qrDialog.setVisible(true);
        if (qrDialog.isPembayaranTerkonfirmasi()) {
            new BookingPassDialog(this, r).setVisible(true);
        }
    }

    private void batalkanReservasi() {
        Reservasi r = getRiwayatTerpilih();
        if (r == null) {
            peringatan("Pilih reservasi pada tabel riwayat terlebih dahulu.");
            return;
        }
        if (r.getStatus() != StatusReservasi.MENUNGGU && r.getStatus() != StatusReservasi.DIKONFIRMASI) {
            peringatan("Hanya reservasi berstatus MENUNGGU atau DIKONFIRMASI yang dapat dibatalkan.");
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
                "Batalkan reservasi " + r.getKodeBooking() + "?",
                "Konfirmasi Pembatalan", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;

        try {
            if (isModeDatabase()) {
                if (!reservasiDAO.batal(r.getId())) {
                    peringatan("Reservasi gagal dibatalkan (status mungkin sudah berubah).");
                }
                muatRiwayat();
                segarkanKetersediaanTab(r.getJenis());
            } else {
                r.setStatus(StatusReservasi.BATAL);
                tampilkanRiwayatKeTabel();
            }
        } catch (SQLException ex) {
            tampilkanErrorDb(ex);
        }
    }

    private void upgradeKeMember() {
        if ("MEMBER".equals(currentUser.getRole())) return;

        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Upgrade akun ke MEMBER untuk mendapatkan diskon 15% pada setiap reservasi?",
                "Upgrade Member",
                JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) return;

        if (!isModeDatabase()) {
            peringatan("Upgrade member hanya tersedia untuk akun yang login melalui database.");
            return;
        }

        try {
            if (userDAO.upgradeMember(currentUser.getId())) {
                currentUser = new CustomerMember(
                        currentUser.getId(),
                        currentUser.getUsername(),
                        currentUser.getNama(),
                        currentUser.getNoHp()
                );
                perbaruiHeaderProfil();
                hitungUlangSemua();
                JOptionPane.showMessageDialog(this,
                        "Selamat! Akun Anda kini berstatus MEMBER dengan diskon 15%.",
                        "Upgrade Berhasil",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException ex) {
            tampilkanErrorDb(ex);
        }
    }

    // ---------- Listeners & Helpers ----------

    private void initListeners() {
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                hentikanCleanupThread();
            }
        });

        btnLogout.addActionListener(e -> {
            hentikanCleanupThread();
            new LoginFrame().setVisible(true);
            dispose();
        });
        btnUpgradeMember.addActionListener(e -> upgradeKeMember());
        btnProfil.addActionListener(e -> new ProfileDialog(this, currentUser, userDAO, this::perbaruiHeaderProfil).setVisible(true));

        tabPane.addChangeListener(e -> {
            int idx = tabPane.getSelectedIndex();
            updateActiveNav(idx);
            if (idx == 3) {
                muatRiwayat();
            }
        });

        // Kamar listeners (filter otomatis)
        tblKamar.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                hitungRingkasanKamar();
                renderKamarCards();
            }
        });
        chkExtraBed.addActionListener(e -> {
            spnExtraBed.setEnabled(chkExtraBed.isSelected());
            hitungRingkasanKamar();
        });
        chkSarapan.addActionListener(e -> {
            spnSarapan.setEnabled(chkSarapan.isSelected());
            hitungRingkasanKamar();
        });
        spnExtraBed.addChangeListener(e -> hitungRingkasanKamar());
        spnSarapan.addChangeListener(e -> hitungRingkasanKamar());
        spnTamuKamar.addChangeListener(e -> filterKamar(false));
        cmbMetodeKamar.addActionListener(e -> hitungRingkasanKamar());
        BooleanSupplier tanggalKamarLengkap = () ->
                isTanggalLengkap(txtCheckIn) && isTanggalLengkap(txtCheckOut);
        pasangListenerFilterTanggal(txtCheckIn, tanggalKamarLengkap,
                () -> filterKamar(false), () -> filterKamar(true), this::hitungRingkasanKamar);
        pasangListenerFilterTanggal(txtCheckOut, tanggalKamarLengkap,
                () -> filterKamar(false), () -> filterKamar(true), this::hitungRingkasanKamar);
        btnPesanKamar.addActionListener(e -> {
            Kamar k = getKamarTerpilih();
            prosesPesan(buatReservasiKamar(true), k != null ? k.toString() : "-");
        });

        // Resto listeners (filter otomatis)
        tblResto.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                hitungRingkasanResto();
                renderRestoCards();
            }
        });
        spnTamuResto.addChangeListener(e -> filterMeja(false));
        cmbJamResto.addActionListener(e -> filterMeja(false));
        cmbMetodeResto.addActionListener(e -> hitungRingkasanResto());
        pasangListenerFilterTanggal(txtTglResto, () -> isTanggalLengkap(txtTglResto),
                () -> filterMeja(false), () -> filterMeja(true), this::hitungRingkasanResto);
        btnPesanResto.addActionListener(e -> {
            MejaRestoran m = getMejaTerpilih();
            prosesPesan(buatReservasiResto(true), m != null ? m.toString() : "-");
        });

        // Kolam listeners (filter otomatis)
        tblKolam.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                hitungRingkasanKolam();
                renderKolamCards();
            }
        });
        chkHanduk.addActionListener(e -> {
            spnHanduk.setEnabled(chkHanduk.isSelected());
            hitungRingkasanKolam();
        });
        spnHanduk.addChangeListener(e -> hitungRingkasanKolam());
        spnTamuKolam.addChangeListener(e -> filterKolam(false));
        cmbMetodeKolam.addActionListener(e -> hitungRingkasanKolam());
        pasangListenerFilterTanggal(txtTglKolam, () -> isTanggalLengkap(txtTglKolam),
                () -> filterKolam(false), () -> filterKolam(true), this::hitungRingkasanKolam);
        btnPesanKolam.addActionListener(e -> {
            SesiKolam s = getKolamTerpilih();
            prosesPesan(buatReservasiKolam(true), s != null ? s.toString() : "-");
        });

        // Riwayat listeners
        cmbFilterJenis.addActionListener(e -> {
            tampilkanRiwayatKeTabel();
            perbaruiTombolRiwayat();
        });
        cmbFilterStatus.addActionListener(e -> {
            tampilkanRiwayatKeTabel();
            perbaruiTombolRiwayat();
        });
        tblRiwayat.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) perbaruiTombolRiwayat();
        });
        tblRiwayat.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tblRiwayat.getSelectedRow() >= 0) {
                    bukaBookingPassRiwayat();
                }
            }
        });
        btnRefreshRiwayat.addActionListener(e -> {
            muatPetaNamaLayanan();
            muatRiwayat();
        });
        btnLihatBukti.addActionListener(e -> bukaBookingPassRiwayat());
        btnBayarQR.addActionListener(e -> bukaPembayaranQR());
        btnBatalkan.addActionListener(e -> batalkanReservasi());
    }

    private boolean isTanggalLengkap(JTextField field) {
        return field.getText().trim().length() == 10;
    }

    private void pasangListenerFilterTanggal(
            JTextField field,
            BooleanSupplier siapFilter,
            Runnable autoFilter,
            Runnable submitFilter,
            Runnable recalc
    ) {
        field.addActionListener(e -> submitFilter.run());
        pasangListenerTeks(field, () -> {
            if (siapFilter.getAsBoolean()) {
                autoFilter.run();
            } else {
                recalc.run();
            }
        });
    }

    private void pasangListenerTeks(JTextField field, Runnable aksi) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { aksi.run(); }
            @Override public void removeUpdate(DocumentEvent e) { aksi.run(); }
            @Override public void changedUpdate(DocumentEvent e) { aksi.run(); }
        });
    }

    private LocalDate validasiTanggalInput(JTextField field, String labelTanggal, boolean validasiKetat) {
        String teks = field.getText() == null ? "" : field.getText().trim();
        if (teks.isEmpty()) {
            if (validasiKetat) peringatan(labelTanggal + " tidak boleh kosong (format YYYY-MM-DD).");
            return null;
        }
        LocalDate tgl = parseTanggal(teks);
        if (tgl == null) {
            if (validasiKetat) peringatan("Format " + labelTanggal + " tidak valid. Gunakan YYYY-MM-DD.");
            return null;
        }
        if (tgl.isBefore(LocalDate.now())) {
            if (validasiKetat) peringatan(labelTanggal + " tidak boleh tanggal lampau.");
            return null;
        }
        return tgl;
    }

    private int bacaSpinnerPositif(JSpinner spinner, String namaField, boolean validasiKetat) {
        try {
            spinner.commitEdit();
        } catch (ParseException ex) {
            if (validasiKetat) peringatan(namaField + " tidak boleh kosong atau bukan angka.");
            return -1;
        }
        Object val = spinner.getValue();
        int angka = val instanceof Number ? ((Number) val).intValue() : -1;
        if (angka <= 0) {
            if (validasiKetat) peringatan(namaField + " harus lebih dari 0.");
            return -1;
        }
        return angka;
    }

    private LocalDate parseTanggal(String teks) {
        try {
            return LocalDate.parse(teks.trim());
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    private void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Validasi", JOptionPane.WARNING_MESSAGE);
    }

    private void tampilkanErrorDb(SQLException ex) {
        JOptionPane.showMessageDialog(this,
                "Gagal mengakses database:\n" + ex.getMessage(),
                "Kesalahan Database",
                JOptionPane.ERROR_MESSAGE);
    }

    public User getCurrentUser() { return currentUser; }
    public JTabbedPane getTabPane() { return tabPane; }
    public DefaultTableModel getModelKamar() { return modelKamar; }
    public DefaultTableModel getModelResto() { return modelResto; }
    public DefaultTableModel getModelKolam() { return modelKolam; }
    public DefaultTableModel getModelRiwayat() { return modelRiwayat; }

    public static void main(String[] args) {
        UiTheme.installLookAndFeel();
        SwingUtilities.invokeLater(() -> new CustomerDashboardFrame().setVisible(true));
    }
}
