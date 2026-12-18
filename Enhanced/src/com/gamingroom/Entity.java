package com.gamingroom;

/**
 * Abstract base class representing a uniquely identifiable entity in the game engine.
 * Enforces encapsulation, immutability of core identifiers, and input validation.
 *
 * @author Christopher Passerini
 * @version 3.0 (CS 499 Milestone Three Enhancement)
 */
public abstract class Entity {
	private final long id;
	private final String name;

	/**
	 * Constructs a validated Entity with a unique identifier and non-empty name.
	 *
	 * @param id   the unique numeric identifier
	 * @param name the non-null, non-blank display name
	 * @throws IllegalArgumentException if id is non-positive or name is null/blank
	 */
	protected Entity(long id, String name) {
		if (id <= 0) {
			throw new IllegalArgumentException("Entity ID must be greater than zero.");
		}
		if (name == null || name.trim().isEmpty()) {
			throw new IllegalArgumentException("Entity name cannot be null or empty.");
		}
		this.id = id;
		this.name = name.trim();
	}

	/**
	 * @return the unique entity identifier
	 */
	public long getId() {
		return id;
	}

	/**
	 * @return the validated entity name
	 */
	public String getName() {
		return name;
	}

	@Override
	public String toString() {
		return getClass().getSimpleName() + " [id=" + id + ", name=" + name + "]";
	}
}