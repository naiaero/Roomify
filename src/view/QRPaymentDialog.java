package view;

import DAO.ReservasiDAO;
import model.Reservasi;
import model.StatusPembayaran;
import model.StatusReservasi;
import thread.QRCountdownThread;
import util.FormatUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.util.Random;

/**
 * Dialog pembayaran QRIS dengan hitung mundur 2 menit (QRCountdownThread)
 * yang terhubung ke ReservasiDAO untuk konfirmasi atau kedaluwarsa otomatis.
 */
public class QRPaymentDialog extends JDialog {
    private final Reservasi reservasi;
    private final ReservasiDAO reservasiDAO;
    private final Runnable onStatusBerubah;

    private JLabel lblCountdown;
    private JButton btnSudahBayar;
    private JButton btnTutup;
    private QRCountdownThread countdownThread;
    private boolean pembayaranTerkonfirmasi;
    private boolean sudahExpired;

    public QRPaymentDialog(Frame owner, Reservasi reservasi, ReservasiDAO reservasiDAO) {
        this(owner, reservasi, reservasiDAO, null);
    }

    public QRPaymentDialog(Frame owner, Reservasi reservasi, ReservasiDAO reservasiDAO, Runnable onStatusBerubah) {
        super(owner, "Pembayaran QR - " + reservasi.getKodeBooking(), true);
        this.reservasi = reservasi;
        this.reservasiDAO = reservasiDAO;
        this.onStatusBerubah = onStatusBerubah;
        UiTheme.applyWindowIcons(this);

        initComponents();
        mulaiCountdown();
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(UiTheme.BG_LIGHT);
        root.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        // Header
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(UiTheme.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JLabel lblBrand = new JLabel("ROOMIFY QRIS");
        lblBrand.setFont(UiTheme.FONT_TITLE);
        lblBrand.setForeground(UiTheme.ACCENT);

        JLabel lblSub = new JLabel("Selesaikan pembayaran dalam batas waktu 2 menit");
        lblSub.setFont(UiTheme.FONT_SMALL);
        lblSub.setForeground(new Color(203, 213, 225));

        header.add(lblBrand);
        header.add(lblSub);
        root.add(header, BorderLayout.NORTH);

        // Konten utama
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(UiTheme.createCardBorder());

        ImageIcon qrisBanner = UiTheme.loadScaledIcon("badges/qris-header.png", 200, 51);
        if (qrisBanner != null) {
            JLabel lblQrisHeader = new JLabel(qrisBanner);
            lblQrisHeader.setAlignmentX(Component.CENTER_ALIGNMENT);
            lblQrisHeader.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
            card.add(lblQrisHeader);
        }

        JLabel lblKode = new JLabel("Kode Booking: " + reservasi.getKodeBooking());
        lblKode.setFont(UiTheme.FONT_BODY_BOLD);
        lblKode.setForeground(UiTheme.TEXT_PRIMARY);
        lblKode.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblLayanan = new JLabel("Layanan " + reservasi.getJenis() + " • " + reservasi.getCustomer().getNama());
        lblLayanan.setFont(UiTheme.FONT_SMALL);
        lblLayanan.setForeground(UiTheme.TEXT_MUTED);
        lblLayanan.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblTotal = new JLabel(FormatUtil.rupiah(reservasi.hitungTotal()));
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblTotal.setForeground(UiTheme.PRIMARY);
        lblTotal.setBorder(BorderFactory.createEmptyBorder(6, 0, 10, 0));
        lblTotal.setAlignmentX(Component.CENTER_ALIGNMENT);

        QRMatrixPanel qrPanel = new QRMatrixPanel(reservasi.getKodeBooking());
        qrPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblScanHint = new JLabel("Scan QRIS di atas melalui aplikasi e-wallet / m-banking");
        lblScanHint.setFont(UiTheme.FONT_SMALL);
        lblScanHint.setForeground(UiTheme.TEXT_MUTED);
        lblScanHint.setBorder(BorderFactory.createEmptyBorder(8, 0, 10, 0));
        lblScanHint.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel timerBox = new JPanel(new BorderLayout(0, 2));
        timerBox.setBackground(UiTheme.BG_LIGHT);
        timerBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)
        ));
        timerBox.setMaximumSize(new Dimension(260, 62));
        timerBox.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblTimerTitle = new JLabel("Sisa Waktu Pembayaran", SwingConstants.CENTER);
        lblTimerTitle.setFont(UiTheme.FONT_SMALL);
        lblTimerTitle.setForeground(UiTheme.TEXT_MUTED);

        lblCountdown = new JLabel("02:00", SwingConstants.CENTER);
        lblCountdown.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblCountdown.setForeground(UiTheme.PRIMARY);

        timerBox.add(lblTimerTitle, BorderLayout.NORTH);
        timerBox.add(lblCountdown, BorderLayout.CENTER);

        card.add(lblKode);
        card.add(Box.createVerticalStrut(2));
        card.add(lblLayanan);
        card.add(lblTotal);
        card.add(qrPanel);
        card.add(lblScanHint);
        card.add(timerBox);
        root.add(card, BorderLayout.CENTER);

        // Tombol aksi
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        actions.setOpaque(false);

        btnSudahBayar = UiTheme.createAccentButton("Saya Sudah Bayar");
        UiTheme.setButtonIcon(btnSudahBayar, "icons/icon-verify.png");
        btnTutup = UiTheme.createSecondaryButton("Bayar Nanti");
        actions.add(btnSudahBayar);
        actions.add(btnTutup);
        root.add(actions, BorderLayout.SOUTH);

        btnSudahBayar.addActionListener(e -> konfirmasiBayar());
        btnTutup.addActionListener(e -> tutupDialog());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                hentikanCountdown();
            }
        });

        setContentPane(root);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        pack();
        setResizable(false);
        setLocationRelativeTo(getOwner());
    }

    private void mulaiCountdown() {
        long sisaDetik = QRCountdownThread.DURASI_DEFAULT_DETIK;
        if (reservasiDAO != null && reservasi.getId() > 0) {
            try {
                sisaDetik = reservasiDAO.getSisaDetik(reservasi.getId());
            } catch (SQLException ex) {
                sisaDetik = QRCountdownThread.DURASI_DEFAULT_DETIK;
            }
        }

        if (sisaDetik <= 0) {
            tanganiExpired();
            return;
        }

        countdownThread = new QRCountdownThread(sisaDetik, this::perbaruiTampilanTimer, this::tanganiExpired);
        countdownThread.start();
    }

    private void perbaruiTampilanTimer(long sisaDetik) {
        lblCountdown.setText(FormatUtil.hitungMundur(sisaDetik));
        lblCountdown.setForeground(sisaDetik <= 30 ? UiTheme.DANGER : UiTheme.PRIMARY);
    }

    private void tanganiExpired() {
        if (sudahExpired || pembayaranTerkonfirmasi) return;
        sudahExpired = true;
        hentikanCountdown();

        lblCountdown.setText("00:00 (EXPIRED)");
        lblCountdown.setForeground(UiTheme.DANGER);
        btnSudahBayar.setEnabled(false);

        if (reservasiDAO != null && reservasi.getId() > 0) {
            try {
                reservasiDAO.expireKadaluarsa();
            } catch (SQLException ignored) {
                // Status akan disinkronkan ulang saat muat riwayat
            }
        }
        reservasi.setStatus(StatusReservasi.EXPIRED);
        if (onStatusBerubah != null) onStatusBerubah.run();

        if (isDisplayable()) {
            JOptionPane.showMessageDialog(this,
                    "Waktu pembayaran QR (2 menit) telah habis.\nReservasi " + reservasi.getKodeBooking() + " otomatis kedaluwarsa.",
                    "Waktu Pembayaran Habis",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void konfirmasiBayar() {
        if (sudahExpired) return;
        btnSudahBayar.setEnabled(false);

        try {
            boolean berhasil = true;
            if (reservasiDAO != null && reservasi.getId() > 0) {
                berhasil = reservasiDAO.konfirmasiBayarQR(reservasi.getId());
            }

            if (!berhasil) {
                tanganiExpired();
                dispose();
                return;
            }

            pembayaranTerkonfirmasi = true;
            hentikanCountdown();
            reservasi.setStatusBayar(StatusPembayaran.MENUNGGU_VERIFIKASI);
            if (onStatusBerubah != null) onStatusBerubah.run();

            JOptionPane.showMessageDialog(this,
                    "Konfirmasi pembayaran QR tercatat!\nStatus pembayaran: MENUNGGU_VERIFIKASI admin.",
                    "Pembayaran Diterima",
                    JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (SQLException ex) {
            btnSudahBayar.setEnabled(true);
            JOptionPane.showMessageDialog(this,
                    "Gagal mengonfirmasi pembayaran QR:\n" + ex.getMessage(),
                    "Kesalahan Database",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tutupDialog() {
        hentikanCountdown();
        dispose();
    }

    private void hentikanCountdown() {
        if (countdownThread != null) {
            countdownThread.stopCountdown();
        }
    }

    @Override
    public void dispose() {
        hentikanCountdown();
        super.dispose();
    }

    public boolean isPembayaranTerkonfirmasi() {
        return pembayaranTerkonfirmasi;
    }

    public boolean isSudahExpired() {
        return sudahExpired;
    }

    // Visualisasi matriks QRIS deterministik berdasarkan kode booking
    private static class QRMatrixPanel extends JComponent {
        private static final int GRID = 21;
        private static final int CELL = 8;
        private static final int PAD = 12;
        private final boolean[][] modules = new boolean[GRID][GRID];

        QRMatrixPanel(String kode) {
            Random rnd = new Random(kode.hashCode());
            for (int r = 0; r < GRID; r++) {
                for (int c = 0; c < GRID; c++) {
                    modules[r][c] = rnd.nextBoolean();
                }
            }
            tandaiFinder(0, 0);
            tandaiFinder(0, GRID - 7);
            tandaiFinder(GRID - 7, 0);
            int size = GRID * CELL + PAD * 2;
            Dimension dim = new Dimension(size, size);
            setPreferredSize(dim);
            setMinimumSize(dim);
            setMaximumSize(dim);
        }

        private void tandaiFinder(int r0, int c0) {
            for (int r = 0; r < 7; r++) {
                for (int c = 0; c < 7; c++) {
                    boolean border = r == 0 || r == 6 || c == 0 || c == 6;
                    boolean core = r >= 2 && r <= 4 && c >= 2 && c <= 4;
                    modules[r0 + r][c0 + c] = border || core;
                }
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setColor(UiTheme.BORDER);
            g.drawRect(0, 0, getWidth() - 1, getHeight() - 1);

            g.setColor(UiTheme.PRIMARY_DARK);
            for (int r = 0; r < GRID; r++) {
                for (int c = 0; c < GRID; c++) {
                    if (modules[r][c]) {
                        g.fillRect(PAD + c * CELL, PAD + r * CELL, CELL, CELL);
                    }
                }
            }
        }
    }
}
