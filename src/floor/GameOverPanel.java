package floor;
// FILE: GameOverPanel.java
// ALSO CONTAINS WinPanel at the bottom — split into two files when adding to project

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class GameOverPanel extends JPanel {

    private Runnable onRestart;
    private static final Color BG     = new Color(10, 4, 4);
    private static final Color ACCENT = new Color(232, 69, 69);
    private static final Color MUTED  = new Color(136, 136, 170);
    private static final Color WHITE  = Color.WHITE;
    private Rectangle restartBtn = new Rectangle(230, 300, 200, 44);
    private boolean hover = false;
    private int animTick = 0;
    private Timer anim;

    public GameOverPanel(Runnable onRestart) {
        this.onRestart = onRestart;
        setPreferredSize(new Dimension(660, 480));
        setBackground(BG);
        anim = new Timer(16, e -> { animTick++; repaint(); });
        anim.start();
        addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { if (restartBtn.contains(e.getPoint())) onRestart.run(); }
        });
        addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseMoved(MouseEvent e) { hover = restartBtn.contains(e.getPoint()); repaint(); }
        });
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int W = getWidth(), H = getHeight();
        g.setColor(BG);
        g.fillRect(0, 0, W, H);

        // Grid
        g.setColor(new Color(40, 10, 10, 80));
        g.setStroke(new BasicStroke(0.4f));
        for (int x = 0; x < W; x += 40) g.drawLine(x, 0, x, H);
        for (int y = 0; y < H; y += 40) g.drawLine(0, y, W, y);
        g.setStroke(new BasicStroke(1f));

        // Pulse
        float pulse = 0.5f + 0.5f * (float) Math.sin(animTick * 0.05);
        g.setColor(new Color(232, 69, 69, (int)(12 * pulse)));
        g.fillRect(0, 0, W, H);

        g.setFont(new Font("Arial Black", Font.BOLD, 62));
        g.setColor(ACCENT);
        g.drawString("GAME OVER", 60, 170);
        g.setColor(MUTED);
        g.setFont(new Font("SansSerif", Font.PLAIN, 15));
        g.drawString("All lives lost. The building wins this time.", 100, 215);
        g.drawString("Every life lost made the bridge longer and time shorter.", 60, 245);

        Color btn = hover ? ACCENT.brighter() : ACCENT;
        g.setColor(btn);
        g.fillRoundRect(restartBtn.x, restartBtn.y, restartBtn.width, restartBtn.height, 10, 10);
        g.setColor(WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        g.drawString("TRY AGAIN", restartBtn.x + 46, restartBtn.y + 29);
    }

    public void stopAnim() { anim.stop(); }
}