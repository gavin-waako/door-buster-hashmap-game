package io.github.gavinwaako.doorbuster.model;

import io.github.gavinwaako.doorbuster.config.GameSettings;

import java.util.ArrayList;
import java.util.List;

public class Fortress {

    // Instance variables
    private static final int MAX = GameSettings.GRID_SIZE - 1;
    private Player player;
    private World world;
    private GameState state;
    private String message;

    private final List<FortressListener> listeners = new ArrayList<>();

    // Constructor
    public Fortress() {

        // Reset gameplay
        reset();
    }

    public void move(Direction direction) {
        if (state != GameState.PLAYING) {
            return; // game over: ignore moves
        }
        player.face(direction);

        int targetX = player.getX() + direction.dx;
        int targetY = player.getY() + direction.dy;
        boolean moved = false;

        if (isInsideGrid(targetX, targetY)) {
        // Normal step inside the chamber
            player.setPosition(targetX, targetY);
            moved = true;
        } else {
            Chamber current = world.getCurrentChamber();
            if (current.hasExit(direction) && isStandingInDoorway(direction)) {
                world.setCurrentRoom(current.getExit(direction));
                placePlayerAtEntrance(direction);
                moved = true;
            }
        }

        if (moved) {
            player.useStep(); // walls cost nothing, real moves cost 1 step
            handleCell(); // pick up / get hurt
            updateState(); // win or lose?
        }

        notifyListeners(); // tells the view to repaint
    }

    // What happens on the cell the player just landed on
    private void handleCell() {
        Chamber chamber = world.getCurrentChamber();
        Cell here = new Cell(player.getX(), player.getY());
        Item item = chamber.getItem(here); // HashMap lookup by cell
        if (item == null) return;

        switch (item) {
            case COIN:
                player.addCoin();
                chamber.removeItem(here);
                message = "+1 coin";
                break;
            case FOOD:
                player.heal(GameSettings.FOOD_HEAL);
                player.addFood();
                chamber.removeItem(here);
                message = "Yum! +" + GameSettings.FOOD_HEAL + " health";
                break;
            case HAZARD:
                player.damage(GameSettings.HAZARD_DAMAGE); // fire stays
                message = "Ouch! -" + GameSettings.HAZARD_DAMAGE + " health";
                break;
        }
    }

    // Win is checked first, so a coin on your last step still wins
    private void updateState() {
        if (player.getCoins() >= GameSettings.WIN_COINS) {
            state = GameState.WON;
            message = "You escaped with the gold!";
        } else if (player.getHealth() <= 0) {
            state = GameState.ELIMINATED;
            message = "Out of health";
        } else if (player.getStepsLeft() <= 0) {
            state = GameState.ELIMINATED;
            message = "Out of steps";
        }
    }

    // B key functionality
    // trade coins for steps
    public void buySteps() {
        if (state != GameState.PLAYING) return;

        if (player.spendCoins(GameSettings.STEP_PRICE_COINS)) {
            player.addSteps(GameSettings.STEPS_PER_PURCHASE);
            message = "Bought " + GameSettings.STEPS_PER_PURCHASE + " steps";
        } else {
            message = "Need " + GameSettings.STEP_PRICE_COINS + " coins to buy steps";
        }
        notifyListeners();
    }

    public int getScore() {
        return player.getCoins() * 10 + player.getFoodEaten() * 5 + player.getHealth() * 2;
    }

    public GameState getState() { return state; }

    public String getMessage() { return message; }

    //
    private boolean isInsideGrid(int x, int y) {
        return x >= 0 && x <= MAX && y >= 0 && y <= MAX;
    }

    private boolean isStandingInDoorway(Direction direction) {
        int alongWall = direction.isHorizontal() ? player.getY() : player.getX();
         return alongWall >= GameSettings.DOOR_START
             && alongWall < GameSettings.DOOR_START + GameSettings.DOOR_SPAN;
    }

    private void placePlayerAtEntrance(Direction travelled) {
         switch (travelled) {
             case EAST:  player.setPosition(0,   player.getY()); break;
             case WEST:  player.setPosition(MAX, player.getY()); break;
             case NORTH: player.setPosition(player.getX(), MAX); break;
             case SOUTH: player.setPosition(player.getX(), 0);   break;
         }
    }

    //
    public Player getPlayer() {
        return player;
    }

    //
    public void reset() {
        world = WorldFactory.createDefaultWorld();
        player = new Player(GameSettings.PLAYER_START_X, GameSettings.PLAYER_START_Y);

        // Step budget using BFS from World class
        int furthest = world.furthestDistanceFrom(GameSettings.START_ROOM);
        player.setSteps(GameSettings.BASE_STEPS + furthest *
                GameSettings.STEPS_PER_CHAMBER);
        state = GameState.PLAYING;
        message = "Collect " + GameSettings.WIN_COINS + " coins to win!";
        notifyListeners();
    }

    //
    public void addListener(FortressListener listener) {
         listeners.add(listener);
    }

    //
    private void notifyListeners() {
         for (FortressListener listener : listeners) {
             listener.onFortressChanged();
         }
    }

    //
    public Chamber getCurrentChamber() {              // NEW 3: getter, at the bottom
        return world.getCurrentChamber();
    }
}







