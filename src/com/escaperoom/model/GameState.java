package com.escaperoom.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Full runtime state for an active escape-room run.
 */
public class GameState {
    private final String mapId;
    private final String mapTitle;
    private final List<Room> rooms;
    private int currentRoomIndex;
    private final Player player;
    private final List<JournalEntry> journal = new ArrayList<>();
    private final Set<String> discoveredIds = new HashSet<>();
    private String statusMessage;
    private boolean statusPositive;
    private boolean statusError;
    private final long startTimeMillis;
    private long finishTimeMillis;
    private int interactionsCount;
    private boolean completed;

    // Optional run metadata for victory summary display
    private String escapeFlightSummary = "";
    private String escapeGateSummary = "";
    private String escapeDestination = "";

    public GameState(String mapId, String mapTitle, List<Room> rooms) {
        this.mapId = mapId;
        this.mapTitle = mapTitle;
        this.rooms = new ArrayList<>(rooms);
        this.currentRoomIndex = 0;
        Room first = this.rooms.get(0);
        this.player = new Player(first.getSpawnX(), first.getSpawnY());
        this.statusMessage = "Explore the room! Use Arrow Keys to move and Click or press E / Space to inspect clues.";
        this.startTimeMillis = System.currentTimeMillis();
    }

    public String getMapId() {
        return mapId;
    }

    public String getMapTitle() {
        return mapTitle;
    }

    public List<Room> getRooms() {
        return Collections.unmodifiableList(rooms);
    }

    public int getTotalRooms() {
        return rooms.size();
    }

    public int getCurrentRoomIndex() {
        return currentRoomIndex;
    }

    public Room getCurrentRoom() {
        return rooms.get(currentRoomIndex);
    }

    public boolean hasNextRoom() {
        return currentRoomIndex + 1 < rooms.size();
    }

    public void advanceToNextRoom() {
        if (hasNextRoom()) {
            currentRoomIndex++;
            Room next = getCurrentRoom();
            player.setX(next.getSpawnX());
            player.setY(next.getSpawnY());
            player.setFacing(Direction.RIGHT);
        }
    }

    public Player getPlayer() {
        return player;
    }

    public void addJournalEntry(JournalEntry entry) {
        if (entry != null && discoveredIds.add(entry.getId())) {
            journal.add(entry);
        }
    }

    public List<JournalEntry> getJournal() {
        return Collections.unmodifiableList(journal);
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    public boolean isStatusPositive() {
        return statusPositive;
    }

    public boolean isStatusError() {
        return statusError;
    }

    public void setStatus(String message, boolean positive, boolean error) {
        this.statusMessage = message;
        this.statusPositive = positive;
        this.statusError = error;
    }

    public long getElapsedSeconds() {
        long end = completed ? finishTimeMillis : System.currentTimeMillis();
        return Math.max(0L, (end - startTimeMillis) / 1000L);
    }

    public int getInteractionsCount() {
        return interactionsCount;
    }

    public void incrementInteractions() {
        interactionsCount++;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void markCompleted() {
        if (!completed) {
            this.completed = true;
            this.finishTimeMillis = System.currentTimeMillis();
        }
    }

    public String getEscapeFlightSummary() {
        return escapeFlightSummary;
    }

    public void setEscapeFlightSummary(String escapeFlightSummary) {
        this.escapeFlightSummary = escapeFlightSummary;
    }

    public String getEscapeGateSummary() {
        return escapeGateSummary;
    }

    public void setEscapeGateSummary(String escapeGateSummary) {
        this.escapeGateSummary = escapeGateSummary;
    }

    public String getEscapeDestination() {
        return escapeDestination;
    }

    public void setEscapeDestination(String escapeDestination) {
        this.escapeDestination = escapeDestination;
    }
}
