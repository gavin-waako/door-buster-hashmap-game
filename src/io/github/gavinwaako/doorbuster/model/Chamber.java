package io.github.gavinwaako.doorbuster.model;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class Chamber {
    private final String name;
    private final Map<Direction, String> exits = new HashMap<>();
    private final Map<Cell, Item> items = new HashMap<>(); // Determines what's on every cell

    // Parameterized constructor
    public Chamber(String name) {
        this.name = name;
    }

    public void addExit(Direction direction, String neighborName) {
        exits.put(direction, neighborName);
    }

    public boolean hasExit(Direction direction) {
       return exits.containsKey(direction);
    }

    public String getExit(Direction direction) {
        return exits.get(direction);
    }

    // Returns names of all neighboring chambers
    public Iterable<String> getNeighborNames() {
        return Collections.unmodifiableCollection(exits.values());
    }

    public void placeItem(int x, int y, Item item) {
        items.put(new Cell(x, y), item);
    }

    // Return the collectible item on a given cell, or null if it is empty
    public Item getItem(Cell cell) {
        return items.get(cell);
    }

    // Remove collectible item from a given cell
    public void removeItem(Cell cell) {
        items.remove(cell);
    }

    public Map<Cell, Item> getItems() {
        return Collections.unmodifiableMap(items);
    }

    public Set<Direction> getExitDirections() {
        return Collections.unmodifiableSet(exits.keySet());
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name + " exits=" + exits + " items=" + items.size();
    }
}