package io.github.gavinwaako.doorbuster.model;

// Something that just happened in the game. The model only records it;
// the view decides what it sounds like.
public enum GameEvent {
    NONE,
    COIN, // picked up a coin
    FOOD, // ate food
    BURN, // stepped on fire
    FIRE_SPREAD, // fire spread to a new cell
    BUY, // bought steps with B
    WIN, // collected enough coins
    ELIMINATED, // out of health or steps
    FROZEN, // caught by the ghost
    GHOST // entered a haunted room, or the ghost is close
}
