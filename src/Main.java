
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
                scanner.close();
                return;
            }

            System.out.println("\nNBA Games\n");

            for (int i = 0; i < games.size(); i++) {
                JsonObject game = games.get(i).getAsJsonObject();
                System.out.println((i + 1) + ". "
                        + game.get("name").getAsString());
            }

            System.out.print("\nSelect a game number: ");

            int selection = scanner.nextInt();

            if (selection < 1 || selection > games.size()) {
                System.out.println("Invalid game selection.");
                scanner.close();
                return;
            }

            JsonObject selectedGame = games.get(selection - 1)
                    .getAsJsonObject();

            JsonArray competitors = selectedGame
                    .getAsJsonArray("competitions")
                    .get(0).getAsJsonObject()
                    .getAsJsonArray("competitors");

            JsonObject competitor1 = competitors.get(0).getAsJsonObject();
            JsonObject competitor2 = competitors.get(1).getAsJsonObject();

            String team1 = competitor1.getAsJsonObject("team")
                    .get("displayName").getAsString();
            String team2 = competitor2.getAsJsonObject("team")
                    .get("displayName").getAsString();

            String record1 = ESPNClient.getTeamRecord(competitor1);
            String record2 = ESPNClient.getTeamRecord(competitor2);

            boolean team1IsHome = competitor1.get("homeAway")
                    .getAsString().equals("home");

            JsonObject homeCompetitor = team1IsHome
                    ? competitor1 : competitor2;
            JsonObject awayCompetitor = team1IsHome
                    ? competitor2 : competitor1;

            String homeTeam = team1IsHome ? team1 : team2;
            String awayTeam = team1IsHome ? team2 : team1;

            String homeRecord = ESPNClient.getLocationRecord(
                    homeCompetitor, "home");
            String awayRecord = ESPNClient.getLocationRecord(
                    awayCompetitor, "road");

            double overall1 = Predictor.getWinPercentage(record1);
            double overall2 = Predictor.getWinPercentage(record2);

            double homePercentage = Predictor.getWinPercentage(homeRecord);
            double awayPercentage = Predictor.getWinPercentage(awayRecord);

            double adjustedHome = homePercentage + 0.05;
            double adjustedAway = awayPercentage;

            String winner = Predictor.predictWinner(
                    homeTeam, adjustedHome, awayTeam, adjustedAway);

            System.out.println("\nTeam Statistics");
            System.out.printf("%s: %s (%.1f%% overall)%n",
                    team1, record1, overall1 * 100);
            System.out.printf("%s: %s (%.1f%% overall)%n",
                    team2, record2, overall2 * 100);

            System.out.println("\nHome and Away Records");
            System.out.printf("%s home record: %s%n",
                    homeTeam, homeRecord);
            System.out.printf("%s road record: %s%n",
                    awayTeam, awayRecord);

            System.out.println("\nAdjusted Win Percentages");
            System.out.printf("%s: %.1f%%%n",
                    homeTeam, adjustedHome * 100);
            System.out.printf("%s: %.1f%%%n",
                    awayTeam, adjustedAway * 100);

            System.out.println("\nPredicted Winner: " + winner);

        } catch (IOException | InterruptedException e) {
            System.out.println("Could not retrieve games from ESPN.");
        } catch (java.util.InputMismatchException e) {
            System.out.println("Please enter a valid number.");
        }

        scanner.close();
    }
}

