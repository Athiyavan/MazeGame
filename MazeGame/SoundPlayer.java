import java.io.File;
import javax.sound.sampled.*;

public class SoundPlayer {

    private static Clip moveClip;

    // Load move sound once
    public static void initMoveSound(String path) {
        try {
            AudioInputStream audio =
                    AudioSystem.getAudioInputStream(new File(path));
            moveClip = AudioSystem.getClip();
            moveClip.open(audio);
        } catch (Exception e) {
            System.out.println("Move sound load error");
        }
    }

    // Start looping walk sound
    public static void startMove() {
        if (moveClip != null && !moveClip.isRunning()) {
            moveClip.setFramePosition(0);
            moveClip.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    // Stop walk sound
    public static void stopMove() {
        if (moveClip != null && moveClip.isRunning()) {
            moveClip.stop();
        }
    }

    // Play one-time sounds (point, win)
    public static void playOnce(String path) {
        try {
            AudioInputStream audio =
                    AudioSystem.getAudioInputStream(new File(path));
            Clip clip = AudioSystem.getClip();
            clip.open(audio);
            clip.start();
        } catch (Exception e) {
            System.out.println("Sound error: " + path);
        }
    }
}
