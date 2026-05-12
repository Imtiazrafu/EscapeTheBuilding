package game;

public class GameState {

    public enum Floor { THIRD, SECOND, FIRST }
    public enum Phase { MENU, PLAYING, PUZZLE, LIFT_OPENING, GAME_OVER, WIN }

    private int lives = 3;
    private Floor currentFloor = Floor.THIRD;
    private Phase phase = Phase.MENU;
    private boolean keyObtained = false;
    private int score = 0;

    public int getLives() { return lives; }
    public void loseLife() { if (lives > 0) lives--; }
    public boolean isAlive() { return lives > 0; }

    public Floor getCurrentFloor() { return currentFloor; }
    public void setCurrentFloor(Floor f) { currentFloor = f; }

    public Phase getPhase() { return phase; }
    public void setPhase(Phase p) { phase = p; }

    public boolean isKeyObtained() { return keyObtained; }
    public void setKeyObtained(boolean k) { keyObtained = k; }

    public int getScore() { return score; }
    public void addScore(int s) { score += s; }

    public void reset() {
        lives = 3;
        currentFloor = Floor.THIRD;
        phase = Phase.MENU;
        keyObtained = false;
        score = 0;
    }
}