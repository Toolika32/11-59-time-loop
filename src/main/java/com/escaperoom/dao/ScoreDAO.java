package com.escaperoom.dao;

import com.escaperoom.util.DBConnection;
import java.sql.*;
import java.util.*;


public class ScoreDAO {
    public void save(String player, int loops, long seconds) throws SQLException {
        String sql = "INSERT INTO scores (player, loops, elapsed_seconds) VALUES (?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, player); 
            ps.setInt(2, loops);
            ps.setLong(3, seconds);
            ps.executeUpdate();
        }
    }

    public List<String[]> top10() throws SQLException {
        String sql = "SELECT player, loops, elapsed_seconds FROM scores ORDER BY loops, elapsed_seconds LIMIT 10";
        List<String[]> rows = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new String[]{rs.getString("player"), rs.getString("loops"), rs.getString("elapsed_seconds")});
            }
        }
        return rows;
    }
}
