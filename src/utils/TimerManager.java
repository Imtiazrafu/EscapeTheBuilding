package utils;

import javax.swing.Timer;

public class TimerManager {

    private Timer swingTimer;
    private int secondsLeft;
    private Runnable onTick;
    private Runnable onExpire;

    public TimerManager(Runnable onTick, Runnable onExpire) {
        this.onTick = onTick;
        this.onExpire = onExpire;
        swingTimer = new Timer(1000, e -> tick());
    }

    private void tick() {
        if (secondsLeft > 0) {
            secondsLeft--;
            if (onTick != null) onTick.run();
        }
        if (secondsLeft <= 0) {
            swingTimer.stop();
            if (onExpire != null) onExpire.run();
        }
    }

    public void start(int seconds) {
        secondsLeft = seconds;
        swingTimer.restart();
    }

    public void stop() { swingTimer.stop(); }
    public void reset(int seconds) { stop(); secondsLeft = seconds; }

    public int getSecondsLeft() { return secondsLeft; }
    public boolean isRunning() { return swingTimer.isRunning(); }
}