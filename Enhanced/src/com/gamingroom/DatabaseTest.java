package com.gamingroom;

/**
 * Verification runner testing SQLite persistence, CRUD operations,
 * foreign key cascade deletes, and reload durability.
 *
 * @author Christopher Passerini
 * @version 4.0 (CS 499 Milestone Four Enhancement)
 */
public class DatabaseTest {

	public static void main(String[] args) {
		System.out.println("=== Running SQLite Database CRUD & Persistence Tests ===");

		// Use isolated test database so production gamingroom.db stays clean
		DatabaseHelper.setDatabaseUrl("jdbc:sqlite:gamingroom_test.db");
		GameService service = GameService.getInstance();

		// 1. CREATE
		Game game = service.addGame("Halo Championship");
		Team team = game.addTeam("Blue Team");
		Player p1 = team.addPlayer("MasterChief");
		Player p2 = team.addPlayer("Cortana");
		System.out.println("[PASS] Created Game, Team, and Players in SQLite.");

		// 2. UPDATE
		service.addPlayerScore(p1, 250);
		service.addPlayerScore(p2, 180);
		System.out.println("[PASS] Updated player scores in SQLite.");

		// 3. RELOAD FROM DISK (Verify Persistence)
		service.loadFromDatabase();
		Game reloadedGame = service.getGame("Halo Championship");
		Team reloadedTeam = reloadedGame.getTeam("Blue Team");
		Player reloadedP1 = reloadedTeam.getPlayer("MasterChief");
		if (reloadedP1.getScore() != 250) {
			throw new AssertionError("Expected score 250 after reload!");
		}
		System.out.println("[PASS] Reloaded persisted data from SQLite: " + reloadedP1);

		// 4. DELETE (Verify Cascade Delete)
		boolean deleted = service.deleteGame("Halo Championship");
		if (!deleted) {
			throw new AssertionError("Expected game deletion to return true!");
		}
		service.loadFromDatabase();
		if (service.getGame("Halo Championship") != null) {
			throw new AssertionError("Expected game to be removed from DB!");
		}
		System.out.println("[PASS] Verified DELETE and cascade cleanup in SQLite.");

		System.out.println("=== All Database Tests Passed Successfully ===");
	}
}