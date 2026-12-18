package DAO;

import config.DatabaseConnection;
import model.Kamar;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class KamarDAO {
    private static volatile boolean schemaChecked = false;

    private static void ensureTanggalColumn(Connection c) throws SQLException {
        if (schemaChecked) return;
        DatabaseMetaData meta = c.getMetaData();
        boolean hasTanggal = false;
        try (ResultSet cols = meta.getColumns(c.getCatalog(), null, "kamar", "tanggal")) {
            hasTanggal = cols.next();
        }
        if (!hasTanggal) {
            try (Statement st = c.createStatement()) {
                st.executeUpdate("ALTER TABLE kamar ADD COLUMN tanggal DATE NULL AFTER nomor");
                st.executeUpdate("UPDATE kamar SET tanggal = CURDATE() WHERE tanggal IS NULL");
            }
        }
        boolean hasOldUnique = false;
        boolean hasCompositeUnique = false;
        try (ResultSet idx = meta.getIndexInfo(c.getCatalog(), null, "kamar", true, false)) {
            while (idx.next()) {
                String name = idx.getString("INDEX_NAME");
                if ("nomor".equalsIgnoreCase(name)) hasOldUnique = true;
                if ("nomor_tanggal".equalsIgnoreCase(name)) hasCompositeUnique = true;
            }
        }
        if (hasOldUnique || !hasCompositeUnique) {
            try (Statement st = c.createStatement()) {
                if (hasOldUnique) st.executeUpdate("ALTER TABLE kamar DROP INDEX nomor");
                if (!hasCompositeUnique) st.executeUpdate("ALTER TABLE kamar ADD UNIQUE KEY nomor_tanggal (nomor, tanggal)");
            }
        }
        schemaChecked = true;
    }

    public List<Kamar> getAll() throws SQLException {
        return query("SELECT * FROM kamar WHERE aktif ORDER BY tanggal, nomor");
    }

    public List<Kamar> getTersedia(LocalDate masuk, LocalDate keluar) throws SQLException {
        return query("SELECT * FROM kamar WHERE aktif AND tanggal=? AND id NOT IN (SELECT id_layanan FROM reservasi "
            + "WHERE jenis='KAMAR' AND " + ReservasiDAO.AKTIF
            + " AND tgl_mulai < ? AND tgl_selesai > ?) ORDER BY nomor",
            Date.valueOf(masuk), Date.valueOf(keluar), Date.valueOf(masuk));
    }

    public void tambah(Kamar k) throws SQLException {
        update("INSERT INTO kamar (nomor,tanggal,tipe,harga,kapasitas) VALUES (?,?,?,?,?)",
            k.getNomor(), Date.valueOf(k.getTanggal()), k.getTipe(), k.getHarga(), k.getKapasitas());
    }

    public void ubah(Kamar k) throws SQLException {
        update("UPDATE kamar SET nomor=?,tanggal=?,tipe=?,harga=?,kapasitas=? WHERE id=?",
            k.getNomor(), Date.valueOf(k.getTanggal()), k.getTipe(), k.getHarga(), k.getKapasitas(), k.getId());
    }

    // soft delete
    public void hapus(int id) throws SQLException {
        update("UPDATE kamar SET aktif=FALSE WHERE id=?", id);
    }

    private List<Kamar> query(String sql, Object... param) throws SQLException {
        List<Kamar> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection()) {
            ensureTanggalColumn(c);
            try (PreparedStatement p = c.prepareStatement(sql)) {
                for (int i = 0; i < param.length; i++) p.setObject(i + 1, param[i]);
                try (ResultSet r = p.executeQuery()) {
                    while (r.next()) {
                        Date d = r.getDate("tanggal");
                        LocalDate tanggal = d != null ? d.toLocalDate() : LocalDate.now();
                        list.add(new Kamar(r.getInt("id"), r.getString("nomor"),
                                tanggal, r.getString("tipe"), r.getDouble("harga"), r.getInt("kapasitas")));
                    }
                }
            }
        }
        return list;
    }

    private void update(String sql, Object... param) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) {
            ensureTanggalColumn(c);
            try (PreparedStatement p = c.prepareStatement(sql)) {
                for (int i = 0; i < param.length; i++) p.setObject(i + 1, param[i]);
                p.executeUpdate();
            }
        }
    }
}
