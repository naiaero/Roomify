package model;

public class Kamar {
    private final int id, kapasitas;
    private final String nomor, tipe;
    private final double harga;

    public Kamar(int id, String nomor, String tipe, double harga, int kapasitas) {
        this.id = id; this.nomor = nomor; this.tipe = tipe;
        this.harga = harga; this.kapasitas = kapasitas;
    }
    public int getId() { return id; }
    public String getNomor() { return nomor; }
    public String getTipe() { return tipe; }
    public double getHarga() { return harga; }
    public int getKapasitas() { return kapasitas; }
    @Override public String toString() { return nomor + " - " + tipe; }
}
