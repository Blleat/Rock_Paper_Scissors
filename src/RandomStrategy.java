import java.util.Random;


public class RandomStrategy implements Strategy {
    private Random rnd = new Random();

    @Override
    public String getMove(String playerMove) {
        int choice = rnd.nextInt(3);
        if (choice == 0) return "R";
        if (choice == 1) return "P";
        return "S";
    }
}