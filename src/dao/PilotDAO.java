package dao;

import exception.ShooterDatabaseException;
import model.PilotProfile;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PilotDAO {
    public void upsertPilot(String callsign, String mode) throws ShooterDatabaseException {
        String sql = "INSERT INTO pilots (callsign, favorite_mode) VALUES (?, ?) " +
                     "ON DUPLICATE KEY UPDATE favorite_mode = VALUES(favorite_mode)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, callsign);
            ps.setString(2, mode);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ShooterDatabaseException("Gagal menyimpan profil pilot ke basis data. Pastikan MySQL aktif.", e);
        }
    }

    public List<PilotProfile> findAllPilots() throws ShooterDatabaseException {
        List<PilotProfile> list = new ArrayList<>();
        String sql = "SELECT id, callsign, favorite_mode FROM pilots ORDER BY callsign ASC";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new PilotProfile(rs.getInt("id"), rs.getString("callsign"), rs.getString("favorite_mode")));
            }
            return list;
        } catch (SQLException e) {
            throw new ShooterDatabaseException("Gagal memuat daftar pilot dari basis data.", e);
        }
    }

    public void deletePilotByCallsign(String callsign) throws ShooterDatabaseException {
        String sql = "DELETE FROM pilots WHERE callsign = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, callsign);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ShooterDatabaseException("Gagal menghapus data pilot dari basis data.", e);
        }
    }
}