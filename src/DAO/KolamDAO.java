package DAO;

import config.DatabaseConnection;
import model.SesiKolam;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class KolamDAO {
    public List<SesiKolam> getAll() throws SQLException {
        List<SesiKolam> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
            PreparedStatement p = c.prepareStatement("SELECT * FROM sesi_kolam WHERE aktif ORDER BY jam_mulai");
            ResultSet r = p.executeQuery()) {
            while (r.next()) list.add(new SesiKolam(r.getInt("id"), r.getString("nama"),
                r.getTime("jam_mulai").toLocalTime(), r.getTime("jam_selesai").toLocalTime(),
                r.getDouble("harga"), r.getInt("kuota")));
        }
        return list;
    }

    public int getSisaKuota(int idSesi, LocalDate tanggal) throws SQLException {
        String sql = "SELECT s.kuota - COALESCE((SELECT SUM(jumlah_orang) FROM reservasi WHERE jenis='KOLAM' "
            + "AND id_layanan=s.id AND tgl_mulai=? AND " + ReservasiDAO.AKTIF + "),0) "
            + "FROM sesi_kolam s WHERE s.id=? AND s.aktif";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setDate(1, Date.valueOf(tanggal));
            p.setInt(2, idSesi);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? r.getInt(1) : 0;
            }
        }
    }

    public void tambah(SesiKolam s) throws SQLException {
        update("INSERT INTO sesi_kolam (nama,jam_mulai,jam_selesai,harga,kuota) VALUES (?,?,?,?,?)",
            s.getNama(), Time.valueOf(s.getJamMulai()), Time.valueOf(s.getJamSelesai()),
            s.getHarga(), s.getKuota());
    }

    public void ubah(SesiKolam s) throws SQLException {
        update("UPDATE sesi_kolam SET nama=?,jam_mulai=?,jam_selesai=?,harga=?,kuota=? WHERE id=?",
            s.getNama(), Time.valueOf(s.getJamMulai()), Time.valueOf(s.getJamSelesai()),
            s.getHarga(), s.getKuota(), s.getId());
    }

    public void hapus(int id) throws SQLException {
        update("UPDATE sesi_kolam SET aktif=FALSE WHERE id=?", id);
    }

    private void update(String sql, Object... param) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            for (int i = 0; i < param.length; i++) p.setObject(i + 1, param[i]);
            p.executeUpdate();
        }
    }
}
