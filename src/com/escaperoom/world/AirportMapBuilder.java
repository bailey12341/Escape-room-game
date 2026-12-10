package com.escaperoom.world;

import com.escaperoom.model.ClueObject;
import com.escaperoom.model.DoorObject;
import com.escaperoom.model.GameState;
import com.escaperoom.model.InteractionResult;
import com.escaperoom.model.JournalEntry;
import com.escaperoom.model.LeverObject;
import com.escaperoom.model.PropObstacle;
import com.escaperoom.model.Room;
import com.escaperoom.model.RoomTheme;
import com.escaperoom.model.SwitchObject;
import com.escaperoom.puzzles.AirportPuzzleConfig;
import com.escaperoom.puzzles.AirportPuzzleGenerator;
import com.escaperoom.puzzles.GateOverridePuzzle;
import com.escaperoom.puzzles.LeverBankPuzzle;

import java.awt.Color;
import java.awt.Rectangle;
import java.util.Arrays;
import java.util.List;

/**
 * Builds the 3-room Small Airport map with freshly randomized, verified puzzles.
 */
public class AirportMapBuilder implements MapDefinition {
    public static final int ROOM_WIDTH = 820;
    public static final int ROOM_HEIGHT = 600;
    public static final int WALL_THICKNESS = 28;

    private final AirportPuzzleGenerator puzzleGenerator = new AirportPuzzleGenerator();

    @Override
    public String getId() {
        return "small_airport";
    }

    @Override
    public String getTitle() {
        return "Small Airport";
    }

    @Override
    public int getRoomCount() {
        return 3;
    }

    @Override
    public GameState createNewRun() {
        AirportPuzzleConfig config = puzzleGenerator.generate();

        Room room1 = buildRoom1(config);
        Room room2 = buildRoom2(config);
        Room room3 = buildRoom3(config);

        GameState state = new GameState(getId(), getTitle(), Arrays.asList(room1, room2, room3));
        state.setEscapeFlightSummary(config.getTargetFlight().getFlightNumber());
        state.setEscapeGateSummary(config.getRoom3GatePuzzle().getGateCode());
        state.setEscapeDestination(
                config.getTargetFlight().getDestination() + " (" + config.getTargetFlight().getAirportCode() + ")");
        return state;
    }

