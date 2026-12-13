package view;

import DAO.UserDAO;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import model.*;
import util.FormatUtil;

/**
 * Dashboard utama customer Roomify dengan form pemesanan
 * Kamar, Resto, Kolam (beserta Add-On dan kalkulasi otomatis), serta Riwayat.
 */
public class CustomerDashboardFrame extends JFrame {
    private final UserDAO userDAO = new UserDAO();
    private User currentUser;

    // Data master & tampilan (siap diisi dari DAO pada integrasi Hari 3)
    private List<Kamar> semuaKamar = new ArrayList<>();
    private List<Kamar> kamarTampil = new ArrayList<>();
    private List<MejaRestoran> semuaMeja = new ArrayList<>();
    private List<MejaRestoran> mejaTampil = new ArrayList<>();
    private List<SesiKolam> semuaKolam = new ArrayList<>();
    private List<SesiKolam> kolamTampil = new ArrayList<>();
    private List<Reservasi> daftarRiwayat = new ArrayList<>();
    private List<Reservasi> riwayatTampil = new ArrayList<>();

    // Header
    private JLabel lblUserInfo;
    private JLabel lblRoleBadge;
    private JButton btnUpgradeMember;
    private JButton btnLogout;

    // Tab utama
    private JTabbedPane tabPane;

    // Tab Kamar
    private JTextField txtCheckIn;
    private JTextField txtCheckOut;
    private JSpinner spnTamuKamar;
    private JButton btnCekKamar;
    private JTable tblKamar;
    private DefaultTableModel modelKamar;
    private JLabel lblPilihanKamar;
    private JCheckBox chkExtraBed;
    private JSpinner spnExtraBed;
    private JCheckBox chkSarapan;
    private JSpinner spnSarapan;
    private JComboBox<MetodeBayar> cmbMetodeKamar;
    private JLabel lblSubtotalKamar;
    private JLabel lblDiskonKamar;
    private JLabel lblTotalKamar;
    private JButton btnPesanKamar;

    // Tab Resto
    private JTextField txtTglResto;
    private JComboBox<String> cmbJamResto;
    private JSpinner spnTamuResto;
    private JButton btnCekMeja;
    private JTable tblResto;
    private DefaultTableModel modelResto;
    private JLabel lblPilihanResto;
    private JComboBox<MetodeBayar> cmbMetodeResto;
    private JLabel lblSubtotalResto;
    private JLabel lblDiskonResto;
    private JLabel lblTotalResto;
    private JButton btnPesanResto;

    // Tab Kolam
    private JTextField txtTglKolam;
    private JSpinner spnTamuKolam;
    private JButton btnCekKolam;
    private JTable tblKolam;
    private DefaultTableModel modelKolam;
    private JLabel lblPilihanKolam;
    private JCheckBox chkHanduk;
    private JSpinner spnHanduk;
    private JComboBox<MetodeBayar> cmbMetodeKolam;
    private JLabel lblSubtotalKolam;
    private JLabel lblDiskonKolam;
    private JLabel lblTotalKolam;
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
        setSize(1080, 680);
        setMinimumSize(new Dimension(920, 600));
        setLocationRelativeTo(null);

