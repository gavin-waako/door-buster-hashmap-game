package io.github.gavinwaako.doorbuster.view;
import io.github.gavinwaako.doorbuster.config.GameSettings;
import javax.swing.*;
import java.awt.*;
import static io.github.gavinwaako.doorbuster.config.GameSettings.WINDOW_TITLE;

// The window. A CardLayout to stack the intro, menu and game, and shows one at a time.
public class GameWindow extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel screens = new JPanel(cards);
    public GameWindow(IntroView intro, MenuView menu, Room view, Hud hud) {

        // Sets window title
        setTitle(WINDOW_TITLE);

        // Closes window if close button pressed
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Makes the window unresizable
        setResizable(false);

        // The game screen = the room on top, the HUD below (same as before)
        JPanel game = new JPanel(new BorderLayout());
        game.add(view, BorderLayout.CENTER);
        game.add(hud, BorderLayout.SOUTH);

        // Each screen is stored under a name, like a HashMap of screens
        screens.add(intro, GameSettings.SCREEN_INTRO);
        screens.add(menu, GameSettings.SCREEN_MENU);
        screens.add(game, GameSettings.SCREEN_GAME);
        add(screens);
        pack();

        // Centers the window on screen
        setLocationRelativeTo(null);

        // Makes window visible on screen
        setVisible(true);
        }

    // Shows the screen with this name (SCREEN_INTRO, SCREEN_MENU or SCREEN_GAME)
    public void showScreen(String name) {
        cards.show(screens, name);
    }
}