    private Room buildRoom1(AirportPuzzleConfig cfg) {
        RoomTheme theme = new RoomTheme(
                new Color(231, 236, 242), // cool terminal limestone floor
                new Color(210, 219, 229), // tile grid
                new Color(30, 41, 59),    // slate navy walls
                new Color(71, 85, 105),   // brushed steel trim
                new Color(14, 116, 144),  // terminal teal carpet
                new Color(56, 189, 248)); // cyan highlight

        Room room = new Room(
                1,
                "Check-In Lobby",
                "Airport Entrance & Check-In",
                ROOM_WIDTH,
                ROOM_HEIGHT,
                WALL_THICKNESS,
                88,
                466,
                theme);

        // Floor carpet runner toward Security Door
        room.addProp(new PropObstacle(new Rectangle(60, 255, 708, 90), false, "carpet_runner", "Terminal Walkway"));

        // Solid terminal furniture
        room.addProp(new PropObstacle(new Rectangle(140, 118, 320, 52), true, "desk", "Check-In Counter"));
        room.addProp(new PropObstacle(new Rectangle(470, 128, 60, 42), true, "scale", "Luggage Scale"));
        room.addProp(new PropObstacle(new Rectangle(215, 238, 195, 14), true, "stanchion", "Queue Stanchion"));
        room.addProp(new PropObstacle(new Rectangle(560, 410, 16, 120), true, "stanchion", "Security Stanchion"));
        room.addProp(new PropObstacle(new Rectangle(235, 378, 190, 34), true, "bench", "Waiting Bench A"));
        room.addProp(new PropObstacle(new Rectangle(235, 474, 190, 34), true, "bench", "Waiting Bench B"));
        room.addProp(new PropObstacle(new Rectangle(40, 40, 40, 40), true, "planter", "Lobby Planter"));
        room.addProp(new PropObstacle(new Rectangle(740, 40, 40, 40), true, "planter", "Lobby Planter"));
        room.addProp(new PropObstacle(new Rectangle(740, 520, 40, 40), true, "planter", "Lobby Planter"));

        // Interactable 1: Main Entrance Doors (flavor / orientation)
        JournalEntry entranceNote = new JournalEntry(
                "r1_entrance",
                1,
                "OBSERVATION",
                "Main Entrance Doors",
                "Automatic glass entrance doors are locked from the outside for late-night terminal hours.\n"
                        + "Your only way out is through the Security Checkpoint to catch your flight.");
        room.addInteractable(new ClueObject(
                "r1_entrance_door",
                "Main Entrance Doors",
                new Rectangle(62, 534, 116, 38),
                "ENTRANCE_DOORS",
                "Inspect",
                "PLAQUE",
                entranceNote,
                false));

        // Interactable 2: Dropped Check-In Memo
        JournalEntry memoEntry = new JournalEntry(
                "r1_memo",
                1,
                "MEMO",
                "Dropped Check-In Memo",
                cfg.buildRoom1MemoText());
        room.addInteractable(new ClueObject(
                "r1_dropped_memo",
                "Dropped Check-In Memo",
                new Rectangle(312, 430, 34, 28),
                "PAPER",
                "Read",
                "PAPER",
                memoEntry,
                true));

        // Interactable 3: Check-In Desk Terminal
        JournalEntry terminalEntry = new JournalEntry(
                "r1_terminal",
                1,
                "TERMINAL",
                "Check-In Desk Terminal",
                cfg.buildRoom1DeskTerminalText());
        room.addInteractable(new ClueObject(
                "r1_desk_terminal",
                "Check-In Desk Terminal",
                new Rectangle(265, 124, 62, 42),
                "MONITOR",
                "Check",
                "MONITOR",
                terminalEntry,
                true));

        // Interactable 4: Baggage Scale Tag Receipt
        JournalEntry receiptEntry = new JournalEntry(
                "r1_receipt",
                1,
                "TAG",
                "Baggage Scale Tag Receipt",
                cfg.buildRoom1BaggageReceiptText());
        room.addInteractable(new ClueObject(
                "r1_scale_receipt",
                "Baggage Scale Receipt",
                new Rectangle(478, 130, 46, 38),
                "PAPER",
                "Read",
                "PAPER",
                receiptEntry,
                true));

        // Interactable 5: Wall Departure Board
        JournalEntry boardEntry = new JournalEntry(
                "r1_departure_board",
                1,
                "BOARD",
                "Wall Departure Board",
                cfg.buildRoom1DepartureBoardText());
        room.addInteractable(new ClueObject(
                "r1_wall_board",
                "Departure Board",
                new Rectangle(495, 28, 225, 44),
                "LED_BOARD",
                "Inspect",
                "LED_BOARD",
                boardEntry,
                true));

        // Interactable 6: Security Checkpoint Door (East Exit)
        DoorObject securityDoor = new DoorObject(
                "r1_security_door",
                "Security Checkpoint Door",
                new Rectangle(768, 250, 28, 100),
                true,
                true,
                false,
                "Security Checkpoint Keypad",
                "Enter your 4-digit Checkpoint Code (Bag Tag Pin + Flight # last 2 digits):",
                "The Security Checkpoint Door is locked. Enter the 4-digit Checkpoint Code.",
                null,
                attempt -> cfg.getRoom1SecurityKeypad().verify(attempt));
        room.addInteractable(securityDoor);

        return room;
    }

