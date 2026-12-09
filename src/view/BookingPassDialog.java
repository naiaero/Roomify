package view;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

// HARI 1: layout panel Digital E-Receipt / QR Booking Pass (isi masih placeholder "-").
// HARI 2: tambah fitur simpan gambar .PNG (ImageIO) dari panelStruk.
public class BookingPassDialog extends JDialog {
    private final JPanel panelStruk; // bagian ini nanti dirender menjadi .PNG

    public BookingPassDialog(Window pemilik) {
        super(pemilik, "Booking Pass", ModalityType.APPLICATION_MODAL);

        panelStruk = new JPanel(new BorderLayout(0, 12));
        panelStruk.setBackground(Color.WHITE);
        panelStruk.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY), new EmptyBorder(18, 18, 18, 18)));
        panelStruk.setPreferredSize(new Dimension(380, 580));

        // Kepala struk
        JPanel kepala = new JPanel(new GridLayout(0, 1, 0, 2));
        kepala.setOpaque(false);
        JLabel judul = new JLabel("ROOMIFY", SwingConstants.CENTER);
        judul.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 26));
        JLabel subjudul = new JLabel("Booking Pass / E-Receipt", SwingConstants.CENTER);
        subjudul.setForeground(Color.GRAY);
        kepala.add(judul);
        kepala.add(subjudul);
        panelStruk.add(kepala, BorderLayout.NORTH);

        // Rincian reservasi
        JPanel rincian = new JPanel(new GridLayout(0, 1, 0, 8));
        rincian.setOpaque(false);
        rincian.add(baris("Kode Booking", true));
        rincian.add(new JSeparator());
        rincian.add(baris("Customer", false));
        rincian.add(baris("Layanan", false));
        rincian.add(baris("Tanggal", false));
        rincian.add(baris("Metode Bayar", false));
        rincian.add(baris("Status", false));
        rincian.add(new JSeparator());
        rincian.add(baris("Total", true));
        panelStruk.add(rincian, BorderLayout.CENTER);

        // Area QR (placeholder)
        JLabel qr = new JLabel("QR", SwingConstants.CENTER);
        qr.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 28));
        qr.setForeground(Color.GRAY);
        qr.setPreferredSize(new Dimension(140, 140));
        qr.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        JPanel pembungkusQr = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pembungkusQr.setOpaque(false);
        pembungkusQr.add(qr);

        JLabel catatan = new JLabel("Tunjukkan QR ini kepada resepsionis saat Check-In",
                SwingConstants.CENTER);
        catatan.setForeground(Color.GRAY);

        JPanel bawahStruk = new JPanel(new BorderLayout(0, 6));
        bawahStruk.setOpaque(false);
        bawahStruk.add(pembungkusQr, BorderLayout.CENTER);
        bawahStruk.add(catatan, BorderLayout.SOUTH);
        panelStruk.add(bawahStruk, BorderLayout.SOUTH);

        // Tombol di luar panel struk supaya tidak ikut tersimpan ke PNG
        JButton tutup = new JButton("Tutup");
        tutup.addActionListener(e -> dispose());
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.CENTER));
        tombol.add(tutup);

        JPanel isi = new JPanel(new BorderLayout(0, 14));
        isi.setBorder(new EmptyBorder(16, 16, 16, 16));
        isi.add(panelStruk, BorderLayout.CENTER);
        isi.add(tombol, BorderLayout.SOUTH);

        setContentPane(isi);
        pack();
        setResizable(false);
        setLocationRelativeTo(pemilik);
    }

    // Satu baris "nama ........ nilai"; nilai masih "-" sampai data asli dipasang.
    private static JPanel baris(String nama, boolean tebal) {
        Font font = new Font(Font.SANS_SERIF, tebal ? Font.BOLD : Font.PLAIN, 14);
        JLabel kiri = new JLabel(nama);
        JLabel kanan = new JLabel("-");
        kiri.setFont(font);
        kanan.setFont(font);

        JPanel p = new JPanel(new BorderLayout(16, 0));
        p.setOpaque(false);
        p.add(kiri, BorderLayout.WEST);
        p.add(kanan, BorderLayout.EAST);
        return p;
    }

    // Sementara untuk preview layout
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            BookingPassDialog d = new BookingPassDialog(null);
            d.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
            d.setVisible(true);
            System.exit(0);
        });
    }
}