import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.net.URL;
import java.util.*;
import java.util.Queue;
import javax.sound.sampled.*;
import javax.swing.*;

public class Combining_level {
    private static final int MAX_MAGNIFYING_GLASSES = 10;

    // Tile class extending JButton to represent each cell on the board
    private class Tile extends JButton {
        int r; // Row index of the tile
        int c; // Column index of the tile

        public Tile(int r, int c) {
            this.r = r;
            this.c = c;
        }
    }

    // Level configuration constants
    private enum Level {
        EASY(9, 70, 10, 5),
        MEDIUM(16, 40, 25, 10),
        HARD(19, 35, 40, 15);

        int numRows;
        int tileSize;
        int trapCount;
        int treasureCount;

        Level(int numRows, int tileSize, int trapCount, int treasureCount) {
            this.numRows = numRows;
            this.tileSize = tileSize;
            this.trapCount = trapCount;
            this.treasureCount = treasureCount;
        }
    }

    // Game settings
    Level currentLevel = Level.EASY;
    int numRows = currentLevel.numRows;
    int numCols = numRows; // Square board
    int tileSize = currentLevel.tileSize;
    int boardWidth = numCols * tileSize;
    int boardHeight = numRows * tileSize;
    int trapCount = currentLevel.trapCount;
    int treasureCount = currentLevel.treasureCount;

    // GUI components
    JFrame frame = new JFrame("HUNT IT");
    JLabel textLabel = new JLabel();
    JLabel timerLabel = new JLabel("Time: 0");
    JPanel textPanel = new JPanel();
    JPanel boardPanel = new JPanel();
    JButton restartButton = new JButton("Restart");
    JButton menuButton = new JButton("Menu"); // Added menuButton
    JComboBox<Level> levelSelector;
    javax.swing.Timer timer; // Fully qualified class name
    int timeElapsed = 0;
    JMenuBar menuBar = new JMenuBar();
    JMenu gameMenu = new JMenu("Game");
    JMenuItem singleplayer = new JMenu("Single Player");
    JMenuItem easy = new JMenuItem("Easy");
    JMenuItem medium = new JMenuItem("Medium");
    JMenuItem hard = new JMenuItem("Hard");
    JMenuItem twoPlayer = new JMenu("Two Player");
    JMenuItem humanVsHuman = new JMenuItem("Human vs. Human");
    JMenuItem humanVsComputer = new JMenuItem("Human vs. Computer");


    // Game variables
    int magnifyingGlassCount = 0; // Declare this as an instance variable
    int treasuresFound = 0;
    int tilesClicked = 0;
    boolean gameOver = false;
    Tile[][] board;
    Map<Tile, Integer> tileStatus; // Map to store tile status: 0 for empty, 1 for trap, 2 for treasure
    Random random = new Random();

    // Paths to sound files
    private static final String BUTTON_CLICK_SOUND = "StartButton.wav"; // Ensure the correct path
    private static final String TILE_CLICK_SOUND = "StartButton.wav";    // Ensure the correct path

