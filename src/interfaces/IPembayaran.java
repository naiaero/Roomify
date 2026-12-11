package interfaces;
import model.MetodeBayar;

public interface IPembayaran {
    double hitungTotal();
    void pilihMetodeBayar(MetodeBayar metode);
}
