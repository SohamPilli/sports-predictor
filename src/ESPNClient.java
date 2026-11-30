import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonParseException;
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
     * @throws IOException if the request or response is invalid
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

        try {
            JsonElement element = JsonParser.parseString(response.body());

            if (!element.isJsonObject()) {
                throw new IOException("Invalid ESPN response.");
            }

            JsonObject data = element.getAsJsonObject();
            JsonElement events = data.get("events");

            if (events == null || !events.isJsonArray()) {
                throw new IOException("Game data is missing from ESPN.");
            }

            return events.getAsJsonArray();

        } catch (JsonParseException e) {
            throw new IOException("Could not read ESPN response.", e);
        }
    }

    /**
     * Gets a team's overall record.
     *
     * @param competitor the team's ESPN data
     * @return the team's overall record or null if unavailable
     */
    public static String getTeamRecord(JsonObject competitor) {
        return getLocationRecord(competitor, "total");
    }

    /**
     * Gets a team's home or away record.
     *
     * @param competitor the team's ESPN data
     * @param recordType the type of record to retrieve
     * @return the team's record or null if unavailable
     */
    public static String getLocationRecord(JsonObject competitor,
            String recordType) {

        if (competitor == null || !competitor.has("records")
                || !competitor.get("records").isJsonArray()) {
            return null;
        }

        JsonArray records = competitor.getAsJsonArray("records");

        for (int i = 0; i < records.size(); i++) {
            JsonElement element = records.get(i);

            if (!element.isJsonObject()) {
                continue;
            }

            JsonObject record = element.getAsJsonObject();

            if (record.has("type") && record.has("summary")
                    && !record.get("type").isJsonNull()
                    && !record.get("summary").isJsonNull()
                    && record.get("type").getAsString().equals(recordType)) {

                String summary = record.get("summary").getAsString();

                if (summary.matches("\\d+-\\d+")) {
                    return summary;
                }
            }
        }

        return null;
    }
}
