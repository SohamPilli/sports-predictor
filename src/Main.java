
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

            boolean team2IsHome = competitor2.get("homeAway")
                    .getAsString().equals("home");

            double percentage1 = Predictor.getWinPercentage(record1);
            double percentage2 = Predictor.getWinPercentage(record2);

            double adjusted1 = Predictor.getAdjustedPercentage(
                    record1, team1IsHome);
            double adjusted2 = Predictor.getAdjustedPercentage(
                    record2, team2IsHome);

            String winner = Predictor.predictWinner(
                    team1, adjusted1, team2, adjusted2);

            System.out.println("\nTeam Statistics");
            System.out.printf("%s: %s (%.1f%%)%n",
                    team1, record1, percentage1 * 100);
            System.out.printf("%s: %s (%.1f%%)%n",
                    team2, record2, percentage2 * 100);

            System.out.println("\nAdjusted Win Percentages");
            System.out.printf("%s: %.1f%%%n",
                    team1, adjusted1 * 100);
            System.out.printf("%s: %.1f%%%n",
                    team2, adjusted2 * 100);

            System.out.println("\nPredicted Winner: " + winner);

        } catch (IOException | InterruptedException e) {
            System.out.println("Could not retrieve games from ESPN.");
        } catch (java.util.InputMismatchException e) {
            System.out.println("Please enter a valid number.");
        }

        scanner.close();
    }
}

