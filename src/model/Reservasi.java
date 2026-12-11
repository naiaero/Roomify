package model;

import interfaces.ICetakBukti;
import interfaces.IPembayaran;
import util.FormatUtil;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public abstract class Reservasi implements IPembayaran, ICetakBukti {
    private int id;
    private String kodeBooking = "RF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    private final User customer;
    private final int idLayanan;
    private final LocalDate tanggalMulai;
    private final LocalDate tanggalSelesai;
    private final LocalTime jam;
    private final int jumlahOrang;
    private final double hargaSatuan;
    private double diskonPersen;
    private final List<AddOnItem> addOns = new ArrayList<>();
    private MetodeBayar metode;
    private StatusReservasi status = StatusReservasi.MENUNGGU;
    private StatusPembayaran statusBayar = StatusPembayaran.BELUM_BAYAR;

    protected Reservasi(User customer, int idLayanan, LocalDate mulai, LocalDate selesai,
                        LocalTime jam, int jumlahOrang, double hargaSatuan) {
        this.customer = customer;
        this.idLayanan = idLayanan;
        this.tanggalMulai = mulai;
        this.tanggalSelesai = selesai;
        this.jam = jam;
        this.jumlahOrang = jumlahOrang;
        this.hargaSatuan = hargaSatuan;
        this.diskonPersen = customer.getDiskon();
    }

    public abstract String getJenis();
    public abstract double hitungHargaDasar();

    public double hitungSubtotal() {
        double total = hitungHargaDasar();
        for (AddOnItem a : addOns) total += a.getSubtotal();
        return total;
    }

    public double hitungDiskon() { return hitungSubtotal() * diskonPersen; }

    @Override
    public double hitungTotal() { return hitungSubtotal() - hitungDiskon(); }

    @Override
    public void pilihMetodeBayar(MetodeBayar metode) {
        this.metode = metode;
        this.status = metode == MetodeBayar.QR
                ? StatusReservasi.MENUNGGU : StatusReservasi.DIKONFIRMASI;
    }

    @Override
    public String generateBukti() {
        return "ROOMIFY\nKode   : " + kodeBooking
                + "\nNama   : " + customer.getNama()
                + "\nLayanan: " + getJenis()
                + "\nTanggal: " + FormatUtil.tanggal(tanggalMulai)
                + "\nTotal  : " + FormatUtil.rupiah(hitungTotal())
                + "\nStatus : " + status + " / " + statusBayar;
    }

    public void tambahAddOn(AddOnItem item) { addOns.add(item); }
    public List<AddOnItem> getAddOns() { return Collections.unmodifiableList(addOns); }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    @Override
    public String getKodeBooking() { return kodeBooking; }
    public void setKodeBooking(String kode) { this.kodeBooking = kode; }
    public User getCustomer() { return customer; }
    public int getIdLayanan() { return idLayanan; }
    public LocalDate getTanggalMulai() { return tanggalMulai; }
    public LocalDate getTanggalSelesai() { return tanggalSelesai; }
    public LocalTime getJam() { return jam; }
    public int getJumlahOrang() { return jumlahOrang; }
    public double getHargaSatuan() { return hargaSatuan; }
    public double getDiskonPersen() { return diskonPersen; }
    public void setDiskonPersen(double d) { this.diskonPersen = d; }
    public MetodeBayar getMetode() { return metode; }
    public StatusReservasi getStatus() { return status; }
    public void setStatus(StatusReservasi s) { this.status = s; }
    public StatusPembayaran getStatusBayar() { return statusBayar; }
    public void setStatusBayar(StatusPembayaran s) { this.statusBayar = s; }
}