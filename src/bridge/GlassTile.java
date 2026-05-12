package bridge;

import java.awt.*;

public class GlassTile {

    public enum Side { LEFT, RIGHT }

    private int x, y;
    public static final int WIDTH = 58;
    public static final int HEIGHT = 18;
    private int width = WIDTH, height = HEIGHT;
    private boolean solid;
    private boolean broken = false;
    private float breakAlpha = 1.0f;

    // Colors matching the dark theme
    private static final Color TILE_DEFAULT  = new Color(26, 32, 64);
    private static final Color TILE_HOVER    = new Color(30, 45, 90);
    private static final Color TILE_SOLID_OK = new Color(24, 58, 34);
    private static final Color TILE_BROKEN   = new Color(42, 10, 10);
    private static final Color BORDER_DEFAULT= new Color(42, 48, 96);
    private static final Color BORDER_NEXT   = new Color(91, 139, 212);
    private static final Color BORDER_SAFE   = new Color(29, 158, 117);
    private static final Color BORDER_BROKEN = new Color(232, 69, 69);
    private static final Color SHINE         = new Color(91, 139, 212, 20);

    private boolean revealed = false; // revealed = safe tile shown after crossing

    public GlassTile(int x, int y, boolean solid) {
        this.x = x;
        this.y = y;
        this.solid = solid;
    }

    public void draw(Graphics2D g, boolean isNextPair) {
        if (broken) {
            breakAlpha = Math.max(0, breakAlpha - 0.05f);
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, breakAlpha));
        }

        Color fill   = broken ? TILE_BROKEN : (revealed ? TILE_SOLID_OK : TILE_DEFAULT);
        Color border = broken ? BORDER_BROKEN : (revealed ? BORDER_SAFE : (isNextPair ? BORDER_NEXT : BORDER_DEFAULT));

        g.setColor(fill);
        g.fillRoundRect(x, y, width, height, 4, 4);

        // Shine effect on top
        g.setColor(SHINE);
        g.fillRoundRect(x + 2, y + 2, width - 4, 5, 2, 2);

        g.setColor(border);
        g.setStroke(new BasicStroke(isNextPair ? 1.5f : 0.8f));
        g.drawRoundRect(x, y, width, height, 4, 4);
        g.setStroke(new BasicStroke(1));

        if (broken) {
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        }
    }

    public Rectangle getBounds() { return new Rectangle(x, y, width, height); }

    public boolean isBroken() { return broken; }
    public void setBroken(boolean b) { broken = b; }
    public boolean isSolid() { return solid; }
    public boolean isRevealed() { return revealed; }
    public void setRevealed(boolean r) { revealed = r; }
    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public float getBreakAlpha() { return breakAlpha; }
}
