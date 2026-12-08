import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.awt.geom.RoundRectangle2D;

public class Tutorial extends JFrame {
    private Clip backgroundClip;

    public Tutorial() {
        setTitle("Hunt it!");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setSize(620, 620);
        setLocationRelativeTo(null);

        // Add window listener to stop music when window is closing
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                stopBackgroundMusic();
                dispose(); // Close the current window
            }
        });

        // Start background music
        playBackgroundMusic("Game_Menu_Music.wav"); // Replace with your music file path

        // Create a panel for the background image
        BackgroundPanel backgroundPanel = new BackgroundPanel("HuntTuto1.jpg");
        backgroundPanel.setLayout(new BorderLayout());

        // Create a panel for the title
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        titlePanel.setOpaque(false);

        // Create a panel to hold the text area
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BorderLayout());
        textPanel.setOpaque(false);
        textPanel.setBorder(BorderFactory.createEmptyBorder(20, -10, 20, -10)); // Add some padding

        // Create a text area for the instructions
        JTextArea instructionsText = new JTextArea();
        instructionsText.setText(
                """
                 Your goal is to find and collect all the hidden treasures while avoiding traps.

                 1. Flagging Traps: Right Click. If you suspect a cell contains a trap, you can use a magnifying glass to mark it. \
                 This helps prevent accidental clicks on that cell.
                
                 2. Revealing Cells: Click on cells to reveal their contents. If a cell contains a treasure, it will be added to your score.\
                 If a cell contains a trap, you will lose points and need to restart the game.
                
                 3. Numbers Indicating Nearby Traps: Some cells display numbers indicating how many traps are in the adjacent cells.
                """
        );
        instructionsText.setFont(new Font("SansSerif", Font.PLAIN, 15));
        instructionsText.setBackground(null); // Fully transparent background
        instructionsText.setForeground(Color.BLACK);
        instructionsText.setEditable(false);
        instructionsText.setLineWrap(true);
        instructionsText.setWrapStyleWord(true);
        instructionsText.setAlignmentX(Component.CENTER_ALIGNMENT);
        instructionsText.setAlignmentY(Component.CENTER_ALIGNMENT);

        // Center the text within the text area
        instructionsText.setOpaque(false); // Make sure the text area itself is not opaque
        instructionsText.setBorder(BorderFactory.createEmptyBorder(150, 20, 20, 20)); // Add padding

        // Wrap text area in a scroll pane
        JScrollPane scrollPane = new JScrollPane(instructionsText);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        // Add the scroll pane to the text panel
        textPanel.add(scrollPane, BorderLayout.CENTER);

        // Create a panel for the "Back" button
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(Color.decode("#BC4A3C"));

        // Create custom round buttons
        JButton backButton = createRoundedButton("Back", Color.decode("#9BDFF5"));
        backButton.addActionListener(e -> {
            stopBackgroundMusic(); // Ensure music stops when navigating back
            dispose(); // Close the current window
            Main.main(null); // Call the main method to reopen the main menu
        });

        // Add the "Back" button to the panel
        buttonPanel.add(backButton);

        // Add the panels to the background panel
        backgroundPanel.add(titlePanel, BorderLayout.NORTH);
        backgroundPanel.add(textPanel, BorderLayout.CENTER);
        backgroundPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Add the background panel to the frame
        getContentPane().add(backgroundPanel);

        // Ensure components are visible
        revalidate();
        repaint();

        // Make the frame visible
        setVisible(true);
    }

    private void playBackgroundMusic(String musicFilePath) {
        try {
            AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(new File(musicFilePath));
            backgroundClip = AudioSystem.getClip();
            backgroundClip.open(audioInputStream);
            backgroundClip.loop(Clip.LOOP_CONTINUOUSLY); // Loop the music indefinitely
            backgroundClip.start(); // Ensure the music starts playing
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            e.printStackTrace();
            System.err.println("Error playing music: " + e.getMessage());
        }
    }

    private void stopBackgroundMusic() {
        if (backgroundClip != null && backgroundClip.isRunning()) {
            backgroundClip.stop();
            backgroundClip.close();
        }
    }

    private JButton createRoundedButton(String text, Color color) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Draw the rounded button
                g2d.setColor(color);
                g2d.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 20, 20));

                // Draw the text
                g2d.setColor(Color.BLACK);
                FontMetrics fm = g2d.getFontMetrics();
                g2d.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);

                g2d.dispose();
            }

            @Override
            public Dimension getPreferredSize() {
                return new Dimension(100, 30);
            }

            @Override
            public Dimension getMinimumSize() {
                return getPreferredSize();
            }

            @Override
            public Dimension getMaximumSize() {
                return getPreferredSize();
            }
        };

        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder());
        button.setContentAreaFilled(false);
        return button;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Tutorial::new);
    }

    // BackgroundPanel class
    private class BackgroundPanel extends JPanel {
        private BufferedImage backgroundImage;

        public BackgroundPanel(String imagePath) {
            try {
                backgroundImage = ImageIO.read(new File(imagePath));
                if (backgroundImage == null) {
                    System.err.println("The image format is not supported.");
                }
            } catch (IOException e) {
                e.printStackTrace();
                System.err.println("Error loading image: " + e.getMessage());
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (backgroundImage != null) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                g2d.dispose();
            }
        }
    }
}
