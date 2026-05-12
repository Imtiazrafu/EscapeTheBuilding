package puzzle;

import java.util.*;

public class LogicGridPuzzle implements Puzzle {

    private String question, answer;
    private String[] options;

    private static final Object[][] GRIDS = {
            {"I am even, less than 10, and not divisible by 4. What am I?",
                    "6", new String[]{"2","4","8"}},
            {"I am odd, greater than 5, and less than 10. Divisible by 3. What am I?",
                    "9", new String[]{"7","5","3"}},
            {"I am a prime number between 10 and 20. My digits sum to 8. What am I?",
                    "17", new String[]{"11","13","19"}},
    };

    public LogicGridPuzzle() {
        Random rand = new Random();
        Object[] grid = GRIDS[rand.nextInt(GRIDS.length)];
        question = (String) grid[0];
        answer   = (String) grid[1];
        String[] wrong = (String[]) grid[2];
        List<String> opts = new ArrayList<>(Arrays.asList(wrong));
        opts.add(answer);
        Collections.shuffle(opts);
        options = opts.toArray(new String[0]);
    }

    @Override public String getType() { return "LOGIC GRID"; }
    @Override public String getQuestion() { return question; }
    @Override public String[] getOptions() { return options; }
    @Override public boolean checkAnswer(String a) { return a.equalsIgnoreCase(answer); }
}