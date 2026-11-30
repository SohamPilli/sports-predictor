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
import java.util.ArrayList;
import java.util.Comparator;

/**
 * Retrieves NBA game data from the ESPN API.
 *
 * @author Soham Pilli
 * @version 1.0
 */
public class ESPNClient {
    private static final String SCOREBOARD_URL =
            "https://site.api.espn.com/apis/site/v2/sports/basketball/nba/scoreboard";

    private static final String TEAM_URL =
            "https://site.api.espn.com/apis/site/v2/sports/basketball/nba/teams/";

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

    /**
     * Gets a team's record across its last five completed games.
     *
     * @param teamId the team's ESPN ID
     * @return the recent wins and losses, or null if unavailable
     * @throws IOException if the request or response is invalid
     * @throws InterruptedException if the request is interrupted
     */
    public static String getRecentRecord(String teamId)
            throws IOException, InterruptedException {

        if (teamId == null || !teamId.matches("\\d+")) {
            return null;
        }

        String scheduleUrl = TEAM_URL + teamId + "/schedule";

        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(scheduleUrl))
                .GET()
                .build();

        HttpResponse<String> response = client.send(
                request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("ESPN schedule request failed.");
        }

        try {
            JsonObject data = JsonParser.parseString(response.body())
                    .getAsJsonObject();

            if (!data.has("events")
                    || !data.get("events").isJsonArray()) {
                return null;
            }

            JsonArray events = data.getAsJsonArray("events");
            ArrayList<JsonObject> completedGames = new ArrayList<>();

            for (int i = 0; i < events.size(); i++) {
                JsonObject game = events.get(i).getAsJsonObject();

                if (game.has("date") && game.has("competitions")) {
                    JsonArray competitions = game
                            .getAsJsonArray("competitions");

                    if (competitions.size() > 0) {
                        JsonArray competitors = competitions.get(0)
                                .getAsJsonObject()
                                .getAsJsonArray("competitors");

                        for (int j = 0; j < competitors.size(); j++) {
                            JsonObject competitor = competitors.get(j)
                                    .getAsJsonObject();

                            if (competitor.has("id")
                                    && competitor.get("id").getAsString()
                                            .equals(teamId)
                                    && competitor.has("winner")
                                    && !competitor.get("winner").isJsonNull()) {
                                completedGames.add(game);
                                break;
                            }
                        }
                    }
                }
            }

            completedGames.sort(Comparator.comparing(
                    game -> game.get("date").getAsString()));

            int wins = 0;
            int losses = 0;
            int gamesCounted = 0;

            for (int i = completedGames.size() - 1;
                    i >= 0 && gamesCounted < 5; i--) {

                JsonArray competitors = completedGames.get(i)
                        .getAsJsonArray("competitions")
                        .get(0).getAsJsonObject()
                        .getAsJsonArray("competitors");

                for (int j = 0; j < competitors.size(); j++) {
                    JsonObject competitor = competitors.get(j)
                            .getAsJsonObject();

                    if (competitor.get("id").getAsString().equals(teamId)) {
                        if (competitor.get("winner").getAsBoolean()) {
                            wins++;
                        } else {
                            losses++;
                        }

                        gamesCounted++;
                        break;
                    }
                }
            }

            if (gamesCounted == 0) {
                return null;
            }

            return wins + "-" + losses;

        } catch (JsonParseException | IllegalStateException e) {
            throw new IOException("Could not read ESPN schedule.", e);
        }
    }
}
