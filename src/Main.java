import io.github.gavinwaako.doorbuster.controller.GameClock;
import io.github.gavinwaako.doorbuster.controller.KeyboardController;
import io.github.gavinwaako.doorbuster.controller.ScreenController;
import io.github.gavinwaako.doorbuster.model.Fortress;
import io.github.gavinwaako.doorbuster.view.GameWindow;
import io.github.gavinwaako.doorbuster.view.Hud;
import io.github.gavinwaako.doorbuster.view.IntroView;
import io.github.gavinwaako.doorbuster.view.MenuView;
import io.github.gavinwaako.doorbuster.view.Room;
import javax.swing.*;

// Build and runs the game
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Fortress model = new Fortress();
            Room view = new Room(model);
            Hud hud = new Hud(model);
            KeyboardController controller = new KeyboardController(model);
            model.addListener(view); // M -> V
            model.addListener(hud); // M -> V (second view)
            view.addKeyListener(controller); // keyboard -> C
            IntroView intro = new IntroView();
            MenuView menu = new MenuView();
            GameWindow window = new GameWindow(intro, menu, view, hud);
            GameClock clock = new GameClock(model);
            new ScreenController(window, intro, menu, view, model, clock).start();
        });
    }
}