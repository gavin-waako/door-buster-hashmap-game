package io.github.gavinwaako.doorbuster.view;

import io.github.gavinwaako.doorbuster.config.GameSettings;
import javax.swing.*;
import java.awt.*;
// The main menu: a title and two buttons. The controller decides what they DO.
public class MenuView extends JPanel {
    private final JButton playButton = makeButton("Play");
    private final JButton quitButton = makeButton("Quit");
    public MenuView() {
        setPreferredSize(new Dimension(GameSettings.WINDOW_PIXELS,
                GameSettings.WINDOW_PIXELS + GameSettings.HUD_HEIGHT));
        setBackground(new Color(24, 26, 36));
        setLayout(new GridBagLayout()); // centers the one box inside it
        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS)); // stack top to bottom
        JLabel title = new JLabel("DOOR BUSTER");
        title.setFont(new Font("SansSerif", Font.BOLD, 40));
        title.setForeground(new Color(242, 182, 48));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel tagline = new JLabel("Collect 7 coins. Dodge the fire. Escape the ghost.");
        tagline.setForeground(new Color(200, 204, 214));
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel keys = new JLabel("Arrows/WASD move B buy steps R restart M mute");
        keys.setFont(new Font("SansSerif", Font.PLAIN, 11));
        keys.setForeground(Color.GRAY);
        keys.setAlignmentX(Component.CENTER_ALIGNMENT);
        box.add(title);
        box.add(Box.createVerticalStrut(8));
        box.add(tagline);
        box.add(Box.createVerticalStrut(32));
        box.add(playButton);
        box.add(Box.createVerticalStrut(12));
        box.add(quitButton);
        box.add(Box.createVerticalStrut(32));
        box.add(keys);
        add(box);
    }
    // The controller plugs in what each button does
    public void onPlay(Runnable action) {
        playButton.addActionListener(e -> action.run());
    }
    public void onQuit(Runnable action) {
        quitButton.addActionListener(e -> action.run());
    }
    // Big, high-contrast button
    private static JButton makeButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 18));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(200, 48));
        button.setFocusPainted(false);
        return button;
    }
}
