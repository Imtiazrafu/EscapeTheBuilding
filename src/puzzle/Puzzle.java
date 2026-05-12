package puzzle;

public interface Puzzle {
    String getType();
    String getQuestion();
    String[] getOptions();
    boolean checkAnswer(String answer);
}