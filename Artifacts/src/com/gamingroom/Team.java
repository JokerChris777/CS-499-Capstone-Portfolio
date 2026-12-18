package com.gamingroom;

/**
 * A simple class to hold information about a team
 * <p>
 * Notice the overloaded constructor that requires
 * an id and name to be passed when creating.
 * Also note that no mutators (setters) defined so
 * these values cannot be changed once a team is
 * created.
 * </p>
 * @author coce@snhu.edu and edited by Chris Passerini
 *
 */
public class Team {
	public Player addPlayer(String name) {

		Player temporaryPlayer = null;


		for (Player currentPlayer : players) {

			if (currentPlayer.name.equalsIgnoreCase(name)){

				return currentPlayer;
			}
		}

		GameService tempService = GameService.getGameService();

		temporaryPlayer = new Player(tempService.getNextPlayerId(), name);

		players.add(temporaryPlayer);

		return orary;
	}

	/**
	 * @return the id
	 */
	public long getId() {
		return id;
	}

	/**
	 * @return the name
	 */
	public String getName() {
		return name;
	}

	@Override
	public String toString() {
		return "Team [id=" + id + ", name=" + name + "]";
	}
}
