package player;

public class Player {

    private double x, y;
    private double vx, vy;
    private int width = 24, height = 32;
    private boolean onGround = false;
    private int facing = 1; // 1=right, -1=left
    private int walkFrame = 0;
    private int walkTimer = 0;

    private static final double GRAVITY = 0.55;
    private static final double SPEED = 3.5;
    private static final double JUMP_FORCE = -11.0;

    public Player(double startX, double startY) {
        this.x = startX;
        this.y = startY;
    }

    public void update(boolean left, boolean right, boolean jump) {
        if (left)  { vx = -SPEED; facing = -1; }
        else if (right) { vx = SPEED;  facing = 1;  }
        else { vx *= 0.75; if (Math.abs(vx) < 0.1) vx = 0; }

        if (jump && onGround) { vy = JUMP_FORCE; onGround = false; }

        vy += GRAVITY;
        x += vx;
        y += vy;

        if (vx != 0 && onGround) {
            walkTimer++;
            if (walkTimer % 8 == 0) walkFrame = (walkFrame + 1) % 4;
        }
    }

    public void landOn(double groundY) {
        y = groundY - height;
        vy = 0;
        onGround = true;
    }

    public void reset(double startX, double startY) {
        x = startX; y = startY;
        vx = 0; vy = 0;
        onGround = false; walkFrame = 0; walkTimer = 0;
    }

    // Getters
    public double getX() { return x; }
    public double getY() { return y; }
    public double getVy() { return vy; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public boolean isOnGround() { return onGround; }
    public void setOnGround(boolean g) { onGround = g; }
    public int getFacing() { return facing; }
    public int getWalkFrame() { return walkFrame; }
    public void setX(double x) { this.x = x; }
    public void setY(double y) { this.y = y; }
    public void setVy(double vy) { this.vy = vy; }
}