package com.escaperoom.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents one room in a linear escape-room sequence.
 */
public class Room {
    private final int roomNumber;
    private final String name;
    private final String subtitle;
    private final int width;
    private final int height;
    private final int wallThickness;
    private final int spawnX;
    private final int spawnY;
    private final RoomTheme theme;
    private final List<PropObstacle> props = new ArrayList<>();
    private final List<InteractiveObject> interactables = new ArrayList<>();
    private DoorObject exitDoor;

    public Room(
            int roomNumber,
            String name,
            String subtitle,
            int width,
            int height,
            int wallThickness,
            int spawnX,
            int spawnY,
            RoomTheme theme) {
        this.roomNumber = roomNumber;
        this.name = name;
        this.subtitle = subtitle;
        this.width = width;
        this.height = height;
        this.wallThickness = wallThickness;
        this.spawnX = spawnX;
        this.spawnY = spawnY;
        this.theme = theme;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public String getName() {
        return name;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int getWallThickness() {
        return wallThickness;
    }

    public int getSpawnX() {
        return spawnX;
    }

    public int getSpawnY() {
        return spawnY;
    }

    public RoomTheme getTheme() {
        return theme;
    }

    public void addProp(PropObstacle prop) {
        props.add(prop);
    }

    public List<PropObstacle> getProps() {
        return Collections.unmodifiableList(props);
    }

    public void addInteractable(InteractiveObject obj) {
        interactables.add(obj);
        if (obj instanceof DoorObject) {
            this.exitDoor = (DoorObject) obj;
        }
    }

    public List<InteractiveObject> getInteractables() {
        return Collections.unmodifiableList(interactables);
    }

    public DoorObject getExitDoor() {
        return exitDoor;
    }

    public int getTotalJournalCluesInRoom() {
        int count = 0;
        for (InteractiveObject obj : interactables) {
            if (obj instanceof ClueObject && ((ClueObject) obj).countsInJournal()) {
                count++;
            }
        }
        return count;
    }

    public int getDiscoveredJournalCluesInRoom() {
        int count = 0;
        for (InteractiveObject obj : interactables) {
            if (obj instanceof ClueObject && ((ClueObject) obj).countsInJournal() && obj.isDiscovered()) {
                count++;
            }
        }
        return count;
    }

    public List<LeverObject> getLevers() {
        List<LeverObject> levers = new ArrayList<>();
        for (InteractiveObject obj : interactables) {
            if (obj instanceof LeverObject) {
                levers.add((LeverObject) obj);
            }
        }
        return levers;
    }
}
