/**
 * Predicts NBA game winners using overall, location-specific,
 * and recent team performance.
 *
 * @author Soham Pilli
 * @version 1.0
 */
public class Predictor {

    /**
     * Calculates a team's win percentage from its record.
     *
     * @param record the team's record (example: 12-7)
     * @return the team's win percentage
     */
    public static double getWinPercentage(String record) {
        if (record == null || !record.matches("\\d+-\\d+")) {
            return 0.0;
        }

        String[] parts = record.split("-");

        int wins = Integer.parseInt(parts[0]);
        int losses = Integer.parseInt(parts[1]);

        if (wins + losses == 0) {
            return 0.0;
        }

        return (double) wins / (wins + losses);
    }

    /**
     * Calculates a prediction score using overall, location,
     * and recent records.
     *
     * @param overallRecord the team's overall record
     * @param locationRecord the team's home or road record
     * @param recentRecord the team's last five games record
     * @param isHome whether the team is playing at home
     * @return the team's prediction score
     */
    public static double getPredictionScore(String overallRecord,
            String locationRecord, String recentRecord, boolean isHome) {

        double overallPercentage = getWinPercentage(overallRecord);
        double locationPercentage = getWinPercentage(locationRecord);
        double recentPercentage = recentRecord == null
                ? overallPercentage : getWinPercentage(recentRecord);

        double score = (overallPercentage * 0.60)
                + (locationPercentage * 0.25)
                + (recentPercentage * 0.15);

        if (isHome) {
            score += 0.05;
        }

        return Math.min(score, 1.0);
    }

    /**
     * Predicts the winner using the two teams' prediction scores.
     *
     * @param team1 first team's name
     * @param score1 first team's prediction score
     * @param team2 second team's name
     * @param score2 second team's prediction score
     * @return the predicted winner
     */
    public static String predictWinner(String team1, double score1,
            String team2, double score2) {

        if (score1 > score2) {
            return team1;
        } else if (score2 > score1) {
            return team2;
        }

        return "Tie";
    }
}
