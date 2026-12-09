package view;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

//HARI 1: kerangka GUI dashboard Admin/Resepsionis (4 tab, masih kosong).
//Isi tiap tab dikerjakan di hari berikutnya. Jangan menulis SQL di sini.
public class AdminDashboardFrame extends JFrame {

    public AdminDashboardFrame() {
        super("Roomify - Dashboard Admin");

        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Validasi", buatPanelKosong("Validasi Reservasi",
                "Verifikasi QR, pelunasan, Check-In / Check-Out (Hari 4)"));
        tab.addTab("Master", buatPanelKosong("Master Data",
                "CRUD Kamar, Meja Restoran, Sesi Kolam (Hari 2-3)"));
        tab.addTab("Member", buatPanelKosong("Manajemen Member",
                "Daftar Customer dan ubah status Reguler / Member (Hari 3)"));
        tab.addTab("Laporan", buatPanelKosong("Laporan Rekap Pendapatan",
                "Filter layanan dan tanggal (Hari 5)"));

        JLabel judul = new JLabel("Dashboard Admin / Resepsionis");
        judul.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBorder(new EmptyBorder(16, 20, 16, 20));
        root.add(judul, BorderLayout.NORTH);
        root.add(tab, BorderLayout.CENTER);

        setContentPane(root);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 620);
        setMinimumSize(new Dimension(800, 500));
        setLocationRelativeTo(null);
    }

    // Panel penanda sementara untuk satu tab. 
    private static JPanel buatPanelKosong(String judul, String keterangan) {
        JPanel isi = new JPanel(new GridLayout(0, 1, 0, 6));
        JLabel j = new JLabel(judul, SwingConstants.CENTER);
        j.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        JLabel k = new JLabel(keterangan, SwingConstants.CENTER);
        k.setForeground(Color.GRAY);
        isi.add(j);
        isi.add(k);

        JPanel p = new JPanel(new GridBagLayout()); // menaruh isi di tengah
        p.add(isi);
        return p;
    }

    //Sementara untuk preview. Nanti dibuka dari LoginFrame setelah Admin login.
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AdminDashboardFrame().setVisible(true));
    }
}