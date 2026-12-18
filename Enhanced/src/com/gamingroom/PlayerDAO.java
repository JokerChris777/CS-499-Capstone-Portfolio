package com.gamingroom;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for CRUD operations on the players table using PreparedStatements.
 *
 * @author Christopher Passerini
 * @version 4.0 (CS 499 Milestone Four Enhancement)
 */
public class PlayerDAO {

	public Player create(long teamId, String name) throws SQLException {
		Player existing = findByTeamAndName(teamId, name);
		if (existing != null) {
			return existing;
		}

		String sql = "INSERT INTO players (team_id, name, score) VALUES (?, ?, 0)";
		try (Connection conn = DatabaseHelper.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			pstmt.setLong(1, teamId);
			pstmt.setString(2, name.trim());
			pstmt.executeUpdate();

			try (ResultSet keys = pstmt.getGeneratedKeys()) {
				if (keys.next()) {
					return new Player(keys.getLong(1), name.trim(), 0);
				}
			}
		}
		throw new SQLException("Creating player failed, no ID obtained.");
	}

	public Player findByTeamAndName(long teamId, String name) throws SQLException {
		if (name == null) {
			return null;
		}
		String sql = "SELECT player_id, name, score FROM players WHERE team_id = ? AND LOWER(name) = LOWER(?)";
		try (Connection conn = DatabaseHelper.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setLong(1, teamId);
			pstmt.setString(2, name.trim());
			try (ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					return new Player(rs.getLong("player_id"), rs.getString("name"), rs.getInt("score"));
				}
			}
		}
		return null;
	}

	public List<Player> findByTeamId(long teamId) throws SQLException {
		List<Player> players = new ArrayList<>();
		String sql = "SELECT player_id, name, score FROM players WHERE team_id = ? ORDER BY player_id ASC";
		try (Connection conn = DatabaseHelper.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setLong(1, teamId);
			try (ResultSet rs = pstmt.executeQuery()) {
				while (rs.next()) {
					players.add(new Player(rs.getLong("player_id"), rs.getString("name"), rs.getInt("score")));
				}
			}
		}
		return players;
	}

	public boolean updateScore(long playerId, int newScore) throws SQLException {
		if (newScore < 0) {
			throw new IllegalArgumentException("Player score cannot be negative.");
		}
		String sql = "UPDATE players SET score = ? WHERE player_id = ?";
		try (Connection conn = DatabaseHelper.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, newScore);
			pstmt.setLong(2, playerId);
			return pstmt.executeUpdate() > 0;
		}
	}

	public boolean delete(long playerId) throws SQLException {
		String sql = "DELETE FROM players WHERE player_id = ?";
		try (Connection conn = DatabaseHelper.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setLong(1, playerId);
			return pstmt.executeUpdate() > 0;
		}
	}
}