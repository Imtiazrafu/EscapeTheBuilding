package bridge;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GlassBridge {

    public static class TilePair {
        public GlassTile left, right;
        public int solidSide; // 0=left solid, 1=right solid
        public boolean crossed = false;

        public TilePair(int x, int y, int solidSide) {
            this.solidSide = solidSide;
            int gap = 14;
            left  = new GlassTile(x, y, solidSide == 0);
            right = new GlassTile(x + GlassTile.WIDTH + gap, y, solidSide == 1);
        }

        public GlassTile getTile(int side) { return side == 0 ? left : right; }
    }

    private List<TilePair> pairs = new ArrayList<>();
    private int currentPairIndex = 0;
    private int startX, tileY;
    private int pairCount;

    private static final Color LABEL_COLOR  = new Color(68, 68, 102);
    private static final Color ARROW_COLOR  = new Color(245, 166, 35, 180);
    private static final Color ABYSS_COLOR  = new Color(4, 4, 14);
    private static final Color ABYSS_LINE   = new Color(50, 50, 110, 20);

    public GlassBridge(int startX, int tileY, int pairCount) {
        this.startX = startX;
        this.tileY = tileY;
        this.pairCount = pairCount;
        build();
    }

    public void build() {
        pairs.clear();
        currentPairIndex = 0;
        Random rand = new Random();
        int pairW = GlassTile.WIDTH * 2 + 14 + 20;
        for (int i = 0; i < pairCount; i++) {
            int solidSide = rand.nextInt(2);
            pairs.add(new TilePair(startX + i * pairW, tileY, solidSide));
        }
    }

    public void draw(Graphics2D g, int panelH) {
        // Abyss below bridge
        int abyssTop = tileY + GlassTile.HEIGHT;
        g.setColor(ABYSS_COLOR);
        // Draw horizontal lines in abyss for depth effect
        for (int y = abyssTop + 10; y < panelH; y += 15) {
            float alpha = Math.min(0.08f, (y - abyssTop) * 0.001f);
            g.setColor(new Color(50, 50, 110, (int)(alpha * 255)));
            // Just color, lines drawn by panel
        }

        // Draw each pair
        for (int i = 0; i < pairs.size(); i++) {
            TilePair pair = pairs.get(i);
            boolean isNext = (i == currentPairIndex);

            pair.left.draw(g, isNext);
            pair.right.draw(g, isNext);

            // Pair number label
            int cx = pair.left.getX() + GlassTile.WIDTH + 7;
            g.setColor(LABEL_COLOR);
            g.setFont(new Font("Monospaced", Font.PLAIN, 9));
            g.drawString("P" + (i + 1), cx - 4, tileY + GlassTile.HEIGHT + 14);

            // Arrow hint on current pair
            if (isNext) {
                g.setColor(ARROW_COLOR);
                g.setFont(new Font("Arial", Font.BOLD, 13));
                g.drawString("←", pair.left.getX() + GlassTile.WIDTH / 2 - 5, tileY - 7);
                g.drawString("→", pair.right.getX() + GlassTile.WIDTH / 2 - 5, tileY - 7);
            }
        }
    }

    public boolean chooseTile(int side) {
        if (currentPairIndex >= pairs.size()) return false;
        TilePair pair = pairs.get(currentPairIndex);
        if (side == pair.solidSide) {
            pair.getTile(side).setRevealed(true);
            pair.crossed = true;
            currentPairIndex++;
            return true; // safe
        } else {
            pair.getTile(side).setBroken(true);
            return false; // broke
        }
    }

    public boolean isComplete() { return currentPairIndex >= pairs.size(); }

    public TilePair getCurrentPair() {
        if (currentPairIndex < pairs.size()) return pairs.get(currentPairIndex);
        return null;
    }

    public int getCurrentPairIndex() { return currentPairIndex; }
    public int getPairCount() { return pairs.size(); }

    // Get X center of current pair for player positioning
    public int getCurrentPairCenterX() {
        TilePair p = getCurrentPair();
        if (p == null) return -1;
        return p.left.getX() + GlassTile.WIDTH + 7;
    }

    public int getTileY() { return tileY; }
}