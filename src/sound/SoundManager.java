package sound;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;

/**
 * SoundManager — loads and plays .wav files from assets/sounds/
 * Put your sound files there and call play("filename") without extension.
 */
public class SoundManager {

    private static SoundManager instance;
    private boolean enabled = true;

    private SoundManager() {}

    public static SoundManager getInstance() {
        if (instance == null) instance = new SoundManager();
        return instance;
    }

    public void play(String name) {
        if (!enabled) return;
        try {
            File f = new File("assets/sounds/" + name + ".wav");
            if (!f.exists()) return;
            AudioInputStream ais = AudioSystem.getAudioInputStream(f);
            Clip clip = AudioSystem.getClip();
            clip.open(ais);
            clip.start();
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            // Sound not critical — silently fail
        }
    }

    public void setEnabled(boolean e) { enabled = e; }
    public boolean isEnabled() { return enabled; }
}