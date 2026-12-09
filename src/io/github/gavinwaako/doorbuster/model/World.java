package io.github.gavinwaako.doorbuster.model;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.Queue;

public class World {
    private final Map<String, Chamber> chambers = new HashMap<>();
    private Chamber currentChamber;

    public void addRoom(Chamber chamber) {
        if (chambers.containsKey(chamber.getName())) {
            throw new IllegalArgumentException("Duplicate room name: " + chamber.getName());
        }
        chambers.put(chamber.getName(), chamber);
    }

    public void connect(String fromName, Direction direction, String toName) {
        getChamber(fromName).addExit(direction, toName);
        getChamber(toName).addExit(direction.opposite(), fromName);
    }

    public Chamber getChamber(String name) {
        Chamber chamber = chambers.get(name);
         if (chamber == null) {
             throw new IllegalArgumentException("No chamber named: " + name);
         }
         return chamber;
    }

    public void setCurrentRoom(String name) {
        currentChamber = getChamber(name);
    }

    public Chamber getCurrentChamber() {
        return currentChamber;
    }

    // Using BFS
    // Return how many doors remaining to the furthest chamber
    public int furthestDistanceFrom(String startName) {

        //
        Map<String, Integer> distance = new HashMap<>(); // chamber -> doors from start (also "visited")

        //
        Queue<String> queue = new ArrayDeque<>();
        distance.put(startName, 0);
        queue.add(startName);
        int furthest = 0;
        while (!queue.isEmpty()) {
            String current = queue.remove();
            int d = distance.get(current);
            furthest = Math.max(furthest, d);

            for (String neighbor : getChamber(current).getNeighborNames()) {
                if (!distance.containsKey(neighbor)) { // not visited yet
                    distance.put(neighbor, d + 1);
                    queue.add(neighbor);
                }
            }
        }
        return furthest;
    }
}
