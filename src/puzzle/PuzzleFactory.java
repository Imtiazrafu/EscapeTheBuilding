package puzzle;

public class PuzzleFactory {
    public static Puzzle create(int lives) {
        if (lives == 3)      return new ShadowPuzzle();
        else if (lives == 2) return new SequencePuzzle();
        else                 return new LogicGridPuzzle();
    }
}