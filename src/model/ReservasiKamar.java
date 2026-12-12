package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class ReservasiKamar extends Reservasi {
    public ReservasiKamar(User u, int idKamar, LocalDate masuk, LocalDate keluar, int orang, double hargaPerMalam) {
        super(u, idKamar, masuk, keluar, null, orang, hargaPerMalam);
    }
    @Override public String getJenis() { return "KAMAR"; }
    @Override public double hitungHargaDasar() {
        return getHargaSatuan() * ChronoUnit.DAYS.between(getTanggalMulai(), getTanggalSelesai());
    }
}