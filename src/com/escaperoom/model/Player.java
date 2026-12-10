package com.escaperoom.model;

import java.awt.Rectangle;

/**
 * The single playable character controlled smoothly via arrow keys.
 */
public class Player {
    private double x;
    private double y;
    private final int width;
    private final int height;
    private Direction facing;
    private double speedPixelsPerSecond;
    private double walkPhase;
    private boolean moving;

    public Player(double startX, double startY) {
        this.x = startX;
        this.y = startY;
        this.width = 26;
        this.height = 26;
        this.facing = Direction.RIGHT;
        this.speedPixelsPerSecond = 215.0;
        this.walkPhase = 0.0;
        this.moving = false;
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public double getCenterX() {
        return x + width / 2.0;
    }

    public double getCenterY() {
        return y + height / 2.0;
    }

    public Rectangle getBoundsAt(double testX, double testY) {
        return new Rectangle((int) Math.round(testX), (int) Math.round(testY), width, height);
    }

    public Rectangle getBounds() {
        return getBoundsAt(x, y);
    }

    public Direction getFacing() {
        return facing;
    }

    public void setFacing(Direction facing) {
        this.facing = facing;
    }

    public double getSpeedPixelsPerSecond() {
        return speedPixelsPerSecond;
    }

    public void setSpeedPixelsPerSecond(double speedPixelsPerSecond) {
        this.speedPixelsPerSecond = speedPixelsPerSecond;
    }

    public double getWalkPhase() {
        return walkPhase;
    }

    public void advanceWalkPhase(double deltaSeconds) {
        this.walkPhase += deltaSeconds * 10.0;
    }

    public boolean isMoving() {
        return moving;
    }

    public void setMoving(boolean moving) {
        this.moving = moving;
    }
}
