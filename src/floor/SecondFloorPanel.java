package floor;

import game.GameState;
import item.Item;
import lift.Lift;
import room.RoomSystem;
import utils.HUDRenderer;
import utils.TimerManager;
import weight.WeightPuzzle;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class SecondFloorPanel extends JPanel {

    public interface FloorListener {
        void onLoseLife(String reason);
        void onFloorComplete();
    }

    private static final int W = 660, H = 480;
    private static final int GROUND_Y = 370;
    private static final int DOOR_W = 78, DOOR_H = 110, DOOR_GAP = 18;
    private static final int DOOR_START_X = 40;
    private static final int LIFT_X = 585, LIFT_Y = 100, LIFT_W = 65, LIFT_H = 210;

    private static final Color BG        = new Color(10, 10, 24);
    private static final Color GRID_LINE = new Color(26, 26, 51, 100);
    private static final Color FLOOR_C   = new Color(24, 24, 48);
    private static final Color MUTED     = new Color(136, 136, 170);
    private static final Color GOLD      = new Color(245, 166, 35);
    private static final Color TEAL      = new Color(29, 158, 117);
    private static final Color ACCENT    = new Color(232, 69, 69);
    private static final Color TRAP_C    = new Color(22, 10, 10);
    private static final Color KEY_C     = new Color(10, 22, 16);
    private static final Color SECRET_C  = new Color(20, 16, 36);
    private static final Color PANEL_BG  = new Color(17, 17, 34);
    private static final Color BORDER    = new Color(42, 42, 80);

    private GameState gameState;
    private FloorListener listener;
    private RoomSystem roomSystem;
    private WeightPuzzle weightPuzzle;
    private Lift lift;
    private TimerManager timer;

    private enum Phase { DOORS, WEIGHT_PUZZLE, LIFT_OPENING, DONE }
    private Phase phase = Phase.DOORS;
    private boolean keyGot = false;
    private String infoMsg = "Walk into a door — choose carefully!";
    private int shakeFrames = 0;

    // Player position (simple 2D movement)
    private double playerX = 35, playerY = GROUND_Y - 30;
    private boolean keyLeft, keyRight;
    private Timer gameLoop;

    // Weight puzzle UI
    private JPanel weightOverlay;
    private JLabel weightStatusLabel;
    private JButton[] itemButtons;
    private JButton enterLiftBtn;

    public SecondFloorPanel(GameState gs, FloorListener listener) {
        this.gameState = gs;
        this.listener = listener;
        setPreferredSize(new Dimension(W, H));
        setBackground(BG);
        setFocusable(true);
        setLayout(null);

        buildWeightOverlay();
        initFloor();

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

    private void initFloor() {
        roomSystem = new RoomSystem();
        weightPuzzle = new WeightPuzzle();
        lift = new Lift(LIFT_X, LIFT_Y, LIFT_W, LIFT_H);
        phase = Phase.DOORS;
        keyGot = false;
        playerX = 35; playerY = GROUND_Y - 30;
        infoMsg = "Walk into a door — 3 have no floor!";
        timer = new TimerManager(this::repaint, () -> listener.onLoseLife("time"));
        timer.start(240);
        weightOverlay.setVisible(false);
    }

    public void restart(GameState gs) {
        this.gameState = gs;
        timer.stop();
        initFloor();
        repaint();
        requestFocusInWindow();
    }

    private void tick() {
        lift.update();

        // Move player
        if (phase == Phase.DOORS || phase == Phase.DONE) {
            double spd = 3.2;
            if (keyLeft)  playerX = Math.max(0, playerX - spd);
            if (keyRight) playerX = Math.min(W - 30, playerX + spd);
        }

        // Check door collision
        if (phase == Phase.DOORS) {
            checkDoorCollision();
        }

        // Check lift entrance
        if (phase == Phase.DONE && lift.isOpen()) {
            if (playerX + 20 > LIFT_X + 8 && playerX < LIFT_X + LIFT_W - 8) {
                gameLoop.stop();
                timer.stop();
                listener.onFloorComplete();
            }
        }

        if (shakeFrames > 0) shakeFrames--;
        repaint();
    }

    private void checkDoorCollision() {
        for (int i = 0; i < roomSystem.getDoorCount(); i++) {
            int dx = DOOR_START_X + i * (DOOR_W + DOOR_GAP);
            if (playerX + 20 > dx && playerX < dx + DOOR_W && playerY + 30 >= GROUND_Y - 5) {
                if (!roomSystem.isOpened(i)) {
                    RoomSystem.DoorResult result = roomSystem.open(i);
                    handleDoorResult(i, result);
                }
            }
        }
    }

    private void handleDoorResult(int idx, RoomSystem.DoorResult result) {
        switch (result) {
            case TRAP:
                infoMsg = "Door " + (idx + 1) + " — no floor! Falling!";
                shakeFrames = 22;
                Timer loseDelay = new Timer(500, e -> {
                    ((Timer)e.getSource()).stop();
                    listener.onLoseLife("fell through door");
                });
                loseDelay.setRepeats(false);
                loseDelay.start();
                break;
            case KEY:
                keyGot = true;
                infoMsg = "Key found! Now open the SECRET ROOM (Door 5) →";
                break;
            case SECRET:
                if (!keyGot) {
                    infoMsg = "Secret room locked — find the key first!";
                    roomSystem.open(idx); // re-close it conceptually
                } else {
                    infoMsg = "Secret room open! Solve the weight puzzle.";
                    showWeightPuzzle();
                }
                break;
        }
    }

    private void showWeightPuzzle() {
        phase = Phase.WEIGHT_PUZZLE;
        timer.stop();
        weightPuzzle.reset();
        updateWeightUI();
        weightOverlay.setVisible(true);
        weightOverlay.requestFocusInWindow();
    }

    private void updateWeightUI() {
        List<Item> items = weightPuzzle.getItems();
        weightStatusLabel.setText("Current: " + weightPuzzle.getTotalWeight() + "kg  /  Need: "
                + weightPuzzle.getTargetWeight() + "kg+");
        weightStatusLabel.setForeground(weightPuzzle.isSolved() ? TEAL : GOLD);

        for (int i = 0; i < itemButtons.length && i < items.size(); i++) {
            Item it = items.get(i);
            itemButtons[i].setText(it.getLabel() + " (" + it.getWeight() + "kg)" + (it.isCarried() ? " ✓" : ""));
            itemButtons[i].setEnabled(!it.isCarried());
            itemButtons[i].setForeground(it.isCarried() ? TEAL : new Color(200, 200, 200));
            itemButtons[i].setBorder(BorderFactory.createLineBorder(
                    it.isCarried() ? TEAL : new Color(42, 42, 68), 1));
        }
        enterLiftBtn.setVisible(weightPuzzle.isSolved());
        if (weightPuzzle.isSolved()) {
            enterLiftBtn.setText("Enter lift (" + weightPuzzle.getTotalWeight() + "kg) — ready!");
        }
    }

    private void buildWeightOverlay() {
        weightOverlay = new JPanel(null) {
            @Override protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0;
                g.setColor(new Color(8, 8, 20, 215));
                g.fillRect(0, 0, getWidth(), getHeight());
                int pw = 320, ph = 280, px = (getWidth() - pw) / 2, py = (getHeight() - ph) / 2;
                g.setColor(new Color(17, 17, 34));
                g.fillRoundRect(px, py, pw, ph, 14, 14);
                g.setColor(TEAL);
                g.setStroke(new BasicStroke(1.2f));
                g.drawRoundRect(px, py, pw, ph, 14, 14);
                g.setStroke(new BasicStroke(1f));
                g.setColor(GOLD);
                g.setFont(new Font("SansSerif", Font.BOLD, 10));
                g.drawString("WEIGHT PUZZLE", px + 14, py + 22);
                g.setColor(Color.WHITE);
                g.setFont(new Font("SansSerif", Font.PLAIN, 13));
                g.drawString("Carry objects. You = 60kg. Reach 80kg+.", px + 14, py + 46);
            }
        };
        weightOverlay.setOpaque(false);
        weightOverlay.setBounds(0, 0, W, H);

        int px = (W - 320) / 2, py = (H - 280) / 2;

        weightStatusLabel = new JLabel("Current: 60kg  /  Need: 80kg+");
        weightStatusLabel.setForeground(GOLD);
        weightStatusLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        weightStatusLabel.setBounds(px + 14, py + 58, 292, 22);
        weightOverlay.add(weightStatusLabel);

        itemButtons = new JButton[5];
        for (int i = 0; i < 5; i++) {
            int bx = px + 14 + (i % 2) * 154;
            int by2 = py + 88 + (i / 2) * 46;
            if (i == 4) bx = px + 14 + 77; // center last one
            JButton btn = new JButton();
            btn.setBounds(bx, by2, 138, 36);
            styleItemBtn(btn);
            final int idx = i;
            btn.addActionListener(e -> {
                List<Item> items = weightPuzzle.getItems();
                if (idx < items.size()) {
                    weightPuzzle.pickItem(items.get(idx));
                    updateWeightUI();
                }
            });
            weightOverlay.add(btn);
            itemButtons[i] = btn;
        }

        enterLiftBtn = new JButton("Enter lift — ready!");
        enterLiftBtn.setBounds(px + 14, py + 232, 292, 36);
        enterLiftBtn.setBackground(TEAL);
        enterLiftBtn.setForeground(new Color(10, 10, 24));
        enterLiftBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        enterLiftBtn.setBorder(BorderFactory.createEmptyBorder());
        enterLiftBtn.setFocusPainted(false);
        enterLiftBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        enterLiftBtn.setVisible(false);
        enterLiftBtn.addActionListener(e -> {
            weightOverlay.setVisible(false);
            phase = Phase.LIFT_OPENING;
            lift.unlock();
            infoMsg = "Lift open! Walk into the lift →";
            Timer liftWait = new Timer(1800, ev -> {
                ((Timer)ev.getSource()).stop();
                phase = Phase.DONE;
            });
            liftWait.setRepeats(false);
            liftWait.start();
            requestFocusInWindow();
        });
        weightOverlay.add(enterLiftBtn);

        weightOverlay.setVisible(false);
        add(weightOverlay);
    }

    private void styleItemBtn(JButton btn) {
        btn.setBackground(new Color(10, 10, 24));
        btn.setForeground(new Color(200, 200, 200));
        btn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        btn.setBorder(BorderFactory.createLineBorder(new Color(42, 42, 68), 1));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int shk = shakeFrames > 0 ? (int)(Math.sin(shakeFrames * 1.7) * shakeFrames * 0.3) : 0;
        g.translate(shk, 0);

        drawBg(g);
        drawFloorSurface(g);
        drawDoors(g);
        lift.draw(g);
        drawPlayer(g);
        drawInfoBox(g);
        g.translate(-shk, 0);

        HUDRenderer.draw(g, W, gameState.getLives(), timer.getSecondsLeft(),
                "2ND FLOOR — DOOR TRAP", HUDRenderer.floorGold(), 0, 0);
        drawBottomBar(g);
    }

    private void drawBg(Graphics2D g) {
        g.setColor(BG);
        g.fillRect(0, 0, W, H);
        g.setColor(GRID_LINE);
        g.setStroke(new BasicStroke(0.4f));
        for (int x = 0; x < W; x += 40) g.drawLine(x, 0, x, H);
        for (int y = 0; y < H; y += 40) g.drawLine(0, y, W, y);
        g.setStroke(new BasicStroke(1f));
    }

    private void drawFloorSurface(Graphics2D g) {
        g.setColor(FLOOR_C);
        g.fillRect(0, GROUND_Y, W, H - GROUND_Y);
        g.setColor(new Color(42, 42, 85));
        g.setStroke(new BasicStroke(0.5f));
        g.drawLine(0, GROUND_Y, W, GROUND_Y);
        g.setStroke(new BasicStroke(1f));
    }

    private void drawDoors(Graphics2D g) {
        for (int i = 0; i < roomSystem.getDoorCount(); i++) {
            int dx = DOOR_START_X + i * (DOOR_W + DOOR_GAP);
            int dy = GROUND_Y - DOOR_H;
            RoomSystem.DoorResult result = roomSystem.getResult(i);
            boolean opened = roomSystem.isOpened(i);
            boolean isSecret = (result == RoomSystem.DoorResult.SECRET);
            boolean isKey    = (result == RoomSystem.DoorResult.KEY);
            boolean isTrap   = (result == RoomSystem.DoorResult.TRAP);

            // Door body
            Color doorFill = isSecret ? SECRET_C : isKey ? KEY_C : TRAP_C;
            Color doorBorder = isSecret ? GOLD : isKey ? TEAL : (opened ? ACCENT : new Color(42,42,85));
            g.setColor(doorFill);
            g.fillRect(dx, dy, DOOR_W, DOOR_H);
            g.setColor(doorBorder);
            g.setStroke(new BasicStroke(opened ? 1.5f : 0.9f));
            g.drawRect(dx, dy, DOOR_W, DOOR_H);
            g.setStroke(new BasicStroke(1f));

            // Door knob
            g.setColor(new Color(42, 42, 68));
            g.fillOval(dx + DOOR_W / 2 - 8, dy + DOOR_H / 2 - 8, 16, 16);
            g.setColor(new Color(58, 58, 100));
            g.drawOval(dx + DOOR_W / 2 - 8, dy + DOOR_H / 2 - 8, 16, 16);
            g.setColor(new Color(90, 90, 136));
            g.fillRect(dx + DOOR_W / 2 - 1, dy + DOOR_H / 2 + 4, 2, 8);
            g.fillOval(dx + DOOR_W / 2 - 4, dy + DOOR_H / 2, 8, 8);

            // Revealed content
            if (opened) {
                if (isTrap) {
                    g.setColor(new Color(232, 69, 69, 20));
                    g.fillRect(dx, dy, DOOR_W, DOOR_H);
                    g.setColor(ACCENT);
                    g.setFont(new Font("SansSerif", Font.BOLD, 13));
                    g.drawString("!", dx + DOOR_W / 2 - 4, dy + DOOR_H / 2 + 5);
                    // Abyss below
                    for (int fy = GROUND_Y; fy < H; fy += 12) {
                        float alpha = Math.max(0f, 0.12f - (fy - GROUND_Y) * 0.003f);
                        g.setColor(new Color(232, 69, 69, (int)(alpha * 255)));
                        g.drawLine(dx, fy, dx + DOOR_W, fy);
                    }
                    g.setColor(ACCENT);
                    g.setFont(new Font("SansSerif", Font.BOLD, 9));
                    g.drawString("NO FLOOR", dx + 8, dy + DOOR_H - 8);
                } else if (isKey) {
                    g.setColor(new Color(29, 158, 117, 20));
                    g.fillRect(dx, dy, DOOR_W, DOOR_H);
                    g.setColor(TEAL);
                    g.setFont(new Font("SansSerif", Font.BOLD, 11));
                    g.drawString("[KEY]", dx + DOOR_W / 2 - 18, dy + DOOR_H / 2 + 4);
                }
            }

            if (isSecret) {
                g.setColor(keyGot ? GOLD : MUTED);
                g.setFont(new Font("SansSerif", Font.BOLD, 9));
                g.drawString(keyGot ? "OPEN" : "LOCKED", dx + 14, dy + 14);
            }

            // Door label
            g.setColor(isSecret ? GOLD : MUTED);
            g.setFont(new Font("SansSerif", Font.PLAIN, 9));
            String lbl = isSecret ? "SECRET ROOM" : "Door " + (i + 1);
            g.drawString(lbl, dx + DOOR_W / 2 - g.getFontMetrics().stringWidth(lbl) / 2, dy - 5);
        }

        // Key indicator
        if (keyGot) {
            g.setColor(GOLD);
            g.setFont(new Font("SansSerif", Font.BOLD, 11));
            g.drawString("KEY", (int)playerX - 4, (int)playerY - 14);
        }
    }

    private void drawPlayer(Graphics2D g) {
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
    }

    private void drawInfoBox(Graphics2D g) {
        int bx = 30, by = GROUND_Y + 14, bw = LIFT_X - 60, bh = 34;
        g.setColor(new Color(10, 10, 24, 210));
        g.fillRoundRect(bx, by, bw, bh, 8, 8);
        g.setColor(new Color(42, 42, 80));
        g.drawRoundRect(bx, by, bw, bh, 8, 8);
        g.setColor(GOLD);
        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(infoMsg, bx + (bw - fm.stringWidth(infoMsg)) / 2, by + 23);
    }

    private void drawBottomBar(Graphics2D g) {
        int by = H - 28;
        g.setColor(new Color(14, 14, 28));
        g.fillRect(0, by, W, 28);
        g.setColor(new Color(42, 42, 80));
        g.drawLine(0, by, W, by);
        String hint = "Use ← → Arrow Keys to walk     |     3 trap doors · 1 key door · 1 secret room";
        g.setColor(MUTED);
        g.setFont(new Font("SansSerif", Font.PLAIN, 11));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(hint, (W - fm.stringWidth(hint)) / 2, by + 19);
    }
}