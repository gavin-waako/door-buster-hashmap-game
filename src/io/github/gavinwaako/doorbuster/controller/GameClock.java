package io.github.gavinwaako.doorbuster.controller;

import io.github.gavinwaako.doorbuster.config.GameSettings;
import io.github.gavinwaako.doorbuster.model.Fortress;
import javax.swing.Timer;

//
public class GameClock {
    private final Timer ghostTimer;
    private final Timer fireTimer;
    public GameClock(Fortress fortress) {
        ghostTimer = new Timer(GameSettings.GHOST_STEP_MS, e -> fortress.moveGhost());
        fireTimer = new Timer(GameSettings.FIRE_SPREAD_MS, e -> fortress.spreadFire());
    }
    public void start() {
        ghostTimer.start();
        fireTimer.start();
    }
}
