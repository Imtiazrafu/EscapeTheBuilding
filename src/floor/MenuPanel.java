package floor;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MenuPanel extends JPanel {

    private Runnable onStart;

    private static final Color BG      = new Color(10, 10, 24);
    private static final Color GRID    = new Color(26, 26, 51);
    private static final Color WHITE   = Color.WHITE;
    private static final Color ACCENT  = new Color(232, 69, 69);
    private static final Color GOLD    = new Color(245, 166, 35);
    private static final Color MUTED   = new Color(136, 136, 170);
    private static final Color TEAL    = new Color(29, 158, 117);
    private static final Color PANEL_BG= new Color(20, 20, 40);
    private static final Color BORDER  = new Color(42, 42, 80);

    private Rectangle startBtn = new Rectangle(200, 320, 200, 46);
    private boolean btnHover = false;
    private int animTick = 0;
    private Timer animTimer;

    public MenuPanel(Runnable onStart) {
        this.onStart = onStart;
        setPreferredSize(new Dimension(660, 480));
        setBackground(BG);

        animTimer = new Timer(16, e -> { animTick++; repaint(); });
        animTimer.start();

        addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (startBtn.contains(e.getPoint())) onStart.run();
            }
            public void mouseEntered(MouseEvent e) {}
        });
        addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseMoved(MouseEvent e) {
                boolean was = btnHover;
                btnHover = startBtn.contains(e.getPoint());
                if (was != btnHover) repaint();
                setCursor(btnHover ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int W = getWidth(), H = getHeight();

        // Background
        g.setColor(BG);
        g.fillRect(0, 0, W, H);

        // Grid lines
        g.setColor(GRID);
        g.setStroke(new BasicStroke(0.4f));
        for (int x = 0; x < W; x += 40) g.drawLine(x, 0, x, H);
        for (int y = 0; y < H; y += 40) g.drawLine(0, y, W, y);
        g.setStroke(new BasicStroke(1f));

        // Left accent bar
        g.setColor(ACCENT);
        g.fillRect(0, 0, 4, H);

        // Pulsing glow behind title
        float pulse = 0.5f + 0.5f * (float) Math.sin(animTick * 0.05);
        g.setColor(new Color(232, 69, 69, (int)(18 * pulse)));
        g.fillRect(30, 55, W - 60, 120);

        // Title
        g.setFont(new Font("Arial Black", Font.BOLD, 58));
        g.setColor(WHITE);
        g.drawString("ESCAPE", 28, 115);
        g.setColor(ACCENT);
        g.drawString("THE BUILDING", 28, 172);

        // Tagline
        g.setFont(new Font("SansSerif", Font.ITALIC, 14));
        g.setColor(GOLD);
        g.drawString("A Glass Bridge Escape & Puzzle Game", 30, 200);

        // Divider
        g.setColor(BORDER);
        g.fillRect(30, 215, W - 60, 1);

        // Three floor cards
        int[] cardX = {28, 228, 428};
        String[] cardLabels = {"3rd Floor", "2nd Floor", "1st Floor"};
        String[] cardSubs   = {"Glass Bridge + Puzzle", "Door Trap + Weight", "Exit Gate"};
        Color[] cardColors  = {new Color(91,139,212), GOLD, TEAL};

        for (int i = 0; i < 3; i++) {
            int cx = cardX[i], cy = 232, cw = 184, ch = 72;
            g.setColor(PANEL_BG);
            g.fillRoundRect(cx, cy, cw, ch, 10, 10);
            g.setColor(cardColors[i]);
            g.fillRoundRect(cx, cy, cw, 4, 3, 3);
            g.setColor(BORDER);
            g.drawRoundRect(cx, cy, cw, ch, 10, 10);
            g.setColor(WHITE);
            g.setFont(new Font("SansSerif", Font.BOLD, 13));
            g.drawString(cardLabels[i], cx + 10, cy + 24);
            g.setColor(MUTED);
            g.setFont(new Font("SansSerif", Font.PLAIN, 11));
            g.drawString(cardSubs[i], cx + 10, cy + 44);
            g.setColor(cardColors[i]);
            g.setFont(new Font("SansSerif", Font.BOLD, 10));
            g.drawString("See →", cx + 10, cy + 62);
        }

        // Start button
        Color btnColor = btnHover ? ACCENT.brighter() : ACCENT;
        g.setColor(btnColor);
        g.fillRoundRect(startBtn.x, startBtn.y, startBtn.width, startBtn.height, 10, 10);
        g.setColor(WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 15));
        FontMetrics fm = g.getFontMetrics();
        g.drawString("START GAME", startBtn.x + (startBtn.width - fm.stringWidth("START GAME")) / 2,
                startBtn.y + 30);

        // Controls hint
        g.setColor(MUTED);
        g.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g.drawString("Use ← → Arrow Keys to choose glass tiles", 145, 390);

        // Bottom bar
        g.setColor(new Color(10, 10, 22));
        g.fillRect(0, H - 26, W, 26);
        g.setColor(MUTED);
        g.setFont(new Font("SansSerif", Font.PLAIN, 10));
        g.drawString("Java Swing  ·  OOP  ·  Data Structures  ·  Algorithms  ·  Discrete Math",
                (W - g.getFontMetrics().stringWidth("Java Swing  ·  OOP  ·  Data Structures  ·  Algorithms  ·  Discrete Math")) / 2,
                H - 8);
    }

    public void stopAnimation() { animTimer.stop(); }
}