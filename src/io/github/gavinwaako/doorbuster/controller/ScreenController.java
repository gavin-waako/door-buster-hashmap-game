package io.github.gavinwaako.doorbuster.controller;

import io.github.gavinwaako.doorbuster.config.GameSettings;
import io.github.gavinwaako.doorbuster.model.Fortress;
import io.github.gavinwaako.doorbuster.view.GameWindow;
import io.github.gavinwaako.doorbuster.view.IntroView;
import io.github.gavinwaako.doorbuster.view.MenuView;
import io.github.gavinwaako.doorbuster.view.Room;
import javax.swing.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

// Runs the flow between screens: intro -> menu -> game.
public class ScreenController {
    private final GameWindow window;
    private final IntroView intro;
    private final Room room;
    private final Fortress fortress;
    private final GameClock clock;
    private final Timer introTimer;
    public ScreenController(GameWindow window, IntroView intro, MenuView menu,
                            Room room, Fortress fortress, GameClock clock) {
        this.window = window;
        this.intro = intro;
        this.room = room;
        this.fortress = fortress;
        this.clock = clock;

        // When the intro has played once, go to the menu
        introTimer = new Timer(GameSettings.INTRO_MILLIS, e -> showMenu());
        introTimer.setRepeats(false);

        // Any key or click skips the intro
        intro.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) { showMenu(); }
        });

        intro.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { showMenu(); }
        });

        // What the menu buttons do
        menu.onPlay(this::startGame);
        menu.onQuit(() -> System.exit(0));
    }

    public void start() {
        window.showScreen(GameSettings.SCREEN_INTRO);
        intro.requestFocusInWindow(); // so the skip key reaches the intro
        introTimer.start();
    }

    private void showMenu() {
        introTimer.stop(); // in case the player skipped early
        window.showScreen(GameSettings.SCREEN_MENU);
    }

    private void startGame() {
        fortress.reset(); // a fresh fortress every time
        window.showScreen(GameSettings.SCREEN_GAME);
        SwingUtilities.invokeLater(room::requestFocusInWindow); // keys go to the room
        clock.start(); // ghost and fire start only now
    }
}
