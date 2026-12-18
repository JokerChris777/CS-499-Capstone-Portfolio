package com.gamingroom;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Manages SQLite JDBC connections, foreign key enforcement, and schema initialization.
 *
 * @author Christopher Passerini
 * @version 4.0 (CS 499 Milestone Four Enhancement)
 */
public class DatabaseHelper {
	private static final String DEFAULT_DB_URL = "jdbc:sqlite:gamingroom.db";
	private static String dbUrl = DEFAULT_DB_URL;

	public static void setDatabaseUrl(String url) {
		dbUrl = url;
	}

	public static Connection getConnection() throws SQLException {
		Connection conn = DriverManager.getConnection(dbUrl);
		try (Statement stmt = conn.createStatement()) {
			stmt.execute("PRAGMA foreign_keys = ON;");
		}
		return conn;
	}

	public static void initializeDatabase() {
		String createGamesTable = "CREATE TABLE IF NOT EXISTS games ("
				+ "game_id INTEGER PRIMARY KEY AUTOINCREMENT, "
				+ "name TEXT NOT NULL UNIQUE COLLATE NOCASE"
				+ ");";

		String createTeamsTable = "CREATE TABLE IF NOT EXISTS teams ("
				+ "team_id INTEGER PRIMARY KEY AUTOINCREMENT, "
				+ "game_id INTEGER NOT NULL, "
				+ "name TEXT NOT NULL COLLATE NOCASE, "
				+ "UNIQUE(game_id, name), "
				+ "FOREIGN KEY (game_id) REFERENCES games(game_id) ON DELETE CASCADE"
				+ ");";

		String createPlayersTable = "CREATE TABLE IF NOT EXISTS players ("
				+ "player_id INTEGER PRIMARY KEY AUTOINCREMENT, "
				+ "team_id INTEGER NOT NULL, "
				+ "name TEXT NOT NULL COLLATE NOCASE, "
				+ "score INTEGER NOT NULL DEFAULT 0 CHECK (score >= 0), "
				+ "UNIQUE(team_id, name), "
				+ "FOREIGN KEY (team_id) REFERENCES teams(team_id) ON DELETE CASCADE"
				+ ");";

		String[] indexes = {
			"CREATE INDEX IF NOT EXISTS idx_games_name ON games(name);",
			"CREATE INDEX IF NOT EXISTS idx_teams_game_id ON teams(game_id);",
			"CREATE INDEX IF NOT EXISTS idx_teams_name ON teams(name);",
			"CREATE INDEX IF NOT EXISTS idx_players_team_id ON players(team_id);",
			"CREATE INDEX IF NOT EXISTS idx_players_score ON players(score DESC);"
		};

		try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
			stmt.execute(createGamesTable);
			stmt.execute(createTeamsTable);
			stmt.execute(createPlayersTable);
			for (String idx : indexes) {
				stmt.execute(idx);
			}
		} catch (SQLException e) {
			throw new RuntimeException("Failed to initialize SQLite database schema: " + e.getMessage(), e);
		}
	}
}