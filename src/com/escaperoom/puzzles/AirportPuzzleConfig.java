package com.escaperoom.puzzles;

import java.util.Collections;
import java.util.List;

/**
 * Complete randomized puzzle state for a single Small Airport run.
 * All room clue text is derived directly from this object so clues and answers always match.
 */
public class AirportPuzzleConfig {
    public static class FlightRow {
        private final String flightNumber;
        private final String lastTwoDigits;
        private final String destination;
        private final String airportCode;
        private final String departureTime;
        private final String gate;
        private final String status;

        public FlightRow(
                String flightNumber,
                String lastTwoDigits,
                String destination,
                String airportCode,
                String departureTime,
                String gate,
                String status) {
            this.flightNumber = flightNumber;
            this.lastTwoDigits = lastTwoDigits;
            this.destination = destination;
            this.airportCode = airportCode;
            this.departureTime = departureTime;
            this.gate = gate;
            this.status = status;
        }

        public String getFlightNumber() {
            return flightNumber;
        }

        public String getLastTwoDigits() {
            return lastTwoDigits;
        }

        public String getDestination() {
            return destination;
        }

        public String getAirportCode() {
            return airportCode;
        }

        public String getDepartureTime() {
            return departureTime;
        }

        public String getGate() {
            return gate;
        }

        public String getStatus() {
            return status;
        }
    }

    private final String passengerName;
    private final String memoPinPrefix;
    private final List<FlightRow> departureBoardFlights;
    private final int targetFlightIndex;
    private final KeypadPuzzle room1SecurityKeypad;
    private final LeverBankPuzzle room2LeverPuzzle;
    private final GateOverridePuzzle room3GatePuzzle;

