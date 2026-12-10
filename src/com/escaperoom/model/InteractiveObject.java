package com.escaperoom.model;

import java.awt.Point;
import java.awt.Rectangle;

/**
 * Base class for any interactive object in a room (clues, signs, levers, switches, doors).
 */
public abstract class InteractiveObject {
    private final String id;
    private final String name;
    private final Rectangle bounds;
    private final String visualKind;
    private boolean discovered;

    protected InteractiveObject(String id, String name, Rectangle bounds, String visualKind) {
        this.id = id;
        this.name = name;
        this.bounds = new Rectangle(bounds);
        this.visualKind = visualKind;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Rectangle getBounds() {
        return bounds;
    }

    public String getVisualKind() {
        return visualKind;
    }

    public boolean isDiscovered() {
        return discovered;
    }

    public void setDiscovered(boolean discovered) {
        this.discovered = discovered;
    }

    public Point getCenter() {
        return new Point(bounds.x + bounds.width / 2, bounds.y + bounds.height / 2);
    }

    /**
     * Shortest distance from a point (e.g., player center) to this object's bounding box.
     */
    public double distanceTo(double px, double py) {
        double dx = 0.0;
        if (px < bounds.x) {
            dx = bounds.x - px;
        } else if (px > bounds.x + bounds.width) {
            dx = px - (bounds.x + bounds.width);
        }

        double dy = 0.0;
        if (py < bounds.y) {
            dy = bounds.y - py;
        } else if (py > bounds.y + bounds.height) {
            dy = py - (bounds.y + bounds.height);
        }

        return Math.hypot(dx, dy);
    }

    public abstract String getPromptLabel();

    public abstract InteractionResult interact(GameState state);
}
