package com.escaperoom.model;

import java.awt.Rectangle;
import java.util.function.Function;

/**
 * A physical toggle switch (e.g., Safe / Armed override switch).
 */
public class SwitchObject extends InteractiveObject {
    private boolean armed;
    private final Function<GameState, InteractionResult> onToggleHandler;

    public SwitchObject(
            String id,
            String name,
            Rectangle bounds,
            boolean initialArmed,
            Function<GameState, InteractionResult> onToggleHandler) {
        super(id, name, bounds, "SWITCH");
        this.armed = initialArmed;
        this.onToggleHandler = onToggleHandler;
    }

    public boolean isArmed() {
        return armed;
    }

    public void setArmed(boolean armed) {
        this.armed = armed;
    }

    public void toggle() {
        this.armed = !this.armed;
    }

    @Override
    public String getPromptLabel() {
        return (armed ? "Disarm " : "Arm ") + getName() + " (" + (armed ? "ARMED" : "SAFE") + ")";
    }

    @Override
    public InteractionResult interact(GameState state) {
        toggle();
        setDiscovered(true);
        if (onToggleHandler != null) {
            return onToggleHandler.apply(state);
        }
        return InteractionResult.builder(getName() + " is now " + (armed ? "ARMED" : "SAFE") + ".")
                .positive(armed)
                .build();
    }
}
