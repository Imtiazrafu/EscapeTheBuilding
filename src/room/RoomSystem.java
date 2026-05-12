package room;

import java.util.Random;

public class RoomSystem {

    public enum DoorResult { TRAP, KEY, SECRET }

    private DoorResult[] doors = new DoorResult[5];
    private boolean[] opened   = new boolean[5];
    private int keyDoorIndex;

    public RoomSystem() { shuffle(); }

    public void shuffle() {
        Random rand = new Random();
        doors = new DoorResult[5];
        opened = new boolean[5];

        // Door 4 (index 4) is always secret room
        doors[4] = DoorResult.SECRET;

        // One of 0-3 has the key
        keyDoorIndex = rand.nextInt(4);
        doors[keyDoorIndex] = DoorResult.KEY;

        // Rest are traps
        for (int i = 0; i < 4; i++) {
            if (i != keyDoorIndex) doors[i] = DoorResult.TRAP;
        }
    }

    public DoorResult open(int index) {
        if (index < 0 || index >= 5) return DoorResult.TRAP;
        opened[index] = true;
        return doors[index];
    }

    public boolean isOpened(int index) { return opened[index]; }
    public DoorResult getResult(int index) { return doors[index]; }
    public int getKeyDoorIndex() { return keyDoorIndex; }
    public int getDoorCount() { return 5; }
}