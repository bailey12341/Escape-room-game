package com.escaperoom.game;

import java.awt.Point;
import java.awt.event.KeyEvent;

/**
 * Tracks movement keys, interaction key presses, and canvas mouse hover state.
 */
public class InputHandler {
    private boolean up;
    private boolean down;
    private boolean left;
    private boolean right;
    private Point mousePosition;

    public void handleKeyPressed(int keyCode) {
        switch (keyCode) {
            case KeyEvent.VK_UP:
            case KeyEvent.VK_W:
                up = true;
                break;
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_S:
                down = true;
                break;
            case KeyEvent.VK_LEFT:
            case KeyEvent.VK_A:
                left = true;
                break;
            case KeyEvent.VK_RIGHT:
            case KeyEvent.VK_D:
                right = true;
                break;
            default:
                break;
        }
    }

    public void handleKeyReleased(int keyCode) {
        switch (keyCode) {
            case KeyEvent.VK_UP:
            case KeyEvent.VK_W:
                up = false;
                break;
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_S:
                down = false;
                break;
            case KeyEvent.VK_LEFT:
            case KeyEvent.VK_A:
                left = false;
                break;
            case KeyEvent.VK_RIGHT:
            case KeyEvent.VK_D:
                right = false;
                break;
            default:
                break;
        }
    }

    public void resetMovementKeys() {
        up = false;
        down = false;
        left = false;
        right = false;
    }

    public double getInputX() {
        double x = 0.0;
        if (left) {
            x -= 1.0;
        }
        if (right) {
            x += 1.0;
        }
        return x;
    }

    public double getInputY() {
        double y = 0.0;
        if (up) {
            y -= 1.0;
        }
        if (down) {
            y += 1.0;
        }
        return y;
    }

    public Point getMousePosition() {
        return mousePosition;
    }

    public void setMousePosition(Point mousePosition) {
        this.mousePosition = mousePosition;
    }
}
