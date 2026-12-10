package com.escaperoom.puzzles;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Generates controlled, guaranteed-solvable randomized puzzles for the Small Airport map.
 */
public class AirportPuzzleGenerator {
    private static final String[][] CITY_POOL = {
            {"SEATTLE", "SEA"},
            {"DENVER", "DEN"},
            {"BOSTON", "BOS"},
            {"PORTLAND", "PDX"},
            {"AUSTIN", "AUS"},
            {"CHICAGO", "ORD"},
            {"MIAMI", "MIA"},
            {"PHOENIX", "PHX"}
    };

    private static final String[] TIME_SLOTS = {"22:15", "22:40", "23:05", "23:30"};
    private static final String[] OTHER_STATUSES = {"ON TIME", "DELAYED", "GATE OPEN"};
    private static final char[] GATE_LETTERS = {'A', 'B', 'C', 'D'};
    private static final char[] SEAT_LETTERS = {'A', 'C', 'D', 'F'};
    private static final String[] RUNWAYS = {"09L", "27R", "14C", "32L"};

    public AirportPuzzleConfig generate() {
        return generate(new Random());
    }

    public AirportPuzzleConfig generate(Random rng) {
        // 1. Choose Room 3 gate / seat / zone early so Room 1 Departure Board matches Room 3 Gate!
        char gateLetter = GATE_LETTERS[rng.nextInt(GATE_LETTERS.length)];
        int gateNumber = 2 + rng.nextInt(8); // 2..9 -> ensures 2-digit checksum
        int boardingZone = 1 + rng.nextInt(5); // 1..5
        int seatRow = 10 + rng.nextInt(19); // 10..28 -> ensures 2-digit checksum (16..55)
        char seatLetter = SEAT_LETTERS[rng.nextInt(SEAT_LETTERS.length)];
        String runway = RUNWAYS[rng.nextInt(RUNWAYS.length)];
        String targetGate = "" + gateLetter + gateNumber;

        // 2. Pick 4 distinct cities and 4 distinct 2-digit flight suffixes
        List<String[]> cities = new ArrayList<>(Arrays.asList(CITY_POOL));
        Collections.shuffle(cities, rng);

        int targetIndex = rng.nextInt(4);
        Set<String> usedSuffixes = new HashSet<>();
        Set<String> usedGates = new HashSet<>();
        usedGates.add(targetGate);

        List<AirportPuzzleConfig.FlightRow> flights = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            String suffix;
            do {
                int s = 10 + rng.nextInt(89);
                suffix = String.format("%02d", s);
            } while (!usedSuffixes.add(suffix));

            int leadDigit = 1 + rng.nextInt(8);
            String flightNum = "AT-" + leadDigit + suffix;

            String gate;
            String status;
            if (i == targetIndex) {
                gate = targetGate;
                status = "BOARDING";
            } else {
                do {
                    char gl = GATE_LETTERS[rng.nextInt(GATE_LETTERS.length)];
                    int gn = 1 + rng.nextInt(9);
                    gate = "" + gl + gn;
                } while (!usedGates.add(gate));
                status = OTHER_STATUSES[rng.nextInt(OTHER_STATUSES.length)];
            }

            flights.add(new AirportPuzzleConfig.FlightRow(
                    flightNum,
                    suffix,
                    cities.get(i)[0],
                    cities.get(i)[1],
                    TIME_SLOTS[i],
                    gate,
                    status));
        }

        String memoPinPrefix = String.format("%02d", 12 + rng.nextInt(87));
        String room1Code = memoPinPrefix + flights.get(targetIndex).getLastTwoDigits();
        KeypadPuzzle room1Keypad = new KeypadPuzzle(room1Code);

        // 3. Generate Room 2 Lever Bank target (1..3 UP) & non-matching initial state
        boolean[] targetLevers = new boolean[4];
        int upCount;
        do {
            upCount = 0;
            for (int i = 0; i < 4; i++) {
                targetLevers[i] = rng.nextBoolean();
                if (targetLevers[i]) {
                    upCount++;
                }
            }
        } while (upCount == 0 || upCount == 4);

        boolean[] initialLevers = new boolean[4];
        int differences;
        do {
            differences = 0;
            for (int i = 0; i < 4; i++) {
                initialLevers[i] = rng.nextBoolean();
                if (initialLevers[i] != targetLevers[i]) {
                    differences++;
                }
            }
        } while (differences < 2);

        LeverBankPuzzle room2Puzzle = new LeverBankPuzzle(targetLevers, initialLevers);

        // 4. Room 3 Gate Override Puzzle
        GateOverridePuzzle room3Puzzle = new GateOverridePuzzle(
                gateLetter,
                gateNumber,
                boardingZone,
                seatRow,
                seatLetter,
                runway);

        return new AirportPuzzleConfig(
                "J. Vance",
                memoPinPrefix,
                flights,
                targetIndex,
                room1Keypad,
                room2Puzzle,
                room3Puzzle);
    }
}
