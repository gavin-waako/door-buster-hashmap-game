package io.github.gavinwaako.doorbuster.model;

public class FortressTest {
    public static void main(String[] args) {
        Fortress m = new Fortress();
        // Walk from the Start Room to the Fire Hall (where a ghost lives)
        m.move(Direction.SOUTH);
        for (int i = 0; i < 10; i++) m.move(Direction.WEST);
        for (int i = 0; i < 6; i++) m.move(Direction.SOUTH);
        System.out.println(m.getCurrentChamber().getName()
                + " ghost at " + m.getGhostCell());

        // Stand still and let the ghost chase you
        int ticks = 0;
        while (m.getState() == GameState.PLAYING) {
            m.moveGhost();
            ticks++;
        }
        System.out.println(m.getState() + " after " + ticks + " ghost steps: " + m.getMessage());

        // Fire: go to the Treasury and let it spread 5 times
        m.reset();
        m.move(Direction.EAST);
        for (int i = 0; i < 7; i++) m.move(Direction.SOUTH);
        for (int i = 0; i < 5; i++) m.spreadFire();
        int fires = 0;
        for (Item item : m.getCurrentChamber().getItems().values()) {
            if (item == Item.HAZARD) fires++;
        }
        System.out.println("Treasury now has " + fires + " fires");
    }
}
