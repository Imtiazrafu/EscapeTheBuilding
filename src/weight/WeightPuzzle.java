package weight;

import item.Item;
import java.util.*;

public class WeightPuzzle {

    private static final int PLAYER_WEIGHT = 60;
    private static final int TARGET_WEIGHT = 80;

    private List<Item> items = new ArrayList<>();
    private int totalCarried = PLAYER_WEIGHT;

    public WeightPuzzle() {
        items.add(new Item("Box A",  7));
        items.add(new Item("Box B", 12));
        items.add(new Item("Box C",  5));
        items.add(new Item("Box D",  8));
        items.add(new Item("Box E",  9));
    }

    public List<Item> getItems() { return items; }

    public void pickItem(Item item) {
        if (!item.isCarried()) {
            item.setCarried(true);
            totalCarried += item.getWeight();
        }
    }

    public int getTotalWeight() { return totalCarried; }
    public int getPlayerWeight() { return PLAYER_WEIGHT; }
    public int getTargetWeight() { return TARGET_WEIGHT; }
    public boolean isSolved() { return totalCarried >= TARGET_WEIGHT; }

    public void reset() {
        for (Item it : items) it.setCarried(false);
        totalCarried = PLAYER_WEIGHT;
    }
}