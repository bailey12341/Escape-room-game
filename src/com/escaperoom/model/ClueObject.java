package com.escaperoom.model;

import java.awt.Rectangle;
import java.util.function.Function;

/**
 * A readable note, wall sign, departure board, monitor, or window view.
 * Optionally generates dynamic text from current GameState (e.g., live status panels).
 */
public class ClueObject extends InteractiveObject {
    private final JournalEntry journalEntry;
    private final String actionVerb;
    private final String dialogStyle;
    private final boolean countInJournal;
    private final Function<GameState, String> dynamicBodySupplier;

    public ClueObject(
            String id,
            String name,
            Rectangle bounds,
            String visualKind,
            String actionVerb,
            String dialogStyle,
            JournalEntry journalEntry,
            boolean countInJournal) {
        this(id, name, bounds, visualKind, actionVerb, dialogStyle, journalEntry, countInJournal, null);
    }

    public ClueObject(
            String id,
            String name,
            Rectangle bounds,
            String visualKind,
            String actionVerb,
            String dialogStyle,
            JournalEntry journalEntry,
            boolean countInJournal,
            Function<GameState, String> dynamicBodySupplier) {
        super(id, name, bounds, visualKind);
        this.actionVerb = actionVerb;
        this.dialogStyle = dialogStyle;
        this.journalEntry = journalEntry;
        this.countInJournal = countInJournal;
        this.dynamicBodySupplier = dynamicBodySupplier;
    }

    public JournalEntry getJournalEntry() {
        return journalEntry;
    }

    public boolean countsInJournal() {
        return countInJournal;
    }

    @Override
    public String getPromptLabel() {
        return actionVerb + " " + getName();
    }

    @Override
    public InteractionResult interact(GameState state) {
        boolean firstTime = !isDiscovered();
        setDiscovered(true);

        String body = dynamicBodySupplier != null
                ? dynamicBodySupplier.apply(state)
                : journalEntry.getBody();

        String status = firstTime && countInJournal
                ? "Clue added to Journal: " + journalEntry.getTitle()
                : "Inspected: " + getName();

        InteractionResult.Builder builder = InteractionResult.builder(status)
                .positive(firstTime && countInJournal)
                .showClueDialog(journalEntry.getTitle(), body, dialogStyle);

        if (countInJournal) {
            builder.discoveredClue(journalEntry);
        }

        return builder.build();
    }
}
