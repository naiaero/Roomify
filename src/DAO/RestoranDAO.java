package DAO;

import config.DatabaseConnection;
import model.MejaRestoran;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class RestoranDAO {
    private static volatile boolean schemaChecked = false;

    private static void ensureTanggalColumn(Connection c) throws SQLException {
        if (schemaChecked) return;
        DatabaseMetaData meta = c.getMetaData();
        boolean hasTanggal = false;
        try (ResultSet cols = meta.getColumns(c.getCatalog(), null, "meja_restoran", "tanggal")) {
            hasTanggal = cols.next();
        }
        if (!hasTanggal) {
            try (Statement st = c.createStatement()) {
                st.executeUpdate("ALTER TABLE meja_restoran ADD COLUMN tanggal DATE NULL AFTER nomor");
                st.executeUpdate("UPDATE meja_restoran SET tanggal = CURDATE() WHERE tanggal IS NULL");
            }
        }
        boolean hasOldUnique = false;
        boolean hasCompositeUnique = false;
        try (ResultSet idx = meta.getIndexInfo(c.getCatalog(), null, "meja_restoran", true, false)) {
            while (idx.next()) {
                String name = idx.getString("INDEX_NAME");
                if ("nomor".equalsIgnoreCase(name)) hasOldUnique = true;
                if ("nomor_tanggal".equalsIgnoreCase(name)) hasCompositeUnique = true;
            }
        }
        if (hasOldUnique || !hasCompositeUnique) {
            try (Statement st = c.createStatement()) {
                if (hasOldUnique) st.executeUpdate("ALTER TABLE meja_restoran DROP INDEX nomor");
                if (!hasCompositeUnique) st.executeUpdate("ALTER TABLE meja_restoran ADD UNIQUE KEY nomor_tanggal (nomor, tanggal)");
            }
        }
        schemaChecked = true;
    }

    public List<MejaRestoran> getAll() throws SQLException {
        return query("SELECT * FROM meja_restoran WHERE aktif ORDER BY tanggal, nomor");
    }

    // satu meja dianggap terpakai 2 jam dan sesuai tanggal ketersediaan meja
    public List<MejaRestoran> getTersedia(LocalDate tanggal, LocalTime jam) throws SQLException {
        return query("SELECT * FROM meja_restoran WHERE aktif AND tanggal=? AND id NOT IN (SELECT id_layanan FROM reservasi "
            + "WHERE jenis='RESTO' AND " + ReservasiDAO.AKTIF + " AND tgl_mulai=? "
            + "AND ABS(TIME_TO_SEC(jam) - TIME_TO_SEC(?)) < 7200) ORDER BY nomor",
            Date.valueOf(tanggal), Date.valueOf(tanggal), Time.valueOf(jam));
    }

    public void tambah(MejaRestoran m) throws SQLException {
        update("INSERT INTO meja_restoran (nomor,tanggal,kapasitas,biaya) VALUES (?,?,?,?)",
            m.getNomor(), Date.valueOf(m.getTanggal()), m.getKapasitas(), m.getBiaya());
    }

    public void ubah(MejaRestoran m) throws SQLException {
        update("UPDATE meja_restoran SET nomor=?,tanggal=?,kapasitas=?,biaya=? WHERE id=?",
            m.getNomor(), Date.valueOf(m.getTanggal()), m.getKapasitas(), m.getBiaya(), m.getId());
    }

    public void hapus(int id) throws SQLException {
        update("UPDATE meja_restoran SET aktif=FALSE WHERE id=?", id);
    }

    private List<MejaRestoran> query(String sql, Object... param) throws SQLException {
        List<MejaRestoran> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection()) {
            ensureTanggalColumn(c);
            try (PreparedStatement p = c.prepareStatement(sql)) {
                for (int i = 0; i < param.length; i++) p.setObject(i + 1, param[i]);
                try (ResultSet r = p.executeQuery()) {
                    while (r.next()) {
                        Date d = r.getDate("tanggal");
                        LocalDate tanggal = d != null ? d.toLocalDate() : LocalDate.now();
                        list.add(new MejaRestoran(r.getInt("id"), r.getString("nomor"),
                                tanggal, r.getInt("kapasitas"), r.getDouble("biaya")));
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
