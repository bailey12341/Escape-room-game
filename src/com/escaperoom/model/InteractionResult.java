package com.escaperoom.model;

/**
 * Describes the UI and game-state effects of interacting with an object.
 */
public class InteractionResult {
    private final String statusMessage;
    private final boolean positive;
    private final boolean error;
    private final JournalEntry discoveredClue;
    private final boolean showClueDialog;
    private final String dialogTitle;
    private final String dialogBody;
    private final String dialogStyle;
    private final boolean requestKeypad;
    private final DoorObject targetDoor;
    private final boolean advanceRoom;
    private final boolean triggerVictory;

    private InteractionResult(Builder builder) {
        this.statusMessage = builder.statusMessage;
        this.positive = builder.positive;
        this.error = builder.error;
        this.discoveredClue = builder.discoveredClue;
        this.showClueDialog = builder.showClueDialog;
        this.dialogTitle = builder.dialogTitle;
        this.dialogBody = builder.dialogBody;
        this.dialogStyle = builder.dialogStyle;
        this.requestKeypad = builder.requestKeypad;
        this.targetDoor = builder.targetDoor;
        this.advanceRoom = builder.advanceRoom;
        this.triggerVictory = builder.triggerVictory;
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    public boolean isPositive() {
        return positive;
    }

    public boolean isError() {
        return error;
    }

    public JournalEntry getDiscoveredClue() {
        return discoveredClue;
    }

    public boolean isShowClueDialog() {
        return showClueDialog;
    }

    public String getDialogTitle() {
        return dialogTitle;
    }

    public String getDialogBody() {
        return dialogBody;
    }

    public String getDialogStyle() {
        return dialogStyle;
    }

    public boolean isRequestKeypad() {
        return requestKeypad;
    }

    public DoorObject getTargetDoor() {
        return targetDoor;
    }

    public boolean isAdvanceRoom() {
        return advanceRoom;
    }

    public boolean isTriggerVictory() {
        return triggerVictory;
    }

    public static Builder builder(String statusMessage) {
        return new Builder(statusMessage);
    }

    public static class Builder {
        private final String statusMessage;
        private boolean positive;
        private boolean error;
        private JournalEntry discoveredClue;
        private boolean showClueDialog;
        private String dialogTitle;
        private String dialogBody;
        private String dialogStyle = "PAPER";
        private boolean requestKeypad;
        private DoorObject targetDoor;
        private boolean advanceRoom;
        private boolean triggerVictory;

        public Builder(String statusMessage) {
            this.statusMessage = statusMessage;
        }

        public Builder positive(boolean positive) {
            this.positive = positive;
            return this;
        }

        public Builder error(boolean error) {
            this.error = error;
            return this;
        }

        public Builder discoveredClue(JournalEntry clue) {
            this.discoveredClue = clue;
            return this;
        }

        public Builder showClueDialog(String title, String body, String style) {
            this.showClueDialog = true;
            this.dialogTitle = title;
            this.dialogBody = body;
            this.dialogStyle = style;
            return this;
        }

        public Builder requestKeypad(DoorObject door) {
            this.requestKeypad = true;
            this.targetDoor = door;
            return this;
        }

        public Builder advanceRoom(boolean advanceRoom) {
            this.advanceRoom = advanceRoom;
            return this;
        }

        public Builder triggerVictory(boolean triggerVictory) {
            this.triggerVictory = triggerVictory;
            return this;
        }

        public InteractionResult build() {
            return new InteractionResult(this);
        }
    }
}
