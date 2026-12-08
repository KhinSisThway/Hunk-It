import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.RenderingHints;
import java.io.File;
import java.io.IOException;
import java.awt.FontFormatException;
import javax.sound.sampled.*;

public class Main {

    private static Clip clip;

    public static void main(String[] args) {
        // Create and set up the main frame
        JFrame frame = new JFrame();
        frame.setTitle("Hunt it!");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.setSize(640, 640);
        frame.setLocationRelativeTo(null); // Center the frame on the screen

        // Add a window listener to handle closing
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                stopBackgroundMusic(); // Stop the music when closing the window
            }
        });

        // Load the custom font
        Font gameFont = loadCustomFont("resources/fonts/PressStart2P-Regular.ttf", 15);

        // Create a custom panel with background image
        JPanel backgroundPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // Load the background image
                ImageIcon icon = new ImageIcon("Hunt.jpg");
                Image img = icon.getImage();
                g.drawImage(img, 0, 0, getWidth(), getHeight(), this);
            }
        };

        // Create a panel for the title
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        titlePanel.setOpaque(false); // Make the title panel transparent

        // Add the title panel to the background panel at the bottom center
        backgroundPanel.add(titlePanel, BorderLayout.SOUTH);

        // Create a panel for buttons with SpringLayout
        JPanel buttonPanel = new JPanel();
        SpringLayout layout = new SpringLayout();
        buttonPanel.setLayout(layout);
        buttonPanel.setOpaque(false); // Make the button panel transparent

        // Create custom round buttons with game font type
        JButton button1 = createRoundedButton("Start", Color.decode("#9BDFF5"), gameFont);
        JButton button2 = createRoundedButton("How To Play", Color.decode("#9BDFF5"), gameFont);

        // Add buttons to button panel
        buttonPanel.add(button1);
        buttonPanel.add(button2);

        // Set up SpringLayout constraints
        layout.putConstraint(SpringLayout.HORIZONTAL_CENTER, button1, 0, SpringLayout.HORIZONTAL_CENTER, buttonPanel);
        layout.putConstraint(SpringLayout.HORIZONTAL_CENTER, button2, 0, SpringLayout.HORIZONTAL_CENTER, buttonPanel);

        // Adjust vertical positions
        layout.putConstraint(SpringLayout.NORTH, button1, -20, SpringLayout.VERTICAL_CENTER, buttonPanel); // Move button1 up from the center
        layout.putConstraint(SpringLayout.NORTH, button2, 20, SpringLayout.SOUTH, button1); // Position button2 below button1

        // Add action listeners to buttons
        button1.addActionListener(e -> {
            stopBackgroundMusic(); // Stop the music if needed
            frame.dispose();
            // Start the next screen
            Start.main(null); // Uncomment and implement as needed
        });

        button2.addActionListener(e -> {
            stopBackgroundMusic(); // Stop the music if needed
            frame.dispose();
            // Start the tutorial screen
            new Tutorial(); // Uncomment and implement as needed
        });

        // Add the button panel to the center of the background panel
        backgroundPanel.add(buttonPanel, BorderLayout.CENTER);

        // Add the background panel to the frame
        frame.add(backgroundPanel);

        // Start background music
        startBackgroundMusic("Game_Menu_Music.wav");

        frame.setVisible(true);
    }

    private static void startBackgroundMusic(String musicFilePath) {
        if (clip != null && clip.isRunning()) {
            return; // Background music is already playing
        }

        try {
            if (clip != null) {
                clip.close(); // Close the previous clip if it's still open
            }
            AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(new File(musicFilePath).getAbsoluteFile());
            clip = AudioSystem.getClip();
            clip.open(audioInputStream);
            clip.loop(Clip.LOOP_CONTINUOUSLY); // Loop the music
            clip.start();
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            e.printStackTrace();
        }
    }

    private static void stopBackgroundMusic() {
        if (clip != null && clip.isRunning()) {
            clip.stop();
            clip.close();
        }
    }

    private static Font loadCustomFont(String fontPath, float size) {
        try {
            Font font = Font.createFont(Font.TRUETYPE_FONT, new File(fontPath)).deriveFont(size);
            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            ge.registerFont(font);
            return font;
        } catch (IOException | FontFormatException e) {
            e.printStackTrace();
            return new Font("Sans Serif", Font.PLAIN, (int) size); // Fallback font
        }
    }

    private static JButton createRoundedButton(String text, Color color, Font font) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Draw the rounded button
                g2d.setColor(color);
                g2d.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 20, 20)); // Adjust rounding

                // Draw the text with specified font
                g2d.setFont(font);
                g2d.setColor(Color.BLACK);
                FontMetrics fm = g2d.getFontMetrics();
                g2d.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);

                g2d.dispose();
            }

            @Override
            public Dimension getPreferredSize() {
                return new Dimension(200, 50); // Set the size of the button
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

        button.setFocusPainted(false); // Remove focus border
        button.setBorder(BorderFactory.createEmptyBorder()); // Remove border
        button.setContentAreaFilled(false); // Remove default button background
        return button;
    }
}
