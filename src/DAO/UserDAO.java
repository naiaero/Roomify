package DAO;

import config.DatabaseConnection;
import model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    // return null kalau username/password salah
    public User login(String username, String password) throws SQLException {
        String sql = "SELECT * FROM users WHERE username=? AND password=SHA2(?,256)";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, username);
            p.setString(2, password);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? map(r) : null;
            }
        }
    }

    public boolean register(String username, String password, String nama, String noHp) throws SQLException {
        String sql = "INSERT INTO users (username,password,nama,no_hp) VALUES (?,SHA2(?,256),?,?)";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, username);
            p.setString(2, password);
            p.setString(3, nama);
            p.setString(4, noHp);
            return p.executeUpdate() == 1;
        }
    }

    public boolean upgradeMember(int userId) throws SQLException {
        return ubahStatusMember(userId, true);
    }

    public boolean ubahStatusMember(int userId, boolean member) throws SQLException {
        String sql = "UPDATE users SET role=? WHERE id=? AND role<>'ADMIN'";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, member ? "MEMBER" : "REGULER");
            p.setInt(2, userId);
            return p.executeUpdate() == 1;
        }
    }

    public boolean updateProfile(int userId, String nama, String noHp) throws SQLException {
        // Username sengaja tidak diubah karena hanya dibuat sekali saat registrasi
        String sql = "UPDATE users SET nama=?, no_hp=? WHERE id=?";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, nama);
            p.setString(2, noHp);
            p.setInt(3, userId);
            return p.executeUpdate() == 1;
        }
    }

    public boolean ubahPassword(int userId, String passwordLama, String passwordBaru) throws SQLException {
        String sql = "UPDATE users SET password=SHA2(?,256) WHERE id=? AND password=SHA2(?,256)";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, passwordBaru);
            p.setInt(2, userId);
            p.setString(3, passwordLama);
            return p.executeUpdate() == 1;
        }
    }

    public List<User> getAllCustomer() throws SQLException {
        List<User> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
            PreparedStatement p = c.prepareStatement("SELECT * FROM users WHERE role<>'ADMIN' ORDER BY nama");
            ResultSet r = p.executeQuery()) {
            while (r.next()) list.add(map(r));
        }
        return list;
    }

    private User map(ResultSet r) throws SQLException {
        int id = r.getInt("id");
        String un = r.getString("username"), nm = r.getString("nama"), hp = r.getString("no_hp");
        switch (r.getString("role")) {
            case "ADMIN": return new Admin(id, un, nm, hp);
            case "MEMBER": return new CustomerMember(id, un, nm, hp);
            default: return new CustomerReguler(id, un, nm, hp);
        }
    }
}