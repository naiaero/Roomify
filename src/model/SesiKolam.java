package model;

import java.time.LocalDate;
import java.time.LocalTime;

public class SesiKolam {
    private final int id, kuota;
    private final String nama;
    private final LocalDate tanggal;
    private final LocalTime jamMulai, jamSelesai;
    private final double harga;

    public SesiKolam(int id, String nama, LocalTime jamMulai, LocalTime jamSelesai, double harga, int kuota) {
        this(id, nama, LocalDate.now(), jamMulai, jamSelesai, harga, kuota);
    }

    public SesiKolam(int id, String nama, LocalDate tanggal, LocalTime jamMulai, LocalTime jamSelesai, double harga, int kuota) {
        this.id = id;
        this.nama = nama;
        this.tanggal = tanggal != null ? tanggal : LocalDate.now();
        this.jamMulai = jamMulai;
        this.jamSelesai = jamSelesai;
        this.harga = harga;
        this.kuota = kuota;
    }

    public int getId() { return id; }
    public String getNama() { return nama; }
    public LocalDate getTanggal() { return tanggal; }
    public LocalTime getJamMulai() { return jamMulai; }
    public LocalTime getJamSelesai() { return jamSelesai; }
    public double getHarga() { return harga; }
    public int getKuota() { return kuota; }
    @Override public String toString() { return nama + " (" + tanggal + " " + jamMulai + "-" + jamSelesai + ")"; }
}
