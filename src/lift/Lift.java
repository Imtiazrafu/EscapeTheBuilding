package lift;

import java.awt.*;

public class Lift {

    public enum State { LOCKED, OPENING, OPEN }

    private int x, y, width, height;
    private State state = State.LOCKED;
    private float doorOpenPct = 0f; // 0=closed, 1=fully open

    private static final Color BG_COLOR     = new Color(13, 13, 36);
    private static final Color BORDER_COLOR = new Color(42, 42, 85);
    private static final Color LINE_COLOR   = new Color(24, 24, 56);
    private static final Color DOOR_COLOR   = new Color(24, 32, 72);
    private static final Color DOOR_BORDER  = new Color(42, 64, 128);
    private static final Color LED_LOCKED   = new Color(232, 69, 69);
    private static final Color LED_OPEN     = new Color(29, 158, 117);
    private static final Color LABEL_LOCKED = new Color(232, 69, 69);
    private static final Color LABEL_OPEN   = new Color(29, 158, 117);
    private static final Color INSIDE_COLOR = new Color(4, 4, 16);

    private static final int DOOR_H = 70;

    public Lift(int x, int y, int width, int height) {
        this.x = x; this.y = y;
        this.width = width; this.height = height;
    }

    public void update() {
        if (state == State.OPENING) {
            doorOpenPct = Math.min(1f, doorOpenPct + 0.03f);
            if (doorOpenPct >= 1f) state = State.OPEN;
        }
    }

    public void draw(Graphics2D g) {
        // Body
        g.setColor(BG_COLOR);
        g.fillRect(x, y, width, height);

        // Horizontal panels
        g.setColor(LINE_COLOR);
        g.setStroke(new BasicStroke(0.5f));
        for (int j = 18; j < height; j += 18) {
            g.drawLine(x, y + j, x + width, y + j);
        }
        g.setStroke(new BasicStroke(1f));

        // Border
        g.setColor(state == State.OPEN ? LED_OPEN : BORDER_COLOR);
        g.setStroke(new BasicStroke(state == State.OPEN ? 1.5f : 1f));
        g.drawRect(x, y, width, height);
        g.setStroke(new BasicStroke(1f));

        // LED indicator
        Color led = state == State.LOCKED ? LED_LOCKED : LED_OPEN;
        g.setColor(led);
        g.fillOval(x + width / 2 - 5, y + height - DOOR_H - 14, 10, 10);

        // Label
        g.setColor(state == State.OPEN ? LABEL_OPEN : LABEL_LOCKED);
        g.setFont(new Font("Monospaced", Font.BOLD, 9));
        FontMetrics fm = g.getFontMetrics();
        String label = state == State.LOCKED ? "LOCKED" : "OPEN";
        g.drawString(label, x + (width - fm.stringWidth(label)) / 2, y + 14);

        // Door area
        int doorY = y + height - DOOR_H;
        int doorW = width / 2;
        int openW = (int)(doorW * doorOpenPct);

        // Inside (visible when doors open)
        g.setColor(INSIDE_COLOR);
        g.fillRect(x, doorY, width, DOOR_H);

        // Left door panel
        if (doorW - openW > 0) {
            g.setColor(DOOR_COLOR);
            g.fillRect(x, doorY, doorW - openW, DOOR_H);
            g.setColor(DOOR_BORDER);
            g.drawRect(x, doorY, doorW - openW, DOOR_H);
        }

        // Right door panel
        if (doorW - openW > 0) {
            g.setColor(DOOR_COLOR);
            g.fillRect(x + doorW + openW, doorY, doorW - openW, DOOR_H);
            g.setColor(DOOR_BORDER);
            g.drawRect(x + doorW + openW, doorY, doorW - openW, DOOR_H);
        }
    }

    public void unlock() {
        if (state == State.LOCKED) state = State.OPENING;
    }

    public boolean isOpen() { return state == State.OPEN; }
    public boolean isLocked() { return state == State.LOCKED; }
    public State getState() { return state; }
    public void reset() { state = State.LOCKED; doorOpenPct = 0f; }

    // Bounds for player entering
    public Rectangle getEntranceBounds() {
        return new Rectangle(x + 4, y + height - DOOR_H, width - 8, DOOR_H);
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
}