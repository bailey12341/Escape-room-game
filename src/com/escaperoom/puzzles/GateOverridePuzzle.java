package com.escaperoom.puzzles;

/**
 * Final boarding-gate puzzle combining a physical override switch and a 4-character gate code.
 */
public class GateOverridePuzzle {
    private final char gateLetter;
    private final int gateNumber;
    private final int boardingZone;
    private final int seatRow;
    private final char seatLetter;
    private final String runway;
    private final KeypadPuzzle keypadPuzzle;

    public GateOverridePuzzle(
            char gateLetter,
            int gateNumber,
            int boardingZone,
            int seatRow,
            char seatLetter,
            String runway) {
        this.gateLetter = Character.toUpperCase(gateLetter);
        this.gateNumber = gateNumber;
        this.boardingZone = boardingZone;
        this.seatRow = seatRow;
        this.seatLetter = Character.toUpperCase(seatLetter);
        this.runway = runway;

        int checksum = (this.gateNumber * 3) + this.seatRow;
        String code = String.format("%c%d%02d", this.gateLetter, this.boardingZone, checksum);
        this.keypadPuzzle = new KeypadPuzzle(code);
    }

    public char getGateLetter() {
        return gateLetter;
    }

    public int getGateNumber() {
        return gateNumber;
    }

    public String getGateCode() {
        return "" + gateLetter + gateNumber;
    }

    public int getBoardingZone() {
        return boardingZone;
    }

    public int getSeatRow() {
        return seatRow;
    }

    public char getSeatLetter() {
        return seatLetter;
    }

    public String getSeatDisplay() {
        return "" + seatRow + seatLetter;
    }

    public String getRunway() {
        return runway;
    }

    public int getChecksum() {
        return (gateNumber * 3) + seatRow;
    }

    public String getExpectedOverrideCode() {
        return keypadPuzzle.getExpectedCode();
    }

    public boolean verifyCode(String attempt) {
        return keypadPuzzle.verify(attempt);
    }
}
