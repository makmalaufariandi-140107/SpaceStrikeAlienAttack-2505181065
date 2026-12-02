package dao;

import exception.ShooterDatabaseException;
import model.ScoreEntry;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ScoreDAO {
    public void insertScore(ScoreEntry entry) throws ShooterDatabaseException {
        String sql = "INSERT INTO high_scores (callsign, difficulty_mode, wave_reached, score) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, entry.getCallsign());
            ps.setString(2, entry.getDifficultyMode());
            ps.setInt(3, entry.getWaveReached());
            ps.setInt(4, entry.getScore());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new ShooterDatabaseException("Gagal menyimpan skor ke papan peringkat.", e);
        }
    }

    public List<ScoreEntry> getTopScores(int limit) throws ShooterDatabaseException {
        List<ScoreEntry> list = new ArrayList<>();
        String sql = "SELECT callsign, difficulty_mode, wave_reached, score FROM high_scores ORDER BY score DESC LIMIT ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new ScoreEntry(
                            rs.getString("callsign"),
                            rs.getString("difficulty_mode"),
                            rs.getInt("wave_reached"),
                            rs.getInt("score")
                    ));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new ShooterDatabaseException("Gagal membaca papan skor dari basis data.", e);
        }
    }
}