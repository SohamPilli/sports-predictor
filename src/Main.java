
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

            System.out.println("\nSelected Matchup");

            for (int i = 0; i < competitors.size(); i++) {
                JsonObject competitor = competitors.get(i)
                        .getAsJsonObject();

                String homeAway = competitor.get("homeAway")
                        .getAsString();

                String teamName = competitor.getAsJsonObject("team")
                        .get("displayName").getAsString();

                System.out.println(homeAway + ": " + teamName);
            }

        } catch (IOException | InterruptedException e) {
            System.out.println("Could not retrieve games from ESPN.");
        } catch (java.util.InputMismatchException e) {
            System.out.println("Please enter a valid number.");
        }

        scanner.close();
    }
}

