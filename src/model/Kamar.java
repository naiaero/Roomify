package model;

import java.time.LocalDate;

public class Kamar {
    private final int id, kapasitas;
    private final String nomor, tipe;
    private final LocalDate tanggal;
    private final double harga;

    public Kamar(int id, String nomor, String tipe, double harga, int kapasitas) {
        this(id, nomor, LocalDate.now(), tipe, harga, kapasitas);
    }

    public Kamar(int id, String nomor, LocalDate tanggal, String tipe, double harga, int kapasitas) {
        this.id = id;
        this.nomor = nomor;
        this.tanggal = tanggal != null ? tanggal : LocalDate.now();
        this.tipe = tipe;
        this.harga = harga;
        this.kapasitas = kapasitas;
    }

    public int getId() { return id; }
    public String getNomor() { return nomor; }
    public LocalDate getTanggal() { return tanggal; }
    public String getTipe() { return tipe; }
    public double getHarga() { return harga; }
    public int getKapasitas() { return kapasitas; }
    @Override public String toString() { return nomor + " - " + tipe; }
}
