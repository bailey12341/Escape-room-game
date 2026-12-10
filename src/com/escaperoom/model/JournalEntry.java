package com.escaperoom.model;

/**
 * A discovered memo, wall sign, board, or log saved in the player's Clue Journal.
 */
public class JournalEntry {
    private final String id;
    private final int roomNumber;
    private final String category;
    private final String title;
    private final String body;

    public JournalEntry(String id, int roomNumber, String category, String title, String body) {
        this.id = id;
        this.roomNumber = roomNumber;
        this.category = category;
        this.title = title;
        this.body = body;
    }

    public String getId() {
        return id;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public String getCategory() {
        return category;
    }

    public String getTitle() {
        return title;
    }

    public String getBody() {
        return body;
    }

    @Override
    public String toString() {
        return "[R" + roomNumber + " • " + category + "] " + title;
    }
}
