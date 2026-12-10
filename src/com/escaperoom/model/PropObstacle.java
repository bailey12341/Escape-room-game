package com.escaperoom.model;

import java.awt.Rectangle;

/**
 * A furniture piece, wall fixture, or floor zone inside a room.
 * Solid props block player movement; non-solid props are decorative floor details.
 */
public class PropObstacle {
    private final Rectangle bounds;
    private final boolean solid;
    private final String kind;
    private final String label;

    public PropObstacle(Rectangle bounds, boolean solid, String kind, String label) {
        this.bounds = new Rectangle(bounds);
        this.solid = solid;
        this.kind = kind;
        this.label = label;
    }

    public Rectangle getBounds() {
        return bounds;
    }

    public boolean isSolid() {
        return solid;
    }

    public String getKind() {
        return kind;
    }

    public String getLabel() {
        return label;
    }
}
