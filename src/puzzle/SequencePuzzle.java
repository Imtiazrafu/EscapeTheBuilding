package puzzle;

import java.util.*;

public class SequencePuzzle implements Puzzle {

    private String question, answer;
    private String[] options;

    private static final Object[][] SEQUENCES = {
            {"Red, Blue, Red, Blue, ?", "Red",  new String[]{"Blue","Green","Yellow"}},
            {"2, 4, 8, 16, ?",          "32",   new String[]{"24","20","64"}},
            {"A, C, E, G, ?",           "I",    new String[]{"H","J","K"}},
            {"1, 4, 9, 16, ?",          "25",   new String[]{"20","30","36"}},
            {"Mon, Wed, Fri, ?",        "Sun",  new String[]{"Sat","Thu","Tue"}},
    };

    public SequencePuzzle() {
        Random rand = new Random();
        Object[] seq = SEQUENCES[rand.nextInt(SEQUENCES.length)];
        question = (String) seq[0];
        answer   = (String) seq[1];
        String[] wrong = (String[]) seq[2];
        List<String> opts = new ArrayList<>(Arrays.asList(wrong));
        opts.add(answer);
        Collections.shuffle(opts);
        options = opts.toArray(new String[0]);
    }

    @Override public String getType() { return "SEQUENCE LOCK"; }
    @Override public String getQuestion() { return question + "\nWhat comes next?"; }
    @Override public String[] getOptions() { return options; }
    @Override public boolean checkAnswer(String a) { return a.equalsIgnoreCase(answer); }
}