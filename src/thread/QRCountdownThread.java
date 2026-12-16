package thread;

import javax.swing.SwingUtilities;
import java.util.function.LongConsumer;

/**
 * Thread hitung mundur pembayaran QR (default 2 menit / 120 detik).
 * Memperbarui komponen Swing melalui EDT dan memicu callback saat waktu habis.
 */
public class QRCountdownThread extends Thread {
    public static final long DURASI_DEFAULT_DETIK = 120L;

    private final long detikAwal;
    private final LongConsumer onTick;
    private final Runnable onExpired;
    private volatile boolean stopped;

    public QRCountdownThread(LongConsumer onTick, Runnable onExpired) {
        this(DURASI_DEFAULT_DETIK, onTick, onExpired);
    }

    public QRCountdownThread(long detikAwal, LongConsumer onTick, Runnable onExpired) {
        super("qr-countdown");
        this.detikAwal = Math.max(0L, detikAwal);
        this.onTick = onTick;
        this.onExpired = onExpired;
        setDaemon(true);
    }

    public void stopCountdown() {
        stopped = true;
        interrupt();
    }

    @Override
    public void run() {
        long sisa = detikAwal;
        while (!stopped && !isInterrupted()) {
            final long detikSekarang = sisa;
            if (onTick != null) {
                SwingUtilities.invokeLater(() -> {
                    if (!stopped) onTick.accept(detikSekarang);
                });
            }
            if (detikSekarang <= 0) {
                if (!stopped && onExpired != null) {
                    SwingUtilities.invokeLater(() -> {
                        if (!stopped) onExpired.run();
                    });
                }
                break;
            }
            try {
                Thread.sleep(1000L);
            } catch (InterruptedException e) {
                if (stopped) break;
                interrupt();
                break;
            }
            sisa--;
        }
    }
}
