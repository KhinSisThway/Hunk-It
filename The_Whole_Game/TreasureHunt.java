import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.HashSet;
import java.util.Random;
import javax.sound.sampled.*;
import javax.swing.*;

public class TreasureHunt {
    private static final int MAX_MAGNIFYING_GLASSES = 10;
    private class Tile extends JButton {
        int r;
        int c;

        public Tile(int r, int c) {
            this.r = r;
            this.c = c;
        }
    }

    int tileSize = 70;
    int numRows = 9;
    int numCols = numRows;
    int boardWidth = numCols * tileSize;
    int boardHeight = numRows * tileSize;
    JFrame frame = new JFrame("HUNT IT");
    JLabel textLabel = new JLabel();
    JLabel timerLabel = new JLabel("Time: 0");
    JLabel playerTurnLabel = new JLabel();
    JPanel textPanel = new JPanel();
    JPanel boardPanel = new JPanel();
    JButton restartButton = new JButton("Restart");
    JButton menuButton = new JButton("Menu"); // Added menuButton
    Timer timer;
    int timeElapsed = 0;
    int magnifyingGlassCount = 0; // Declare this as an instance variable

    int trapCount = 10;
    int treasureCount = 5;
    int treasuresFoundPlayer1 = 0;
    int treasuresFoundPlayer2 = 0;
    Tile[][] board = new Tile[numRows][numCols];
    HashSet<Tile> trapList;
    HashSet<Tile> treasureList;
    Random random = new Random();

    int tilesClicked = 0; // goal is to click all tiles except the ones containing traps
    boolean gameOver = false;

    boolean isTwoPlayer = false;
    boolean isHumanTurn = true;
    boolean isVsComputer = false;

    private static final String BUTTON_CLICK_SOUND = "StartButton.wav"; // Ensure the correct path
    private static final String TILE_CLICK_SOUND = "StartButton.wav";    // Ensure the correct path


