package io.github.gavinwaako.doorbuster.model;

/**
 * Current state of the game. Player moves are ignored except when current state is PLAYING.
 **/
public enum GameState {
    PLAYING,
    WON,
    ELIMINATED,
    FROZEN // Attacked/caught by the ghost
}