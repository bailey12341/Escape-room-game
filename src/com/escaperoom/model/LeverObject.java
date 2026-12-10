package com.escaperoom.model;

import java.awt.Rectangle;
import java.util.function.Function;

/**
 * A mechanical two-position lever (UP / DOWN) used in physical/logic puzzles.
 */
public class LeverObject extends InteractiveObject {
    private final int index;
    private final String codeLetter;
    private boolean up;
    private final Function<GameState, InteractionResult> onToggleHandler;

    public LeverObject(
            String id,
            String name,
            Rectangle bounds,
            int index,
            String codeLetter,
            boolean initialUp,
            Function<GameState, InteractionResult> onToggleHandler) {
        super(id, name, bounds, "LEVER");
        this.index = index;
        this.codeLetter = codeLetter;
        this.up = initialUp;
        this.onToggleHandler = onToggleHandler;
    }

    public int getIndex() {
        return index;
    }

    public String getCodeLetter() {
        return codeLetter;
    }

    public boolean isUp() {
        return up;
    }

    public void setUp(boolean up) {
        this.up = up;
    }

    public void toggle() {
        this.up = !this.up;
    }

    public String getStateLabel() {
        return up ? "UP" : "DOWN";
    }

    @Override
    public String getPromptLabel() {
        return "Flip " + getName() + " (" + getStateLabel() + " -> " + (up ? "DOWN" : "UP") + ")";
    }

    @Override
    public InteractionResult interact(GameState state) {
        toggle();
        setDiscovered(true);
        if (onToggleHandler != null) {
            return onToggleHandler.apply(state);
        }
        return InteractionResult.builder(getName() + " flipped to " + getStateLabel() + ".")
                .positive(true)
                .build();
    }
}
