package floor;

import bridge.GlassBridge;
import bridge.GlassTile;
import game.GameState;
import lift.Lift;
import player.Player;
import puzzle.Puzzle;
import puzzle.PuzzleFactory;
import utils.HUDRenderer;
import utils.TimerManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class ThirdFloorPanel extends JPanel {

    public interface FloorListener {
        void onLoseLife(String reason);
        void onFloorComplete();
    }

    // ── Layout constants ──────────────────────────────────────────
    private static final int W = 660, H = 480;
    private static final int GROUND_Y = 370;
    private static final int BRIDGE_Y = 290;
    private static final int PLATFORM_W = 90;
    private static final int LIFT_X = 585, LIFT_Y = 100;
    private static final int LIFT_W = 65, LIFT_H = 210;

    // ── Colors ────────────────────────────────────────────────────
    private static final Color BG         = new Color(10, 10, 24);
    private static final Color GRID_LINE  = new Color(26, 26, 51, 120);
    private static final Color PLATFORM   = new Color(24, 24, 48);
    private static final Color PLAT_BORDER= new Color(42, 42, 85);
    private static final Color ABYSS      = new Color(4, 4, 14);
    private static final Color ABYSS_GLOW = new Color(50, 50, 110, 18);
    private static final Color MUTED      = new Color(136, 136, 170);
    private static final Color GOLD       = new Color(245, 166, 35);
    private static final Color TEAL       = new Color(29, 158, 117);
    private static final Color ACCENT     = new Color(232, 69, 69);
    private static final Color INFO_BG    = new Color(10, 10, 24, 220);
    private static final Color INFO_BORDER= new Color(42, 42, 80);
    private static final Color PZL_BG     = new Color(17, 17, 34, 240);
    private static final Color PZL_BORDER = new Color(245, 166, 35);
    private static final Color HINT_BG    = new Color(10, 10, 24, 200);

    // ── Game objects ──────────────────────────────────────────────
    private GameState gameState;
    private GlassBridge bridge;
    private Lift lift;
    private Player player;
    private TimerManager timer;
    private FloorListener listener;

    // ── State ─────────────────────────────────────────────────────
    private enum Phase { BRIDGE, PUZZLE, LIFT_OPENING, DONE }
    private Phase phase = Phase.BRIDGE;
    private Puzzle currentPuzzle;
    private String infoMsg = "Choose: ← left tile  |  right tile →";
    private int shakeFrames = 0;
    private List<Particle> particles = new ArrayList<>();

    // ── Player movement ───────────────────────────────────────────
    private boolean keyLeft, keyRight;
    private boolean playerMovingToPair = false;
    private double playerTargetX;
    private Timer gameLoop;

    // ── Puzzle UI ─────────────────────────────────────────────────
    private JPanel puzzleOverlay;
    private JLabel puzzleTypeLabel, puzzleQLabel;
    private JButton[] puzzleButtons = new JButton[4];

    public ThirdFloorPanel(GameState gs, FloorListener listener) {
        this.gameState = gs;
        this.listener = listener;
        setPreferredSize(new Dimension(W, H));
        setBackground(BG);
        setFocusable(true);
        setLayout(null);

        buildPuzzleOverlay();
        initFloor();

        addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (phase == Phase.BRIDGE && !playerMovingToPair) {
                    if (e.getKeyCode() == KeyEvent.VK_LEFT)  chooseTile(0);
                    if (e.getKeyCode() == KeyEvent.VK_RIGHT) chooseTile(1);
                }
            }
        });

        gameLoop = new Timer(16, e -> tick());
        gameLoop.start();
        requestFocusInWindow();
    }

    private void initFloor() {
        int pairCount = 8 + (3 - gameState.getLives());
        bridge = new GlassBridge(PLATFORM_W + 16, BRIDGE_Y, pairCount);
        lift   = new Lift(LIFT_X, LIFT_Y, LIFT_W, LIFT_H);
        player = new Player(PLATFORM_W / 2.0 - 10, GROUND_Y - 32);
        phase  = Phase.BRIDGE;
        infoMsg = "Use ← → arrow keys to choose a tile in each pair";
        timer  = new TimerManager(this::repaint, () -> listener.onLoseLife("time"));
        timer.start(180);
        particles.clear();
        puzzleOverlay.setVisible(false);
    }

    public void restart(GameState gs) {
        this.gameState = gs;
        timer.stop();
        initFloor();
        repaint();
        requestFocusInWindow();
    }

    private void tick() {
        // Animate lift
        lift.update();

        // Animate player toward target
        if (playerMovingToPair) {
            double dx = playerTargetX - player.getX();
            if (Math.abs(dx) < 3) {
                player.setX(playerTargetX);
                playerMovingToPair = false;
            } else {
                player.setX(player.getX() + dx * 0.18);
            }
        }

        // Particles
        particles.removeIf(p -> p.life <= 0);
        for (Particle p : particles) p.update();

        // Shake
        if (shakeFrames > 0) shakeFrames--;

        // Lift done → next floor
        if (phase == Phase.DONE && lift.isOpen()) {
            // Player walks into lift
            if (player.getX() < LIFT_X + LIFT_W / 2.0) {
                player.setX(player.getX() + 2.5);
            } else {
                gameLoop.stop();
                timer.stop();
                listener.onFloorComplete();
            }
        }

        repaint();
    }

    private void chooseTile(int side) {
        if (bridge.isComplete() || playerMovingToPair) return;
        GlassBridge.TilePair pair = bridge.getCurrentPair();
        if (pair == null) return;

        // Move player to tile
        double tileX = (side == 0 ? pair.left.getX() : pair.right.getX()) + GlassTile.WIDTH / 2.0 - 12;
        playerTargetX = tileX;
        playerMovingToPair = true;

        Timer delayCheck = new Timer(280, e -> {
            ((Timer)e.getSource()).stop();
            boolean safe = bridge.chooseTile(side);
            if (safe) {
                infoMsg = "Pair " + bridge.getCurrentPairIndex() + "/" + bridge.getPairCount() + " — safe! Keep going.";
                if (bridge.isComplete()) {
                    infoMsg = "Bridge cleared! Solve the lift puzzle.";
                    phase = Phase.PUZZLE;
                    // Move player to lift zone
                    playerTargetX = LIFT_X - 30;
                    playerMovingToPair = true;
                    Timer showPzl = new Timer(700, ev -> {
                        ((Timer)ev.getSource()).stop();
                        showPuzzle();
                    });
                    showPzl.setRepeats(false);
                    showPzl.start();
                }
            } else {
                infoMsg = "Wrong tile — falling!";
                shakeFrames = 22;
                spawnParticles((int)player.getX(), BRIDGE_Y, ACCENT);
                Timer loseDelay = new Timer(500, ev -> {
                    ((Timer)ev.getSource()).stop();
                    listener.onLoseLife("fell through glass");
                });
                loseDelay.setRepeats(false);
                loseDelay.start();
            }
        });
        delayCheck.setRepeats(false);
        delayCheck.start();
    }

    private void showPuzzle() {
        timer.stop();
        currentPuzzle = PuzzleFactory.create(gameState.getLives());
        puzzleTypeLabel.setText(currentPuzzle.getType());
        puzzleQLabel.setText("<html><body style='width:230px'>" + currentPuzzle.getQuestion().replace("\n","<br>") + "</body></html>");
        String[] opts = currentPuzzle.getOptions();
        for (int i = 0; i < puzzleButtons.length; i++) {
            if (i < opts.length) {
                puzzleButtons[i].setText(opts[i]);
                puzzleButtons[i].setVisible(true);
                final String opt = opts[i];
                for (ActionListener al : puzzleButtons[i].getActionListeners())
                    puzzleButtons[i].removeActionListener(al);
                puzzleButtons[i].addActionListener(e -> answerPuzzle(opt));
            } else {
                puzzleButtons[i].setVisible(false);
            }
        }
        puzzleOverlay.setVisible(true);
        puzzleOverlay.requestFocusInWindow();
    }

    private void answerPuzzle(String answer) {
        puzzleOverlay.setVisible(false);
        if (currentPuzzle.checkAnswer(answer)) {
            infoMsg = "Correct! Lift unlocking...";
            phase = Phase.LIFT_OPENING;
            lift.unlock();
            // After lift fully open
            Timer liftWait = new Timer(1800, e -> {
                ((Timer)e.getSource()).stop();
                phase = Phase.DONE;
                infoMsg = "Walk into the lift!";
            });
            liftWait.setRepeats(false);
            liftWait.start();
        } else {
            infoMsg = "Wrong answer! Losing a life...";
            shakeFrames = 20;
            Timer loseDelay = new Timer(500, e -> {
                ((Timer)e.getSource()).stop();
                listener.onLoseLife("wrong answer");
            });
            loseDelay.setRepeats(false);
            loseDelay.start();
        }
        requestFocusInWindow();
    }

    private void spawnParticles(int x, int y, Color color) {
        for (int i = 0; i < 8; i++) {
            particles.add(new Particle(x, y, color));
        }
    }

    // ── Drawing ───────────────────────────────────────────────────
    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int shk = shakeFrames > 0 ? (int)(Math.sin(shakeFrames * 1.7) * shakeFrames * 0.3) : 0;
        g.translate(shk, 0);

        drawBackground(g);
        drawPlatform(g);
        drawAbyss(g);
        bridge.draw(g, H);
        lift.draw(g);
        drawPlayer(g);
        drawParticles(g);
        drawInfoBox(g);
        g.translate(-shk, 0);

        // HUD on top (no shake)
        HUDRenderer.draw(g, W, gameState.getLives(), timer.getSecondsLeft(),
                "3RD FLOOR — GLASS BRIDGE", HUDRenderer.floorBlue(),
                bridge.getCurrentPairIndex(), bridge.getPairCount());

        // Bottom info bar
        drawBottomBar(g);
    }

    private void drawBackground(Graphics2D g) {
        g.setColor(BG);
        g.fillRect(0, 0, W, H);
        g.setColor(GRID_LINE);
        g.setStroke(new BasicStroke(0.4f));
        for (int x = 0; x < W; x += 40) g.drawLine(x, 0, x, H);
        for (int y = 0; y < H; y += 40) g.drawLine(0, y, W, y);
        g.setStroke(new BasicStroke(1f));
    }

    private void drawPlatform(Graphics2D g) {
        g.setColor(PLATFORM);
        g.fillRect(0, GROUND_Y, PLATFORM_W, H - GROUND_Y);
        g.setColor(PLAT_BORDER);
        g.setStroke(new BasicStroke(1f));
        g.drawRect(0, GROUND_Y, PLATFORM_W, H - GROUND_Y);
        // Floor tiles
        for (int x = 4; x < PLATFORM_W; x += 16) {
            g.setColor(new Color(32, 32, 60));
            g.fillRect(x, GROUND_Y, 12, 3);
        }
        g.setColor(MUTED);
        g.setFont(new Font("SansSerif", Font.PLAIN, 9));
        g.drawString("START", PLATFORM_W / 2 - 16, GROUND_Y - 7);
    }

    private void drawAbyss(Graphics2D g) {
        int ax = PLATFORM_W, ay = BRIDGE_Y + GlassTile.HEIGHT;
        g.setColor(ABYSS);
        g.fillRect(ax, ay, LIFT_X - ax, H - ay);
        // Depth lines
        for (int y = ay + 10; y < H; y += 14) {
            float alpha = Math.min(0.07f, (y - ay) * 0.001f);
            g.setColor(new Color(50, 50, 110, (int)(alpha * 255)));
            g.drawLine(ax, y, LIFT_X, y);
        }
    }

    private void drawPlayer(Graphics2D g) {
        int px = (int) player.getX();
        int py = (int) Math.min(player.getY(), GROUND_Y - player.getHeight());

        g.setColor(new Color(240, 192, 160));
        g.fillRect(px + 3, py - 11, 14, 11);
        g.setColor(new Color(26, 26, 68));
        g.fillRect(px + 3, py - 14, 14, 5);
        g.setColor(new Color(232, 69, 69));
        g.fillRect(px + 1, py, 18, 16);
        g.setColor(new Color(30, 30, 72));
        g.fillRect(px + 2, py + 16, 6, 9);
        g.fillRect(px + 12, py + 16, 6, 9);
        g.setColor(new Color(240, 192, 160));
        g.fillRect(px - 1, py + 1, 4, 8);
        g.fillRect(px + 19, py + 1, 4, 8);
    }

    private void drawParticles(Graphics2D g) {
        for (Particle p : particles) {
            g.setColor(new Color(p.color.getRed(), p.color.getGreen(), p.color.getBlue(),
                    Math.max(0, (int)(255 * p.life / 30.0))));
            g.fillRect((int)p.x - 3, (int)p.y - 3, 6, 6);
        }
    }

    private void drawInfoBox(Graphics2D g) {
        int bx = PLATFORM_W + 20, by = GROUND_Y + 16, bw = LIFT_X - bx - 20, bh = 36;
        g.setColor(INFO_BG);
        g.fillRoundRect(bx, by, bw, bh, 8, 8);
        g.setColor(INFO_BORDER);
        g.drawRoundRect(bx, by, bw, bh, 8, 8);
        g.setColor(GOLD);
        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(infoMsg, bx + (bw - fm.stringWidth(infoMsg)) / 2, by + 24);
    }

    private void drawBottomBar(Graphics2D g) {
        int by = H - 28;
        g.setColor(new Color(14, 14, 28));
        g.fillRect(0, by, W, 28);
        g.setColor(new Color(42, 42, 80));
        g.drawLine(0, by, W, by);
        String hint = "← Left tile     |     Right tile →     |     Cross all " + bridge.getPairCount() + " pairs to unlock the lift";
        g.setColor(MUTED);
        g.setFont(new Font("SansSerif", Font.PLAIN, 11));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(hint, (W - fm.stringWidth(hint)) / 2, by + 19);
    }

    // ── Puzzle overlay ────────────────────────────────────────────
    private void buildPuzzleOverlay() {
        puzzleOverlay = new JPanel(null) {
            @Override protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0;
                g.setColor(new Color(8, 8, 20, 210));
                g.fillRect(0, 0, getWidth(), getHeight());
                // Puzzle card
                int pw = 300, ph = 220, px = (getWidth() - pw) / 2, py = (getHeight() - ph) / 2;
                g.setColor(new Color(17, 17, 34));
                g.fillRoundRect(px, py, pw, ph, 14, 14);
                g.setColor(new Color(245, 166, 35));
                g.setStroke(new BasicStroke(1.2f));
                g.drawRoundRect(px, py, pw, ph, 14, 14);
                g.setStroke(new BasicStroke(1f));
            }
        };
        puzzleOverlay.setOpaque(false);
        puzzleOverlay.setBounds(0, 0, W, H);

        int px = (W - 300) / 2, py = (H - 220) / 2;

        puzzleTypeLabel = new JLabel("PUZZLE");
        puzzleTypeLabel.setForeground(GOLD);
        puzzleTypeLabel.setFont(new Font("SansSerif", Font.BOLD, 10));
        puzzleTypeLabel.setBounds(px + 14, py + 14, 270, 18);
        puzzleOverlay.add(puzzleTypeLabel);

        puzzleQLabel = new JLabel();
        puzzleQLabel.setForeground(Color.WHITE);
        puzzleQLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        puzzleQLabel.setBounds(px + 14, py + 36, 272, 60);
        puzzleOverlay.add(puzzleQLabel);

        for (int i = 0; i < 4; i++) {
            int bx = px + 14 + (i % 2) * 138;
            int by2 = py + 108 + (i / 2) * 46;
            JButton btn = new JButton();
            btn.setBounds(bx, by2, 126, 36);
            styleOptionBtn(btn);
            puzzleOverlay.add(btn);
            puzzleButtons[i] = btn;
        }

        puzzleOverlay.setVisible(false);
        add(puzzleOverlay);
    }

    private void styleOptionBtn(JButton btn) {
        btn.setBackground(new Color(10, 10, 24));
        btn.setForeground(new Color(200, 200, 200));
        btn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        btn.setBorder(BorderFactory.createLineBorder(new Color(42, 42, 68), 1));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBorder(BorderFactory.createLineBorder(GOLD, 1));
                btn.setForeground(GOLD);
            }
            public void mouseExited(MouseEvent e) {
                btn.setBorder(BorderFactory.createLineBorder(new Color(42, 42, 68), 1));
                btn.setForeground(new Color(200, 200, 200));
            }
        });
    }

    // ── Particle helper ───────────────────────────────────────────
    private static class Particle {
        double x, y, vx, vy;
        int life = 30;
        Color color;
        Particle(int x, int y, Color c) {
            this.x = x; this.y = y;
            vx = (Math.random() - 0.5) * 5;
            vy = -(Math.random() * 4 + 1);
            color = c;
        }
        void update() { x += vx; y += vy; vy += 0.2; life--; }
    }
}