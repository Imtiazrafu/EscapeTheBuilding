package item;

public class Item {
    private String label;
    private int weight;
    private boolean carried = false;

    public Item(String label, int weight) {
        this.label = label;
        this.weight = weight;
    }

    public String getLabel() { return label; }
    public int getWeight() { return weight; }
    public boolean isCarried() { return carried; }
    public void setCarried(boolean c) { carried = c; }
}