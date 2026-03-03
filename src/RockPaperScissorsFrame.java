import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Random;


public class RockPaperScissorsFrame extends JFrame {

    private JPanel mainPanel, buttonPanel, statsPanel, resultsPanel;
    private JButton rockBtn, paperBtn, scissorsBtn, quitBtn;
    private JTextField playerWinsField, compWinsField, tiesField;
    private JTextArea resultsArea;


    private int playerWins = 0;
    private int compWins = 0;
    private int ties = 0;
    private int rockCount = 0;
    private int paperCount = 0;
    private int scissorsCount = 0;
    private String lastPlayerMove = null;
    private Random rnd = new Random();

    public RockPaperScissorsFrame() {
        setTitle("Rock Paper Scissors Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 600);
        setLocationRelativeTo(null);

        mainPanel = new JPanel(new BorderLayout());

        createButtonPanel();
        createStatsPanel();
        createResultsPanel();

        add(mainPanel);
    }

    private void createButtonPanel() {
        buttonPanel = new JPanel();
        buttonPanel.setBorder(BorderFactory.createTitledBorder("Choose Your Move"));


        rockBtn = new JButton("Rock");
        paperBtn = new JButton("Paper");
        scissorsBtn = new JButton("Scissors");
        quitBtn = new JButton("Quit");


        GameListener listener = new GameListener();
        rockBtn.addActionListener(listener);
        paperBtn.addActionListener(listener);
        scissorsBtn.addActionListener(listener);

        quitBtn.addActionListener(e -> System.exit(0));

        buttonPanel.add(rockBtn);
        buttonPanel.add(paperBtn);
        buttonPanel.add(scissorsBtn);
        buttonPanel.add(quitBtn);

        mainPanel.add(buttonPanel, BorderLayout.NORTH);
    }

    private void createStatsPanel() {
        statsPanel = new JPanel(new GridLayout(1, 6, 10, 10));
        statsPanel.setBorder(BorderFactory.createTitledBorder("Statistics"));

        playerWinsField = new JTextField("0", 5);
        compWinsField = new JTextField("0", 5);
        tiesField = new JTextField("0", 5);

        playerWinsField.setEditable(false);
        compWinsField.setEditable(false);
        tiesField.setEditable(false);

        statsPanel.add(new JLabel("Player Wins:"));
        statsPanel.add(playerWinsField);
        statsPanel.add(new JLabel("Computer Wins:"));
        statsPanel.add(compWinsField);
        statsPanel.add(new JLabel("Ties:"));
        statsPanel.add(tiesField);

        mainPanel.add(statsPanel, BorderLayout.SOUTH);
    }

    private void createResultsPanel() {
        resultsPanel = new JPanel(new BorderLayout());
        resultsPanel.setBorder(BorderFactory.createTitledBorder("Game Results"));

        resultsArea = new JTextArea();
        resultsArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(resultsArea);

        resultsPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(resultsPanel, BorderLayout.CENTER);
    }


    private class GameListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String playerMove = "";


            if (e.getSource() == rockBtn) playerMove = "R";
            else if (e.getSource() == paperBtn) playerMove = "P";
            else if (e.getSource() == scissorsBtn) playerMove = "S";


            int probability = rnd.nextInt(100) + 1;
            Strategy currentStrategy;
            String strategyName;

            if (probability <= 10) {
                currentStrategy = new CheatStrategy();
                strategyName = "Cheat";
            } else if (probability <= 30) {
                currentStrategy = new LeastUsedStrategy();
                strategyName = "Least Used";
            } else if (probability <= 50) {
                currentStrategy = new MostUsedStrategy();
                strategyName = "Most Used";
            } else if (probability <= 70) {
                currentStrategy = new LastUsedStrategy();
                strategyName = "Last Used";
            } else {
                currentStrategy = new RandomStrategy();
                strategyName = "Random";
            }


            String compMove = currentStrategy.getMove(playerMove);


            String resultText = evaluateRound(playerMove, compMove, strategyName);
            resultsArea.append(resultText + "\n");


            playerWinsField.setText(String.valueOf(playerWins));
            compWinsField.setText(String.valueOf(compWins));
            tiesField.setText(String.valueOf(ties));


            lastPlayerMove = playerMove;
            if (playerMove.equals("R")) rockCount++;
            else if (playerMove.equals("P")) paperCount++;
            else if (playerMove.equals("S")) scissorsCount++;
        }
    }

    private String evaluateRound(String pMove, String cMove, String stratName) {
        if (pMove.equals(cMove)) {
            ties++;
            return getMoveName(pMove) + " ties " + getMoveName(cMove) + " (Tie! Computer: " + stratName + ")";
        }

        boolean playerWon = false;
        String action = "";


        if (pMove.equals("R") && cMove.equals("S")) { playerWon = true; action = "Rock breaks scissors"; }
        else if (pMove.equals("P") && cMove.equals("R")) { playerWon = true; action = "Paper covers rock"; }
        else if (pMove.equals("S") && cMove.equals("P")) { playerWon = true; action = "Scissors cuts paper"; }
        else if (cMove.equals("R") && pMove.equals("S")) { action = "Rock breaks scissors"; }
        else if (cMove.equals("P") && pMove.equals("R")) { action = "Paper covers rock"; }
        else if (cMove.equals("S") && pMove.equals("P")) { action = "Scissors cuts paper"; }

        if (playerWon) {
            playerWins++;
            return action + " (Player wins! Computer: " + stratName + ")";
        } else {
            compWins++;
            return action + " (Computer wins! Computer: " + stratName + ")";
        }
    }

    private String getMoveName(String move) {
        if (move.equals("R")) return "Rock";
        if (move.equals("P")) return "Paper";
        return "Scissors";
    }


    private class LeastUsedStrategy implements Strategy {
        @Override
        public String getMove(String playerMove) {
            String leastUsed = "R";
            int min = rockCount;

            if (paperCount < min) { min = paperCount; leastUsed = "P"; }
            if (scissorsCount < min) { min = scissorsCount; leastUsed = "S"; }


            if (leastUsed.equals("R")) return "P";
            if (leastUsed.equals("P")) return "S";
            return "R";
        }
    }


    private class MostUsedStrategy implements Strategy {
        @Override
        public String getMove(String playerMove) {
            String mostUsed = "R";
            int max = rockCount;

            if (paperCount > max) { max = paperCount; mostUsed = "P"; }
            if (scissorsCount > max) { max = scissorsCount; mostUsed = "S"; }


            if (mostUsed.equals("R")) return "P";
            if (mostUsed.equals("P")) return "S";
            return "R";
        }
    }


    private class LastUsedStrategy implements Strategy {
        @Override
        public String getMove(String playerMove) {
            if (lastPlayerMove == null) {

                return new RandomStrategy().getMove(playerMove);
            }
            return lastPlayerMove;
        }
    }


    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            RockPaperScissorsFrame frame = new RockPaperScissorsFrame();
            frame.setVisible(true);
        });
    }
}