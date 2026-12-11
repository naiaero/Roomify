package model;

public class AddOnItem {
    private final String nama;
    private final double harga;
    private final int jumlah;

    public AddOnItem(String nama, double harga, int jumlah) {
        this.nama = nama;
        this.harga = harga;
        this.jumlah = jumlah;
    }

    public static AddOnItem extraBed(int jumlah) { return new AddOnItem("Extra Bed", 150000, jumlah); }
    public static AddOnItem sarapan(int jumlah) { return new AddOnItem("Sarapan", 75000, jumlah); }
    public static AddOnItem handuk(int jumlah) { return new AddOnItem("Sewa Handuk", 20000, jumlah); }

    public String getNama() { return nama; }
    public double getHarga() { return harga; }
    public int getJumlah() { return jumlah; }
    public double getSubtotal() { return harga * jumlah; }
}