    private Room buildRoom2(AirportPuzzleConfig cfg) {
        RoomTheme theme = new RoomTheme(
                new Color(218, 224, 230), // industrial concrete floor
                new Color(196, 204, 214), // floor seams
                new Color(39, 48, 63),    // security slate walls
                new Color(100, 116, 139), // steel trim
                new Color(245, 158, 11),  // caution amber accent
                new Color(251, 191, 36)); // amber highlight

        Room room = new Room(
                2,
                "Security & Baggage Hall",
                "Baggage Screening & Belt Control",
                ROOM_WIDTH,
                ROOM_HEIGHT,
                WALL_THICKNESS,
                62,
                286,
                theme);

        // Metal detector archway posts (walkable gap between y=246..354)
        room.addProp(new PropObstacle(new Rectangle(112, 220, 22, 24), true, "metal_detector_post", "Detector Post"));
        room.addProp(new PropObstacle(new Rectangle(112, 356, 22, 24), true, "metal_detector_post", "Detector Post"));
        room.addProp(new PropObstacle(new Rectangle(116, 244, 14, 112), false, "metal_detector_lane", "Walk-Through Scanner"));

        // Hazard zone + Conveyor belt + X-ray tunnel
        room.addProp(new PropObstacle(new Rectangle(245, 222, 370, 96), false, "hazard_zone", "Conveyor Safety Zone"));
        room.addProp(new PropObstacle(new Rectangle(260, 240, 340, 60), true, "conveyor", "Baggage Conveyor Belt"));

        // Security podium & baggage sorting rack
        room.addProp(new PropObstacle(new Rectangle(185, 430, 145, 56), true, "desk", "Security Officer Podium"));
        room.addProp(new PropObstacle(new Rectangle(545, 430, 160, 52), true, "rack", "Baggage Sorting Rack"));

        // Lever console backdrop (non-solid strip behind levers)
        room.addProp(new PropObstacle(new Rectangle(228, 108, 405, 60), false, "lever_console", "Power Control Console"));

        // Interactable 1: Wall Status Indicator Panel (live telemetry + Power Balance Rule)
        JournalEntry statusEntry = new JournalEntry(
                "r2_status_panel",
                2,
                "PANEL",
                "Wall Status Indicator Panel",
                cfg.buildRoom2StatusPanelRuleText());
        room.addInteractable(new ClueObject(
                "r2_status_panel_obj",
                "Wall Status Indicator Panel",
                new Rectangle(290, 28, 240, 44),
                "STATUS_PANEL",
                "Inspect",
                "LED_BOARD",
                statusEntry,
                true,
                state -> cfg.buildRoom2StatusPanelText(extractCurrentLeverStates(state.getCurrentRoom()))));

        // Interactable 2: Maintenance Shift Note (on Security Podium)
        JournalEntry shiftEntry = new JournalEntry(
                "r2_shift_note",
                2,
                "LOG",
                "Maintenance Shift Note",
                cfg.buildRoom2ShiftNoteText());
        room.addInteractable(new ClueObject(
                "r2_shift_note_obj",
                "Maintenance Shift Note",
                new Rectangle(232, 436, 52, 44),
                "CLIPBOARD",
                "Read",
                "PAPER",
                shiftEntry,
                true));

        // Interactable 3: Baggage Routing Chart (on Baggage Sorting Rack)
        JournalEntry routingEntry = new JournalEntry(
                "r2_routing_chart",
                2,
                "CHART",
                "Baggage Routing Chart",
                cfg.buildRoom2RoutingChartText());
        room.addInteractable(new ClueObject(
                "r2_routing_chart_obj",
                "Baggage Routing Chart",
                new Rectangle(600, 436, 54, 42),
                "CLIPBOARD",
                "Read",
                "PAPER",
                routingEntry,
                true));

        // Interactable 4: X-Ray Monitor (atmosphere & helpful reminder)
        JournalEntry xrayEntry = new JournalEntry(
                "r2_xray_monitor",
                2,
                "SCAN",
                "X-Ray Screening Monitor",
                "X-RAY SCANNER FEED — BELT #2\n"
                        + "----------------------------------------\n"
                        + "Last Bag Scanned: Carry-on Suitcase\n"
                        + "Contents Detected: Keys, Headphones, Travel Mug.\n"
                        + "Status: CLEARED.\n\n"
                        + "Note: Check the Shift Note, Routing Chart, and Wall\n"
                        + "Status Panel to align Levers A–D and release the\n"
                        + "Concourse Gate Door mag-lock.");
        room.addInteractable(new ClueObject(
                "r2_xray_obj",
                "X-Ray Monitor",
                new Rectangle(395, 244, 68, 52),
                "MONITOR",
                "View",
                "MONITOR",
                xrayEntry,
                false));

        // Interactables 5-8: 4 Mechanical Belt / Power Levers
        LeverBankPuzzle leverPuzzle = cfg.getRoom2LeverPuzzle();
        String[] leverNames = {
                "Belt Lever A (Main Power)",
                "Belt Lever B (Diverter)",
                "Belt Lever C (X-Ray Motor)",
                "Belt Lever D (Aux Relay)"
        };
        String[] letters = {"A", "B", "C", "D"};
        int[] leverX = {246, 351, 456, 561};

        for (int i = 0; i < 4; i++) {
            final int idx = i;
            LeverObject lever = new LeverObject(
                    "r2_lever_" + letters[i],
                    leverNames[i],
                    new Rectangle(leverX[i], 112, 48, 52),
                    idx,
                    letters[i],
                    leverPuzzle.getInitialState(i),
                    state -> handleLeverToggle(state, cfg, letters[idx]));
            room.addInteractable(lever);
        }

        // Interactable 9: Concourse Gate Door (East Exit)
        DoorObject concourseDoor = new DoorObject(
                "r2_concourse_door",
                "Concourse Gate Door",
                new Rectangle(768, 250, 28, 100),
                true,
                false,
                false,
                "",
                "",
                "Concourse Gate mag-lock engaged! Align all 4 belt levers using the Shift Note, Routing Chart, and Wall Status Panel.",
                null,
                null);
        room.addInteractable(concourseDoor);

        return room;
    }

