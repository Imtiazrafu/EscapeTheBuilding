package floor;

import game.GameState;
import utils.HUDRenderer;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class FirstFloorPanel extends JPanel {

    public interface FloorListener { void onEscaped(); }

    private static final int W = 660, H = 480;
    private static final int GROUND_Y = 370;
    private static final int EXIT_X = 580, EXIT_Y = 220, EXIT_W = 70, EXIT_H = 150;
    private static final Color BG    = new Color(4, 14, 8);
    private static final Color TEAL  = new Color(29, 158, 117);
    private static final Color MUTED = new Color(136, 136, 170);
    private static final Color GOLD  = new Color(245, 166, 35);

    private GameState gameState;
    private FloorListener listener;
    private double playerX = 35, playerY = GROUND_Y - 30;
    private boolean keyLeft, keyRight;
    private Timer gameLoop;
    private int animTick = 0;

    public FirstFloorPanel(GameState gs, FloorListener listener) {
        this.gameState = gs;
        this.listener = listener;
        setPreferredSize(new Dimension(W, H));
        setBackground(BG);
        setFocusable(true);
        setLayout(null);

        addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_LEFT)  keyLeft = true;
                if (e.getKeyCode() == KeyEvent.VK_RIGHT) keyRight = true;
            }
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_LEFT)  keyLeft = false;
                if (e.getKeyCode() == KeyEvent.VK_RIGHT) keyRight = false;
            }
        });

        gameLoop = new Timer(16, e -> tick());
        gameLoop.start();
        requestFocusInWindow();
    }

    private void tick() {
        animTick++;
        double spd = 3.2;
        if (keyLeft)  playerX = Math.max(0, playerX - spd);
        if (keyRight) playerX = Math.min(W - 30, playerX + spd);
        playerY = GROUND_Y - 30;

        // Reached exit
        if (playerX + 20 > EXIT_X && playerX < EXIT_X + EXIT_W) {
            gameLoop.stop();
            listener.onEscaped();
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Background
        g.setColor(BG);
        g.fillRect(0, 0, W, H);
        g.setColor(new Color(10, 30, 16, 80));
        for (int x = 0; x < W; x += 40) g.drawLine(x, 0, x, H);
        for (int y = 0; y < H; y += 40) g.drawLine(0, y, W, y);

        // Floor surface
        g.setColor(new Color(18, 48, 26));
        g.fillRect(0, GROUND_Y, W, H - GROUND_Y);
        g.setColor(new Color(29, 80, 40));
        g.setStroke(new BasicStroke(0.5f));
        g.drawLine(0, GROUND_Y, W, GROUND_Y);
        g.setStroke(new BasicStroke(1f));

        // Exit gate with glow
        float pulse = 0.5f + 0.5f * (float) Math.sin(animTick * 0.06);
        g.setColor(new Color(29, 158, 117, (int)(30 * pulse)));
        g.fillOval(EXIT_X - 30, EXIT_Y - 30, EXIT_W + 60, EXIT_H + 60);

        g.setColor(new Color(10, 42, 24));
        g.fillRect(EXIT_X, EXIT_Y, EXIT_W, EXIT_H);
        g.setColor(TEAL);
        g.setStroke(new BasicStroke(2f));
        g.drawRect(EXIT_X, EXIT_Y, EXIT_W, EXIT_H);
        g.setStroke(new BasicStroke(1f));

        // Gate bars
        for (int i = 0; i < 4; i++) {
            int bx = EXIT_X + 10 + i * 15;
            g.setColor(new Color(29, 100, 70));
            g.fillRect(bx, EXIT_Y, 4, EXIT_H);
        }

        g.setColor(TEAL);
        g.setFont(new Font("Arial Black", Font.BOLD, 14));
        g.drawString("EXIT", EXIT_X + 12, EXIT_Y + EXIT_H / 2 + 5);

        // Hint arrow
        g.setColor(new Color(245, 166, 35, 180));
        g.setFont(new Font("SansSerif", Font.BOLD, 18));
        g.drawString("→", EXIT_X - 30 + (int)(Math.sin(animTick * 0.1) * 6), EXIT_Y + EXIT_H / 2 + 6);

        // Player
        int px = (int) playerX, py = (int) playerY;
        g.setColor(new Color(240, 192, 160));
        g.fillRect(px + 3, py - 10, 12, 10);
        g.setColor(new Color(26, 26, 68));
        g.fillRect(px + 3, py - 13, 12, 4);
        g.setColor(new Color(232, 69, 69));
        g.fillRect(px + 1, py, 16, 14);
        g.setColor(new Color(30, 30, 72));
        g.fillRect(px + 2, py + 14, 5, 8);
        g.fillRect(px + 10, py + 14, 5, 8);
        g.setColor(new Color(240, 192, 160));
        g.fillRect(px - 1, py + 1, 3, 7);
        g.fillRect(px + 17, py + 1, 3, 7);

        // Info
        g.setColor(TEAL);
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        g.drawString("Reach the exit gate!", W / 2 - 80, 60);

        HUDRenderer.draw(g, W, gameState.getLives(), 9999,
                "1ST FLOOR — ESCAPE", HUDRenderer.floorTeal(), 0, 0);

        // Bottom
        int by = H - 28;
        g.setColor(new Color(8, 20, 10));
        g.fillRect(0, by, W, 28);
        g.setColor(MUTED);
        g.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g.drawString("Walk right to reach the EXIT gate", (W - g.getFontMetrics().stringWidth("Walk right to reach the EXIT gate")) / 2, by + 19);
    }
}