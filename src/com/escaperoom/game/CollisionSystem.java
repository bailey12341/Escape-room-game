package com.escaperoom.game;

import com.escaperoom.model.Direction;
import com.escaperoom.model.DoorObject;
import com.escaperoom.model.Player;
import com.escaperoom.model.PropObstacle;
import com.escaperoom.model.Room;

import java.awt.Rectangle;

/**
 * Axis-separated AABB collision detection for smooth wall, furniture, and closed-door sliding.
 */
public class CollisionSystem {
    public void movePlayer(Player player, Room room, double inputX, double inputY, double deltaSeconds) {
        if (inputX == 0.0 && inputY == 0.0) {
            player.setMoving(false);
            return;
        }

        double len = Math.hypot(inputX, inputY);
        double dirX = inputX / len;
        double dirY = inputY / len;

        if (Math.abs(dirX) >= Math.abs(dirY)) {
            player.setFacing(dirX > 0 ? Direction.RIGHT : Direction.LEFT);
        } else {
            player.setFacing(dirY > 0 ? Direction.DOWN : Direction.UP);
        }

        double stepX = dirX * player.getSpeedPixelsPerSecond() * deltaSeconds;
        double stepY = dirY * player.getSpeedPixelsPerSecond() * deltaSeconds;

        double oldX = player.getX();
        double oldY = player.getY();

        if (!collides(player.getBoundsAt(oldX + stepX, oldY), room)) {
            player.setX(oldX + stepX);
        }
        if (!collides(player.getBoundsAt(player.getX(), oldY + stepY), room)) {
            player.setY(oldY + stepY);
        }

        boolean moved = Math.abs(player.getX() - oldX) > 0.01 || Math.abs(player.getY() - oldY) > 0.01;
        player.setMoving(moved);
        if (moved) {
            player.advanceWalkPhase(deltaSeconds);
        }
    }

    public boolean collides(Rectangle playerRect, Room room) {
        int wall = room.getWallThickness();
        int maxX = room.getWidth() - wall;
        int maxY = room.getHeight() - wall;

        DoorObject exitDoor = room.getExitDoor();
        boolean allowExitThreshold = exitDoor != null && !exitDoor.isLocked();

        if (playerRect.x < wall || playerRect.y < wall || playerRect.y + playerRect.height > maxY) {
            return true;
        }

        if (playerRect.x + playerRect.width > maxX) {
            // Allow stepping slightly into an unlocked east exit door to walk through
            if (allowExitThreshold && exitDoor.getBounds().intersects(playerRect)) {
                return false;
            }
            return true;
        }

        for (PropObstacle prop : room.getProps()) {
            if (prop.isSolid() && prop.getBounds().intersects(playerRect)) {
                return true;
            }
        }

        if (exitDoor != null && exitDoor.isLocked() && exitDoor.getBounds().intersects(playerRect)) {
            return true;
        }

        return false;
    }

    public boolean isTouchingUnlockedExit(Player player, Room room) {
        DoorObject exitDoor = room.getExitDoor();
        if (exitDoor == null || exitDoor.isLocked()) {
            return false;
        }
        Rectangle expanded = new Rectangle(
                exitDoor.getBounds().x - 6,
                exitDoor.getBounds().y + 6,
                exitDoor.getBounds().width + 8,
                exitDoor.getBounds().height - 12);
        return expanded.intersects(player.getBounds());
    }
}