    private InteractionResult handleLeverToggle(GameState state, AirportPuzzleConfig cfg, String letter) {
        Room room = state.getCurrentRoom();
        boolean[] current = extractCurrentLeverStates(room);
        boolean solved = cfg.getRoom2LeverPuzzle().isSolved(current);

        DoorObject door = room.getExitDoor();
        door.setLocked(!solved);

        if (solved) {
            return InteractionResult.builder(
                    "Lever " + letter + " aligned! All 4 belt systems match — Concourse Gate Door mag-lock RELEASED!")
                    .positive(true)
                    .build();
        }

        LeverObject toggled = null;
        for (LeverObject l : room.getLevers()) {
            if (l.getCodeLetter().equals(letter)) {
                toggled = l;
                break;
            }
        }
        String pos = toggled != null ? toggled.getStateLabel() : "";
        return InteractionResult.builder("Lever " + letter + " flipped to " + pos + ". (Concourse Gate still locked)")
                .positive(false)
                .build();
    }

    private boolean[] extractCurrentLeverStates(Room room) {
        List<LeverObject> levers = room.getLevers();
        boolean[] arr = new boolean[levers.size()];
        for (int i = 0; i < levers.size(); i++) {
            arr[i] = levers.get(i).isUp();
        }
        return arr;
    }

