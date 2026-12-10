package com.escaperoom.game;

import com.escaperoom.model.ClueObject;
import com.escaperoom.model.DoorObject;
import com.escaperoom.model.GameState;
import com.escaperoom.model.InteractiveObject;
import com.escaperoom.model.LeverObject;
import com.escaperoom.model.Room;
import com.escaperoom.model.SwitchObject;
import com.escaperoom.puzzles.AirportPuzzleConfig;
import com.escaperoom.puzzles.AirportPuzzleGenerator;
import com.escaperoom.ui.GameCanvasPanel;
import com.escaperoom.ui.HudPanel;
import com.escaperoom.ui.MainFrame;
import com.escaperoom.ui.VictoryPanel;
import com.escaperoom.world.MapRegistry;

import javax.swing.SwingUtilities;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * End-to-end smoke test verifying full 3-room gameplay progression, clue-to-solution
 * deduction, collision/exit transitions, and Swing component rendering.
 */
public class EndToEndSmokeTest {
    public static void main(String[] args) throws Exception {
        // 1. Verify MapRegistry lists all 3 maps
        MapRegistry registry = new MapRegistry();
        if (registry.getCatalog().size() != 3) {
            throw new AssertionError("Expected 3 maps in MapRegistry.");
        }

        // 2. Test full gameplay progression using AirportPuzzleGenerator + GameController
        AirportPuzzleConfig cfg = new AirportPuzzleGenerator().generate(new Random(42));
        GameState state = registry.getMapDefinition("small_airport").createNewRun();

        final boolean[] victoryTriggered = {false};
        GameController controller = new GameController(state, new GameController.UiCallbacks() {
            @Override
            public void onHudRefresh() {
            }

            @Override
            public void onShowClueDialog(String title, String body, String style) {
            }

            @Override
            public void onRequestKeypad(DoorObject door) {
            }

            @Override
            public void onVictory(GameState s) {
                victoryTriggered[0] = true;
            }
        });

        // Room 1: Inspect clues and deduce code from memo + departure board text
        Room r1 = state.getCurrentRoom();
        String memoBody = readClue(controller, r1, "r1_dropped_memo");
        readClue(controller, r1, "r1_desk_terminal");
        String boardBody = readClue(controller, r1, "r1_wall_board");
        readClue(controller, r1, "r1_scale_receipt");

        String pinPrefix = matchGroup(memoBody, "Bag Tag Pin:\\s+(\\d{2})");
        String destCity = matchGroup(memoBody, "Destination:\\s+([A-Z]+)");
        String flightSuffix = matchGroup(boardBody, "AT-\\d(\\d{2})\\s+" + destCity);
        String room1Code = pinPrefix + flightSuffix;

        DoorObject d1 = r1.getExitDoor();
        if (controller.submitDoorCode(d1, "0000")) {
            throw new AssertionError("Room 1 accepted invalid code.");
        }
        if (!controller.submitDoorCode(d1, room1Code) || d1.isLocked()) {
            throw new AssertionError("Room 1 rejected deduced valid code: " + room1Code);
        }
        // Step through unlocked door
        controller.executeInteraction(d1);
        if (state.getCurrentRoomIndex() != 1) {
            throw new AssertionError("Failed to transition to Room 2.");
        }

        // Room 2: Read clues, derive lever positions, flip levers
        Room r2 = state.getCurrentRoom();
        String shiftNote = readClue(controller, r2, "r2_shift_note_obj");
        String routingChart = readClue(controller, r2, "r2_routing_chart_obj");
        String statusRule = readClue(controller, r2, "r2_status_panel_obj");

        boolean targetA = shiftNote.contains("Must be set to:  UP");
        boolean sameB = shiftNote.contains("THE SAME POSITION AS Lever A");
        boolean targetB = sameB == targetA;
        boolean sameC = routingChart.contains("THE SAME POSITION AS Lever B");
        boolean targetC = sameC == targetB;
        int requiredUp = Integer.parseInt(matchGroup(statusRule, "EXACTLY (\\d) of 4"));
        int abcUp = (targetA ? 1 : 0) + (targetB ? 1 : 0) + (targetC ? 1 : 0);
        boolean targetD = (requiredUp - abcUp) == 1;

        boolean[] desired = {targetA, targetB, targetC, targetD};
        for (LeverObject lever : r2.getLevers()) {
            if (lever.isUp() != desired[lever.getIndex()]) {
                controller.executeInteraction(lever);
            }
        }

        DoorObject d2 = r2.getExitDoor();
        if (d2.isLocked()) {
            throw new AssertionError("Room 2 Concourse Gate Door remained locked after setting deduced levers.");
        }
        controller.executeInteraction(d2);
        if (state.getCurrentRoomIndex() != 2) {
            throw new AssertionError("Failed to transition to Room 3.");
        }

        // Room 3: Read Gate Sign, Boarding Pass, Riddle Log, arm switch, enter code
        Room r3 = state.getCurrentRoom();
        String gateSign = readClue(controller, r3, "r3_gate_sign_obj");
        String pass = readClue(controller, r3, "r3_boarding_pass_obj");
        readClue(controller, r3, "r3_riddle_log_obj");

        String gateCode = matchGroup(gateSign, "BOARDING GATE SIGN — ([A-D]\\d)");
        char gateLetter = gateCode.charAt(0);
        int gateNum = Integer.parseInt(gateCode.substring(1));
        int zone = Integer.parseInt(matchGroup(pass, "Boarding Zone:\\s+(\\d)"));
        int seatRow = Integer.parseInt(matchGroup(pass, "Seat:\\s+(\\d+)[A-Z]"));
        String room3Code = "" + gateLetter + zone + ((gateNum * 3) + seatRow);

        DoorObject d3 = r3.getExitDoor();
        // Verify precondition blocks keypad before switch is armed
        if (d3.interact(state).isRequestKeypad()) {
            throw new AssertionError("Room 3 allowed keypad before Podium Override Switch was armed.");
        }
        SwitchObject sw = (SwitchObject) findById(r3, "r3_override_switch");
        controller.executeInteraction(sw);

        if (!d3.interact(state).isRequestKeypad()) {
            throw new AssertionError("Room 3 did not open keypad after arming switch.");
        }
        if (!controller.submitDoorCode(d3, room3Code.toLowerCase()) || d3.isLocked()) {
            throw new AssertionError("Room 3 rejected deduced valid code: " + room3Code);
        }
        controller.executeInteraction(d3);

        if (!victoryTriggered[0] || !state.isCompleted()) {
            throw new AssertionError("Victory was not triggered after boarding via Jetway Door.");
        }

        // 3. Verify Swing UI construction & painting offscreen without exceptions
        SwingUtilities.invokeAndWait(() -> {
            MainFrame frame = new MainFrame();
            GameCanvasPanel canvas = new GameCanvasPanel(controller);
            canvas.setSize(820, 600);
            BufferedImage img = new BufferedImage(820, 600, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = img.createGraphics();
            canvas.paint(g2);
            g2.dispose();

            HudPanel hud = new HudPanel(() -> {}, () -> {});
            hud.refresh(state);

            VictoryPanel victory = new VictoryPanel(() -> {}, () -> {});
            victory.updateSummary(state);
            victory.setSize(820, 600);
            BufferedImage vImg = new BufferedImage(820, 600, BufferedImage.TYPE_INT_ARGB);
            Graphics2D vg2 = vImg.createGraphics();
            victory.paint(vg2);
            vg2.dispose();

            frame.dispose();
        });

        System.out.println("PASS: Full 3-room Small Airport smoke test & Swing rendering succeeded (cfg unused check="
                + (cfg.getPassengerName() != null) + ").");
        System.exit(0);
    }

    private static String readClue(GameController controller, Room room, String id) {
        InteractiveObject obj = findById(room, id);
        if (!(obj instanceof ClueObject)) {
            throw new AssertionError("Missing ClueObject: " + id);
        }
        controller.executeInteraction(obj);
        return ((ClueObject) obj).getJournalEntry().getBody();
    }

    private static InteractiveObject findById(Room room, String id) {
        for (InteractiveObject obj : room.getInteractables()) {
            if (obj.getId().equals(id)) {
                return obj;
            }
        }
        throw new AssertionError("Object not found: " + id);
    }

    private static String matchGroup(String text, String regex) {
        Matcher m = Pattern.compile(regex).matcher(text);
        if (!m.find()) {
            throw new AssertionError("Regex '" + regex + "' did not match text:\n" + text);
        }
        return m.group(1);
    }
}
