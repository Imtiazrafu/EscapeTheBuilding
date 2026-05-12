package floor;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class WinPanel extends JPanel {

    private Runnable onRestart;
    private static final Color BG    = new Color(4, 14, 8);
    private static final Color TEAL  = new Color(29, 158, 117);
    private static final Color MUTED = new Color(136, 136, 170);
    private static final Color WHITE = Color.WHITE;
    private Rectangle restartBtn = new Rectangle(230, 360, 200, 44);
    private boolean hover = false;
    private int animTick = 0;
    private Timer anim;

    public WinPanel(Runnable onRestart) {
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
        g.setColor(new Color(10, 30, 16, 80));
        g.setStroke(new BasicStroke(0.4f));
        for (int x = 0; x < W; x += 40) g.drawLine(x, 0, x, H);
        for (int y = 0; y < H; y += 40) g.drawLine(0, y, W, y);
        g.setStroke(new BasicStroke(1f));

        float pulse = 0.5f + 0.5f * (float) Math.sin(animTick * 0.05);
        g.setColor(new Color(29, 158, 117, (int)(15 * pulse)));
        g.fillRect(0, 0, W, H);

        g.setFont(new Font("Arial Black", Font.BOLD, 72));
        g.setColor(TEAL);
        g.drawString("ESCAPED!", 60, 170);
        g.setColor(new Color(160, 230, 200));
        g.setFont(new Font("SansSerif", Font.ITALIC, 16));
        g.drawString("You made it out of the building!", 100, 215);

        // Stats
        String[] stats = {"3 floors cleared", "Glass bridge survived", "All puzzles solved"};
        for (int i = 0; i < stats.length; i++) {
            int bx = 80 + i * 175, by = 255, bw = 155, bh = 46;
            g.setColor(new Color(10, 30, 16));
            g.fillRoundRect(bx, by, bw, bh, 10, 10);
            g.setColor(TEAL);
            g.drawRoundRect(bx, by, bw, bh, 10, 10);
            g.setColor(WHITE);
            g.setFont(new Font("SansSerif", Font.PLAIN, 11));
            g.drawString(stats[i], bx + 10, by + 28);
        }

        Color btn = hover ? TEAL.brighter() : TEAL;
        g.setColor(btn);
        g.fillRoundRect(restartBtn.x, restartBtn.y, restartBtn.width, restartBtn.height, 10, 10);
        g.setColor(new Color(10, 10, 24));
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        g.drawString("PLAY AGAIN", restartBtn.x + 44, restartBtn.y + 29);
    }

    public void stopAnim() { anim.stop(); }
}