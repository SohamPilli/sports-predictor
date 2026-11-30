import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.Scanner;

/**
 * Main class for the Sports Predictor.
 *
 * @author Soham Pilli
 * @version 1.0
 */
public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("================================");
        System.out.println("       SPORTS PREDICTOR");
        System.out.println("================================");

        try {
            JsonArray games = ESPNClient.getGames();

            if (games.size() == 0) {
                System.out.println("No NBA games found.");
                return;
            }

            boolean running = true;

            while (running) {
                System.out.println("\nNBA Games\n");

                for (int i = 0; i < games.size(); i++) {
                    JsonObject game = games.get(i).getAsJsonObject();
                    System.out.println((i + 1) + ". "
                            + game.get("name").getAsString());
                }

                System.out.println("0. Exit");
                System.out.print("\nSelect a game number: ");

                if (!scanner.hasNextInt()) {
                    System.out.println("Please enter a valid number.");
                    scanner.nextLine();
                    continue;
                }

                int selection = scanner.nextInt();

                if (selection == 0) {
                    running = false;
                } else if (selection < 1 || selection > games.size()) {
                    System.out.println("Invalid game selection.");
                } else {
                    predictGame(games.get(selection - 1).getAsJsonObject());
                }
            }

            System.out.println("\nThanks for using Sports Predictor!");

        } catch (IOException | InterruptedException e) {
            System.out.println(
                    "Could not retrieve games or team schedules from ESPN.");
        } catch (RuntimeException e) {
            System.out.println(
                    "ESPN returned incomplete or invalid game data.");
        } finally {
            scanner.close();
        }
    }

    /**
     * Predicts the winner of a selected game.
     *
     * @param selectedGame the selected ESPN game
     * @throws IOException if team schedule data cannot be retrieved
     * @throws InterruptedException if the request is interrupted
     */
    private static void predictGame(JsonObject selectedGame)
            throws IOException, InterruptedException {

        JsonArray competitors = selectedGame
                .getAsJsonArray("competitions")
                .get(0).getAsJsonObject()
                .getAsJsonArray("competitors");

        if (competitors.size() != 2) {
            System.out.println("Invalid matchup data from ESPN.");
            return;
        }

        JsonObject competitor1 = competitors.get(0).getAsJsonObject();
        JsonObject competitor2 = competitors.get(1).getAsJsonObject();

        String team1 = competitor1.getAsJsonObject("team")
                .get("displayName").getAsString();
        String team2 = competitor2.getAsJsonObject("team")
                .get("displayName").getAsString();

        boolean team1IsHome = competitor1.get("homeAway")
                .getAsString().equals("home");

        JsonObject homeCompetitor = team1IsHome
                ? competitor1 : competitor2;
        JsonObject awayCompetitor = team1IsHome
                ? competitor2 : competitor1;

        String homeTeam = team1IsHome ? team1 : team2;
        String awayTeam = team1IsHome ? team2 : team1;

        String homeOverall = ESPNClient.getTeamRecord(homeCompetitor);
        String awayOverall = ESPNClient.getTeamRecord(awayCompetitor);

        String homeRecord = ESPNClient.getLocationRecord(
                homeCompetitor, "home");
        String awayRecord = ESPNClient.getLocationRecord(
                awayCompetitor, "road");

        System.out.println("\nTeam Statistics");
        displayRecord(homeTeam, homeOverall, "overall");
        displayRecord(awayTeam, awayOverall, "overall");

        System.out.println("\nHome and Away Records");
        displayRecord(homeTeam, homeRecord, "home");
        displayRecord(awayTeam, awayRecord, "road");

        if (homeOverall == null || awayOverall == null) {
            System.out.println("\nPrediction unavailable.");
            System.out.println("Overall team records are missing.");
            return;
        }

        if (homeRecord == null) {
            homeRecord = homeOverall;
            System.out.println("\nHome record unavailable. "
                    + "Using overall record instead.");
        }

        if (awayRecord == null) {
            awayRecord = awayOverall;
            System.out.println("\nRoad record unavailable. "
                    + "Using overall record instead.");
        }

        String homeTeamId = homeCompetitor.get("id").getAsString();
        String awayTeamId = awayCompetitor.get("id").getAsString();

        String homeRecent = ESPNClient.getRecentRecord(homeTeamId);
        String awayRecent = ESPNClient.getRecentRecord(awayTeamId);

        System.out.println("\nRecent Performance");
        displayRecord(homeTeam, homeRecent, "last five games");
        displayRecord(awayTeam, awayRecent, "last five games");

        double homeScore = Predictor.getPredictionScore(
                homeOverall, homeRecord, homeRecent, true);
        double awayScore = Predictor.getPredictionScore(
                awayOverall, awayRecord, awayRecent, false);

        String winner = Predictor.predictWinner(
                homeTeam, homeScore, awayTeam, awayScore);

        System.out.println("\nPrediction Scores");
        System.out.printf("%s: %.1f%%%n",
                homeTeam, homeScore * 100);
        System.out.printf("%s: %.1f%%%n",
                awayTeam, awayScore * 100);

        System.out.println("\nPredicted Winner: " + winner);
    }

    /**
     * Displays a team's record or indicates that it is unavailable.
     *
     * @param team the team's name
     * @param record the team's record
     * @param recordType the type of record
     */
    private static void displayRecord(String team, String record,
            String recordType) {
        System.out.println(team + " " + recordType + ": "
                + (record == null ? "Unavailable" : record));
    }
}
