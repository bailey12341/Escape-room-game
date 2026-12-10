package com.escaperoom.puzzles;

import java.util.Arrays;

/**
 * Validates a bank of mechanical UP/DOWN levers against a target combination.
 */
public class LeverBankPuzzle {
    private final boolean[] targetStates;
    private final boolean[] initialStates;

    public LeverBankPuzzle(boolean[] targetStates, boolean[] initialStates) {
        this.targetStates = Arrays.copyOf(targetStates, targetStates.length);
        this.initialStates = Arrays.copyOf(initialStates, initialStates.length);
    }

    public int getLeverCount() {
        return targetStates.length;
    }

    public boolean getTargetState(int index) {
        return targetStates[index];
    }

    public boolean getInitialState(int index) {
        return initialStates[index];
    }

    public int getTargetUpCount() {
        int count = 0;
        for (boolean state : targetStates) {
            if (state) {
                count++;
            }
        }
        return count;
    }

    public boolean isSameAsPrevious(int index) {
        if (index <= 0 || index >= targetStates.length) {
            throw new IllegalArgumentException("Index must be between 1 and " + (targetStates.length - 1));
        }
        return targetStates[index] == targetStates[index - 1];
    }

    public boolean isSolved(boolean[] currentStates) {
        if (currentStates == null || currentStates.length != targetStates.length) {
            return false;
        }
        return Arrays.equals(targetStates, currentStates);
    }
}
