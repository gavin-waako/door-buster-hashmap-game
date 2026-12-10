package io.github.gavinwaako.doorbuster.view;

import io.github.gavinwaako.doorbuster.config.GameSettings;
import io.github.gavinwaako.doorbuster.model.Fortress;
import io.github.gavinwaako.doorbuster.model.FortressListener;
import io.github.gavinwaako.doorbuster.model.Player;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class Hud extends JPanel implements FortressListener {
    private final Fortress fortress;
    private final AssetManager assets = new AssetManager();

    public Hud(Fortress fortress) {
        this.fortress = fortress;
        setPreferredSize(new Dimension(GameSettings.WINDOW_PIXELS, GameSettings.HUD_HEIGHT));
        setBackground(new Color(24, 26, 36));
    }

    @Override
    public void onFortressChanged() { repaint(); }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);                 // paints the dark background
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        Player p = fortress.getPlayer();
        int row1 = 24;                           // y of the top line of text

        // Health as hearts: filled = current health, outline = missing
        for (int i = 0; i < GameSettings.MAX_HEALTH; i++) {
            drawHeart(g2, 10 + i * 20, row1 - 14, i < p.getHealth());
        }

        // Coins (out of the goal), food, steps
        g2.setFont(new Font("SansSerif", Font.BOLD, 15));
        int x = 120;
        x = drawStat(g2, GameSettings.IMG_COIN, p.getCoins() + "/" + GameSettings.WIN_COINS, x, row1);
        x = drawStat(g2, GameSettings.IMG_FOOD, String.valueOf(p.getFoodEaten()), x, row1);

        g2.setColor(new Color(143, 179, 240));
        g2.drawString("Steps " + p.getStepsLeft(), x + 6, row1 + 1);

        // Score, right-aligned
        g2.setColor(new Color(242, 182, 48));
        String score = "Score " + fortress.getScore();
        g2.drawString(score, GameSettings.WINDOW_PIXELS - g2.getFontMetrics().stringWidth(score) - 10, row1 + 1);

        // Second row: last event (left) + controls hint (right)
        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2.setColor(Color.WHITE);
        g2.drawString(fortress.getMessage(), 10, 52);
        g2.setColor(Color.GRAY);
        String hint = "B: buy steps (2 coins = +3)   R: restart";
        g2.drawString(hint, GameSettings.WINDOW_PIXELS - g2.getFontMetrics().stringWidth(hint) - 10, 52);
    }

    // Draws a small icon plus its value; returns the x where the next stat starts
    private int drawStat(Graphics2D g, String imageName, String value, int x, int baseline) {
        BufferedImage img = assets.getImage(imageName);
        if (img != null) {
            g.drawImage(img, x, baseline - 18, 22, 22, null);
        }
        g.setColor(Color.WHITE);
        g.drawString(value, x + 26, baseline + 1);
        return x + 26 + g.getFontMetrics().stringWidth(value) + 16;
    }

    // Draws one heart shape: red if filled, grey outline if not
    private void drawHeart(Graphics2D g, int x, int y, boolean filled) {
        int[] xs = {x + 8, x, x + 1, x + 4, x + 8, x + 12, x + 15, x + 16};
        int[] ys = {y + 15, y + 6, y + 2, y, y + 3, y, y + 2, y + 6};
        Polygon heart = new Polygon(xs, ys, xs.length);
        if (filled) {
            g.setColor(new Color(235, 70, 80));
            g.fillPolygon(heart);
        } else {
            g.setColor(new Color(110, 110, 120));
            g.drawPolygon(heart);
        }
    }
}