    public AirportPuzzleConfig(
            String passengerName,
            String memoPinPrefix,
            List<FlightRow> departureBoardFlights,
            int targetFlightIndex,
            KeypadPuzzle room1SecurityKeypad,
            LeverBankPuzzle room2LeverPuzzle,
            GateOverridePuzzle room3GatePuzzle) {
        this.passengerName = passengerName;
        this.memoPinPrefix = memoPinPrefix;
        this.departureBoardFlights = Collections.unmodifiableList(departureBoardFlights);
        this.targetFlightIndex = targetFlightIndex;
        this.room1SecurityKeypad = room1SecurityKeypad;
        this.room2LeverPuzzle = room2LeverPuzzle;
        this.room3GatePuzzle = room3GatePuzzle;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public String getMemoPinPrefix() {
        return memoPinPrefix;
    }

    public List<FlightRow> getDepartureBoardFlights() {
        return departureBoardFlights;
    }

    public FlightRow getTargetFlight() {
        return departureBoardFlights.get(targetFlightIndex);
    }

    public KeypadPuzzle getRoom1SecurityKeypad() {
        return room1SecurityKeypad;
    }

    public LeverBankPuzzle getRoom2LeverPuzzle() {
        return room2LeverPuzzle;
    }

    public GateOverridePuzzle getRoom3GatePuzzle() {
        return room3GatePuzzle;
    }

    // --- Dynamic Clue Text Builders (strictly tied to puzzle state) ---

    public String buildRoom1MemoText() {
        FlightRow target = getTargetFlight();
        return "AIRPORT CHECK-IN MEMO (DROPPED)\n"
                + "----------------------------------------\n"
                + "Passenger:       " + passengerName + "\n"
                + "Destination:     " + target.getDestination() + " (" + target.getAirportCode() + ")\n"
                + "Assigned Seat:   " + room3GatePuzzle.getSeatDisplay() + "\n"
                + "Bag Tag Pin:     " + memoPinPrefix + "\n\n"
                + "Reminder to self:\n"
                + "My Bag Tag Pin (" + memoPinPrefix + ") is only the FIRST HALF\n"
                + "of the 4-digit Security Checkpoint Code.\n"
                + "Check the Check-In Desk Terminal for the rule\n"
                + "and look up our flight on the Departure Board!";
    }

    public String buildRoom1DeskTerminalText() {
        return "SELF-CHECK-IN DESK TERMINAL\n"
                + "----------------------------------------\n"
                + "PASSENGER SECURITY CODE PROTOCOL:\n\n"
                + "To pass through the Security Checkpoint Door,\n"
                + "enter your 4-digit Checkpoint Code:\n\n"
                + "  [2-digit Bag Tag Pin from Check-In Memo]\n"
                + "        + [Last 2 digits of your Flight #]\n\n"
                + "Example:\n"
                + "  Bag Tag Pin = 14, Flight AT-592  -->  1492\n\n"
                + "Find your destination on the north-wall\n"
                + "Departure Board to get your Flight #.";
    }

    public String buildRoom1DepartureBoardText() {
        StringBuilder sb = new StringBuilder();
        sb.append("TERMINAL A — LIVE DEPARTURE BOARD\n");
        sb.append("====================================================\n");
        sb.append(String.format("%-9s %-12s %-8s %-6s %-10s%n",
                "FLIGHT", "DESTINATION", "DEPARTS", "GATE", "STATUS"));
        sb.append("----------------------------------------------------\n");
        for (FlightRow row : departureBoardFlights) {
            sb.append(String.format("%-9s %-12s %-8s %-6s %-10s%n",
                    row.getFlightNumber(),
                    row.getDestination(),
                    row.getDepartureTime(),
                    row.getGate(),
                    row.getStatus()));
        }
        sb.append("====================================================\n");
        sb.append("Passengers: Proceed to Security Checkpoint (East Door).");
        return sb.toString();
    }

    public String buildRoom1BaggageReceiptText() {
        FlightRow target = getTargetFlight();
        return "BAGGAGE SCALE TAG RECEIPT\n"
                + "----------------------------------------\n"
                + "Carrier:     AirTerminal Regional\n"
                + "Surname:     Vance\n"
                + "Routing:     HUB  -->  " + target.getAirportCode() + "\n"
                + "Weight:      18.4 kg  (APPROVED)\n"
                + "Tag Prefix:  " + memoPinPrefix + "-XXXX";
    }

    public String buildRoom2ShiftNoteText() {
        String leverAStr = room2LeverPuzzle.getTargetState(0) ? "UP" : "DOWN";
        String leverBRel = room2LeverPuzzle.isSameAsPrevious(1)
                ? "THE SAME POSITION AS Lever A"
                : "OPPOSITE TO Lever A";

        return "SECURITY & BAGGAGE SHIFT NOTE\n"
                + "----------------------------------------\n"
                + "Night Screening Calibration (Technician Log):\n\n"
                + "1) Main Belt Power (Lever A):\n"
                + "   Must be set to:  " + leverAStr + "\n\n"
                + "2) Baggage Diverter (Lever B):\n"
                + "   Must be set to:  " + leverBRel + "\n\n"
                + "Check the Baggage Routing Chart near the\n"
                + "conveyor belt and the Wall Status Panel\n"
                + "before unlocking the Concourse Gate Door.";
    }

    public String buildRoom2RoutingChartText() {
        String leverCRel = room2LeverPuzzle.isSameAsPrevious(2)
                ? "THE SAME POSITION AS Lever B"
                : "OPPOSITE TO Lever B";

        return "BAGGAGE ROUTING & MOTOR CHART\n"
                + "----------------------------------------\n"
                + "Conveyor Interlock Specification:\n\n"
                + "3) X-Ray Scanner Motor (Lever C):\n"
                + "   Must be set to:  " + leverCRel + "\n\n"
                + "4) Aux Gate Relay (Lever D):\n"
                + "   Does not have a fixed direction of its own.\n"
                + "   Set Lever D so the total count of UP levers\n"
                + "   matches the Wall Status Indicator Panel!";
    }

    public String buildRoom2StatusPanelRuleText() {
        int requiredUp = room2LeverPuzzle.getTargetUpCount();
        return "WALL STATUS INDICATOR PANEL (RULE)\n"
                + "----------------------------------------\n"
                + "MAG-LOCK POWER BALANCE RULE:\n"
                + "  Required UP Levers:  EXACTLY " + requiredUp + " of 4\n"
                + "  (Plus Levers A-C aligned per Shift & Routing logs)\n\n"
                + "Inspect the Wall Status Indicator Panel in the room\n"
                + "at any time to view live UP/DOWN lever telemetry.";
    }

    public String buildRoom2StatusPanelText(boolean[] currentStates) {
        int requiredUp = room2LeverPuzzle.getTargetUpCount();
        int currentUp = 0;
        for (boolean s : currentStates) {
            if (s) {
                currentUp++;
            }
        }
        boolean solved = room2LeverPuzzle.isSolved(currentStates);

        return "WALL STATUS INDICATOR PANEL\n"
                + "----------------------------------------\n"
                + "MAG-LOCK POWER BALANCE RULE:\n"
                + "  Required UP Levers:  EXACTLY " + requiredUp + " of 4\n"
                + "  (Plus Levers A-C aligned per Shift & Routing logs)\n\n"
                + "LIVE TELEMETRY:\n"
                + "  Lever A (Main Belt):     " + (currentStates[0] ? "UP" : "DOWN") + "\n"
                + "  Lever B (Diverter):      " + (currentStates[1] ? "UP" : "DOWN") + "\n"
                + "  Lever C (X-Ray Motor):   " + (currentStates[2] ? "UP" : "DOWN") + "\n"
                + "  Lever D (Aux Relay):     " + (currentStates[3] ? "UP" : "DOWN") + "\n\n"
                + "  Current UP Count:  " + currentUp + " / " + requiredUp + "\n"
                + "  Concourse Door:    " + (solved ? "MAG-LOCK RELEASED (OPEN)" : "LOCKED");
    }

    public String buildRoom3GateSignText() {
        FlightRow target = getTargetFlight();
        return "BOARDING GATE SIGN — " + room3GatePuzzle.getGateCode() + "\n"
                + "========================================\n"
                + "FLIGHT:       " + target.getFlightNumber() + "\n"
                + "DESTINATION:  " + target.getDestination() + " (" + target.getAirportCode() + ")\n"
                + "RUNWAY:       " + room3GatePuzzle.getRunway() + "\n"
                + "STATUS:       FINAL CALL — BOARDING NOW\n"
                + "========================================\n"
                + "JETWAY ACCESS PROTOCOL:\n"
                + "1) Flip the Podium Override Switch to ARMED.\n"
                + "2) Enter the 4-character Gate Override Code\n"
                + "   at the Jetway Door Keypad.";
    }

    public String buildRoom3BoardingPassText() {
        FlightRow target = getTargetFlight();
        return "BOARDING PASS — AIRTERMINAL REGIONAL\n"
                + "----------------------------------------\n"
                + "Passenger:      " + passengerName + "\n"
                + "Flight:         " + target.getFlightNumber() + "\n"
                + "To:             " + target.getDestination() + " (" + target.getAirportCode() + ")\n"
                + "Gate:           " + room3GatePuzzle.getGateCode() + "\n"
                + "Boarding Zone:  " + room3GatePuzzle.getBoardingZone() + "\n"
                + "Seat:           " + room3GatePuzzle.getSeatDisplay() + "\n"
                + "----------------------------------------\n"
                + "Keep pass handy for Jetway Gate Override.";
    }

    public String buildRoom3RiddleLogText() {
        return "GATE AGENT OVERRIDE RIDDLE LOG\n"
                + "----------------------------------------\n"
                + "4-Character Jetway Code ([Letter][3 Digits]):\n\n"
                + "  1st Char (Letter):\n"
                + "    The Gate Letter shown on the Wall Gate Sign.\n\n"
                + "  2nd Char (Digit):\n"
                + "    Your Boarding Zone from the Boarding Pass.\n\n"
                + "  3rd & 4th Chars (2 Digits):\n"
                + "    Multiply the Gate Number by 3,\n"
                + "    then ADD your Seat Row number (digits only).\n\n"
                + "Worked Example:\n"
                + "  Gate Z4, Zone 2, Seat 15C\n"
                + "  --> 4 x 3 + 15 = 27  -->  Code: Z227";
    }
}
