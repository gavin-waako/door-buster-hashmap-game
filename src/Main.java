import io.github.gavinwaako.doorbuster.controller.KeyboardController;
import io.github.gavinwaako.doorbuster.controller.GameClock;
import io.github.gavinwaako.doorbuster.model.Fortress;
import io.github.gavinwaako.doorbuster.model.FortressListener;
import io.github.gavinwaako.doorbuster.view.GameWindow;
import io.github.gavinwaako.doorbuster.view.Hud;
import io.github.gavinwaako.doorbuster.view.Room;
import io.github.gavinwaako.doorbuster.model.Player;
import java.awt.image.BufferedImage;

import javax.swing.*;

// Build and runs the game
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {

            Fortress model = new Fortress();
            Room view = new Room(model);
            Hud hud = new Hud(model);
            KeyboardController controller = new KeyboardController(model);

            model.addListener(view);               // M -> V
            model.addListener(hud);                // M -> V (second view)
            view.addKeyListener(controller);       // keyboard -> C
            new GameWindow(view, hud);
            new GameClock(model).start();
        });
    }
}

