package DAO;

import config.DatabaseConnection;
import model.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class ReservasiDAO {
    static final String AKTIF = "status IN ('MENUNGGU','DIKONFIRMASI','CHECK_IN') "
        + "AND (expired_at IS NULL OR expired_at > NOW())";

        public Reservasi simpan(Reservasi r) throws SQLException {
        if (r.getMetode() == null) throw new SQLException("Metode bayar belum dipilih");
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            c.setAutoCommit(false);
            try {
                cekKetersediaan(c, r);
                insertInduk(c, r);
                insertAddOn(c, r);
                c.commit();
                return r;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private void cekKetersediaan(Connection c, Reservasi r) throws SQLException {
        if (r.getJumlahOrang() <= 0) throw new SQLException("Jumlah orang harus lebih dari 0");
        if (r.getTanggalMulai().isBefore(LocalDate.now())) throw new SQLException("Tanggal sudah lewat");
        boolean kamar = r.getJenis().equals("KAMAR");
        boolean kolam = r.getJenis().equals("KOLAM");
        if (kamar && !r.getTanggalSelesai().isAfter(r.getTanggalMulai()))
            throw new SQLException("Tanggal check-out harus setelah check-in");

        String tabel = kamar ? "kamar" : kolam ? "sesi_kolam" : "meja_restoran";
        String kolom = kolam ? "kuota" : "kapasitas";
        int batas;
        // mengunci baris layanan agar tidak terjadi double booking
        try (PreparedStatement p = c.prepareStatement(
                "SELECT " + kolom + " FROM " + tabel + " WHERE id=? AND aktif FOR UPDATE")) {
            p.setInt(1, r.getIdLayanan());
            try (ResultSet rs = p.executeQuery()) {
                if (!rs.next()) throw new SQLException("Layanan tidak ditemukan");
                batas = rs.getInt(1);
            }
        }

        String sql = "SELECT COUNT(*), COALESCE(SUM(jumlah_orang),0) FROM reservasi "
                + "WHERE jenis=? AND id_layanan=? AND " + AKTIF;
        if (kamar) sql += " AND tgl_mulai < ? AND tgl_selesai > ?";
        else if (kolam) sql += " AND tgl_mulai = ?";
        else sql += " AND tgl_mulai = ? AND ABS(TIME_TO_SEC(jam) - TIME_TO_SEC(?)) < 7200";

        try (PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, r.getJenis());
            p.setInt(2, r.getIdLayanan());
            if (kamar) {
                p.setDate(3, Date.valueOf(r.getTanggalSelesai()));
                p.setDate(4, Date.valueOf(r.getTanggalMulai()));
            } else {
                p.setDate(3, Date.valueOf(r.getTanggalMulai()));
                if (!kolam) p.setTime(4, Time.valueOf(r.getJam()));
            }
            try (ResultSet rs = p.executeQuery()) {
                rs.next();
                if (kolam) {
                    if (rs.getInt(2) + r.getJumlahOrang() > batas) throw new SQLException("Kuota kolam tidak cukup");
                } else {
                    if (r.getJumlahOrang() > batas) throw new SQLException("Melebihi kapasitas");
                    if (rs.getInt(1) > 0) throw new SQLException("Sudah dipesan pada waktu tersebut");
                }
            }
        }
    }

    private void insertInduk(Connection c, Reservasi r) throws SQLException {
        String sql = "INSERT INTO reservasi (kode,user_id,jenis,id_layanan,tgl_mulai,tgl_selesai,jam,"
                + "jumlah_orang,harga_satuan,diskon_persen,total,metode,status,status_bayar,expired_at) "
                + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,IF(?='QR', NOW() + INTERVAL 120 SECOND, NULL))";
        try (PreparedStatement p = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            p.setString(1, r.getKodeBooking());
            p.setInt(2, r.getCustomer().getId());
            p.setString(3, r.getJenis());
            p.setInt(4, r.getIdLayanan());
            p.setDate(5, Date.valueOf(r.getTanggalMulai()));
            p.setDate(6, Date.valueOf(r.getTanggalSelesai()));
            p.setTime(7, r.getJam() == null ? null : Time.valueOf(r.getJam()));
            p.setInt(8, r.getJumlahOrang());
            p.setDouble(9, r.getHargaSatuan());
            p.setDouble(10, r.getDiskonPersen());
            p.setDouble(11, r.hitungTotal());
            p.setString(12, r.getMetode().name());
            p.setString(13, r.getStatus().name());
            p.setString(14, r.getStatusBayar().name());
            p.setString(15, r.getMetode().name());
            p.executeUpdate();
            try (ResultSet k = p.getGeneratedKeys()) {
                k.next();
                r.setId(k.getInt(1));
            }
        }
    }

    private void insertAddOn(Connection c, Reservasi r) throws SQLException {
        try (PreparedStatement p = c.prepareStatement(
                "INSERT INTO reservasi_addon (reservasi_id,nama,harga,jumlah) VALUES (?,?,?,?)")) {
            for (AddOnItem a : r.getAddOns()) {
                p.setInt(1, r.getId());
                p.setString(2, a.getNama());
                p.setDouble(3, a.getHarga());
                p.setInt(4, a.getJumlah());
                p.executeUpdate();
            }
        }
    }

    //Update status, return false kalau syarat tidak terpenuhi
    public boolean konfirmasiBayarQR(int id) throws SQLException {
        return ubah("UPDATE reservasi SET status_bayar='MENUNGGU_VERIFIKASI', expired_at=NULL "
                + "WHERE id=? AND metode='QR' AND status='MENUNGGU' AND expired_at > NOW()", id);
    }

    public boolean verifikasiBayarQR(int id) throws SQLException {
        return ubah("UPDATE reservasi SET status='DIKONFIRMASI', status_bayar='LUNAS' "
                + "WHERE id=? AND status='MENUNGGU' AND status_bayar='MENUNGGU_VERIFIKASI'", id);
    }

    public boolean lunasiDiTempat(int id) throws SQLException {
        return ubah("UPDATE reservasi SET status_bayar='LUNAS' "
                + "WHERE id=? AND metode='ON_SITE' AND status='DIKONFIRMASI'", id);
    }

    public boolean checkIn(int id) throws SQLException {
        return ubah("UPDATE reservasi SET status='CHECK_IN' "
                + "WHERE id=? AND status='DIKONFIRMASI' AND status_bayar='LUNAS'", id);
    }

    public boolean checkOut(int id) throws SQLException {
        return ubah("UPDATE reservasi SET status='CHECK_OUT' WHERE id=? AND status='CHECK_IN'", id);
    }

    public boolean batal(int id) throws SQLException {
        return ubah("UPDATE reservasi SET status='BATAL', expired_at=NULL "
                + "WHERE id=? AND status IN ('MENUNGGU','DIKONFIRMASI')", id);
    }

    public int expireKadaluarsa() throws SQLException {
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement p = c.prepareStatement(
                "UPDATE reservasi SET status='EXPIRED' WHERE status='MENUNGGU' AND expired_at <= NOW()")) {
            return p.executeUpdate();
        }
    }

    public long getSisaDetik(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement p = c.prepareStatement(
                "SELECT TIMESTAMPDIFF(SECOND, NOW(), expired_at) FROM reservasi WHERE id=?")) {
            p.setInt(1, id);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? Math.max(0, r.getLong(1)) : 0;
            }
        }
    }

    private boolean ubah(String sql, int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, id);
            return p.executeUpdate() == 1;
        }
    }

    //Pembacaan data
    public List<Reservasi> findAll() throws SQLException {
        return cari("1=1");
    }

    public List<Reservasi> findByCustomer(int userId) throws SQLException {
        return cari("r.user_id=?", userId);
    }

    private List<Reservasi> cari(String where, Object... param) throws SQLException {
        String sql = "SELECT r.*, u.username, u.nama, u.no_hp, u.role FROM reservasi r "
                + "JOIN users u ON u.id=r.user_id WHERE " + where + " ORDER BY r.dibuat DESC";
        List<Reservasi> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            for (int i = 0; i < param.length; i++) p.setObject(i + 1, param[i]);
            try (ResultSet rs = p.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
            for (Reservasi r : list) muatAddOn(c, r);
        }
        return list;
    }

    private Reservasi map(ResultSet rs) throws SQLException {
        int uid = rs.getInt("user_id");
        User u = rs.getString("role").equals("MEMBER")
                ? new CustomerMember(uid, rs.getString("username"), rs.getString("nama"), rs.getString("no_hp"))
                : new CustomerReguler(uid, rs.getString("username"), rs.getString("nama"), rs.getString("no_hp"));
        int idL = rs.getInt("id_layanan"), orang = rs.getInt("jumlah_orang");
        double harga = rs.getDouble("harga_satuan");
        LocalDate mulai = rs.getDate("tgl_mulai").toLocalDate();
        Reservasi r;
        switch (rs.getString("jenis")) {
            case "KAMAR":
                r = new ReservasiKamar(u, idL, mulai, rs.getDate("tgl_selesai").toLocalDate(), orang, harga);
                break;
            case "RESTO":
                LocalTime jam = rs.getTime("jam").toLocalTime();
                r = new ReservasiResto(u, idL, mulai, jam, orang, harga);
                break;
            default:
                r = new ReservasiKolam(u, idL, mulai, orang, harga);
        }
        r.setId(rs.getInt("id"));
        r.setKodeBooking(rs.getString("kode"));
        r.setDiskonPersen(rs.getDouble("diskon_persen"));
        r.pilihMetodeBayar(MetodeBayar.valueOf(rs.getString("metode")));
        r.setStatus(StatusReservasi.valueOf(rs.getString("status")));
        r.setStatusBayar(StatusPembayaran.valueOf(rs.getString("status_bayar")));
        return r;
    }

    private void muatAddOn(Connection c, Reservasi r) throws SQLException {
        try (PreparedStatement p = c.prepareStatement("SELECT * FROM reservasi_addon WHERE reservasi_id=?")) {
            p.setInt(1, r.getId());
            try (ResultSet rs = p.executeQuery()) {
                while (rs.next()) r.tambahAddOn(new AddOnItem(
                        rs.getString("nama"), rs.getDouble("harga"), rs.getInt("jumlah")));
            }
        }
    }
}