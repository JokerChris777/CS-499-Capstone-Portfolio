package com.gamingroom;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents a team participating in a Game and manages its roster of Players
 * backed by SQLite JDBC persistence alongside O(1) hash maps and O(n log n) Quick Sort.
 *
 * @author Christopher Passerini
 * @version 4.0 (CS 499 Milestone Four Enhancement)
 */
public class Team extends Entity {

	private final Map<Long, Player> playersById = new HashMap<>();
	private final Map<String, Player> playersByName = new HashMap<>();
	private final PlayerDAO playerDAO = new PlayerDAO();

	public Team(long id, String name) {
		super(id, name);
	}

	void loadPlayer(Player player) {
		playersById.put(player.getId(), player);
		playersByName.put(player.getName().toLowerCase(), player);
	}

	public Player addPlayer(String name) {
		if (name == null || name.trim().isEmpty()) {
			throw new IllegalArgumentException("Player name cannot be null or empty.");
		}
		String normalized = name.trim();
		String lookupKey = normalized.toLowerCase();

		Player existing = playersByName.get(lookupKey);
		if (existing != null) {
			return existing;
		}

		try {
			Player persistedPlayer = playerDAO.create(getId(), normalized);
			playersById.put(persistedPlayer.getId(), persistedPlayer);
			playersByName.put(lookupKey, persistedPlayer);
			return persistedPlayer;
		} catch (SQLException e) {
			throw new RuntimeException("Database error adding player: " + e.getMessage(), e);
		}
	}

	public boolean removePlayer(String name) {
		Player target = getPlayer(name);
		if (target == null) {
			return false;
		}
		try {
			if (playerDAO.delete(target.getId())) {
				playersById.remove(target.getId());
				playersByName.remove(target.getName().toLowerCase());
				return true;
			}
			return false;
		} catch (SQLException e) {
			throw new RuntimeException("Database error deleting player: " + e.getMessage(), e);
		}
	}

	public Player getPlayer(long id) {
		return playersById.get(id);
	}

	public Player getPlayer(String name) {
		if (name == null) {
			return null;
		}
		return playersByName.get(name.trim().toLowerCase());
	}

	public int getTotalScore() {
		int total = 0;
		for (Player player : playersById.values()) {
			total += player.getScore();
		}
		return total;
	}

	public List<Player> getPlayersSortedByScore() {
		List<Player> roster = new ArrayList<>(playersById.values());
		if (roster.size() > 1) {
			quickSortByScore(roster, 0, roster.size() - 1);
		}
		return Collections.unmodifiableList(roster);
	}

	private void quickSortByScore(List<Player> list, int low, int high) {
		if (low < high) {
			int pivotIndex = partition(list, low, high);
			quickSortByScore(list, low, pivotIndex - 1);
			quickSortByScore(list, pivotIndex + 1, high);
		}
	}

	private int partition(List<Player> list, int low, int high) {
		Player pivot = list.get(high);
		int i = low - 1;
		for (int j = low; j < high; j++) {
			Player current = list.get(j);
			if (current.getScore() > pivot.getScore()
					|| (current.getScore() == pivot.getScore()
							&& current.getName().compareToIgnoreCase(pivot.getName()) < 0)) {
				i++;
				Collections.swap(list, i, j);
			}
		}
		Collections.swap(list, i + 1, high);
		return i + 1;
	}

	public List<Player> getPlayers() {
		return Collections.unmodifiableList(new ArrayList<>(playersById.values()));
	}
}