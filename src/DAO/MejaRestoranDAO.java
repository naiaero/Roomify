package DAO;

import config.DatabaseConnection;
import model.MejaRestoran;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class MejaRestoranDAO {
    public List<MejaRestoran> getAll() throws SQLException {
        return query("SELECT * FROM meja_restoran WHERE aktif ORDER BY nomor");
    }

    // satu meja dianggap terpakai 2 jam
    public List<MejaRestoran> getTersedia(LocalDate tanggal, LocalTime jam) throws SQLException {
        return query("SELECT * FROM meja_restoran WHERE aktif AND id NOT IN (SELECT id_layanan FROM reservasi "
            + "WHERE jenis='RESTO' AND " + ReservasiDAO.AKTIF + " AND tgl_mulai=? "
            + "AND ABS(TIME_TO_SEC(jam) - TIME_TO_SEC(?)) < 7200) ORDER BY nomor",
            Date.valueOf(tanggal), Time.valueOf(jam));
    }

    public void tambah(MejaRestoran m) throws SQLException {
        update("INSERT INTO meja_restoran (nomor,kapasitas,biaya) VALUES (?,?,?)",
            m.getNomor(), m.getKapasitas(), m.getBiaya());
    }

    public void ubah(MejaRestoran m) throws SQLException {
        update("UPDATE meja_restoran SET nomor=?,kapasitas=?,biaya=? WHERE id=?",
            m.getNomor(), m.getKapasitas(), m.getBiaya(), m.getId());
    }

    public void hapus(int id) throws SQLException {
        update("UPDATE meja_restoran SET aktif=FALSE WHERE id=?", id);
    }

    private List<MejaRestoran> query(String sql, Object... param) throws SQLException {
        List<MejaRestoran> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            for (int i = 0; i < param.length; i++) p.setObject(i + 1, param[i]);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) list.add(new MejaRestoran(r.getInt("id"), r.getString("nomor"),
                    r.getInt("kapasitas"), r.getDouble("biaya")));
            }
        }
        return list;
    }

    private void update(String sql, Object... param) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            for (int i = 0; i < param.length; i++) p.setObject(i + 1, param[i]);
            p.executeUpdate();
        }
    }
}
