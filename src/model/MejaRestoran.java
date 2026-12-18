package model;

import java.time.LocalDate;

public class MejaRestoran {
    private final int id, kapasitas;
    private final String nomor;
    private final LocalDate tanggal;
    private final double biaya;

    public MejaRestoran(int id, String nomor, int kapasitas, double biaya) {
        this(id, nomor, LocalDate.now(), kapasitas, biaya);
    }

    public MejaRestoran(int id, String nomor, LocalDate tanggal, int kapasitas, double biaya) {
        this.id = id;
        this.nomor = nomor;
        this.tanggal = tanggal != null ? tanggal : LocalDate.now();
        this.kapasitas = kapasitas;
        this.biaya = biaya;
    }

    public int getId() { return id; }
    public String getNomor() { return nomor; }
    public LocalDate getTanggal() { return tanggal; }
    public int getKapasitas() { return kapasitas; }
    public double getBiaya() { return biaya; }
    @Override public String toString() { return nomor + " (" + tanggal + ", " + kapasitas + " orang)"; }
}
