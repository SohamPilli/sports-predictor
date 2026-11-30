
/**
 * Predicts NBA game winners using team win percentages
 * and home-court advantage.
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
        String[] parts = record.split("-");

        int wins = Integer.parseInt(parts[0]);
        int losses = Integer.parseInt(parts[1]);

        return (double) wins / (wins + losses);
    }

    /**
     * Adjusts a team's win percentage based on home-court advantage.
     *
     * @param record the team's record
     * @param isHome whether the team is playing at home
     * @return the adjusted win percentage
     */
    public static double getAdjustedPercentage(String record,
            boolean isHome) {
        double percentage = getWinPercentage(record);

        if (isHome) {
            percentage += 0.05;
        }

        return percentage;
    }

    /**
     * Predicts the winner using adjusted win percentages.
     *
     * @param team1 first team's name
     * @param percentage1 first team's adjusted percentage
     * @param team2 second team's name
     * @param percentage2 second team's adjusted percentage
     * @return the predicted winner
     */
    public static String predictWinner(String team1, double percentage1,
            String team2, double percentage2) {

        if (percentage1 > percentage2) {
            return team1;
        } else if (percentage2 > percentage1) {
            return team2;
        }

        return "Tie";
    }
}

