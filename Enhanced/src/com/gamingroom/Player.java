package com.gamingroom;

/**
 * Represents an individual player within a team.
 * Inherits core identity properties from Entity and tracks player score.
 *
 * @author Christopher Passerini
 * @version 4.0 (CS 499 Milestone Four Enhancement)
 */
public class Player extends Entity {
	private int score;

	public Player(long id, String name) {
		this(id, name, 0);
	}

	public Player(long id, String name, int score) {
		super(id, name);
		if (score < 0) {
			throw new IllegalArgumentException("Player score cannot be negative.");
		}
		this.score = score;
	}

	public int getScore() {
		return score;
	}

	public void addScore(int points) {
		if (this.score + points < 0) {
			throw new IllegalArgumentException("Player score cannot be negative.");
		}
		this.score += points;
	}

	@Override
	public String toString() {
		return "Player [id=" + getId() + ", name=" + getName() + ", score=" + score + "]";
	}
}