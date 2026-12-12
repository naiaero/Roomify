package model;

public class MejaRestoran {
    private final int id, kapasitas;
    private final String nomor;
    private final double biaya;

    public MejaRestoran(int id, String nomor, int kapasitas, double biaya) {
        this.id = id; this.nomor = nomor; this.kapasitas = kapasitas; this.biaya = biaya;
    }
    public int getId() { return id; }
    public String getNomor() { return nomor; }
    public int getKapasitas() { return kapasitas; }
    public double getBiaya() { return biaya; }
    @Override public String toString() { return nomor + " (" + kapasitas + " orang)"; }
}
