package utils;

import java.awt.*;

public class HUDRenderer {

    private static final Color HUD_BG      = new Color(17, 17, 34);
    private static final Color HUD_BORDER  = new Color(30, 30, 64);
    private static final Color HEART_COLOR = new Color(232, 69, 69);
    private static final Color HEART_EMPTY = new Color(42, 42, 68);
    private static final Color TIMER_COLOR = new Color(245, 166, 35);
    private static final Color FLOOR_BLUE  = new Color(91, 139, 212);
    private static final Color FLOOR_GOLD  = new Color(245, 166, 35);
    private static final Color FLOOR_TEAL  = new Color(29, 158, 117);
    private static final Color ACCENT      = new Color(232, 69, 69);
    private static final Color PROGRESS_BG = new Color(24, 24, 48);
    private static final Color PROGRESS_FG = new Color(29, 158, 117);

    public static final int HUD_HEIGHT = 42;

    public static void draw(Graphics2D g, int panelW, int lives, int timerSec,
                            String floorLabel, Color floorColor,
                            int progressCur, int progressMax) {
        // HUD background
        g.setColor(HUD_BG);
        g.fillRect(0, 0, panelW, HUD_HEIGHT);
        g.setColor(HUD_BORDER);
        g.setStroke(new BasicStroke(0.5f));
        g.drawLine(0, HUD_HEIGHT, panelW, HUD_HEIGHT);
        g.setStroke(new BasicStroke(1f));

        // Left color accent bar
        g.setColor(floorColor);
        g.fillRect(0, 0, 4, HUD_HEIGHT);

        // Floor label
        g.setColor(floorColor);
        g.setFont(new Font("SansSerif", Font.BOLD, 10));
        g.drawString(floorLabel, 12, 16);

        // Progress bar (pair progress or similar)
        if (progressMax > 0) {
            int bx = 12, by = 24, bw = 150, bh = 6;
            g.setColor(PROGRESS_BG);
            g.fillRoundRect(bx, by, bw, bh, 3, 3);
            int filled = (int)(bw * ((double) progressCur / progressMax));
            if (filled > 0) {
                g.setColor(PROGRESS_FG);
                g.fillRoundRect(bx, by, filled, bh, 3, 3);
            }
            g.setColor(HUD_BORDER);
            g.drawRoundRect(bx, by, bw, bh, 3, 3);
            g.setColor(new Color(136, 136, 170));
            g.setFont(new Font("SansSerif", Font.PLAIN, 9));
            g.drawString(progressCur + " / " + progressMax, bx + bw + 6, by + 7);
        }

        // Hearts (lives)
        for (int i = 0; i < 3; i++) {
            drawHeart(g, panelW / 2 - 28 + i * 22, 13, i < lives);
        }

        // Timer
        int min = timerSec / 60;
        int sec = timerSec % 60;
        String timeStr = String.format("%d:%02d", min, sec);
        g.setColor(timerSec <= 30 ? ACCENT : TIMER_COLOR);
        g.setFont(new Font("Monospaced", Font.BOLD, 14));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(timeStr, panelW - fm.stringWidth(timeStr) - 14, 26);
    }

    private static void drawHeart(Graphics2D g, int cx, int cy, boolean filled) {
        int[] xp = {cx, cx-7, cx-7, cx-4, cx, cx+4, cx+7, cx+7};
        int[] yp = {cy+8, cy+2, cy-2, cy-6, cy-4, cy-6, cy-2, cy+2};
        g.setColor(filled ? HEART_COLOR : HEART_EMPTY);
        g.fillPolygon(xp, yp, xp.length);
    }

    // Color helpers
    public static Color floorBlue() { return FLOOR_BLUE; }
    public static Color floorGold() { return FLOOR_GOLD; }
    public static Color floorTeal() { return FLOOR_TEAL; }
}