package view;

import model.*;
import util.FormatUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;

public class CustomerDashboardFrame extends JFrame {
    private final User currentUser;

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
        initSkeletonListeners();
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

        boolean isMember = "MEMBER".equals(currentUser.getRole());
        String badgeText = isMember ? "MEMBER (Diskon 15%)" : "REGULER";
        lblRoleBadge = new JLabel(badgeText);
        lblRoleBadge.setFont(UiTheme.FONT_SMALL);
        lblRoleBadge.setOpaque(true);
        lblRoleBadge.setBackground(isMember ? UiTheme.ACCENT : new Color(51, 65, 85));
        lblRoleBadge.setForeground(Color.WHITE);
        lblRoleBadge.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        btnUpgradeMember = UiTheme.createAccentButton("Upgrade Member");
        btnUpgradeMember.setVisible(!isMember);

        btnLogout = UiTheme.createSecondaryButton("Keluar");

        rightBox.add(lblUserInfo);
        rightBox.add(lblRoleBadge);
        rightBox.add(btnUpgradeMember);
        rightBox.add(btnLogout);

        header.add(brandBox, BorderLayout.WEST);
        header.add(rightBox, BorderLayout.EAST);
        return header;
    }

    private JPanel createKamarTab() {
        JPanel panel = new JPanel(new BorderLayout(14, 14));
        panel.setBackground(UiTheme.BG_LIGHT);
        panel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        // Filter tanggal & tamu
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

        // Tabel kamar
        modelKamar = createReadOnlyTableModel("ID", "No. Kamar", "Tipe", "Kapasitas", "Harga / Malam", "Status");
        tblKamar = new JTable(modelKamar);
        UiTheme.styleTable(tblKamar);
        panel.add(wrapTableCard("Daftar Kamar Tersedia", tblKamar), BorderLayout.CENTER);

        // Panel add-on + ringkasan kanan
        JPanel addOnPanel = new JPanel();
        addOnPanel.setLayout(new BoxLayout(addOnPanel, BoxLayout.Y_AXIS));
        addOnPanel.setBackground(UiTheme.CARD_BG);
        addOnPanel.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));

        chkExtraBed = new JCheckBox("Extra Bed (" + FormatUtil.rupiah(150000) + ")");
        chkExtraBed.setBackground(UiTheme.CARD_BG);
        chkExtraBed.setFont(UiTheme.FONT_SMALL);
        spnExtraBed = new JSpinner(new SpinnerNumberModel(1, 1, 5, 1));

        chkSarapan = new JCheckBox("Sarapan (" + FormatUtil.rupiah(75000) + ")");
        chkSarapan.setBackground(UiTheme.CARD_BG);
        chkSarapan.setFont(UiTheme.FONT_SMALL);
        spnSarapan = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));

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
                "Kode Booking", "Jenis", "Layanan", "Tanggal", "Total", "Metode", "Status", "Pembayaran"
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

    private void initSkeletonListeners() {
        btnLogout.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        btnUpgradeMember.addActionListener(e -> showPlaceholderInfo("Fitur Upgrade Member akan dihubungkan ke UserDAO."));
        btnCekKamar.addActionListener(e -> showPlaceholderInfo("Cek ketersediaan kamar siap dihubungkan ke KamarDAO."));
        btnPesanKamar.addActionListener(e -> showPlaceholderInfo("Pembuatan reservasi kamar siap dihubungkan ke ReservasiDAO."));
        btnCekMeja.addActionListener(e -> showPlaceholderInfo("Cek ketersediaan meja resto siap dihubungkan ke MejaRestoranDAO."));
        btnPesanResto.addActionListener(e -> showPlaceholderInfo("Pembuatan reservasi resto siap dihubungkan ke ReservasiDAO."));
        btnCekKolam.addActionListener(e -> showPlaceholderInfo("Cek kuota sesi kolam siap dihubungkan ke SesiKolamDAO."));
        btnPesanKolam.addActionListener(e -> showPlaceholderInfo("Pembuatan reservasi kolam siap dihubungkan ke ReservasiDAO."));
        btnRefreshRiwayat.addActionListener(e -> showPlaceholderInfo("Refresh riwayat reservasi siap dihubungkan ke ReservasiDAO."));
        btnLihatBukti.addActionListener(e -> showPlaceholderInfo("Tampilan BookingPassDialog siap dihubungkan ke komponen Anggota 3."));
        btnBayarQR.addActionListener(e -> showPlaceholderInfo("Konfirmasi pembayaran QR siap dihubungkan ke ReservasiDAO."));
        btnBatalkan.addActionListener(e -> showPlaceholderInfo("Pembatalan reservasi siap dihubungkan ke ReservasiDAO."));
    }

    private void showPlaceholderInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Kerangka GUI - Hari 1", JOptionPane.INFORMATION_MESSAGE);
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
