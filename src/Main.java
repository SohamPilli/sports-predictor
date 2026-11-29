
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

        System.out.print("Enter the first team: ");
        String team1 = scanner.nextLine();

        System.out.print("Enter the second team: ");
        String team2 = scanner.nextLine();

        System.out.println("\nUpcoming Matchup");
        System.out.println(team1 + " vs. " + team2);

        scanner.close();
    }
}

