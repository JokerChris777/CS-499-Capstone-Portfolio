package com.gamingroom;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for CRUD operations on the games table using PreparedStatements.
 *
 * @author Christopher Passerini
 * @version 4.0 (CS 499 Milestone Four Enhancement)
 */
public class GameDAO {

	public Game create(String name) throws SQLException {
		Game existing = findByName(name);
		if (existing != null) {
			return existing;
		}

		String sql = "INSERT INTO games (name) VALUES (?)";
		try (Connection conn = DatabaseHelper.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			pstmt.setString(1, name.trim());
			pstmt.executeUpdate();

			try (ResultSet keys = pstmt.getGeneratedKeys()) {
				if (keys.next()) {
					return new Game(keys.getLong(1), name.trim());
				}
			}
		}
		throw new SQLException("Creating game failed, no ID obtained.");
	}

	public Game findById(long id) throws SQLException {
		String sql = "SELECT game_id, name FROM games WHERE game_id = ?";
		try (Connection conn = DatabaseHelper.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setLong(1, id);
			try (ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					return new Game(rs.getLong("game_id"), rs.getString("name"));
				}
			}
		}
		return null;
	}

	public Game findByName(String name) throws SQLException {
		if (name == null) {
			return null;
		}
		String sql = "SELECT game_id, name FROM games WHERE LOWER(name) = LOWER(?)";
		try (Connection conn = DatabaseHelper.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, name.trim());
			try (ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					return new Game(rs.getLong("game_id"), rs.getString("name"));
				}
			}
		}
		return null;
	}

	public List<Game> findAll() throws SQLException {
		List<Game> games = new ArrayList<>();
		String sql = "SELECT game_id, name FROM games ORDER BY game_id ASC";
		try (Connection conn = DatabaseHelper.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql);
			 ResultSet rs = pstmt.executeQuery()) {
			while (rs.next()) {
				games.add(new Game(rs.getLong("game_id"), rs.getString("name")));
			}
		}
		return games;
	}

	public boolean updateName(long gameId, String newName) throws SQLException {
		String sql = "UPDATE games SET name = ? WHERE game_id = ?";
		try (Connection conn = DatabaseHelper.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, newName.trim());
			pstmt.setLong(2, gameId);
			return pstmt.executeUpdate() > 0;
		}
	}

	public boolean delete(long gameId) throws SQLException {
		String sql = "DELETE FROM games WHERE game_id = ?";
		try (Connection conn = DatabaseHelper.getConnection();
			 PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setLong(1, gameId);
			return pstmt.executeUpdate() > 0;
		}
	}
}