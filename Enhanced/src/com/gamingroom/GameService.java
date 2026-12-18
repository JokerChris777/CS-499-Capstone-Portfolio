package com.gamingroom;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Thread-safe Singleton service managing active games backed by SQLite JDBC DAOs,
 * O(1) concurrent hash maps, O(n log n) Merge Sort, and O(log n) Binary Search.
 *
 * @author Christopher Passerini
 * @version 4.0 (CS 499 Milestone Four Enhancement)
 */
public class GameService {
	private static volatile GameService instance;

	private final Map<Long, Game> gamesById = new ConcurrentHashMap<>();
	private final Map<String, Game> gamesByName = new ConcurrentHashMap<>();

	private final GameDAO gameDAO = new GameDAO();
	private final TeamDAO teamDAO = new TeamDAO();
	private final PlayerDAO playerDAO = new PlayerDAO();

	private GameService() {
		DatabaseHelper.initializeDatabase();
		loadFromDatabase();
	}

	public static GameService getInstance() {
		if (instance == null) {
			synchronized (GameService.class) {
				if (instance == null) {
					instance = new GameService();
				}
			}
		}
		return instance;
	}

	public synchronized void loadFromDatabase() {
		gamesById.clear();
		gamesByName.clear();
		try {
			for (Game game : gameDAO.findAll()) {
				for (Team team : teamDAO.findByGameId(game.getId())) {
					for (Player player : playerDAO.findByTeamId(team.getId())) {
						team.loadPlayer(player);
					}
					game.loadTeam(team);
				}
				gamesById.put(game.getId(), game);
				gamesByName.put(game.getName().toLowerCase(), game);
			}
		} catch (SQLException e) {
			throw new RuntimeException("Failed to load state from SQLite database: " + e.getMessage(), e);
		}
	}

	public synchronized Game addGame(String name) {
		if (name == null || name.trim().isEmpty()) {
			throw new IllegalArgumentException("Game name cannot be null or empty.");
		}
		String normalized = name.trim();
		String lookupKey = normalized.toLowerCase();

		Game existing = gamesByName.get(lookupKey);
		if (existing != null) {
			return existing;
		}

		try {
			Game persistedGame = gameDAO.create(normalized);
			gamesById.put(persistedGame.getId(), persistedGame);
			gamesByName.put(lookupKey, persistedGame);
			return persistedGame;
		} catch (SQLException e) {
			throw new RuntimeException("Database error adding game: " + e.getMessage(), e);
		}
	}

	public synchronized void addPlayerScore(Player player, int points) {
		if (player == null) {
			throw new IllegalArgumentException("Player cannot be null.");
		}
		int updatedScore = player.getScore() + points;
		if (updatedScore < 0) {
			throw new IllegalArgumentException("Player score cannot be negative.");
		}
		try {
			playerDAO.updateScore(player.getId(), updatedScore);
			player.addScore(points);
		} catch (SQLException e) {
			throw new RuntimeException("Database error updating player score: " + e.getMessage(), e);
		}
	}

	public synchronized boolean deleteGame(String name) {
		Game target = getGame(name);
		if (target == null) {
			return false;
		}
		try {
			if (gameDAO.delete(target.getId())) {
				gamesById.remove(target.getId());
				gamesByName.remove(target.getName().toLowerCase());
				return true;
			}
			return false;
		} catch (SQLException e) {
			throw new RuntimeException("Database error deleting game: " + e.getMessage(), e);
		}
	}

	public synchronized Game getGame(int index) {
		List<Game> snapshot = new ArrayList<>(gamesById.values());
		if (index < 0 || index >= snapshot.size()) {
			throw new IndexOutOfBoundsException("Invalid game index: " + index);
		}
		return snapshot.get(index);
	}

	public Game getGame(long id) {
		return gamesById.get(id);
	}

	public Game getGame(String name) {
		if (name == null || name.trim().isEmpty()) {
			return null;
		}
		return gamesByName.get(name.trim().toLowerCase());
	}

	public synchronized List<Game> getGamesSortedByName() {
		List<Game> gameList = new ArrayList<>(gamesById.values());
		if (gameList.size() > 1) {
			gameList = mergeSortGames(gameList);
		}
		return Collections.unmodifiableList(gameList);
	}

	private List<Game> mergeSortGames(List<Game> list) {
		if (list.size() <= 1) {
			return list;
		}
		int mid = list.size() / 2;
		List<Game> left = mergeSortGames(new ArrayList<>(list.subList(0, mid)));
		List<Game> right = mergeSortGames(new ArrayList<>(list.subList(mid, list.size())));
		return mergeGames(left, right);
	}

	private List<Game> mergeGames(List<Game> left, List<Game> right) {
		List<Game> merged = new ArrayList<>(left.size() + right.size());
		int i = 0, j = 0;
		while (i < left.size() && j < right.size()) {
			if (left.get(i).getName().compareToIgnoreCase(right.get(j).getName()) <= 0) {
				merged.add(left.get(i++));
			} else {
				merged.add(right.get(j++));
			}
		}
		while (i < left.size()) merged.add(left.get(i++));
		while (j < right.size()) merged.add(right.get(j++));
		return merged;
	}

	public synchronized Game binarySearchGameByName(String targetName) {
		if (targetName == null || targetName.trim().isEmpty()) {
			return null;
		}
		List<Game> sortedGames = getGamesSortedByName();
		int low = 0, high = sortedGames.size() - 1;
		String cleanTarget = targetName.trim();
		while (low <= high) {
			int mid = low + (high - low) / 2;
			Game midGame = sortedGames.get(mid);
			int comparison = midGame.getName().compareToIgnoreCase(cleanTarget);
			if (comparison == 0) return midGame;
			else if (comparison < 0) low = mid + 1;
			else high = mid - 1;
		}
		return null;
	}

	public synchronized List<Game> getAllGames() {
		return Collections.unmodifiableList(new ArrayList<>(gamesById.values()));
	}

	public int getGameCount() {
		return gamesById.size();
	}
}