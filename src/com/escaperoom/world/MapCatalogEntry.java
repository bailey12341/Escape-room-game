package com.escaperoom.world;

import java.awt.Color;

/**
 * Metadata displayed on the Map Selection menu for each escape-room setting.
 */
public class MapCatalogEntry {
    private final String id;
    private final String title;
    private final int roomCount;
    private final String estimatedDuration;
    private final String description;
    private final boolean playable;
    private final Color themeColor;

    public MapCatalogEntry(
            String id,
            String title,
            int roomCount,
            String estimatedDuration,
            String description,
            boolean playable,
            Color themeColor) {
        this.id = id;
        this.title = title;
        this.roomCount = roomCount;
        this.estimatedDuration = estimatedDuration;
        this.description = description;
        this.playable = playable;
        this.themeColor = themeColor;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public int getRoomCount() {
        return roomCount;
    }

    public String getEstimatedDuration() {
        return estimatedDuration;
    }

    public String getDescription() {
        return description;
    }

    public boolean isPlayable() {
        return playable;
    }

    public Color getThemeColor() {
        return themeColor;
    }
}
