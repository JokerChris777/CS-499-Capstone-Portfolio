package com.gamingroom;

/**
 * A simple class to hold information about a game
 * 
 * <p>
 * Notice the overloaded constructor that requires
 * an id and name to be passed when creating.
 * Also note that no mutators (setters) defined so
 * these values cannot be changed once a game is
 * created.
 * </p>
 * 
 * @author coce@snhu.edu and edited by Chris Passerini
 *
 */
public class Game {
	long id;
	String name;
	private static List<Team> teams = new ArrayList<Team>();


	
	/**
	 * Hide the default constructor to prevent creating empty instances.
	 */
	@SuppressWarnings("unused")
	private Game() {
	}

	/**
	 * Constructor with an identifier and name
	 */
	public Game(long id, String name) {
		super(id, name);
	}

	public Team addTeam(String name) {

		Team tempTeam = null;


		for (Team currentTeam : teams) {

			if (currentTeam.name.equalsIgnoreCase(name)) {

				return currentTeam;
			}
		}

		GameService tempService = GameService.getGameService();

		temporaryTeam = new Team(tempService.getNextTeamId(), name);

		teams.add(temporaryTeam);

		return temporaryTeam;
	}

	@Override
	public String toString() {
		
		return "Game [id=" + id + ", name=" + name + "]";
	}

}
