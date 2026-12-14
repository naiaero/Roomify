package DAO;

import config.DatabaseConnection;
import model.Kamar;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class KamarDAO {
    public List<Kamar> getAll() throws SQLException {
        return query("SELECT * FROM kamar WHERE aktif ORDER BY nomor");
    }

    public List<Kamar> getTersedia(LocalDate masuk, LocalDate keluar) throws SQLException {
        return query("SELECT * FROM kamar WHERE aktif AND id NOT IN (SELECT id_layanan FROM reservasi "
            + "WHERE jenis='KAMAR' AND " + ReservasiDAO.AKTIF
            + " AND tgl_mulai < ? AND tgl_selesai > ?) ORDER BY nomor",
            Date.valueOf(keluar), Date.valueOf(masuk));
    }

    public void tambah(Kamar k) throws SQLException {
        update("INSERT INTO kamar (nomor,tipe,harga,kapasitas) VALUES (?,?,?,?)",
            k.getNomor(), k.getTipe(), k.getHarga(), k.getKapasitas());
    }

    public void ubah(Kamar k) throws SQLException {
        update("UPDATE kamar SET nomor=?,tipe=?,harga=?,kapasitas=? WHERE id=?",
            k.getNomor(), k.getTipe(), k.getHarga(), k.getKapasitas(), k.getId());
    }

    // soft delete
    public void hapus(int id) throws SQLException {
        update("UPDATE kamar SET aktif=FALSE WHERE id=?", id);
    }

    private List<Kamar> query(String sql, Object... param) throws SQLException {
        List<Kamar> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            for (int i = 0; i < param.length; i++) p.setObject(i + 1, param[i]);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) list.add(new Kamar(r.getInt("id"), r.getString("nomor"),
                    r.getString("tipe"), r.getDouble("harga"), r.getInt("kapasitas")));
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
