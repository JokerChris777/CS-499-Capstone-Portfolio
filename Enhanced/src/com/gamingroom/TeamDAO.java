package com.gamingroom;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for CRUD operations on the teams table using PreparedStatements.
 *
 * @author Christopher Passerini
 * @version 4.0 (CS 499 Milestone Four Enhancement)
 */
public class TeamDAO {

	public Team create(long gameId, String name) throws SQLException {
		Team existing = findByGameAndName(gameId, name);
		if (existing != null) {
			return existing;
		}

		String sql = "INSERT INTO teams (game_id, name) VALUES (?, ?)";
		try (Connection conn = DatabaseHelper.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			pstmt.setLong(1, gameId);
			pstmt.setString(2, name.trim());
			pstmt.executeUpdate();

			try (ResultSet keys = pstmt.getGeneratedKeys()) {
				if (keys.next()) {
					return new Team(keys.getLong(1), name.trim());
				}
			}
		}
		throw new SQLException("Creating team failed, no ID obtained.");
	}

	public Team findByGameAndName(long gameId, String name) throws SQLException {
		if (name == null) {
			return null;
		}
		String sql = "SELECT team_id, name FROM teams WHERE game_id = ? AND LOWER(name) = LOWER(?)";
		try (Connection conn = DatabaseHelper.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setLong(1, gameId);
			pstmt.setString(2, name.trim());
			try (ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					return new Team(rs.getLong("team_id"), rs.getString("name"));
				}
			}
		}
		return null;
	}

	public List<Team> findByGameId(long gameId) throws SQLException {
		List<Team> teams = new ArrayList<>();
		String sql = "SELECT team_id, name FROM teams WHERE game_id = ? ORDER BY team_id ASC";
		try (Connection conn = DatabaseHelper.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setLong(1, gameId);
			try (ResultSet rs = pstmt.executeQuery()) {
				while (rs.next()) {
					teams.add(new Team(rs.getLong("team_id"), rs.getString("name")));
				}
			}
		}
		return teams;
	}

	public boolean updateName(long teamId, String newName) throws SQLException {
		String sql = "UPDATE teams SET name = ? WHERE team_id = ?";
		try (Connection conn = DatabaseHelper.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, newName.trim());
			pstmt.setLong(2, teamId);
			return pstmt.executeUpdate() > 0;
		}
	}

	public boolean delete(long teamId) throws SQLException {
		String sql = "DELETE FROM teams WHERE team_id = ?";
		try (Connection conn = DatabaseHelper.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setLong(1, teamId);
			return pstmt.executeUpdate() > 0;
		}
	}
}