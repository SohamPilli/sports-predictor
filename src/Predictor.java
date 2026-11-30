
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
     * Predicts the winner using win percentages and home-court advantage.
     *
     * @param team1 first team's name
     * @param record1 first team's record
     * @param team2 second team's name
     * @param record2 second team's record
     * @param homeTeam name of the home team
     * @return the predicted winner
     */
    public static String predictWinner(String team1, String record1,
            String team2, String record2, String homeTeam) {

        double percentage1 = getWinPercentage(record1);
        double percentage2 = getWinPercentage(record2);

        if (team1.equals(homeTeam)) {
            percentage1 += 0.05;
        } else if (team2.equals(homeTeam)) {
            percentage2 += 0.05;
        }

        if (percentage1 > percentage2) {
            return team1;
        } else if (percentage2 > percentage1) {
            return team2;
        }

        return "Tie";
    }
}

