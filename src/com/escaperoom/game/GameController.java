package com.escaperoom.game;

import com.escaperoom.model.DoorObject;
import com.escaperoom.model.GameState;
import com.escaperoom.model.InteractionResult;
import com.escaperoom.model.InteractiveObject;
import com.escaperoom.model.Player;
import com.escaperoom.model.Room;

import java.awt.Point;

/**
 * Coordinates player movement, proximity/hover targeting, interactions, and room transitions.
 */
public class GameController {
    public static final double INTERACTION_REACH = 56.0;

    public interface UiCallbacks {
        void onHudRefresh();

        void onShowClueDialog(String title, String body, String style);

        void onRequestKeypad(DoorObject door);

        void onVictory(GameState state);
    }

    private final CollisionSystem collisionSystem = new CollisionSystem();
    private final InputHandler inputHandler = new InputHandler();
    private GameState gameState;
    private UiCallbacks callbacks;
    private boolean modalOpen;

    public GameController(GameState initialState, UiCallbacks callbacks) {
        this.gameState = initialState;
        this.callbacks = callbacks;
    }

    public void setGameState(GameState newState) {
        this.gameState = newState;
        this.inputHandler.resetMovementKeys();
        this.modalOpen = false;
        if (callbacks != null) {
            callbacks.onHudRefresh();
        }
    }

    public GameState getGameState() {
        return gameState;
    }

    public InputHandler getInputHandler() {
        return inputHandler;
    }

    public void setModalOpen(boolean modalOpen) {
        this.modalOpen = modalOpen;
        if (modalOpen) {
            inputHandler.resetMovementKeys();
        }
    }

    public boolean isModalOpen() {
        return modalOpen;
    }

    public void update(double deltaSeconds) {
        if (gameState == null || gameState.isCompleted() || modalOpen) {
            return;
        }

        Room room = gameState.getCurrentRoom();
        Player player = gameState.getPlayer();

        collisionSystem.movePlayer(
                player,
                room,
                inputHandler.getInputX(),
                inputHandler.getInputY(),
                deltaSeconds);

        if (collisionSystem.isTouchingUnlockedExit(player, room)) {
            handleExitTransition(room.getExitDoor());
        }
    }

    /**
     * Finds the closest interactive object within reach of the player.
     */
    public InteractiveObject findNearestInteractable() {
        if (gameState == null) {
            return null;
        }
        Room room = gameState.getCurrentRoom();
        Player player = gameState.getPlayer();
        double px = player.getCenterX();
        double py = player.getCenterY();

        InteractiveObject best = null;
        double bestDist = Double.MAX_VALUE;

        for (InteractiveObject obj : room.getInteractables()) {
            double dist = obj.distanceTo(px, py);
            if (dist <= INTERACTION_REACH && dist < bestDist) {
                bestDist = dist;
                best = obj;
            }
        }
        return best;
    }

    /**
     * Finds the interactive object currently under the mouse pointer (expanded slightly for easy clicking).
     */
    public InteractiveObject findHoveredInteractable() {
        Point mouse = inputHandler.getMousePosition();
        if (gameState == null || mouse == null) {
            return null;
        }
        Room room = gameState.getCurrentRoom();
        for (InteractiveObject obj : room.getInteractables()) {
            java.awt.Rectangle r = obj.getBounds();
            java.awt.Rectangle hit = new java.awt.Rectangle(r.x - 6, r.y - 6, r.width + 12, r.height + 12);
            if (hit.contains(mouse)) {
                return obj;
            }
        }
        return null;
    }

    public void interactWithNearest() {
        if (modalOpen || gameState == null || gameState.isCompleted()) {
            return;
        }
        InteractiveObject target = findNearestInteractable();
        if (target != null) {
            executeInteraction(target);
        }
    }

    public void handleCanvasClick(Point point) {
        if (modalOpen || gameState == null || gameState.isCompleted()) {
            return;
        }
        inputHandler.setMousePosition(point);
        InteractiveObject clicked = findHoveredInteractable();
        if (clicked != null) {
            executeInteraction(clicked);
        }
    }

    public void executeInteraction(InteractiveObject obj) {
        gameState.incrementInteractions();
        InteractionResult result = obj.interact(gameState);

        if (result.getDiscoveredClue() != null) {
            gameState.addJournalEntry(result.getDiscoveredClue());
        }
        gameState.setStatus(result.getStatusMessage(), result.isPositive(), result.isError());

        if (callbacks != null) {
            callbacks.onHudRefresh();
        }

        if (result.isTriggerVictory()) {
            triggerVictory();
            return;
        }
        if (result.isAdvanceRoom()) {
            advanceRoom();
            return;
        }
        if (result.isShowClueDialog() && callbacks != null) {
            setModalOpen(true);
            callbacks.onShowClueDialog(result.getDialogTitle(), result.getDialogBody(), result.getDialogStyle());
            setModalOpen(false);
        } else if (result.isRequestKeypad() && callbacks != null) {
            setModalOpen(true);
            callbacks.onRequestKeypad(result.getTargetDoor());
            setModalOpen(false);
        }
    }

    public boolean submitDoorCode(DoorObject door, String codeAttempt) {
        if (door.verifyCode(codeAttempt)) {
            door.setLocked(false);
            if (door.isFinalExit()) {
                gameState.setStatus(
                        "Gate Override ACCEPTED! Jetway Door unlocked — walk through or click to board your plane!",
                        true,
                        false);
            } else {
                gameState.setStatus(
                        "Code ACCEPTED! " + door.getName() + " unlocked — step through or click to enter the next room!",
                        true,
                        false);
            }
            if (callbacks != null) {
                callbacks.onHudRefresh();
            }
            return true;
        } else {
            gameState.setStatus(
                    "Invalid code entered at " + door.getName() + ". Re-check your Clue Journal!",
                    false,
                    true);
            if (callbacks != null) {
                callbacks.onHudRefresh();
            }
            return false;
        }
    }

    private void handleExitTransition(DoorObject door) {
        if (door.isFinalExit()) {
            triggerVictory();
        } else {
            advanceRoom();
        }
    }

    private void advanceRoom() {
        if (!gameState.hasNextRoom()) {
            triggerVictory();
            return;
        }
        gameState.advanceToNextRoom();
        Room next = gameState.getCurrentRoom();
        gameState.setStatus(
                "Entered Room " + next.getRoomNumber() + " of " + gameState.getTotalRooms() + ": " + next.getName() + ".",
                true,
                false);
        if (callbacks != null) {
            callbacks.onHudRefresh();
        }
    }

    private void triggerVictory() {
        gameState.markCompleted();
        gameState.setStatus("Flight Boarded — Escaped!", true, false);
        if (callbacks != null) {
            callbacks.onHudRefresh();
            callbacks.onVictory(gameState);
        }
    }
}
