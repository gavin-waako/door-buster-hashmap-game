package io.github.gavinwaako.doorbuster.view;

import io.github.gavinwaako.doorbuster.config.GameSettings;
import io.github.gavinwaako.doorbuster.model.Fortress;
import io.github.gavinwaako.doorbuster.model.Player;
import io.github.gavinwaako.doorbuster.model.FortressListener;
import io.github.gavinwaako.doorbuster.model.Chamber;
import io.github.gavinwaako.doorbuster.model.Direction;
import java.awt.image.BufferedImage;
import io.github.gavinwaako.doorbuster.model.Cell;
import io.github.gavinwaako.doorbuster.model.GameState;
import io.github.gavinwaako.doorbuster.model.Item;
import java.awt.geom.AffineTransform;
import java.util.Map;

import javax.swing.JPanel;
import java.awt.*;

// This is the drawing surface onto which game components are drawn
public class Room extends JPanel implements FortressListener {

    private final Fortress fortress;
    private final Theme theme = new Theme();
    private final AssetManager assets = new AssetManager();

    public Room(Fortress fortress) {
        this.fortress = fortress;
        setPreferredSize(new Dimension(GameSettings.WINDOW_PIXELS, GameSettings.WINDOW_PIXELS));
        setFocusable(true);
    }

