package com.escaperoom.model;

import java.awt.Rectangle;
import java.util.function.Function;

/**
 * Exit door connecting linear rooms or completing the escape.
 */
public class DoorObject extends InteractiveObject {
    private boolean locked;
    private final boolean keypadProtected;
    private final boolean finalExit;
    private final String keypadTitle;
    private final String keypadSubtitle;
    private final String lockedMessage;
    private final Function<GameState, String> preconditionChecker;
    private final Function<String, Boolean> codeValidator;

    public DoorObject(
            String id,
            String name,
            Rectangle bounds,
            boolean locked,
            boolean keypadProtected,
            boolean finalExit,
            String keypadTitle,
            String keypadSubtitle,
            String lockedMessage,
            Function<GameState, String> preconditionChecker,
            Function<String, Boolean> codeValidator) {
        super(id, name, bounds, finalExit ? "JETWAY_DOOR" : "DOOR");
        this.locked = locked;
        this.keypadProtected = keypadProtected;
        this.finalExit = finalExit;
        this.keypadTitle = keypadTitle;
        this.keypadSubtitle = keypadSubtitle;
        this.lockedMessage = lockedMessage;
        this.preconditionChecker = preconditionChecker;
        this.codeValidator = codeValidator;
    }

    public boolean isLocked() {
        return locked;
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
    }

    public boolean isKeypadProtected() {
        return keypadProtected;
    }

    public boolean isFinalExit() {
        return finalExit;
    }

    public String getKeypadTitle() {
        return keypadTitle;
    }

    public String getKeypadSubtitle() {
        return keypadSubtitle;
    }

    public boolean verifyCode(String input) {
        if (codeValidator == null) {
            return false;
        }
        return codeValidator.apply(input == null ? "" : input.trim());
    }

    @Override
    public String getPromptLabel() {
        if (!locked) {
            return finalExit ? "Board Plane via " + getName() : "Enter " + getName();
        }
        if (keypadProtected) {
            return "Enter Code at " + getName();
        }
        return "Inspect " + getName() + " (LOCKED)";
    }

    @Override
    public InteractionResult interact(GameState state) {
        setDiscovered(true);
        if (!locked) {
            if (finalExit) {
                return InteractionResult.builder("Boarding aircraft via Jetway!")
                        .positive(true)
                        .triggerVictory(true)
                        .build();
            }
            return InteractionResult.builder("Entering next area...")
                    .positive(true)
                    .advanceRoom(true)
                    .build();
        }

        if (preconditionChecker != null) {
            String blockReason = preconditionChecker.apply(state);
            if (blockReason != null && !blockReason.isEmpty()) {
                return InteractionResult.builder(blockReason)
                        .error(true)
                        .build();
            }
        }

        if (keypadProtected) {
            return InteractionResult.builder("Enter security code for " + getName() + ".")
                    .requestKeypad(this)
                    .build();
        }

        return InteractionResult.builder(lockedMessage)
                .error(true)
                .build();
    }
}
