package com.escaperoom.model;

import java.awt.Color;

/**
 * Color palette and visual atmosphere for an individual room.
 */
public class RoomTheme {
    private final Color floorBase;
    private final Color floorGrid;
    private final Color wallColor;
    private final Color wallTrim;
    private final Color accentColor;
    private final Color promptHighlight;

    public RoomTheme(
            Color floorBase,
            Color floorGrid,
            Color wallColor,
            Color wallTrim,
            Color accentColor,
            Color promptHighlight) {
        this.floorBase = floorBase;
        this.floorGrid = floorGrid;
        this.wallColor = wallColor;
        this.wallTrim = wallTrim;
        this.accentColor = accentColor;
        this.promptHighlight = promptHighlight;
    }

    public Color getFloorBase() {
        return floorBase;
    }

    public Color getFloorGrid() {
        return floorGrid;
    }

    public Color getWallColor() {
        return wallColor;
    }

    public Color getWallTrim() {
        return wallTrim;
    }

    public Color getAccentColor() {
        return accentColor;
    }

    public Color getPromptHighlight() {
        return promptHighlight;
    }
}