    Combining_level(Level level) {
        // Set the current level
        this.currentLevel = level;
        updateLevelSettings();
        //magnifyingGlassCount = 0; // Ensure magnifying glass count is reset when st

        // Initialize the frame
        frame.setSize(boardWidth, boardHeight + 100);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        // Set up text labels
        textLabel.setFont(new Font("Arial", Font.BOLD, 16));
        textLabel.setHorizontalAlignment(JLabel.CENTER);
        updateTextLabel(); // Update the label with initial values
        textLabel.setOpaque(true);

        timerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        timerLabel.setHorizontalAlignment(JLabel.CENTER);
        timerLabel.setOpaque(true);

        // Timer setup for game duration
        timer = new javax.swing.Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!gameOver) {
                    timeElapsed++;
                    timerLabel.setText("Time: " + timeElapsed);
                }
            }
        });
        timer.start();

        twoPlayer.add(humanVsHuman);
        twoPlayer.add(humanVsComputer);
        singleplayer.add(easy);
        singleplayer.add(medium);
        singleplayer.add(hard);
        gameMenu.add(singleplayer);
        gameMenu.add(twoPlayer);
        menuBar.add(gameMenu);
        menuBar.add(textLabel);
        menuBar.add(Box.createHorizontalGlue());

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
                restartGame();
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

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        textPanel.add(textLabel, gbc);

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

        easy.addActionListener(e -> {
            currentLevel = Level.EASY;
            updateLevelSettings();
            playSound(BUTTON_CLICK_SOUND);
            restartGame();
        });

        medium.addActionListener(e -> {
            currentLevel = Level.MEDIUM;
            updateLevelSettings();
            playSound(BUTTON_CLICK_SOUND);
            restartGame();
        });

        hard.addActionListener(e -> {
            currentLevel = Level.HARD;
            updateLevelSettings();
            playSound(BUTTON_CLICK_SOUND);
            restartGame();
        });


        initializeBoard();
        frame.setJMenuBar(menuBar);
        frame.setVisible(true);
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

    // Update level settings
    void updateLevelSettings() {
        this.numRows = currentLevel.numRows;
        this.numCols = numRows; // Square board
        this.tileSize = currentLevel.tileSize;
        this.boardWidth = numCols * tileSize;
        this.boardHeight = numRows * tileSize;
        this.trapCount = currentLevel.trapCount;
        this.treasureCount = currentLevel.treasureCount;

        // Update frame size to match the new board size
        frame.setSize(boardWidth, boardHeight + 100);

        // Rebuild the board panel with the new size
        boardPanel.setLayout(new GridLayout(numRows, numCols));
    }

    // Initialize or reinitialize the game board
    void initializeBoard() {
        boardPanel.removeAll();
        tileStatus = new HashMap<>(); // Initialize the map
        tilesClicked = 0;
        treasuresFound = 0;
        gameOver = false;
        timeElapsed = 0;
        timerLabel.setText("Time: 0");
        updateTextLabel(); // Update the text label with initial values

        board = new Tile[numRows][numCols];
        for (int r = 0; r < numRows; r++) {
            for (int c = 0; c < numCols; c++) {
                Tile tile = new Tile(r, c);
                board[r][c] = tile;
                tileStatus.put(tile, 0); // Initialize each tile as empty (0)

                // Configure each tile's appearance and add mouse listener
                tile.setFocusable(false);
                tile.setMargin(new Insets(0, 0, 0, 0));
                tile.setFont(new Font("Arial Unicode MS", Font.PLAIN, 16));
                tile.setBackground(Color.decode("#C5DCE4"));
                tile.setOpaque(true);
                tile.setBorder(BorderFactory.createLineBorder(Color.GRAY));

                // Mouse listener for tile clicks
                tile.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mousePressed(MouseEvent e) {
                        playSound(TILE_CLICK_SOUND); // Play sound on tile click
                        if (gameOver) return;
                        Tile tile = (Tile) e.getSource();

                        if (e.getButton() == MouseEvent.BUTTON1) {
                            if (tile.getText().isEmpty()) {
                                int status = tileStatus.get(tile);
                                if (status == 1) { // Trap
                                    revealTraps();
                                } else if (status == 2) { // Treasure
                                    findTreasure(tile);
                                } else {
                                    // Use BFS to reveal adjacent tiles
                                    bfsReveal(tile.r, tile.c);
                                }
                            }
                        } else if (e.getButton() == MouseEvent.BUTTON3) {
                            if (tile.getText().isEmpty() && tile.isEnabled()) {
                                if (magnifyingGlassCount < MAX_MAGNIFYING_GLASSES) {
                                    tile.setText("🔍");
                                    tile.setForeground(Color.BLUE);
                                    magnifyingGlassCount++;
                                }
                            } else if (tile.getText().equals("🔍")) {
                                tile.setText("");
                                magnifyingGlassCount--;
                            }
                        }
                    }
                });

                // Add tile to the board panel
                boardPanel.add(tile);
            }
        }

        placeTrapsAndTreasures(); // Place traps and treasures on the board
        frame.revalidate();
        frame.repaint();
    }

    // Place traps and treasures on the board
    void placeTrapsAndTreasures() {
        int trapsLeft = trapCount;
        int treasuresLeft = treasureCount;

        while (trapsLeft > 0 || treasuresLeft > 0) {
            int r = random.nextInt(numRows);
            int c = random.nextInt(numCols);
            Tile tile = board[r][c];

            if (trapsLeft > 0 && tileStatus.get(tile) == 0) { // Check if the tile is empty
                tileStatus.put(tile, 1); // Mark as a trap
                trapsLeft--;
            }

            if (treasuresLeft > 0 && tileStatus.get(tile) == 0) { // Check if the tile is empty
                tileStatus.put(tile, 2); // Mark as a treasure
                treasuresLeft--;
            }
        }
    }

    // Reveal all traps when the game is over
    void revealTraps() {
        for (Map.Entry<Tile, Integer> entry : tileStatus.entrySet()) {
            Tile tile = entry.getKey();
            if (entry.getValue() == 1) { // Trap
                tile.setText("\uD83D\uDCA3");
                tile.setForeground(Color.BLACK);
                tile.setBackground(Color.decode("#A63841"));
            }
        }

        gameOver = true;
        textLabel.setText("Game Over!");
        JOptionPane.showMessageDialog(frame, "Game Over! You hit a trap.", "Game Over", JOptionPane.INFORMATION_MESSAGE);
    }

    // Handle finding a treasure
    void findTreasure(Tile tile) {
        tile.setEnabled(false);
        tile.setBackground(Color.decode("#f1ee8e"));
        tile.setText("💰");
        treasuresFound++;
        updateTextLabel(); // Update the text label with the current counts

        if (treasuresFound == treasureCount) {
            gameOver = true;
            textLabel.setText("You found all the treasures!");
            JOptionPane.showMessageDialog(frame, "Congratulations! You found all the treasures.", "You Win", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // Update the text label with the current counts
    void updateTextLabel() {
        textLabel.setText("<html>Traps: " + trapCount + " | Treasures: " + treasuresFound + "</html>");
    }

    // Perform BFS to reveal all connected tiles from a given tile
    void bfsReveal(int startRow, int startCol) {
        // BFS Queue and visited set
        Queue<Tile> queue = new LinkedList<>();
        Set<Tile> visited = new HashSet<>();

        // Add the start tile to the queue and mark it as visited
        Tile startTile = board[startRow][startCol];
        queue.add(startTile);
        visited.add(startTile);

        // Perform BFS
        while (!queue.isEmpty()) {
            Tile currentTile = queue.poll();

            if (!currentTile.isEnabled()) continue;

            currentTile.setEnabled(false);
            currentTile.setBackground(Color.decode("#EBEBEB"));
            tilesClicked++;

            // Count adjacent traps
            int trapsFound = countAdjacentTraps(currentTile.r, currentTile.c);

            if (trapsFound > 0) {
                currentTile.setText(Integer.toString(trapsFound));
                currentTile.setForeground(Color.RED);
            } else {
                // Enqueue adjacent tiles if they haven't been visited
                for (int dr = -1; dr <= 1; dr++) {
                    for (int dc = -1; dc <= 1; dc++) {
                        if (dr == 0 && dc == 0) continue;
                        int newRow = currentTile.r + dr;
                        int newCol = currentTile.c + dc;

                        if (isInBounds(newRow, newCol)) {
                            Tile adjacentTile = board[newRow][newCol];
                            if (!visited.contains(adjacentTile) && adjacentTile.isEnabled()) {
                                queue.add(adjacentTile);
                                visited.add(adjacentTile);
                            }
                        }
                    }
                }
            }

            if (tilesClicked == numRows * numCols - trapCount) {
                textLabel.setText("You Win!");
                gameOver = true;
            }
        }
    }

    // Count adjacent traps around a specific tile
    int countAdjacentTraps(int r, int c) {
        int trapsFound = 0;
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                if (dr == 0 && dc == 0) continue;
                int newRow = r + dr;
                int newCol = c + dc;
                if (isInBounds(newRow, newCol) && tileStatus.get(board[newRow][newCol]) == 1) {
                    trapsFound++;
                }
            }
        }
        return trapsFound;
    }

    // Check if the given coordinates are within the board bounds
    boolean isInBounds(int r, int c) {
        return r >= 0 && r < numRows && c >= 0 && c < numCols;
    }

    // Restart the game by reinitializing the board and variables
    void restartGame() {
        magnifyingGlassCount = 0; // Reset magnifying glass count
        initializeBoard();
    }

    // GameMenu class for demonstration purposes
   
    public static void main(String[] args) {
        // Run the game at different levels
        new Combining_level(Level.EASY); // For easy level
        // Uncomment the next line to try other levels
        //new Combining_level(Level.MEDIUM); // For medium level
        //new Combining_level(Level.HARD); // For hard level
    }
}
