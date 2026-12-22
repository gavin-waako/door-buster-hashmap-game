package io.github.gavinwaako.doorbuster.view;

import io.github.gavinwaako.doorbuster.config.GameSettings;
import io.github.gavinwaako.doorbuster.model.Fortress;
import io.github.gavinwaako.doorbuster.model.FortressListener;
import io.github.gavinwaako.doorbuster.model.GameEvent;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

// A third view: it "shows" the game through the speakers instead of the screen.
public class SoundEffects implements FortressListener {
    private final Fortress fortress;
    private final Map<GameEvent, Clip> clips = new HashMap<>(); // event -> its sound
    private int lastHeard = 0; // eventCount the last time we played a sound
    private boolean muted = false;
    public SoundEffects(Fortress fortress) {
        this.fortress = fortress;
        for (GameEvent event : GameEvent.values()) {
            if (event != GameEvent.NONE) {
                Clip clip = load(event.name().toLowerCase() + ".wav"); // COIN -> coin.wav
                if (clip != null) {
                    clips.put(event, clip);
                }
            }
        }
    }
    // Called by the Fortress after every change, like the other views
    @Override
    public void onFortressChanged() {
        int count = fortress.getEventCount();
        if (count != lastHeard) { // something new happened
            lastHeard = count;
            play(fortress.getLastEvent());
        }
    }
    public void toggleMute() {
        muted = !muted;
    }
    private void play(GameEvent event) {
        Clip clip = clips.get(event);
        if (muted || clip == null) return;
        clip.stop();
        clip.setFramePosition(0); // rewind so it can replay
        clip.start();
    }
    // Loads one .wav file from src/sounds into memory, or returns null
    private Clip load(String fileName) {
        String path = GameSettings.SOUND_FOLDER + fileName;
        try (InputStream raw = SoundEffects.class.getResourceAsStream(path)) {
            if (raw == null) {
                System.err.println("Sound not found: " + fileName);
                return null;
            }
            AudioInputStream audio =
                    AudioSystem.getAudioInputStream(new BufferedInputStream(raw));
            Clip clip = AudioSystem.getClip();
            clip.open(audio);
            return clip;
        } catch (Exception e) {
            System.err.println("Could not load " + fileName + ": " + e.getMessage());
            return null;
        }
    }
}
