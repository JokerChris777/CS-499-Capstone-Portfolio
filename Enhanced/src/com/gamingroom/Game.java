package com.gamingroom;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents an active game session and manages competing teams
 * backed by SQLite JDBC persistence alongside O(1) hash maps and O(n log n) Merge Sort.
 *
 * @author Christopher Passerini
 * @version 4.0 (CS 499 Milestone Four Enhancement)
 */
public class Game extends Entity {

	private final Map<Long, Team> teamsById = new HashMap<>();
	private final Map<String, Team> teamsByName = new HashMap<>();
	private final TeamDAO teamDAO = new TeamDAO();

	public Game(long id, String name) {
		super(id, name);
	}

	void loadTeam(Team team) {
		teamsById.put(team.getId(), team);
		teamsByName.put(team.getName().toLowerCase(), team);
	}

	public Team addTeam(String name) {
		if (name == null || name.trim().isEmpty()) {
			throw new IllegalArgumentException("Team name cannot be null or empty.");
		}
		String normalized = name.trim();
		String lookupKey = normalized.toLowerCase();

		Team existing = teamsByName.get(lookupKey);
		if (existing != null) {
			return existing;
		}

		try {
			Team persistedTeam = teamDAO.create(getId(), normalized);
			teamsById.put(persistedTeam.getId(), persistedTeam);
			teamsByName.put(lookupKey, persistedTeam);
			return persistedTeam;
		} catch (SQLException e) {
			throw new RuntimeException("Database error adding team: " + e.getMessage(), e);
		}
	}

	public boolean removeTeam(String name) {
		Team target = getTeam(name);
		if (target == null) {
			return false;
		}
		try {
			if (teamDAO.delete(target.getId())) {
				teamsById.remove(target.getId());
				teamsByName.remove(target.getName().toLowerCase());
				return true;
			}
			return false;
		} catch (SQLException e) {
			throw new RuntimeException("Database error deleting team: " + e.getMessage(), e);
		}
	}

	public Team getTeam(long id) {
		return teamsById.get(id);
	}

	public Team getTeam(String name) {
		if (name == null) {
			return null;
		}
		return teamsByName.get(name.trim().toLowerCase());
	}

	public List<Team> getTeamsSortedByTotalScore() {
		List<Team> standings = new ArrayList<>(teamsById.values());
		if (standings.size() > 1) {
			standings = mergeSortTeams(standings);
		}
		return Collections.unmodifiableList(standings);
	}

	private List<Team> mergeSortTeams(List<Team> list) {
		if (list.size() <= 1) {
			return list;
		}
		int mid = list.size() / 2;
		List<Team> left = mergeSortTeams(new ArrayList<>(list.subList(0, mid)));
		List<Team> right = mergeSortTeams(new ArrayList<>(list.subList(mid, list.size())));
		return mergeTeams(left, right);
	}

	private List<Team> mergeTeams(List<Team> left, List<Team> right) {
		List<Team> merged = new ArrayList<>(left.size() + right.size());
		int i = 0, j = 0;
		while (i < left.size() && j < right.size()) {
			Team leftTeam = left.get(i);
			Team rightTeam = right.get(j);
			int leftScore = leftTeam.getTotalScore();
			int rightScore = rightTeam.getTotalScore();
			if (leftScore > rightScore
					|| (leftScore == rightScore
							&& leftTeam.getName().compareToIgnoreCase(rightTeam.getName()) <= 0)) {
				merged.add(leftTeam);
				i++;
			} else {
				merged.add(rightTeam);
				j++;
			}
		}
		while (i < left.size()) merged.add(left.get(i++));
		while (j < right.size()) merged.add(right.get(j++));
		return merged;
	}

	public List<Team> getTeams() {
		return Collections.unmodifiableList(new ArrayList<>(teamsById.values()));
	}
}