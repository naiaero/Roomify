package model;

import java.time.LocalDate;

public class ReservasiKolam extends Reservasi {
    public ReservasiKolam(User u, int idSesi, LocalDate tanggal, int orang, double hargaTiket) {
        super(u, idSesi, tanggal, tanggal, null, orang, hargaTiket);
    }
    @Override public String getJenis() { return "KOLAM"; }
    @Override public double hitungHargaDasar() { return getHargaSatuan() * getJumlahOrang(); }
}