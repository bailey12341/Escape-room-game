package com.escaperoom.puzzles;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

/**
 * Self-contained verification suite checking 1,000 randomized runs for solvability and uniqueness.
 */
public class PuzzleVerificationTest {
    public static void main(String[] args) {
        AirportPuzzleGenerator generator = new AirportPuzzleGenerator();
        for (int seed = 0; seed < 1000; seed++) {
            AirportPuzzleConfig config = generator.generate(new Random(seed));
            verifyRoom1(config, seed);
            verifyRoom2(config, seed);
            verifyRoom3(config, seed);
        }
        System.out.println("PASS: Verified 1,000 randomized Small Airport puzzle runs (all 3 rooms solvable & consistent).");
    }

    private static void verifyRoom1(AirportPuzzleConfig cfg, int seed) {
        Set<String> cities = new HashSet<>();
        Set<String> suffixes = new HashSet<>();
        for (AirportPuzzleConfig.FlightRow row : cfg.getDepartureBoardFlights()) {
            if (!cities.add(row.getDestination())) {
                throw new AssertionError("Duplicate city at seed " + seed);
            }
            if (!suffixes.add(row.getLastTwoDigits())) {
                throw new AssertionError("Duplicate flight suffix at seed " + seed);
            }
        }
        String expected = cfg.getMemoPinPrefix() + cfg.getTargetFlight().getLastTwoDigits();
        if (expected.length() != 4 || !cfg.getRoom1SecurityKeypad().verify(expected)) {
            throw new AssertionError("Room 1 code mismatch at seed " + seed);
        }
        String memo = cfg.buildRoom1MemoText();
        String board = cfg.buildRoom1DepartureBoardText();
        if (!memo.contains(cfg.getTargetFlight().getDestination())
                || !memo.contains(cfg.getMemoPinPrefix())
                || !board.contains(cfg.getTargetFlight().getFlightNumber())) {
            throw new AssertionError("Room 1 clue text missing required data at seed " + seed);
        }
    }

    private static void verifyRoom2(AirportPuzzleConfig cfg, int seed) {
        LeverBankPuzzle puzzle = cfg.getRoom2LeverPuzzle();
        int solutionCount = 0;
        for (int mask = 0; mask < 16; mask++) {
            boolean[] candidate = new boolean[4];
            int upCount = 0;
            for (int i = 0; i < 4; i++) {
                candidate[i] = ((mask >> i) & 1) == 1;
                if (candidate[i]) {
                    upCount++;
                }
            }
            boolean matchesRules = (candidate[0] == puzzle.getTargetState(0))
                    && ((candidate[1] == candidate[0]) == puzzle.isSameAsPrevious(1))
                    && ((candidate[2] == candidate[1]) == puzzle.isSameAsPrevious(2))
                    && (upCount == puzzle.getTargetUpCount());
            if (matchesRules) {
                solutionCount++;
                if (!puzzle.isSolved(candidate)) {
                    throw new AssertionError("Rule-matching candidate did not solve LeverBankPuzzle at seed " + seed);
                }
            }
        }
        if (solutionCount != 1) {
            throw new AssertionError("Expected exactly 1 unique lever solution, got " + solutionCount + " at seed " + seed);
        }
        boolean[] initial = new boolean[4];
        for (int i = 0; i < 4; i++) {
            initial[i] = puzzle.getInitialState(i);
        }
        if (puzzle.isSolved(initial)) {
            throw new AssertionError("Room 2 started already solved at seed " + seed);
        }
    }

    private static void verifyRoom3(AirportPuzzleConfig cfg, int seed) {
        GateOverridePuzzle gatePuzzle = cfg.getRoom3GatePuzzle();
        String code = gatePuzzle.getExpectedOverrideCode();
        if (code.length() != 4) {
            throw new AssertionError("Room 3 override code length != 4 at seed " + seed);
        }
        int expectedChecksum = gatePuzzle.getGateNumber() * 3 + gatePuzzle.getSeatRow();
        String rebuilt = "" + gatePuzzle.getGateLetter() + gatePuzzle.getBoardingZone() + expectedChecksum;
        if (!gatePuzzle.verifyCode(rebuilt) || !gatePuzzle.verifyCode(rebuilt.toLowerCase())) {
            throw new AssertionError("Room 3 code validation failed at seed " + seed);
        }
        if (!cfg.getTargetFlight().getGate().equals(gatePuzzle.getGateCode())) {
            throw new AssertionError("Departure board gate does not match Room 3 gate at seed " + seed);
        }
    }
}
