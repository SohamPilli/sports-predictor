
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.io.IOException;

/**
 * Main class for the Sports Predictor.
 *
 * @author Soham Pilli
 * @version 1.0
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("================================");
        System.out.println("       SPORTS PREDICTOR");
        System.out.println("================================");

        try {
            JsonArray games = ESPNClient.getGames();

            System.out.println("\nNBA Games\n");

            for (int i = 0; i < games.size(); i++) {
                JsonObject game = games.get(i).getAsJsonObject();

                String matchup = game.get("name").getAsString();
                String date = game.get("date").getAsString();

                System.out.println((i + 1) + ". " + matchup);
                System.out.println("   Date: " + date);
            }
        } catch (IOException | InterruptedException e) {
            System.out.println("Could not retrieve games from ESPN.");
        }
    }
}

