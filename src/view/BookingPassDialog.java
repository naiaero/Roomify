package view;

import model.AddOnItem;
import model.Reservasi;
import model.StatusPembayaran;
import util.FormatUtil;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class BookingPassDialog extends JDialog {
    private final Reservasi reservasi;
    private final JPanel panelPass;

    public BookingPassDialog(Frame owner, Reservasi reservasi) {
        super(owner, "Booking Pass - " + reservasi.getKodeBooking(), true);
        this.reservasi = reservasi;
        UiTheme.applyWindowIcons(this);

        panelPass = buatPanelPass();

        JButton btnSimpan = UiTheme.createAccentButton("Simpan sebagai PNG");
        UiTheme.setButtonIcon(btnSimpan, "icons/icon-save.png");
        JButton btnTutup = UiTheme.createSecondaryButton("Tutup");
        btnSimpan.addActionListener(e -> simpanPng());
        btnTutup.addActionListener(e -> dispose());

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        bawah.setBackground(UiTheme.BG_LIGHT);
        bawah.add(btnSimpan);
        bawah.add(btnTutup);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.BG_LIGHT);
        root.setBorder(BorderFactory.createEmptyBorder(14, 14, 0, 14));
        root.add(panelPass, BorderLayout.CENTER);
        root.add(bawah, BorderLayout.SOUTH);

        setContentPane(root);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    // ---------- Tampilan struk ----------

    private JPanel buatPanelPass() {
        JPanel pass = new JPanel(new BorderLayout());
        pass.setBackground(Color.WHITE);
        pass.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER, 1));

        JPanel kepala = UiTheme.createGradientHeader();
        kepala.setLayout(new BoxLayout(kepala, BoxLayout.Y_AXIS));
        kepala.setBorder(BorderFactory.createEmptyBorder(16, 22, 18, 22));
        JLabel brand = UiTheme.createBrandLogoLabel(false, 185, 47);
        JLabel judul = new JLabel("Booking Pass / E-Receipt");
        judul.setFont(UiTheme.FONT_SUBTITLE);
        judul.setForeground(Color.WHITE);
        judul.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 12));
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);
        kepala.add(brand);
        kepala.add(judul);
        pass.add(kepala, BorderLayout.NORTH);

        JPanel isi = new JPanel(new GridBagLayout());
        isi.setBackground(Color.WHITE);
        isi.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));
        int baris = 0;
        baris = tambahBaris(isi, baris, "Kode Booking", reservasi.getKodeBooking(), true);
        baris = tambahBaris(isi, baris, "Nama Tamu", reservasi.getCustomer().getNama(), false);
        baris = tambahBaris(isi, baris, "Layanan", reservasi.getJenis(), false);
        baris = tambahBaris(isi, baris, "Tanggal", rentangTanggal(), false);
        if (reservasi.getJam() != null) {
            baris = tambahBaris(isi, baris, "Jam", reservasi.getJam().toString(), false);
        }
        baris = tambahBaris(isi, baris, "Jumlah Orang", String.valueOf(reservasi.getJumlahOrang()), false);
        baris = tambahBaris(isi, baris, "Harga Dasar", FormatUtil.rupiah(reservasi.hitungHargaDasar()), false);
        for (AddOnItem a : reservasi.getAddOns()) {
            baris = tambahBaris(isi, baris, a.getNama() + " x" + a.getJumlah(),
                    FormatUtil.rupiah(a.getSubtotal()), false);
        }
        if (reservasi.getDiskonPersen() > 0) {
            baris = tambahBaris(isi, baris,
                    "Diskon Member " + Math.round(reservasi.getDiskonPersen() * 100) + "%",
                    "- " + FormatUtil.rupiah(reservasi.hitungDiskon()), false);
        }
        baris = tambahBaris(isi, baris, "TOTAL", FormatUtil.rupiah(reservasi.hitungTotal()), true);
        baris = tambahBaris(isi, baris, "Metode",
                reservasi.getMetode() == null ? "-" : reservasi.getMetode().toString(), false);
        baris = tambahBaris(isi, baris, "Status",
                reservasi.getStatus() + " / " + reservasi.getStatusBayar(), false);
        pass.add(isi, BorderLayout.CENTER);

        JPanel bagianBawah = new JPanel(new BorderLayout());
        bagianBawah.setBackground(Color.WHITE);
        bagianBawah.add(new KodeVisual(reservasi.getKodeBooking()), BorderLayout.CENTER);
        if (reservasi.getStatusBayar() == StatusPembayaran.LUNAS) {
            ImageIcon stamp = UiTheme.loadScaledIcon("badges/stamp-lunas.png", 140, 70);
            if (stamp != null) {
                JLabel lblStamp = new JLabel(stamp, SwingConstants.CENTER);
                lblStamp.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
                bagianBawah.add(lblStamp, BorderLayout.SOUTH);
            }
        }
        pass.add(bagianBawah, BorderLayout.SOUTH);
        return pass;
    }

    private String rentangTanggal() {
        if (reservasi.getTanggalMulai().equals(reservasi.getTanggalSelesai())) {
            return FormatUtil.tanggal(reservasi.getTanggalMulai());
        }
        return FormatUtil.tanggal(reservasi.getTanggalMulai()) + " - "
                + FormatUtil.tanggal(reservasi.getTanggalSelesai());
    }

    private int tambahBaris(JPanel p, int baris, String label, String nilai, boolean tebal) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = baris;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;
        g.weightx = 0.45;
        g.insets = new Insets(4, 0, 4, 20);
        JLabel l = new JLabel(label);
        l.setFont(UiTheme.FONT_BODY);
        l.setForeground(UiTheme.TEXT_MUTED);
        g.gridx = 0;
        p.add(l, g);

        JLabel v = new JLabel(nilai, SwingConstants.RIGHT);
        v.setFont(tebal ? UiTheme.FONT_SECTION : UiTheme.FONT_BODY_BOLD);
        v.setForeground(UiTheme.TEXT_PRIMARY);
        g.gridx = 1;
        g.anchor = GridBagConstraints.EAST;
        g.weightx = 0.55;
        g.insets = new Insets(4, 0, 4, 0);
        p.add(v, g);
        return baris + 1;
    }

    // ---------- Simpan PNG ----------

    private void simpanPng() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("BookingPass-" + reservasi.getKodeBooking() + ".png"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File file = fc.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".png")) {
            file = new File(file.getParentFile(), file.getName() + ".png");
        }

        try {
            BufferedImage gambar = new BufferedImage(
                    panelPass.getWidth(), panelPass.getHeight(), BufferedImage.TYPE_INT_RGB);
            Graphics2D g2 = gambar.createGraphics();
            panelPass.paint(g2);
            g2.dispose();
            ImageIO.write(gambar, "png", file);
            JOptionPane.showMessageDialog(this, "Booking Pass tersimpan:\n" + file.getAbsolutePath(),
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan gambar:\n" + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Pola kotak dekoratif dari hash kode booking (bukan QR sungguhan; ganti ZXing jika perlu).
    private static class KodeVisual extends JComponent {
        private static final int SEL = 21, UKURAN = 6;
        private final boolean[][] pola = new boolean[SEL][SEL];

        KodeVisual(String kode) {
            java.util.Random acak = new java.util.Random(kode.hashCode());
            for (int y = 0; y < SEL; y++)
                for (int x = 0; x < SEL; x++) pola[y][x] = acak.nextBoolean();
            setPreferredSize(new Dimension(445, SEL * UKURAN + 28));
        }

        @Override
        protected void paintComponent(Graphics g) {
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setColor(UiTheme.PRIMARY_DARK);
            int x0 = (getWidth() - SEL * UKURAN) / 2, y0 = 8;
            for (int y = 0; y < SEL; y++)
                for (int x = 0; x < SEL; x++)
                    if (pola[y][x]) g.fillRect(x0 + x * UKURAN, y0 + y * UKURAN, UKURAN, UKURAN);
        }
    }
}
