package thread;

import DAO.ReservasiDAO;

public class ReservationCleanupThread extends Thread {
    private static final long INTERVAL_MS = 15_000;
    private final ReservasiDAO dao = new ReservasiDAO();
    private final Runnable onExpired;

    public ReservationCleanupThread(Runnable onExpired) {
        super("reservation-cleaner");
        this.onExpired = onExpired;
        setDaemon(true);
    }

    @Override
    public void run() {
        while (!isInterrupted()) {
            try {
                int jumlah = dao.expireKadaluarsa();
                if (jumlah > 0 && onExpired != null) onExpired.run();
            } catch (Exception e) {
                // thread tetap hidup walau database sedang bermasalah
                System.err.println("Cleaner: " + e.getMessage());
            }
            try {
                Thread.sleep(INTERVAL_MS);
            } catch (InterruptedException e) {
                interrupt();
            }
        }
    }
}