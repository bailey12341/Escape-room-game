package com.escaperoom.world;

import com.escaperoom.model.GameState;

/**
 * Contract for building a playable escape-room map (1 to 3 linear rooms).
 */
public interface MapDefinition {
    String getId();

    String getTitle();

    int getRoomCount();

    GameState createNewRun();
}
