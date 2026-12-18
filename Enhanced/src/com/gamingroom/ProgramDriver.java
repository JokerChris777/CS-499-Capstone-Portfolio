package com.gamingroom;

import java.util.List;
import java.util.Scanner;

/**
 * Interactive console driver demonstrating the enhanced Gaming Room architecture
 * with SQLite JDBC persistence, DAO CRUD operations, O(1) hash map lookups,
 * O(n log n) Merge/Quick Sort, and O(log n) Binary Search.
 *
 * @author Christopher Passerini
 * @version 4.0 (CS 499 Milestone Four Enhancement)
 */
public class ProgramDriver {

	public static void main(String[] args) {
		GameService service = GameService.getInstance();
		Scanner scanner = new Scanner(System.in);
		boolean running = true;

		System.out.println("=== Welcome to The Gaming Room Engine (v4.0 - SQLite Persisted) ===");
		System.out.println("Loaded " + service.getGameCount() + " persisted game(s) from database.");

		while (running) {
			System.out.println("\nSelect an option:");
			System.out.println("1. Create or Find a Game (Persisted to SQLite)");
			System.out.println("2. Add a Team to a Game (Persisted to SQLite)");
			System.out.println("3. Add a Player to a Team (Persisted to SQLite)");
			System.out.println("4. Add Score to a Player (Updated in SQLite)");
			System.out.println("5. View All Active Games, Teams & Players");
			System.out.println("6. View Games Sorted Alphabetically (O(n log n) Merge Sort)");
			System.out.println("7. Search for a Game by Name (O(log n) Binary Search)");
			System.out.println("8. View Game Standings & Player Leaderboards (Merge & Quick Sort)");
			System.out.println("9. Delete a Game from Database (Cascade Delete)");
			System.out.println("10. Exit");
			System.out.print("Choice: ");

			String choice = scanner.nextLine().trim();

			try {
				switch (choice) {
					case "1":
						System.out.print("Enter unique game name: ");
						Game game = service.addGame(scanner.nextLine());
						System.out.println("Persisted Game: " + game);
						break;

					case "2":
						System.out.print("Enter existing game name: ");
						Game targetGame = service.getGame(scanner.nextLine());
						if (targetGame == null) {
							System.out.println("Game not found.");
						} else {
							System.out.print("Enter unique team name: ");
							Team team = targetGame.addTeam(scanner.nextLine());
							System.out.println("Persisted Team in " + targetGame.getName() + ": " + team);
						}
						break;

					case "3":
						System.out.print("Enter existing game name: ");
						Game g = service.getGame(scanner.nextLine());
						if (g == null) {
							System.out.println("Game not found.");
							break;
						}
						System.out.print("Enter existing team name: ");
						Team foundTeam = g.getTeam(scanner.nextLine());
						if (foundTeam == null) {
							System.out.println("Team not found in this game.");
						} else {
							System.out.print("Enter unique player name: ");
							Player player = foundTeam.addPlayer(scanner.nextLine());
							System.out.println("Persisted Player: " + player);
						}
						break;

					case "4":
						System.out.print("Enter existing game name: ");
						Game scoreGame = service.getGame(scanner.nextLine());
						if (scoreGame == null) {
							System.out.println("Game not found.");
							break;
						}
						System.out.print("Enter existing team name: ");
						Team scoreTeam = scoreGame.getTeam(scanner.nextLine());
						if (scoreTeam == null) {
							System.out.println("Team not found.");
							break;
						}
						System.out.print("Enter existing player name: ");
						Player scorePlayer = scoreTeam.getPlayer(scanner.nextLine());
						if (scorePlayer == null) {
							System.out.println("Player not found.");
							break;
						}
						System.out.print("Enter points to add: ");
						int points = Integer.parseInt(scanner.nextLine().trim());
						service.addPlayerScore(scorePlayer, points);
						System.out.println("Updated & Persisted Player: " + scorePlayer);
						break;

					case "5":
						if (service.getGameCount() == 0) {
							System.out.println("No active games.");
						} else {
							for (Game activeGame : service.getAllGames()) {
								System.out.println("- " + activeGame);
								for (Team t : activeGame.getTeams()) {
									System.out.println("   * " + t + " [Total Score: " + t.getTotalScore() + "]");
									for (Player p : t.getPlayers()) {
										System.out.println("      - " + p);
									}
								}
							}
						}
						break;

					case "6":
						List<Game> sortedGames = service.getGamesSortedByName();
						if (sortedGames.isEmpty()) {
							System.out.println("No active games to sort.");
						} else {
							System.out.println("--- Games Sorted Alphabetically (Merge Sort) ---");
							for (Game sorted : sortedGames) {
								System.out.println("- " + sorted);
							}
						}
						break;

					case "7":
						System.out.print("Enter exact game name to search: ");
						Game binaryResult = service.binarySearchGameByName(scanner.nextLine());
						if (binaryResult != null) {
							System.out.println("Binary Search Match Found: " + binaryResult);
						} else {
							System.out.println("No matching game found.");
						}
						break;

					case "8":
						System.out.print("Enter existing game name for standings: ");
						Game standingsGame = service.getGame(scanner.nextLine());
						if (standingsGame == null) {
							System.out.println("Game not found.");
							break;
						}
						System.out.println("--- Team Standings by Total Score (Merge Sort) ---");
						int rank = 1;
						for (Team rankedTeam : standingsGame.getTeamsSortedByTotalScore()) {
							System.out.println(rank++ + ". " + rankedTeam + " | Total Score: " + rankedTeam.getTotalScore());
							for (Player rankedPlayer : rankedTeam.getPlayersSortedByScore()) {
								System.out.println("      * " + rankedPlayer);
							}
						}
						break;

					case "9":
						System.out.print("Enter game name to permanently delete: ");
						String delName = scanner.nextLine();
						if (service.deleteGame(delName)) {
							System.out.println("Deleted game '" + delName.trim() + "' and cascaded teams/players from SQLite.");
						} else {
							System.out.println("Game not found.");
						}
						break;

					case "10":
						running = false;
						System.out.println("Exiting The Gaming Room. All changes are saved in SQLite!");
						break;

					default:
						System.out.println("Invalid option. Please choose 1-10.");
				}
			} catch (NumberFormatException e) {
				System.out.println("Input Error: Please enter a valid whole number.");
			} catch (IllegalArgumentException e) {
				System.out.println("Input Error: " + e.getMessage());
			}
		}

		scanner.close();
	}
}