    private Room buildRoom3(AirportPuzzleConfig cfg) {
        RoomTheme theme = new RoomTheme(
                new Color(224, 231, 240), // lounge terrazzo
                new Color(200, 210, 224), // subtle grid
                new Color(23, 37, 84),    // aviation deep navy walls
                new Color(217, 119, 6),   // warm boarding gold trim
                new Color(30, 58, 138),   // boarding lane navy carpet
                new Color(250, 204, 21)); // gold highlight

        Room room = new Room(
                3,
                "Boarding Gate & Jetway",
                "Final Boarding & Jetway Override",
                ROOM_WIDTH,
                ROOM_HEIGHT,
                WALL_THICKNESS,
                62,
                286,
                theme);

        // Boarding lane carpet runner
        room.addProp(new PropObstacle(new Rectangle(60, 255, 708, 90), false, "carpet_runner", "Boarding Lane"));

        // Gate Agent Podium & Lounge seating
        room.addProp(new PropObstacle(new Rectangle(505, 136, 130, 56), true, "desk", "Gate Agent Podium"));
        room.addProp(new PropObstacle(new Rectangle(130, 405, 225, 36), true, "bench", "Gate Seating Row 1"));
        room.addProp(new PropObstacle(new Rectangle(130, 492, 225, 36), true, "bench", "Gate Seating Row 2"));
        room.addProp(new PropObstacle(new Rectangle(470, 392, 190, 14), true, "stanchion", "Priority Boarding Belt"));
        room.addProp(new PropObstacle(new Rectangle(42, 42, 34, 34), true, "planter", "Gate Planter"));
        room.addProp(new PropObstacle(new Rectangle(744, 42, 34, 34), true, "planter", "Gate Planter"));
        room.addProp(new PropObstacle(new Rectangle(744, 524, 34, 34), true, "planter", "Gate Planter"));

        // Interactable 1: Wall Gate Sign
        JournalEntry gateSignEntry = new JournalEntry(
                "r3_gate_sign",
                3,
                "SIGN",
                "Wall Gate Sign (" + cfg.getRoom3GatePuzzle().getGateCode() + ")",
                cfg.buildRoom3GateSignText());
        room.addInteractable(new ClueObject(
                "r3_gate_sign_obj",
                "Wall Gate Sign",
                new Rectangle(86, 28, 165, 44),
                "LED_BOARD",
                "Read",
                "LED_BOARD",
                gateSignEntry,
                true));

        // Interactable 2: Panoramic Tarmac Window with 2D Airplane
        GateOverridePuzzle gatePuzzle = cfg.getRoom3GatePuzzle();
        JournalEntry windowEntry = new JournalEntry(
                "r3_window",
                3,
                "VIEW",
                "Panoramic Tarmac Window",
                "AIRCRAFT APRON — RUNWAY " + gatePuzzle.getRunway() + "\n"
                        + "----------------------------------------\n"
                        + "Through the terminal glass, your twin-engine regional\n"
                        + "jet (" + cfg.getTargetFlight().getFlightNumber() + " to "
                        + cfg.getTargetFlight().getDestination() + ") sits fueled and ready!\n"
                        + "Jetway bridge is aligned at Gate " + gatePuzzle.getGateCode() + ".");
        room.addInteractable(new ClueObject(
                "r3_tarmac_window",
                "Tarmac Window (Airplane)",
                new Rectangle(270, 28, 340, 44),
                "WINDOW_PLANE",
                "Look Out",
                "PLAQUE",
                windowEntry,
                false));

        // Interactable 3: Lost Boarding Pass
        JournalEntry passEntry = new JournalEntry(
                "r3_boarding_pass",
                3,
                "PASS",
                "Dropped Boarding Pass",
                cfg.buildRoom3BoardingPassText());
        room.addInteractable(new ClueObject(
                "r3_boarding_pass_obj",
                "Dropped Boarding Pass",
                new Rectangle(225, 452, 42, 26),
                "TICKET",
                "Inspect",
                "PAPER",
                passEntry,
                true));

        // Interactable 4: Gate Agent Riddle Log (on Gate Podium)
        JournalEntry riddleEntry = new JournalEntry(
                "r3_riddle_log",
                3,
                "RIDDLE",
                "Gate Agent Riddle Log",
                cfg.buildRoom3RiddleLogText());
        room.addInteractable(new ClueObject(
                "r3_riddle_log_obj",
                "Gate Agent Riddle Log",
                new Rectangle(545, 144, 52, 42),
                "CLIPBOARD",
                "Read",
                "PAPER",
                riddleEntry,
                true));

        // Interactable 5: Podium Override Switch
        SwitchObject overrideSwitch = new SwitchObject(
                "r3_override_switch",
                "Podium Override Switch",
                new Rectangle(648, 142, 46, 46),
                false,
                s -> {
                    SwitchObject sw = (SwitchObject) s.getCurrentRoom().getInteractables().stream()
                            .filter(o -> o.getId().equals("r3_override_switch"))
                            .findFirst()
                            .orElse(null);
                    boolean armed = sw != null && sw.isArmed();
                    return InteractionResult.builder(
                            armed
                                    ? "Podium Override Switch ARMED! The Jetway Door Keypad now has power."
                                    : "Podium Override Switch set to SAFE (Jetway Keypad powered off).")
                            .positive(armed)
                            .build();
                });
        room.addInteractable(overrideSwitch);

        // Interactable 6: Jetway Door (Final Escape Exit)
        DoorObject jetwayDoor = new DoorObject(
                "r3_jetway_door",
                "Jetway Door",
                new Rectangle(768, 250, 28, 100),
                true,
                true,
                true,
                "Jetway Gate Override Keypad",
                "Enter 4-character Override Code (Gate Letter + Zone + Checksum):",
                "Jetway Door is locked.",
                state -> {
                    SwitchObject sw = (SwitchObject) state.getCurrentRoom().getInteractables().stream()
                            .filter(o -> o.getId().equals("r3_override_switch"))
                            .findFirst()
                            .orElse(null);
                    if (sw == null || !sw.isArmed()) {
                        return "Jetway Keypad has no power! Flip the Podium Override Switch to ARMED first.";
                    }
                    return null;
                },
                attempt -> gatePuzzle.verifyCode(attempt));
        room.addInteractable(jetwayDoor);

        return room;
    }
}
