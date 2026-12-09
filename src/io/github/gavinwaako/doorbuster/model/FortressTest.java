package io.github.gavinwaako.doorbuster.model;

public class FortressTest {
    public static void main(String[] args) {
        Fortress m = new Fortress();
        System.out.println("Start: " + m.getPlayer().getStepsLeft()); // 85

        m.move(Direction.WEST);
        m.move(Direction.WEST);
        System.out.println("After 2 steps: " + m.getPlayer().getStepsLeft()); // 83

        for (int i = 0; i < 4; i++) m.move(Direction.NORTH); // reach the top wall
        int before = m.getPlayer().getStepsLeft();
    }
}
