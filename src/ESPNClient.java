import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * Retrieves NBA game data from the ESPN API.
 *
 * @author Soham Pilli
 * @version 1.0
 */
public class ESPNClient {
    private static final String SCOREBOARD_URL =
            "https://site.api.espn.com/apis/site/v2/sports/basketball/nba/scoreboard";

    /**
     * Gets the games listed on the ESPN scoreboard.
     *
     * @return an array containing the games
     * @throws IOException if the request fails
     * @throws InterruptedException if the request is interrupted
     */
    public static JsonArray getGames() throws IOException, InterruptedException {
        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(SCOREBOARD_URL))
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("ESPN API returned status "
                    + response.statusCode());
        }

        JsonObject data = JsonParser.parseString(response.body())
                .getAsJsonObject();

        return data.getAsJsonArray("events");
    }

    /**
     * Gets a team's overall record.
     *
     * @param competitor the team's ESPN data
     * @return the team's overall record
     */
    public static String getTeamRecord(JsonObject competitor) {
        return getLocationRecord(competitor, "total");
    }

    /**
     * Gets a team's home or away record.
     *
     * @param competitor the team's ESPN data
     * @param recordType the type of record to retrieve
     * @return the team's home or away record
     */
    public static String getLocationRecord(JsonObject competitor,
            String recordType) {
        JsonArray records = competitor.getAsJsonArray("records");

        for (int i = 0; i < records.size(); i++) {
            JsonObject record = records.get(i).getAsJsonObject();

            if (record.get("type").getAsString().equals(recordType)) {
                return record.get("summary").getAsString();
            }
        }

        return "0-0";
    }
}
