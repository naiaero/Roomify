package model;

import java.time.LocalDate;
import java.time.LocalTime;

public class ReservasiResto extends Reservasi {
    public ReservasiResto(User u, int idMeja, LocalDate tanggal, LocalTime jam, int orang, double biayaMeja) {
        super(u, idMeja, tanggal, tanggal, jam, orang, biayaMeja);
    }
    @Override public String getJenis() { return "RESTO"; }
    @Override public double hitungHargaDasar() { return getHargaSatuan(); }
}