        initComponents();
        muatDataAwal();
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.BG_LIGHT);

        root.add(createHeaderPanel(), BorderLayout.NORTH);

        tabPane = new JTabbedPane();
        tabPane.setFont(UiTheme.FONT_BODY_BOLD);
        tabPane.setBackground(Color.WHITE);
        tabPane.setBorder(BorderFactory.createEmptyBorder(10, 14, 14, 14));

        tabPane.addTab("Kamar", createKamarTab());
        tabPane.addTab("Resto", createRestoTab());
        tabPane.addTab("Kolam", createKolamTab());
        tabPane.addTab("Riwayat", createRiwayatTab());

        root.add(tabPane, BorderLayout.CENTER);
        setContentPane(root);
        initListeners();
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(UiTheme.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(14, 22, 14, 22));

        JPanel brandBox = new JPanel();
        brandBox.setLayout(new BoxLayout(brandBox, BoxLayout.Y_AXIS));
        brandBox.setOpaque(false);

        JLabel lblBrand = new JLabel("ROOMIFY");
        lblBrand.setFont(UiTheme.FONT_BRAND);
        lblBrand.setForeground(UiTheme.ACCENT);

        JLabel lblSubtitle = new JLabel("Dashboard Layanan & Reservasi Customer");
        lblSubtitle.setFont(UiTheme.FONT_SMALL);
        lblSubtitle.setForeground(new Color(203, 213, 225));

        brandBox.add(lblBrand);
        brandBox.add(lblSubtitle);

        JPanel rightBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        rightBox.setOpaque(false);

        lblUserInfo = new JLabel(currentUser.getNama() + " (@" + currentUser.getUsername() + ")");
        lblUserInfo.setFont(UiTheme.FONT_BODY_BOLD);
        lblUserInfo.setForeground(Color.WHITE);

        lblRoleBadge = new JLabel();
        lblRoleBadge.setFont(UiTheme.FONT_SMALL);
        lblRoleBadge.setOpaque(true);
        lblRoleBadge.setForeground(Color.WHITE);
        lblRoleBadge.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        btnUpgradeMember = UiTheme.createAccentButton("Upgrade Member");
        btnLogout = UiTheme.createSecondaryButton("Keluar");

        perbaruiHeaderRole();

        rightBox.add(lblUserInfo);
        rightBox.add(lblRoleBadge);
        rightBox.add(btnUpgradeMember);
        rightBox.add(btnLogout);

        header.add(brandBox, BorderLayout.WEST);
        header.add(rightBox, BorderLayout.EAST);
        return header;
    }

    private void perbaruiHeaderRole() {
        boolean isMember = "MEMBER".equals(currentUser.getRole());
        lblRoleBadge.setText(isMember ? "MEMBER (Diskon 15%)" : "REGULER");
        lblRoleBadge.setBackground(isMember ? UiTheme.ACCENT : new Color(51, 65, 85));
        btnUpgradeMember.setVisible(!isMember);
    }

    private JPanel createKamarTab() {
        JPanel panel = new JPanel(new BorderLayout(14, 14));
        panel.setBackground(UiTheme.BG_LIGHT);
        panel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel filterBar = createFilterBar();
        txtCheckIn = createDateField(LocalDate.now());
        txtCheckOut = createDateField(LocalDate.now().plusDays(1));
        spnTamuKamar = new JSpinner(new SpinnerNumberModel(2, 1, 10, 1));
        btnCekKamar = UiTheme.createPrimaryButton("Cek Ketersediaan");

        filterBar.add(createLabeledInput("Check-in (YYYY-MM-DD)", txtCheckIn));
        filterBar.add(createLabeledInput("Check-out (YYYY-MM-DD)", txtCheckOut));
        filterBar.add(createLabeledInput("Jumlah Tamu", spnTamuKamar));
        filterBar.add(btnCekKamar);
        panel.add(filterBar, BorderLayout.NORTH);

        modelKamar = createReadOnlyTableModel("ID", "No. Kamar", "Tipe", "Kapasitas", "Harga / Malam", "Status");
        tblKamar = new JTable(modelKamar);
        UiTheme.styleTable(tblKamar);
        panel.add(wrapTableCard("Daftar Kamar Tersedia", tblKamar), BorderLayout.CENTER);

        JPanel addOnPanel = new JPanel();
        addOnPanel.setLayout(new BoxLayout(addOnPanel, BoxLayout.Y_AXIS));
        addOnPanel.setBackground(UiTheme.CARD_BG);
        addOnPanel.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));

        chkExtraBed = new JCheckBox("Extra Bed (" + FormatUtil.rupiah(150000) + ")");
        chkExtraBed.setBackground(UiTheme.CARD_BG);
        chkExtraBed.setFont(UiTheme.FONT_SMALL);
        spnExtraBed = new JSpinner(new SpinnerNumberModel(1, 1, 5, 1));
        spnExtraBed.setEnabled(false);

        chkSarapan = new JCheckBox("Sarapan (" + FormatUtil.rupiah(75000) + ")");
        chkSarapan.setBackground(UiTheme.CARD_BG);
        chkSarapan.setFont(UiTheme.FONT_SMALL);
        spnSarapan = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));
        spnSarapan.setEnabled(false);

        addOnPanel.add(createAddOnRow(chkExtraBed, spnExtraBed));
        addOnPanel.add(Box.createVerticalStrut(6));
        addOnPanel.add(createAddOnRow(chkSarapan, spnSarapan));

        lblPilihanKamar = new JLabel("Belum ada kamar dipilih");
        cmbMetodeKamar = new JComboBox<>(MetodeBayar.values());
        lblSubtotalKamar = new JLabel(FormatUtil.rupiah(0));
        lblDiskonKamar = new JLabel(FormatUtil.rupiah(0));
        lblTotalKamar = new JLabel(FormatUtil.rupiah(0));
        btnPesanKamar = UiTheme.createAccentButton("Pesan Kamar");

        panel.add(createOrderSummaryCard(
                "Ringkasan Reservasi Kamar",
                lblPilihanKamar,
                addOnPanel,
                cmbMetodeKamar,
                lblSubtotalKamar,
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
        cmbJamResto.setFont(UiTheme.FONT_BODY);
        spnTamuResto = new JSpinner(new SpinnerNumberModel(2, 1, 12, 1));
        btnCekMeja = UiTheme.createPrimaryButton("Cek Meja");

        filterBar.add(createLabeledInput("Tanggal (YYYY-MM-DD)", txtTglResto));
        filterBar.add(createLabeledInput("Jam Kedatangan", cmbJamResto));
        filterBar.add(createLabeledInput("Jumlah Orang", spnTamuResto));
        filterBar.add(btnCekMeja);
        panel.add(filterBar, BorderLayout.NORTH);

        modelResto = createReadOnlyTableModel("ID", "No. Meja", "Kapasitas", "Biaya Reservasi", "Status");
        tblResto = new JTable(modelResto);
        UiTheme.styleTable(tblResto);
        panel.add(wrapTableCard("Daftar Meja Restoran", tblResto), BorderLayout.CENTER);

        lblPilihanResto = new JLabel("Belum ada meja dipilih");
        cmbMetodeResto = new JComboBox<>(MetodeBayar.values());
        lblSubtotalResto = new JLabel(FormatUtil.rupiah(0));
        lblDiskonResto = new JLabel(FormatUtil.rupiah(0));
        lblTotalResto = new JLabel(FormatUtil.rupiah(0));
        btnPesanResto = UiTheme.createAccentButton("Pesan Meja Resto");

        panel.add(createOrderSummaryCard(
                "Ringkasan Reservasi Resto",
                lblPilihanResto,
                null,
                cmbMetodeResto,
                lblSubtotalResto,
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
        spnTamuKolam = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
        btnCekKolam = UiTheme.createPrimaryButton("Cek Kuota Sesi");

        filterBar.add(createLabeledInput("Tanggal (YYYY-MM-DD)", txtTglKolam));
        filterBar.add(createLabeledInput("Jumlah Orang", spnTamuKolam));
        filterBar.add(btnCekKolam);
        panel.add(filterBar, BorderLayout.NORTH);

        modelKolam = createReadOnlyTableModel("ID", "Nama Sesi", "Jam Mulai", "Jam Selesai", "Sisa Kuota", "Harga Tiket");
        tblKolam = new JTable(modelKolam);
        UiTheme.styleTable(tblKolam);
        panel.add(wrapTableCard("Daftar Sesi Kolam Renang", tblKolam), BorderLayout.CENTER);

        JPanel addOnPanel = new JPanel();
        addOnPanel.setLayout(new BoxLayout(addOnPanel, BoxLayout.Y_AXIS));
        addOnPanel.setBackground(UiTheme.CARD_BG);
        addOnPanel.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));

        chkHanduk = new JCheckBox("Sewa Handuk (" + FormatUtil.rupiah(20000) + ")");
        chkHanduk.setBackground(UiTheme.CARD_BG);
        chkHanduk.setFont(UiTheme.FONT_SMALL);
        spnHanduk = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
        spnHanduk.setEnabled(false);
        addOnPanel.add(createAddOnRow(chkHanduk, spnHanduk));

        lblPilihanKolam = new JLabel("Belum ada sesi dipilih");
        cmbMetodeKolam = new JComboBox<>(MetodeBayar.values());
        lblSubtotalKolam = new JLabel(FormatUtil.rupiah(0));
        lblDiskonKolam = new JLabel(FormatUtil.rupiah(0));
        lblTotalKolam = new JLabel(FormatUtil.rupiah(0));
        btnPesanKolam = UiTheme.createAccentButton("Pesan Sesi Kolam");

        panel.add(createOrderSummaryCard(
                "Ringkasan Reservasi Kolam",
                lblPilihanKolam,
                addOnPanel,
                cmbMetodeKolam,
                lblSubtotalKolam,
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
        cmbFilterJenis.setFont(UiTheme.FONT_BODY);

        String[] statusItems = new String[StatusReservasi.values().length + 1];
        statusItems[0] = "Semua";
        for (int i = 0; i < StatusReservasi.values().length; i++) {
            statusItems[i + 1] = StatusReservasi.values()[i].name();
        }
        cmbFilterStatus = new JComboBox<>(statusItems);
        cmbFilterStatus.setFont(UiTheme.FONT_BODY);

        btnRefreshRiwayat = UiTheme.createPrimaryButton("Refresh");

        filterBar.add(createLabeledInput("Jenis Layanan", cmbFilterJenis));
        filterBar.add(createLabeledInput("Status Reservasi", cmbFilterStatus));
        filterBar.add(btnRefreshRiwayat);
        panel.add(filterBar, BorderLayout.NORTH);

        modelRiwayat = createReadOnlyTableModel(
                "Kode Booking", "Jenis", "ID Layanan", "Tanggal", "Total", "Metode", "Status", "Pembayaran"
        );
        tblRiwayat = new JTable(modelRiwayat);
        UiTheme.styleTable(tblRiwayat);
        panel.add(wrapTableCard("Riwayat Reservasi Anda", tblRiwayat), BorderLayout.CENTER);

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        actionBar.setBackground(UiTheme.CARD_BG);
        actionBar.setBorder(UiTheme.createCardBorder());

        btnLihatBukti = UiTheme.createPrimaryButton("Lihat Booking Pass");
        btnBayarQR = UiTheme.createAccentButton("Konfirmasi Bayar QR");
        btnBatalkan = UiTheme.createDangerButton("Batalkan Reservasi");

        actionBar.add(btnLihatBukti);
        actionBar.add(btnBayarQR);
        actionBar.add(btnBatalkan);
        panel.add(actionBar, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createFilterBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        bar.setBackground(UiTheme.CARD_BG);
        bar.setBorder(UiTheme.createCardBorder());
        return bar;
    }

    private JPanel createLabeledInput(String labelText, JComponent input) {
        JPanel box = new JPanel(new BorderLayout(0, 4));
        box.setOpaque(false);
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(UiTheme.FONT_SMALL);
        lbl.setForeground(UiTheme.TEXT_MUTED);
        box.add(lbl, BorderLayout.NORTH);
        box.add(input, BorderLayout.CENTER);
        return box;
    }

    private JTextField createDateField(LocalDate date) {
        JTextField field = new JTextField(date.toString(), 11);
        field.setFont(UiTheme.FONT_BODY);
        field.setBorder(UiTheme.createInputBorder());
        return field;
    }

    private JPanel wrapTableCard(String title, JTable table) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(UiTheme.CARD_BG);
        card.setBorder(UiTheme.createCardBorder());

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(UiTheme.FONT_SECTION);
        lblTitle.setForeground(UiTheme.TEXT_PRIMARY);
        card.add(lblTitle, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER));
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
            JLabel lblSelectedItem,
            JPanel extraSection,
            JComboBox<MetodeBayar> cmbMetode,
            JLabel lblSubtotal,
            JLabel lblDiskon,
            JLabel lblTotal,
            JButton btnSubmit
    ) {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(UiTheme.CARD_BG);
        card.setBorder(UiTheme.createCardBorder());
        card.setPreferredSize(new Dimension(320, 0));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(UiTheme.FONT_SECTION);
        lblTitle.setForeground(UiTheme.TEXT_PRIMARY);
        card.add(lblTitle, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(UiTheme.CARD_BG);

        lblSelectedItem.setFont(UiTheme.FONT_BODY_BOLD);
        lblSelectedItem.setForeground(UiTheme.PRIMARY);
        lblSelectedItem.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(lblSelectedItem);
        body.add(Box.createVerticalStrut(10));

        if (extraSection != null) {
            JLabel lblAddOnTitle = new JLabel("Layanan Tambahan (Add-On)");
            lblAddOnTitle.setFont(UiTheme.FONT_SMALL);
            lblAddOnTitle.setForeground(UiTheme.TEXT_MUTED);
            lblAddOnTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
            extraSection.setAlignmentX(Component.LEFT_ALIGNMENT);
            body.add(lblAddOnTitle);
            body.add(extraSection);
            body.add(Box.createVerticalStrut(10));
        }

        JLabel lblMetode = new JLabel("Metode Pembayaran");
        lblMetode.setFont(UiTheme.FONT_SMALL);
        lblMetode.setForeground(UiTheme.TEXT_MUTED);
        lblMetode.setAlignmentX(Component.LEFT_ALIGNMENT);
        cmbMetode.setFont(UiTheme.FONT_BODY);
        cmbMetode.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        cmbMetode.setAlignmentX(Component.LEFT_ALIGNMENT);

        body.add(lblMetode);
        body.add(Box.createVerticalStrut(4));
        body.add(cmbMetode);
        body.add(Box.createVerticalStrut(14));

        JPanel priceGrid = new JPanel(new GridLayout(3, 2, 6, 6));
        priceGrid.setBackground(UiTheme.BG_LIGHT);
        priceGrid.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        priceGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        priceGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));

        addPriceRow(priceGrid, "Subtotal", lblSubtotal, UiTheme.FONT_BODY, UiTheme.TEXT_PRIMARY);
        addPriceRow(priceGrid, "Diskon", lblDiskon, UiTheme.FONT_BODY, UiTheme.SUCCESS);
        addPriceRow(priceGrid, "Total", lblTotal, UiTheme.FONT_BODY_BOLD, UiTheme.PRIMARY);

        body.add(priceGrid);
        card.add(body, BorderLayout.CENTER);
        card.add(btnSubmit, BorderLayout.SOUTH);
        return card;
    }

    private void addPriceRow(JPanel grid, String title, JLabel valueLabel, Font font, Color color) {
        JLabel lblKey = new JLabel(title);
        lblKey.setFont(font);
        lblKey.setForeground(UiTheme.TEXT_MUTED);

        valueLabel.setFont(font);
        valueLabel.setForeground(color);
        valueLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        grid.add(lblKey);
        grid.add(valueLabel);
    }

    private DefaultTableModel createReadOnlyTableModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    // Data Awal & Setter untuk Integrasi DAO

    private void muatDataAwal() {
        List<Kamar> defaultKamar = new ArrayList<>();
        defaultKamar.add(new Kamar(1, "101", "Standard", 350000, 2));
        defaultKamar.add(new Kamar(2, "102", "Standard", 350000, 2));
        defaultKamar.add(new Kamar(3, "201", "Deluxe", 550000, 3));
        defaultKamar.add(new Kamar(4, "202", "Deluxe", 550000, 3));
        defaultKamar.add(new Kamar(5, "301", "Suite", 950000, 4));
        defaultKamar.add(new Kamar(6, "302", "Family Suite", 1250000, 6));
        setDaftarKamar(defaultKamar);

        List<MejaRestoran> defaultMeja = new ArrayList<>();
        defaultMeja.add(new MejaRestoran(1, "M-01", 2, 50000));
        defaultMeja.add(new MejaRestoran(2, "M-02", 4, 75000));
        defaultMeja.add(new MejaRestoran(3, "M-03", 4, 75000));
        defaultMeja.add(new MejaRestoran(4, "M-04", 6, 100000));
        defaultMeja.add(new MejaRestoran(5, "M-05", 8, 150000));
        setDaftarMeja(defaultMeja);

        List<SesiKolam> defaultKolam = new ArrayList<>();
        defaultKolam.add(new SesiKolam(1, "Sesi Pagi", LocalTime.of(7, 0), LocalTime.of(10, 0), 50000, 25));
        defaultKolam.add(new SesiKolam(2, "Sesi Siang", LocalTime.of(11, 0), LocalTime.of(14, 0), 60000, 25));
        defaultKolam.add(new SesiKolam(3, "Sesi Sore", LocalTime.of(15, 0), LocalTime.of(18, 0), 75000, 30));
        setDaftarKolam(defaultKolam);

        refreshRiwayat();
    }

    public void setDaftarKamar(List<Kamar> daftar) {
        semuaKamar = daftar != null ? new ArrayList<>(daftar) : new ArrayList<>();
        filterKamar(false);
    }

    public void setDaftarMeja(List<MejaRestoran> daftar) {
        semuaMeja = daftar != null ? new ArrayList<>(daftar) : new ArrayList<>();
        filterMeja(false);
    }

    public void setDaftarKolam(List<SesiKolam> daftar) {
        semuaKolam = daftar != null ? new ArrayList<>(daftar) : new ArrayList<>();
        filterKolam(false);
    }

    public void setDaftarRiwayat(List<Reservasi> daftar) {
        daftarRiwayat = daftar != null ? new ArrayList<>(daftar) : new ArrayList<>();
        refreshRiwayat();
    }

    //  Filter Layanan 
    private void filterKamar(boolean validasiPesan) {
        LocalDate checkIn = parseTanggal(txtCheckIn.getText());
        LocalDate checkOut = parseTanggal(txtCheckOut.getText());
        if (checkIn == null || checkOut == null || !checkOut.isAfter(checkIn)) {
            if (validasiPesan) {
                peringatan("Tanggal check-out harus setelah tanggal check-in (format YYYY-MM-DD).");
            }
            return;
        }
        int tamu = (int) spnTamuKamar.getValue();
        kamarTampil.clear();
        modelKamar.setRowCount(0);
        for (Kamar k : semuaKamar) {
            if (k.getKapasitas() >= tamu) {
                kamarTampil.add(k);
                modelKamar.addRow(new Object[]{
                        k.getId(), k.getNomor(), k.getTipe(),
                        k.getKapasitas() + " orang", FormatUtil.rupiah(k.getHarga()), "Tersedia"
                });
            }
        }
        hitungRingkasanKamar();
    }

    private void filterMeja(boolean validasiPesan) {
        LocalDate tanggal = parseTanggal(txtTglResto.getText());
        if (tanggal == null) {
            if (validasiPesan) {
                peringatan("Format tanggal resto harus YYYY-MM-DD.");
            }
            return;
        }
        int tamu = (int) spnTamuResto.getValue();
        mejaTampil.clear();
        modelResto.setRowCount(0);
        for (MejaRestoran m : semuaMeja) {
            if (m.getKapasitas() >= tamu) {
                mejaTampil.add(m);
                modelResto.addRow(new Object[]{
                        m.getId(), m.getNomor(), m.getKapasitas() + " orang",
                        FormatUtil.rupiah(m.getBiaya()), "Tersedia"
                });
            }
        }
        hitungRingkasanResto();
    }

    private void filterKolam(boolean validasiPesan) {
        LocalDate tanggal = parseTanggal(txtTglKolam.getText());
        if (tanggal == null) {
            if (validasiPesan) {
                peringatan("Format tanggal kolam harus YYYY-MM-DD.");
            }
            return;
        }
        int tamu = (int) spnTamuKolam.getValue();
        kolamTampil.clear();
        modelKolam.setRowCount(0);
        for (SesiKolam s : semuaKolam) {
            if (s.getKuota() >= tamu) {
                kolamTampil.add(s);
                modelKolam.addRow(new Object[]{
                        s.getId(), s.getNama(), s.getJamMulai(), s.getJamSelesai(),
                        s.getKuota() + " orang", FormatUtil.rupiah(s.getHarga())
                });
            }
        }
        hitungRingkasanKolam();
    }

    // ---------- Kalkulasi & Pembentukan Model Reservasi ----------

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

        LocalDate checkIn = parseTanggal(txtCheckIn.getText());
        LocalDate checkOut = parseTanggal(txtCheckOut.getText());
        if (checkIn == null || checkOut == null || !checkOut.isAfter(checkIn)) {
            if (validasiKetat) peringatan("Tanggal check-in/check-out tidak valid.");
            return null;
        }
        if (validasiKetat && checkIn.isBefore(LocalDate.now())) {
            peringatan("Tanggal check-in tidak boleh sebelum hari ini.");
            return null;
        }

        int tamu = (int) spnTamuKamar.getValue();
        if (validasiKetat && tamu > kamar.getKapasitas()) {
            peringatan("Jumlah tamu melebihi kapasitas kamar (" + kamar.getKapasitas() + " orang).");
            return null;
        }

        ReservasiKamar r = new ReservasiKamar(currentUser, kamar.getId(), checkIn, checkOut, tamu, kamar.getHarga());
        if (chkExtraBed.isSelected()) {
            r.tambahAddOn(AddOnItem.extraBed((int) spnExtraBed.getValue()));
        }
        if (chkSarapan.isSelected()) {
            r.tambahAddOn(AddOnItem.sarapan((int) spnSarapan.getValue()));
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

        LocalDate tanggal = parseTanggal(txtTglResto.getText());
        if (tanggal == null) {
            if (validasiKetat) peringatan("Format tanggal reservasi resto harus YYYY-MM-DD.");
            return null;
        }
        if (validasiKetat && tanggal.isBefore(LocalDate.now())) {
            peringatan("Tanggal reservasi tidak boleh sebelum hari ini.");
            return null;
        }

        int tamu = (int) spnTamuResto.getValue();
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
        SesiKolam sesi = getKolamTerpilih();
        if (sesi == null) {
            if (validasiKetat) peringatan("Pilih sesi kolam dari tabel terlebih dahulu.");
            return null;
        }

        LocalDate tanggal = parseTanggal(txtTglKolam.getText());
        if (tanggal == null) {
            if (validasiKetat) peringatan("Format tanggal kolam harus YYYY-MM-DD.");
            return null;
        }
        if (validasiKetat && tanggal.isBefore(LocalDate.now())) {
            peringatan("Tanggal kunjungan tidak boleh sebelum hari ini.");
            return null;
        }

        int tamu = (int) spnTamuKolam.getValue();
        if (validasiKetat && tamu > sesi.getKuota()) {
            peringatan("Jumlah orang melebihi kuota sesi (" + sesi.getKuota() + " orang).");
            return null;
        }

        ReservasiKolam r = new ReservasiKolam(currentUser, sesi.getId(), tanggal, tamu, sesi.getHarga());
        if (chkHanduk.isSelected()) {
            r.tambahAddOn(AddOnItem.handuk((int) spnHanduk.getValue()));
        }
        r.pilihMetodeBayar((MetodeBayar) cmbMetodeKolam.getSelectedItem());
        return r;
    }

    private void hitungRingkasanKamar() {
        Kamar kamar = getKamarTerpilih();
        ReservasiKamar r = buatReservasiKamar(false);
        if (kamar == null || r == null) {
            lblPilihanKamar.setText(kamar == null ? "Belum ada kamar dipilih" : kamar.toString());
            perbaruiLabelHarga(null, lblSubtotalKamar, lblDiskonKamar, lblTotalKamar);
            return;
        }
        long malam = ChronoUnit.DAYS.between(r.getTanggalMulai(), r.getTanggalSelesai());
        lblPilihanKamar.setText("Kamar " + kamar + " (" + malam + " malam)");
        perbaruiLabelHarga(r, lblSubtotalKamar, lblDiskonKamar, lblTotalKamar);
    }

    private void hitungRingkasanResto() {
        MejaRestoran meja = getMejaTerpilih();
        ReservasiResto r = buatReservasiResto(false);
        if (meja == null || r == null) {
            lblPilihanResto.setText(meja == null ? "Belum ada meja dipilih" : "Meja " + meja);
            perbaruiLabelHarga(null, lblSubtotalResto, lblDiskonResto, lblTotalResto);
            return;
        }
        lblPilihanResto.setText("Meja " + meja + " @ " + r.getJam());
        perbaruiLabelHarga(r, lblSubtotalResto, lblDiskonResto, lblTotalResto);
    }

    private void hitungRingkasanKolam() {
        SesiKolam sesi = getKolamTerpilih();
        ReservasiKolam r = buatReservasiKolam(false);
        if (sesi == null || r == null) {
            lblPilihanKolam.setText(sesi == null ? "Belum ada sesi dipilih" : sesi.getNama());
            perbaruiLabelHarga(null, lblSubtotalKolam, lblDiskonKolam, lblTotalKolam);
            return;
        }
        lblPilihanKolam.setText(sesi.getNama() + " (" + r.getJumlahOrang() + " orang)");
        perbaruiLabelHarga(r, lblSubtotalKolam, lblDiskonKolam, lblTotalKolam);
    }

    private void hitungUlangSemua() {
        hitungRingkasanKamar();
        hitungRingkasanResto();
        hitungRingkasanKolam();
    }

    private void perbaruiLabelHarga(Reservasi r, JLabel lblSubtotal, JLabel lblDiskon, JLabel lblTotal) {
        if (r == null) {
            lblSubtotal.setText(FormatUtil.rupiah(0));
            lblDiskon.setText(FormatUtil.rupiah(0));
            lblTotal.setText(FormatUtil.rupiah(0));
            return;
        }
        lblSubtotal.setText(FormatUtil.rupiah(r.hitungSubtotal()));
        lblDiskon.setText("- " + FormatUtil.rupiah(r.hitungDiskon()));
        lblTotal.setText(FormatUtil.rupiah(r.hitungTotal()));
    }

    // ---------- Submit Pemesanan & Riwayat ----------

    private void prosesPesan(Reservasi r, String namaPilihan) {
        if (r == null) return;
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
        pesan.append("\nMetode  : ").append(r.getMetode())
                .append("\nTotal   : ").append(FormatUtil.rupiah(r.hitungTotal()));

        int ok = JOptionPane.showConfirmDialog(this, pesan.toString(),
                "Konfirmasi Reservasi", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;

        daftarRiwayat.add(0, r);
        refreshRiwayat();
        new BookingPassDialog(this, r).setVisible(true);
    }

    private void refreshRiwayat() {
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
                    "#" + r.getIdLayanan(),
                    FormatUtil.tanggal(r.getTanggalMulai()),
                    FormatUtil.rupiah(r.hitungTotal()),
                    r.getMetode(),
                    r.getStatus(),
                    r.getStatusBayar()
            });
        }
    }

    private Reservasi getRiwayatTerpilih() {
        int row = tblRiwayat.getSelectedRow();
        if (row < 0 || row >= riwayatTampil.size()) {
            peringatan("Pilih data reservasi pada tabel riwayat terlebih dahulu.");
            return null;
        }
        return riwayatTampil.get(row);
    }

    private void upgradeKeMember() {
        if ("MEMBER".equals(currentUser.getRole())) return;

        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Upgrade akun ke MEMBER untuk mendapatkan diskon 15% pada setiap reservasi?",
                "Upgrade Member",
                JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) return;

        if (currentUser.getId() <= 0) {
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
                perbaruiHeaderRole();
                hitungUlangSemua();
                JOptionPane.showMessageDialog(this,
                        "Selamat! Akun Anda kini berstatus MEMBER dengan diskon 15%.",
                        "Upgrade Berhasil",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memperbarui status member:\n" + ex.getMessage(),
                    "Kesalahan Database",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------- Listeners & Helpers ----------

    private void initListeners() {
        btnLogout.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        btnUpgradeMember.addActionListener(e -> upgradeKeMember());

        // Kamar listeners
        btnCekKamar.addActionListener(e -> filterKamar(true));
        tblKamar.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) hitungRingkasanKamar();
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
        spnTamuKamar.addChangeListener(e -> hitungRingkasanKamar());
        cmbMetodeKamar.addActionListener(e -> hitungRingkasanKamar());
        pasangListenerTeks(txtCheckIn, this::hitungRingkasanKamar);
        pasangListenerTeks(txtCheckOut, this::hitungRingkasanKamar);
        btnPesanKamar.addActionListener(e -> {
            Kamar k = getKamarTerpilih();
            prosesPesan(buatReservasiKamar(true), k != null ? k.toString() : "-");
        });

        // Resto listeners
        btnCekMeja.addActionListener(e -> filterMeja(true));
        tblResto.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) hitungRingkasanResto();
        });
        spnTamuResto.addChangeListener(e -> hitungRingkasanResto());
        cmbJamResto.addActionListener(e -> hitungRingkasanResto());
        cmbMetodeResto.addActionListener(e -> hitungRingkasanResto());
        pasangListenerTeks(txtTglResto, this::hitungRingkasanResto);
        btnPesanResto.addActionListener(e -> {
            MejaRestoran m = getMejaTerpilih();
            prosesPesan(buatReservasiResto(true), m != null ? m.toString() : "-");
        });

        // Kolam listeners
        btnCekKolam.addActionListener(e -> filterKolam(true));
        tblKolam.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) hitungRingkasanKolam();
        });
        chkHanduk.addActionListener(e -> {
            spnHanduk.setEnabled(chkHanduk.isSelected());
            hitungRingkasanKolam();
        });
        spnHanduk.addChangeListener(e -> hitungRingkasanKolam());
        spnTamuKolam.addChangeListener(e -> hitungRingkasanKolam());
        cmbMetodeKolam.addActionListener(e -> hitungRingkasanKolam());
        pasangListenerTeks(txtTglKolam, this::hitungRingkasanKolam);
        btnPesanKolam.addActionListener(e -> {
            SesiKolam s = getKolamTerpilih();
            prosesPesan(buatReservasiKolam(true), s != null ? s.toString() : "-");
        });

        // Riwayat listeners
        cmbFilterJenis.addActionListener(e -> refreshRiwayat());
        cmbFilterStatus.addActionListener(e -> refreshRiwayat());
        btnRefreshRiwayat.addActionListener(e -> refreshRiwayat());
        btnLihatBukti.addActionListener(e -> {
            Reservasi r = getRiwayatTerpilih();
            if (r != null) new BookingPassDialog(this, r).setVisible(true);
        });
        btnBayarQR.addActionListener(e -> {
            Reservasi r = getRiwayatTerpilih();
            if (r == null) return;
            if (r.getMetode() != MetodeBayar.QR || r.getStatus() != StatusReservasi.MENUNGGU) {
                peringatan("Konfirmasi QR hanya berlaku untuk reservasi QR berstatus MENUNGGU.");
                return;
            }
            r.setStatusBayar(StatusPembayaran.MENUNGGU_VERIFIKASI);
            refreshRiwayat();
            JOptionPane.showMessageDialog(this,
                    "Pembayaran QR ditandai MENUNGGU_VERIFIKASI untuk kode " + r.getKodeBooking() + ".",
                    "Pembayaran QR", JOptionPane.INFORMATION_MESSAGE);
        });
        btnBatalkan.addActionListener(e -> {
            Reservasi r = getRiwayatTerpilih();
            if (r == null) return;
            if (r.getStatus() != StatusReservasi.MENUNGGU && r.getStatus() != StatusReservasi.DIKONFIRMASI) {
                peringatan("Hanya reservasi berstatus MENUNGGU atau DIKONFIRMASI yang dapat dibatalkan.");
                return;
            }
            int ok = JOptionPane.showConfirmDialog(this,
                    "Batalkan reservasi " + r.getKodeBooking() + "?",
                    "Konfirmasi Pembatalan", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                r.setStatus(StatusReservasi.BATAL);
                refreshRiwayat();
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