    TreasureHunt() {
        frame.setSize(boardWidth, boardHeight + 150);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        textLabel.setFont(new Font("Arial", Font.BOLD, 16));
        textLabel.setHorizontalAlignment(JLabel.CENTER);
        textLabel.setText("Traps: " + trapCount + " | Treasures: " + treasuresFoundPlayer1);
        textLabel.setOpaque(true);

        timerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        timerLabel.setHorizontalAlignment(JLabel.CENTER);
        timerLabel.setOpaque(true);

        playerTurnLabel.setFont(new Font("Arial", Font.BOLD, 16));
        playerTurnLabel.setHorizontalAlignment(JLabel.CENTER);
        updatePlayerTurnLabel();

        timer = new Timer(1000, e -> {
            if (!gameOver) {
                timeElapsed++;
                timerLabel.setText("Time: " + timeElapsed);
            }
        });
        timer.start();

        textPanel.setLayout(new GridLayout(1, 3));
        textPanel.add(timerLabel);

        textPanel.add(playerTurnLabel);
        frame.add(textPanel, BorderLayout.NORTH);

        boardPanel.setLayout(new GridLayout(numRows, numCols));
        frame.add(boardPanel, BorderLayout.CENTER);

        for (int r = 0; r < numRows; r++) {
            for (int c = 0; c < numCols; c++) {
                Tile tile = new Tile(r, c);
                board[r][c] = tile;

                tile.setFocusable(false);
                tile.setMargin(new Insets(0, 0, 0, 0));
                tile.setFont(new Font("Arial Unicode MS", Font.PLAIN, 16));
                tile.setBackground(Color.decode("#C5DCE4"));
                tile.setOpaque(true);
                //titlePanel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
                tile.setBorder(BorderFactory.createLineBorder(Color.GRAY));
                tile.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mousePressed(MouseEvent e) {
                        if (gameOver || (!isHumanTurn && isTwoPlayer && isVsComputer)) {
                            return;
                        }
                        Tile tile = (Tile) e.getSource();
                        playClickSound();
                        handleTileClick(tile, e.getButton() == MouseEvent.BUTTON1);
                    }
                });

                boardPanel.add(tile);
            }
        }

        setTrapsAndTreasures();


        JMenuBar menuBar = new JMenuBar();
        JMenu gameMenu = new JMenu("Game");
        JMenuItem singlePlayer = new JMenu("Single Player");
        JMenuItem easy = new JMenuItem("Easy");
        JMenuItem medium = new JMenuItem("Medium");
        JMenuItem hard = new JMenuItem("Hard");
        JMenuItem twoPlayer = new JMenu("Two Player");
        JMenuItem humanVsHuman = new JMenuItem("Human vs. Human");
        JMenuItem humanVsComputer = new JMenuItem("Human vs. Computer");


        easy.addActionListener(e -> {
            isTwoPlayer = false;
            isVsComputer = false;
            resetGame();
        });

        medium.addActionListener(e -> {
            isTwoPlayer = false;
            isVsComputer = false;
            resetGame();
        });

        hard.addActionListener(e -> {
            isTwoPlayer = false;
            isVsComputer = false;
            resetGame();
        });

        humanVsHuman.addActionListener(e -> {
            isTwoPlayer = true;
            isVsComputer = false;
            resetGame();
        });

        humanVsComputer.addActionListener(e -> {
            isTwoPlayer = true;
            isVsComputer = true;
            resetGame();
        });


        twoPlayer.add(humanVsHuman);
        twoPlayer.add(humanVsComputer);
        singlePlayer.add(easy);
        singlePlayer.add(medium);
        singlePlayer.add(hard);
        gameMenu.add(singlePlayer);
        gameMenu.add(twoPlayer);
        menuBar.add(gameMenu);
        menuBar.add(textLabel);

        JButton restartButton = new JButton("Restart");
        //restartButton.setBackground(Color.decode("#89C2D9"));
        //restartButton.setForeground(Color.BLACK);

        // Configure the restart button to reset the game when clicked
        restartButton.setFont(new Font("Arial", Font.BOLD, 14)); // Reduced font size
        restartButton.setFocusPainted(false);
        restartButton.setBackground(Color.decode("#89C2D9"));
        restartButton.setForeground(Color.BLACK);
        restartButton.setOpaque(true);
        restartButton.setBorderPainted(false);
        restartButton.setPreferredSize(new Dimension(100, 30)); // Adjusted button size

        restartButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                playSound(BUTTON_CLICK_SOUND); // Play sound on button click
                resetGame();
            }
        });

        // Initialize the menu button
        menuButton.setFont(new Font("Arial", Font.BOLD, 14)); // Adjust font size
        menuButton.setFocusPainted(false);
        menuButton.setBackground(Color.decode("#89C2D9"));
        menuButton.setForeground(Color.BLACK);
        menuButton.setOpaque(true);
        menuButton.setBorderPainted(false);
        menuButton.setPreferredSize(new Dimension(100, 30)); // Adjust button size

        menuButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                playSound(BUTTON_CLICK_SOUND); // Play sound on button click
                frame.dispose(); // Close the current game window
                Main.main(null);  // Open the game menu
            }
        });


        // Add labels, buttons to the text panel
        textPanel.setLayout(new GridBagLayout());  // Use GridBagLayout for better control
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

       
        gbc.gridx = 1;
        textPanel.add(timerLabel, gbc);

        gbc.gridx = 2;
        textPanel.add(restartButton, gbc);

        gbc.gridx = 3;
        textPanel.add(menuButton, gbc);

        // Add the text panel to the frame
        frame.add(textPanel, BorderLayout.NORTH);

        // Set up the board panel with a grid layout
        frame.add(boardPanel, BorderLayout.CENTER);

        frame.setJMenuBar(menuBar);
        frame.setVisible(true);
    }

    void aiMove() {
        if (gameOver) {
            return;
        }

        Timer aiTimer = new Timer(500, e -> {
            boolean moveMade = false;
            while (!moveMade) {
                int r = random.nextInt(numRows);
                int c = random.nextInt(numCols);
                Tile tile = board[r][c];
                if (tile.isEnabled() && tile.getText().isEmpty()) {
                    handleTileClick(tile, true);
                    moveMade = true;
                }
            }
            isHumanTurn = true;
            updatePlayerTurnLabel();
            ((Timer) e.getSource()).stop();
        });
        aiTimer.start();
    }

    void handleTileClick(Tile tile, boolean isLeftClick) {
        if (isLeftClick) {
            if (tile.getText().isEmpty()) {
                if (trapList.contains(tile)) {
                    revealTraps();
                    if (!isHumanTurn) {
                        textLabel.setText("Player 1 Wins!");
                    } else {
                        textLabel.setText("Game Over!");
                    }
                    gameOver = true;
                } else if (treasureList.contains(tile)) {
                    findTreasure(tile);
                } else {
                    checkTile(tile.r, tile.c);
                }
                if (isTwoPlayer) {
                    isHumanTurn = !isHumanTurn;
                    updatePlayerTurnLabel();
                    if (!isHumanTurn && isVsComputer) {
                        aiMove();
                    }
                }
            }
        } else {
            if (tile.getText().isEmpty() && tile.isEnabled()) {
                tile.setText("🔍");
                tile.setForeground(Color.BLUE);
            } else if (tile.getText().equals("🔍")) {
                tile.setText("");
            }
        }
    }

    void setTrapsAndTreasures() {
        trapList = new HashSet<>();
        treasureList = new HashSet<>();

        int trapsLeft = trapCount;
        int treasuresLeft = treasureCount;

        while (trapsLeft > 0 || treasuresLeft > 0) {
            int r = random.nextInt(numRows);
            int c = random.nextInt(numCols);

            Tile tile = board[r][c];
            if (trapsLeft > 0 && !trapList.contains(tile) && !treasureList.contains(tile)) {
                trapList.add(tile);
                trapsLeft--;
            }
            if (treasuresLeft > 0 && !trapList.contains(tile) && !treasureList.contains(tile)) {
                treasureList.add(tile);
                treasuresLeft--;
            }
        }
    }

    // Method to play sound
    private void playSound(String filePath) {
        try {
            URL url = getClass().getResource(filePath);
            if (url != null) {
                AudioInputStream audioIn = AudioSystem.getAudioInputStream(url);
                Clip clip = AudioSystem.getClip();
                clip.open(audioIn);
                clip.start();
            } else {
                System.err.println("Sound file not found: " + filePath);
            }
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            e.printStackTrace();
        }
    }

    void revealTraps() {
        for (Tile tile : trapList) {
            tile.setText("\uD83D\uDCA3");
            tile.setForeground(Color.BLACK);
            tile.setBackground(Color.decode("#A63841"));
        }

        gameOver = true;
        textLabel.setText("Game Over!");

    }

    void findTreasure(Tile tile) {
        tile.setEnabled(false);
        tile.setBackground(Color.decode("#f1ee8e"));
        tile.setText("💰");
        if (isHumanTurn) {
            treasuresFoundPlayer1++;
        } else {
            treasuresFoundPlayer2++;
        }
        if (isTwoPlayer) {
            textLabel.setText("Traps: " + trapCount + " | Player 1 Treasures: " + treasuresFoundPlayer1 + " | Player 2 Treasures: " + treasuresFoundPlayer2);
            if (isVsComputer) {
                textLabel.setText("Traps: " + trapCount + " | Player 1 Treasures: " + treasuresFoundPlayer1 + " | AI Treasures: " + treasuresFoundPlayer2);
            }
        } else {
            textLabel.setText("Traps: " + trapCount + " | Treasures Found: " + treasuresFoundPlayer1);
        }
        if (treasuresFoundPlayer1 + treasuresFoundPlayer2 == treasureCount) {
            gameOver = true;
            determineWinner();
        }
    }

    void checkTile(int r, int c) {
        if (r < 0 || r >= numRows || c < 0 || c >= numCols) {
            return;
        }

        Tile tile = board[r][c];
        if (!tile.isEnabled()) {
            return;
        }
        tile.setEnabled(false);
        tile.setBackground(Color.decode("#EBEBEB"));
        tilesClicked++;

        int trapsFound = 0;

        // Top 3
        trapsFound += countTrap(r - 1, c - 1); // top left
        trapsFound += countTrap(r - 1, c); // top
        trapsFound += countTrap(r - 1, c + 1); // top right

        // Left and right
        trapsFound += countTrap(r, c - 1); // left
        trapsFound += countTrap(r, c + 1); // right

        // Bottom 3
        trapsFound += countTrap(r + 1, c - 1); // bottom left
        trapsFound += countTrap(r + 1, c); // bottom
        trapsFound += countTrap(r + 1, c + 1); // bottom right

        if (trapsFound > 0) {
            tile.setText(Integer.toString(trapsFound));
        } else {
            // check tiles around empty tile
            checkTile(r - 1, c - 1); // top left
            checkTile(r - 1, c); // top
            checkTile(r - 1, c + 1); // top right

            checkTile(r, c - 1); // left
            checkTile(r, c + 1); // right

            checkTile(r + 1, c - 1); // bottom left
            checkTile(r + 1, c); // bottom
            checkTile(r + 1, c + 1); // bottom right
        }

        if (tilesClicked == numRows * numCols - trapCount) {
            gameOver = true;
            textLabel.setText("You Win!");
        }
    }

    int countTrap(int r, int c) {
        if (r < 0 || r >= numRows || c < 0 || c >= numCols) {
            return 0;
        }

        if (trapList.contains(board[r][c])) {
            return 1;
        }

        return 0;
    }

    void resetGame() {
        gameOver = false;
        timeElapsed = 0;
        treasuresFoundPlayer1 = 0;
        treasuresFoundPlayer2 = 0;
        tilesClicked = 0;
        isHumanTurn = true;

        timerLabel.setText("Time: 0");
        if (isTwoPlayer) {
            textLabel.setText("Traps: " + trapCount + " | Player 1 Treasures: 0 | Player 2 Treasures: 0");
            if (isVsComputer) {
                textLabel.setText("Traps: " + trapCount + " | Player 1 Treasures: 0 | AI Treasures: 0");
            }
        } else {
            textLabel.setText("Traps: " + trapCount + " | Treasures Found: 0");
        }
        updatePlayerTurnLabel();

        boardPanel.removeAll();
        boardPanel.setLayout(new GridLayout(numRows, numCols));
        for (int r = 0; r < numRows; r++) {
            for (int c = 0; c < numCols; c++) {
                Tile tile = new Tile(r, c);
                board[r][c] = tile;

                tile.setFocusable(false);
                tile.setMargin(new Insets(0, 0, 0, 0));
                tile.setFont(new Font("Arial Unicode MS", Font.PLAIN, 16));
                tile.setBackground(Color.decode("#C5DCE4")); // Ensure consistent color on restart
                tile.setOpaque(true);
                tile.setBorder(BorderFactory.createLineBorder(Color.GRAY));
                tile.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mousePressed(MouseEvent e) {
                        if (gameOver || (!isHumanTurn && isTwoPlayer && isVsComputer)) {
                            return;
                        }
                        Tile tile = (Tile) e.getSource();
                        playClickSound();
                        handleTileClick(tile, e.getButton() == MouseEvent.BUTTON1);
                    }
                });

                boardPanel.add(tile);
            }
        }
        setTrapsAndTreasures();
        boardPanel.revalidate();
        boardPanel.repaint();
    }

    void determineWinner() {
        if (treasuresFoundPlayer1 > treasuresFoundPlayer2) {
            textLabel.setText("Player 1 Wins!");
        } else if (treasuresFoundPlayer1 < treasuresFoundPlayer2) {
            if (isVsComputer) {
                textLabel.setText("AI Wins!");

            } else {
                textLabel.setText("Player 2 Wins!");

            }
        } else {
            textLabel.setText("It's a Draw!");

        }
    }

    void updatePlayerTurnLabel() {
        if (isTwoPlayer) {
            if (isVsComputer) {
                playerTurnLabel.setText("Current Turn: " + (isHumanTurn ? "Player 1" : "AI"));
            } else {
                playerTurnLabel.setText("Current Turn: " + (isHumanTurn ? "Player 1" : "Player 2"));
            }
        } else {
            playerTurnLabel.setText("Current Turn: Player 1");
        }
    }

    void playClickSound() {
        try {
            File soundFile = new File("StartButton.wav"); // Path to your sound file
            AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(soundFile);
            Clip clip = AudioSystem.getClip();
            clip.open(audioInputStream);
            clip.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(TreasureHunt::new);
    }
}

