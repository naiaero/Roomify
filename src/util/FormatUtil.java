package util;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class FormatUtil {
    private static final Locale ID = new Locale("id", "ID");

    private FormatUtil() {}

    public static String rupiah(double nilai) {
        NumberFormat f = NumberFormat.getNumberInstance(ID);
        f.setMaximumFractionDigits(0);
        return "Rp " + f.format(nilai);
    }

    public static String tanggal(LocalDate t) {
        return t == null ? "-" : t.format(DateTimeFormatter.ofPattern("dd MMM yyyy", ID));
    }

    public static String waktu(LocalDateTime t) {
        return t == null ? "-" : t.format(DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", ID));
    }

    public static String hitungMundur(long detik) {
        long d = Math.max(0, detik);
        return String.format("%02d:%02d", d / 60, d % 60);
    }
}