    //
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        drawFloor(g2);
        drawGrid(g2);
        drawDoors(g2, fortress.getCurrentChamber());
        drawItems(g2, fortress.getCurrentChamber());
        drawPlayer(g2, fortress.getPlayer());
        drawGhost(g2);
        drawRoomLabel(g2, fortress.getCurrentChamber());
        drawGameOver(g2);
    }

    //
    private void drawFloor(Graphics2D g) {
        g.setColor(theme.floorColorFor(fortress.getCurrentChamber().getName()));
        g.fillRect(0, 0, GameSettings.WINDOW_PIXELS, GameSettings.WINDOW_PIXELS);
    }

    private void drawGrid(Graphics2D g) {
        int cell = GameSettings.CELL_SIZE;
        int grid = GameSettings.GRID_SIZE;

        g.setColor(new Color(255, 255, 255, 30));

        for (int i = 0; i < grid; i++) {
            g.drawRect(i * cell, 0, cell, cell * grid);   // column i
            g.drawRect(0, i * cell, cell * grid, cell);   // row i
        }
    }

    // Called by the Fortress after every move
    @Override
    public void onFortressChanged() {
        repaint();
    }

    private void drawPlayer(Graphics2D g, Player p) {
        int cell = GameSettings.CELL_SIZE;
        int px = p.getX() * cell;
        int py = p.getY() * cell;
        BufferedImage img = assets.getImage(GameSettings.IMG_PLAYER);
        if (img == null) {
            g.setColor(Color.CYAN);
            g.fillRect(px + 5, py + 5, cell - 10, cell - 10);
        } else if (p.getFacing() == Direction.WEST) {
            // mirror player image when direction changes
            g.drawImage(img, px + cell, py, -cell, cell, null);
        } else {
            g.drawImage(img, px, py, cell, cell, null);
        }
}

    private Rectangle doorBounds(Direction dir) {
     int cell = GameSettings.CELL_SIZE;
     int start = GameSettings.DOOR_START * cell;
     int length = GameSettings.DOOR_SPAN * cell;
     int far = (GameSettings.GRID_SIZE - 1) * cell;

     switch (dir) {
         case EAST:  return new Rectangle(far, start, cell, length);
         case WEST:  return new Rectangle(0,   start, cell, length);
         case NORTH: return new Rectangle(start, 0,   length, cell);
         default:    return new Rectangle(start, far, length, cell);
     }
 }

 private void drawDoors(Graphics2D g, Chamber chamber) {
        BufferedImage img = assets.getImage(GameSettings.IMG_DOOR);

         for (Direction dir : chamber.getExitDirections()) {
             Rectangle r = doorBounds(dir);
             if (img == null) {
                 g.setColor(new Color(139, 69, 19));
                 g.fillRect(r.x, r.y, r.width, r.height);
             } else if (dir == Direction.WEST) {
                 g.drawImage(img, r.x, r.y, r.width, r.height, null);
             } else if (dir == Direction.EAST) {
                 g.drawImage(img, r.x + r.width, r.y, -r.width, r.height, null);   // mirrored
             } else {   // NORTH or SOUTH
                 AffineTransform saved = g.getTransform();
                 g.translate(r.x + r.width / 2.0, r.y + r.height / 2.0);
                 g.rotate(Math.toRadians(dir == Direction.NORTH ? 90 : -90));
                 g.drawImage(img, -r.height / 2, -r.width / 2, r.height, r.width, null);
                 g.setTransform(saved);    // always undo the rotation
             }
         }
 }

 //
 private void drawRoomLabel(Graphics2D g, Chamber chamber) {
     g.setFont(new Font("SansSerif", Font.BOLD, 14));
     g.setColor(new Color(0, 0, 0, 120));
     g.drawString(chamber.getName(), 9, 19);
     g.setColor(Color.WHITE);
     g.drawString(chamber.getName(), 8, 18);
 }

    // ---- NEW in Step 15 ----

    // Draws every item in this chamber's HashMap<Cell, Item>
    private void drawItems(Graphics2D g, Chamber chamber) {
        int cell = GameSettings.CELL_SIZE;
        for (Map.Entry<Cell, Item> entry : chamber.getItems().entrySet()) {
            int px = entry.getKey().x() * cell;      // key = the cell
            int py = entry.getKey().y() * cell;
            BufferedImage img = assets.getImage(imageNameFor(entry.getValue()));   // value = the item
            if (img != null) {
                g.drawImage(img, px + 2, py + 2, cell - 4, cell - 4, null);
            }
        }
    }

    // Picks the image name for an item
    private String imageNameFor(Item item) {
        switch (item) {
            case COIN: return GameSettings.IMG_COIN;
            case FOOD: return GameSettings.IMG_FOOD;
            default:   return GameSettings.IMG_HAZARD;
        }
    }

    // Dark overlay + "YOU WIN!" or "ELIMINATED" when the game has ended
    private void drawGameOver(Graphics2D g) {
        GameState state = fortress.getState();
        if (state == GameState.PLAYING) {
            return;                                  // still playing: draw nothing
        }
        int size = GameSettings.WINDOW_PIXELS;
        String title;
        Color color;
        Color overlay = new Color(0, 0, 0, 170); // see-through black

        if (state == GameState.WON) {
            title = "YOU WIN!";
            color = new Color(242, 182, 48);
        } else if (state == GameState.FROZEN) {
            title = "FROZEN!";
            color = new Color(160, 220, 255);
            overlay = new Color(20, 60, 110, 180); // icy blue
        } else {
            title = "ELIMINATED";
            color = new Color(240, 90, 80);
        }
        g.setColor(overlay);
        g.fillRect(0, 0, size, size);

        drawCentered(g, title, new Font("SansSerif", Font.BOLD, 44), color, size / 2 - 20);
        drawCentered(g, fortress.getMessage(), new Font("SansSerif", Font.PLAIN, 18), Color.WHITE, size / 2 + 20);
        drawCentered(g, "Score: " + fortress.getScore(), new Font("SansSerif", Font.BOLD, 18), Color.WHITE, size / 2 + 50);
        drawCentered(g, "Press R to play again", new Font("SansSerif", Font.PLAIN, 14), Color.LIGHT_GRAY, size / 2 + 85);
    }

    // Draws the ghost (slightly see-through) if this room has one
    private void drawGhost(Graphics2D g) {
        Cell ghost = fortress.getGhostCell();
        if (ghost == null) return;
        int cell = GameSettings.CELL_SIZE;
        int px = ghost.x() * cell;
        int py = ghost.y() * cell;
        BufferedImage img = assets.getImage(GameSettings.IMG_GHOST);
        Composite saved = g.getComposite();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.85f));
        if (img != null) {
            g.drawImage(img, px, py, cell, cell, null);
        } else {
            g.setColor(new Color(220, 235, 255));
            g.fillOval(px + 4, py + 4, cell - 8, cell - 8);
        }
        g.setComposite(saved); // back to fully solid
    }

    // Draws text centred left-to-right at height y
    private void drawCentered(Graphics2D g, String text, Font font, Color color, int y) {
        g.setFont(font);
        g.setColor(color);
        int width = g.getFontMetrics().stringWidth(text);
        g.drawString(text, (GameSettings.WINDOW_PIXELS - width) / 2, y);
    }
}









