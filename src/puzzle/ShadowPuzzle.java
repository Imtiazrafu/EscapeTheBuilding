package puzzle;

import java.util.*;

public class ShadowPuzzle implements Puzzle {

    private String answer;
    private String[] options;
    private static final String[] OBJECTS = {"chair","cup","key","clock","bottle","lamp","book","phone"};

    public ShadowPuzzle() {
        Random rand = new Random();
        answer = OBJECTS[rand.nextInt(OBJECTS.length)];
        List<String> opts = new ArrayList<>();
        opts.add(answer);
        List<String> pool = new ArrayList<>(Arrays.asList(OBJECTS));
        pool.remove(answer);
        Collections.shuffle(pool);
        for (int i = 0; i < 3; i++) opts.add(pool.get(i));
        Collections.shuffle(opts);
        options = opts.toArray(new String[0]);
    }

    @Override public String getType() { return "SHADOW PUZZLE"; }
    @Override public String getQuestion() {
        return "The shadow on the wall looks like a " + answer + ".\nWhat is the object casting it?";
    }
    @Override public String[] getOptions() { return options; }
    @Override public boolean checkAnswer(String a) { return a.equalsIgnoreCase(answer); }
}