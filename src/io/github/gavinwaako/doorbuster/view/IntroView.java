package io.github.gavinwaako.doorbuster.view;

import io.github.gavinwaako.doorbuster.config.GameSettings;

import javax.swing.*;

import java.awt.*;
import java.net.URL;

import static javax.swing.text.StyleConstants.setBackground;

// Shows the intro animation. It only DISPLAYS; the ScreenController decides when it ends.
public class IntroView extends JPanel {
    public IntroView() {
        setPreferredSize(new Dimension(GameSettings.WINDOW_PIXELS,
                GameSettings.WINDOW_PIXELS + GameSettings.HUD_HEIGHT));
        setBackground(Color.BLACK);
        setLayout(new BorderLayout());
        setFocusable(true); // so it can receive the "skip" key
        JLabel video = new JLabel();
        video.setHorizontalAlignment(SwingConstants.CENTER);
        URL gif = IntroView.class.getResource(GameSettings.INTRO_GIF);
        if (gif != null) {
            video.setIcon(new ImageIcon(gif)); // ImageIcon animates GIFs by itself
        } else {
            video.setText("DOOR BUSTER"); // fallback if intro.gif is missing
            video.setForeground(new Color(242, 182, 48));
            video.setFont(new Font("SansSerif", Font.BOLD, 44));
        }
        add(video, BorderLayout.CENTER);
        JLabel hint = new JLabel("Press any key or click to skip", SwingConstants.CENTER);
        hint.setForeground(Color.GRAY);
        hint.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        add(hint, BorderLayout.SOUTH);
    }
}
