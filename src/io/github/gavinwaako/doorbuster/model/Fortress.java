package io.github.gavinwaako.doorbuster.model;

import io.github.gavinwaako.doorbuster.config.GameSettings;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Random;

public class Fortress {

    // Instance variables
    private static final int MAX = GameSettings.GRID_SIZE - 1;
    private Player player;
    private World world;
    private GameState state;
    private String message;

    private final List<FortressListener> listeners = new ArrayList<>();

    // The last thing that happened, for sound effects
    private GameEvent lastEvent = GameEvent.NONE;
    private int eventCount = 0;

    // Moving hazards
    private Map<String, Cell> ghosts; // chamber name refers to where its ghost is
    private final Random random = new Random(); // picks where fire spreads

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
                if (getGhostCell() != null) {
                    announce(GameEvent.GHOST); // you walked into a haunted room
                }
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
                announce(GameEvent.COIN);
                break;
            case FOOD:
                player.heal(GameSettings.FOOD_HEAL);
                player.addFood();
                chamber.removeItem(here);
                message = "Yum! +" + GameSettings.FOOD_HEAL + " health";
                announce(GameEvent.FOOD);
                break;
            case HAZARD:
                player.damage(GameSettings.HAZARD_DAMAGE); // fire stays
                message = "Ouch! -" + GameSettings.HAZARD_DAMAGE + " health";
                announce(GameEvent.BURN);
                break;
        }
    }

    // Win is checked first, so a coin on your last step still wins
    private void updateState() {
        if (player.getCoins() >= GameSettings.WIN_COINS) {
            state = GameState.WON;
            message = "You escaped with the gold!";
            announce(GameEvent.WIN);
        } else if (player.getHealth() <= 0) {
            state = GameState.ELIMINATED;
            message = "Out of health";
            announce(GameEvent.ELIMINATED);
        } else if (player.getStepsLeft() <= 0) {
            state = GameState.ELIMINATED;
            message = "Out of steps";
            announce(GameEvent.ELIMINATED);
        } else if (isTouchingGhost()) {
        state = GameState.FROZEN;
        message = "The ghost froze you!";
        announce(GameEvent.FROZEN);
        }
    }

    // B key functionality
    // trade coins for steps
    public void buySteps() {
        if (state != GameState.PLAYING) return;

        if (player.spendCoins(GameSettings.STEP_PRICE_COINS)) {
            player.addSteps(GameSettings.STEPS_PER_PURCHASE);
            message = "Bought " + GameSettings.STEPS_PER_PURCHASE + " steps";
            announce(GameEvent.BUY);
        } else {
            message = "Need " + GameSettings.STEP_PRICE_COINS + " coins to buy steps";
        }
        notifyListeners();
    }

    public int getScore() {
        return player.getCoins() * 10 + player.getFoodEaten() * 5 + player.getHealth() * 2;
    }

    public GameState getState() { return state; }

    // Records an event so listeners (the sound effects) can react to it
    private void announce(GameEvent event) {
        lastEvent = event;
        eventCount++;
    }
    public GameEvent getLastEvent() { return lastEvent; }
    public int getEventCount() { return eventCount; }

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
        player.setSteps(GameSettings.BASE_STEPS + furthest * GameSettings.STEPS_PER_CHAMBER);

        // Ghosts: chamber name -> starting cell (far from the doors)
        ghosts = new HashMap<>();
        ghosts.put("Fire Hall", new Cell(9, 9));
        ghosts.put("Garden", new Cell(1, 9));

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

    // Spreading fire (called by the clock every few seconds)
    public void spreadFire() {
        if (state != GameState.PLAYING) return;
        Chamber chamber = world.getCurrentChamber();
        // Find every fire cell in this room
        List<Cell> fires = new ArrayList<>();
        for (Map.Entry<Cell, Item> entry : chamber.getItems().entrySet()) {
            if (entry.getValue() == Item.HAZARD) {
                fires.add(entry.getKey());
            }
        }
        if (fires.isEmpty() || fires.size() >= GameSettings.MAX_FIRES_PER_ROOM) {
            return; // nothing to spread, or room is full
        }
        // Collect every empty cell next to a fire
        List<Cell> options = new ArrayList<>();
        for (Cell fire : fires) {
            for (Direction d : Direction.values()) {
                Cell next = new Cell(fire.x() + d.dx, fire.y() + d.dy);
                if (canBurn(chamber, next) && !options.contains(next)) {
                    options.add(next);
                }
            }
        }
        if (options.isEmpty()) {
            return;
        };

        // Set one of them on fire, chosen at random
        Cell target = options.get(random.nextInt(options.size()));
        chamber.placeItem(target.x(), target.y(), Item.HAZARD);
        message = "The fire is spreading!";
        announce(GameEvent.FIRE_SPREAD);
        notifyListeners();
    }

    // A cell can catch fire if it is inside the room, empty, not a doorway,
    // and nobody (player or ghost) is standing on it
    private boolean canBurn(Chamber chamber, Cell cell) {
        if (!isInsideGrid(cell.x(), cell.y())) return false;
        if (chamber.getItem(cell) != null) return false; // coin, food or fire is there
        if (isDoorCell(cell)) return false; // never block a door
        if (cell.x() == player.getX() && cell.y() == player.getY()) return false;
        return !cell.equals(ghosts.get(chamber.getName()));
    }

    // True for the cells right in front of the 4 doors
    private boolean isDoorCell(Cell cell) {
        boolean onSideWall = cell.x() == 0 || cell.x() == MAX;
        boolean onTopOrBottom = cell.y() == 0 || cell.y() == MAX;
        return (onSideWall && inDoorSpan(cell.y())) || (onTopOrBottom && inDoorSpan(cell.x()));
    }

    private boolean inDoorSpan(int along) {
        return along >= GameSettings.DOOR_START
                && along < GameSettings.DOOR_START + GameSettings.DOOR_SPAN;
    }

    // The ghost (called by the clock every GHOST_STEP_MS)
    public void moveGhost() {
        if (state != GameState.PLAYING) return;
        String room = world.getCurrentChamber().getName();
        Cell ghost = ghosts.get(room);
        if (ghost == null) return; // no ghost in the room you are in
        Cell target = new Cell(player.getX(), player.getY());
        Cell next = nextStepToward(world.getCurrentChamber(), ghost, target);
        ghosts.put(room, next); // the ghost moves 1 cell
        updateState();

        if (state == GameState.PLAYING && isGhostNear(next)) {
            announce(GameEvent.GHOST); // the ghost is close behind you
        }

        notifyListeners();
    }

    // BFS: returns the first cell on the shortest path from 'start' to 'goal'.
    // The ghost will not float through fire. If there is no path, it waits.
    private Cell nextStepToward(Chamber chamber, Cell start, Cell goal) {
        Queue<Cell> queue = new ArrayDeque<>();
        Map<Cell, Cell> cameFrom = new HashMap<>(); // cell -> where we came from
        queue.add(start);
        cameFrom.put(start, start);
        while (!queue.isEmpty()) {
            Cell current = queue.remove();
            if (current.equals(goal)) break; // found the player
            for (Direction d : Direction.values()) {
                Cell next = new Cell(current.x() + d.dx, current.y() + d.dy);
                boolean blocked = !isInsideGrid(next.x(), next.y())
                        || (chamber.getItem(next) == Item.HAZARD && !next.equals(goal));
                if (!blocked && !cameFrom.containsKey(next)) {
                    cameFrom.put(next, current);
                    queue.add(next);
                }
            }
        }

        if (!cameFrom.containsKey(goal)) {
            return start; // fire blocks every path: wait
        }

        // Walk backwards from the player until we reach the cell right after the ghost
        Cell step = goal;
        while (!cameFrom.get(step).equals(start)) {
            step = cameFrom.get(step);
        }
        return step;
    }

    // True when the ghost is within GHOST_NEAR_CELLS steps of the player
    private boolean isGhostNear(Cell ghost) {
        int dx = Math.abs(ghost.x() - player.getX());
        int dy = Math.abs(ghost.y() - player.getY());
        return dx + dy <= GameSettings.GHOST_NEAR_CELLS; // steps apart, not diagonal
    }

    private boolean isTouchingGhost() {
        Cell ghost = ghosts.get(world.getCurrentChamber().getName());
        return ghost != null && ghost.x() == player.getX() && ghost.y() == player.getY();
    }

    // For the view: where the ghost in the current room is, or null if there is none
    public Cell getGhostCell() {
        return ghosts.get(world.getCurrentChamber().getName());
    }
}







