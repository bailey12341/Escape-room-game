package com.escaperoom.ui;

import com.escaperoom.game.GameController;
import com.escaperoom.model.ClueObject;
import com.escaperoom.model.Direction;
import com.escaperoom.model.DoorObject;
import com.escaperoom.model.GameState;
import com.escaperoom.model.InteractiveObject;
import com.escaperoom.model.LeverObject;
import com.escaperoom.model.Player;
import com.escaperoom.model.PropObstacle;
import com.escaperoom.model.Room;
import com.escaperoom.model.RoomTheme;
import com.escaperoom.model.SwitchObject;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.List;

/**
 * Top-down 2D room canvas rendering floors, airport props, interactive clues/levers/doors,
 * the player character, and clear on-screen interaction prompts.
 */
public class GameCanvasPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final GameController controller;
    private long animTick = 0L;

    public GameCanvasPanel(GameController controller) {
        this.controller = controller;
        setPreferredSize(new Dimension(820, 600));
        setBackground(new Color(15, 23, 42));

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                controller.getInputHandler().setMousePosition(e.getPoint());
                InteractiveObject hovered = controller.findHoveredInteractable();
                setCursor(hovered != null
                        ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                        : Cursor.getDefaultCursor());
            }
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                controller.getInputHandler().setMousePosition(null);
                setCursor(Cursor.getDefaultCursor());
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (e.getButton() == MouseEvent.BUTTON1) {
                    controller.handleCanvasClick(e.getPoint());
                }
            }
        });
    }

    public void stepAnimationTick() {
        animTick++;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        GameState state = controller.getGameState();
        if (state == null) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        Room room = state.getCurrentRoom();
        drawFloorAndWalls(g2, room);
        drawProps(g2, room);
        drawInteractables(g2, room);
        drawPlayer(g2, state.getPlayer());
        drawRoomBanner(g2, state, room);
        drawInteractionPrompt(g2, room);

        g2.dispose();
    }

    private void drawFloorAndWalls(Graphics2D g2, Room room) {
        RoomTheme theme = room.getTheme();
        int w = room.getWidth();
        int h = room.getHeight();
        int wall = room.getWallThickness();

        // Floor base
        g2.setColor(theme.getFloorBase());
        g2.fillRect(0, 0, w, h);

        // Tile grid
        g2.setColor(theme.getFloorGrid());
        g2.setStroke(new BasicStroke(1f));
        for (int x = wall; x < w - wall; x += 40) {
            g2.drawLine(x, wall, x, h - wall);
        }
        for (int y = wall; y < h - wall; y += 40) {
            g2.drawLine(wall, y, w - wall, y);
        }

        // Non-solid floor props (carpets, hazard zones, etc.)
        for (PropObstacle prop : room.getProps()) {
            if (!prop.isSolid()) {
                drawProp(g2, prop, theme);
            }
        }

        // Perimeter walls
        g2.setColor(theme.getWallColor());
        g2.fillRect(0, 0, w, wall);
        g2.fillRect(0, h - wall, w, wall);
        g2.fillRect(0, 0, wall, h);
        g2.fillRect(w - wall, 0, wall, h);

        // Wall inner trim
        g2.setColor(theme.getWallTrim());
        g2.setStroke(new BasicStroke(3f));
        g2.drawRect(wall, wall, w - wall * 2, h - wall * 2);
    }

    private void drawProps(Graphics2D g2, Room room) {
        RoomTheme theme = room.getTheme();
        for (PropObstacle prop : room.getProps()) {
            if (prop.isSolid()) {
                drawProp(g2, prop, theme);
            }
        }
    }

    private void drawProp(Graphics2D g2, PropObstacle prop, RoomTheme theme) {
        Rectangle r = prop.getBounds();
        String kind = prop.getKind();

        switch (kind) {
            case "carpet_runner":
                g2.setColor(theme.getAccentColor());
                g2.fillRoundRect(r.x, r.y, r.width, r.height, 14, 14);
                g2.setColor(new Color(255, 255, 255, 65));
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                        10f, new float[]{10f, 8f}, 0f));
                g2.drawLine(r.x + 18, r.y + r.height / 2, r.x + r.width - 18, r.y + r.height / 2);
                g2.setStroke(new BasicStroke(1f));
                break;

            case "hazard_zone":
                g2.setColor(new Color(251, 191, 36, 48));
                g2.fillRect(r.x, r.y, r.width, r.height);
                g2.setColor(new Color(217, 119, 6));
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                        10f, new float[]{8f, 6f}, 0f));
                g2.drawRect(r.x, r.y, r.width, r.height);
                g2.setStroke(new BasicStroke(1f));
                break;

            case "lever_console":
                g2.setColor(new Color(51, 65, 85));
                g2.fillRoundRect(r.x, r.y, r.width, r.height, 12, 12);
                g2.setColor(new Color(148, 163, 184));
                g2.drawRoundRect(r.x, r.y, r.width, r.height, 12, 12);
                break;

            case "metal_detector_lane":
                g2.setColor(new Color(56, 189, 248, 45));
                g2.fillRect(r.x, r.y, r.width, r.height);
                break;

            case "metal_detector_post":
                g2.setColor(new Color(71, 85, 105));
                g2.fillRoundRect(r.x, r.y, r.width, r.height, 6, 6);
                g2.setColor(new Color(56, 189, 248));
                g2.fillOval(r.x + 6, r.y + 6, 10, 10);
                break;

            case "desk":
                g2.setColor(new Color(0, 0, 0, 40));
                g2.fillRoundRect(r.x + 3, r.y + 4, r.width, r.height, 10, 10);
                g2.setColor(new Color(71, 85, 105));
                g2.fillRoundRect(r.x, r.y, r.width, r.height, 10, 10);
                g2.setColor(new Color(148, 163, 184));
                g2.fillRoundRect(r.x + 6, r.y + 6, r.width - 12, r.height - 12, 6, 6);
                g2.setColor(new Color(30, 41, 59));
                g2.drawRoundRect(r.x, r.y, r.width, r.height, 10, 10);
                break;

            case "scale":
                g2.setColor(new Color(100, 116, 139));
                g2.fillRoundRect(r.x, r.y, r.width, r.height, 6, 6);
                g2.setColor(new Color(51, 65, 85));
                g2.fillRect(r.x + 6, r.y + 6, r.width - 12, r.height - 12);
                break;

            case "bench":
                g2.setColor(new Color(0, 0, 0, 35));
                g2.fillRoundRect(r.x + 2, r.y + 3, r.width, r.height, 8, 8);
                g2.setColor(new Color(30, 58, 138));
                g2.fillRoundRect(r.x, r.y, r.width, r.height, 8, 8);
                g2.setColor(new Color(148, 163, 184));
                for (int sx = r.x + 12; sx < r.x + r.width - 28; sx += 44) {
                    g2.setColor(new Color(59, 130, 246));
                    g2.fillRoundRect(sx, r.y + 5, 34, r.height - 10, 5, 5);
                }
                break;

            case "stanchion":
                g2.setColor(new Color(185, 28, 28));
                g2.fillRoundRect(r.x, r.y, r.width, r.height, 6, 6);
                g2.setColor(new Color(226, 232, 240));
                g2.fillOval(r.x - 2, r.y - 2, 14, 14);
                g2.fillOval(r.x + r.width - 12, r.y + r.height - 12, 14, 14);
                break;

            case "planter":
                g2.setColor(new Color(120, 53, 15));
                g2.fillRoundRect(r.x, r.y, r.width, r.height, 10, 10);
                g2.setColor(new Color(22, 163, 74));
                g2.fillOval(r.x + 4, r.y + 4, r.width - 8, r.height - 8);
                g2.setColor(new Color(74, 222, 128));
                g2.fillOval(r.x + 10, r.y + 10, r.width - 20, r.height - 20);
                break;

            case "conveyor":
                g2.setColor(new Color(31, 41, 55));
                g2.fillRoundRect(r.x, r.y, r.width, r.height, 8, 8);
                g2.setColor(new Color(75, 85, 99));
                int offset = (int) ((animTick / 4) % 18);
                for (int cx = r.x + 12 + offset; cx < r.x + r.width - 10; cx += 18) {
                    g2.drawLine(cx, r.y + 6, cx, r.y + r.height - 6);
                }
                // Stylized suitcases on belt
                g2.setColor(new Color(180, 83, 9));
                g2.fillRoundRect(r.x + 36, r.y + 14, 34, 28, 5, 5);
                g2.setColor(new Color(37, 99, 235));
                g2.fillRoundRect(r.x + 258, r.y + 16, 30, 26, 5, 5);
                // X-Ray Tunnel Hood in center
                g2.setColor(new Color(71, 85, 105));
                g2.fillRoundRect(r.x + 115, r.y - 6, 110, r.height + 12, 10, 10);
                g2.setColor(new Color(245, 158, 11));
                g2.drawRoundRect(r.x + 115, r.y - 6, 110, r.height + 12, 10, 10);
                break;

            case "rack":
                g2.setColor(new Color(71, 85, 105));
                g2.fillRoundRect(r.x, r.y, r.width, r.height, 8, 8);
                g2.setColor(new Color(148, 163, 184));
                g2.drawRoundRect(r.x + 3, r.y + 3, r.width - 6, r.height - 6, 6, 6);
                break;

            default:
                g2.setColor(Color.DARK_GRAY);
                g2.fillRect(r.x, r.y, r.width, r.height);
                break;
        }
    }

    private void drawInteractables(Graphics2D g2, Room room) {
        InteractiveObject nearest = controller.findNearestInteractable();
        InteractiveObject hovered = controller.findHoveredInteractable();

        for (InteractiveObject obj : room.getInteractables()) {
            drawInteractiveObject(g2, obj, room);

            if (obj == nearest || obj == hovered) {
                Rectangle r = obj.getBounds();
                g2.setColor(room.getTheme().getPromptHighlight());
                g2.setStroke(new BasicStroke(3f));
                g2.drawRoundRect(r.x - 4, r.y - 4, r.width + 8, r.height + 8, 10, 10);
                g2.setStroke(new BasicStroke(1f));
            }
        }
    }

    private void drawInteractiveObject(Graphics2D g2, InteractiveObject obj, Room room) {
        Rectangle r = obj.getBounds();
        String kind = obj.getVisualKind();

        switch (kind) {
            case "ENTRANCE_DOORS":
                g2.setColor(new Color(14, 165, 233, 120));
                g2.fillRect(r.x, r.y + 6, r.width, r.height - 10);
                g2.setColor(new Color(226, 232, 240));
                g2.setStroke(new BasicStroke(2f));
                g2.drawRect(r.x, r.y + 6, r.width, r.height - 10);
                g2.drawLine(r.x + r.width / 2, r.y + 6, r.x + r.width / 2, r.y + r.height - 4);
                g2.setStroke(new BasicStroke(1f));
                drawSmallTag(g2, "ENTRANCE", r.x + r.width / 2, r.y - 6);
                break;

            case "PAPER":
                g2.setColor(new Color(254, 249, 195));
                g2.fillRoundRect(r.x, r.y, r.width, r.height, 4, 4);
                g2.setColor(new Color(148, 163, 184));
                g2.drawRoundRect(r.x, r.y, r.width, r.height, 4, 4);
                g2.setColor(new Color(100, 116, 139));
                g2.drawLine(r.x + 6, r.y + 8, r.x + r.width - 8, r.y + 8);
                g2.drawLine(r.x + 6, r.y + 14, r.x + r.width - 10, r.y + 14);
                g2.drawLine(r.x + 6, r.y + 20, r.x + r.width - 14, r.y + 20);
                break;

            case "TICKET":
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(r.x, r.y, r.width, r.height, 4, 4);
                g2.setColor(new Color(37, 99, 235));
                g2.fillRect(r.x, r.y, r.width, 7);
                g2.setColor(new Color(15, 23, 42));
                g2.drawLine(r.x + 6, r.y + 14, r.x + r.width - 12, r.y + 14);
                g2.drawLine(r.x + 6, r.y + 20, r.x + r.width - 8, r.y + 20);
                g2.drawRect(r.x, r.y, r.width, r.height);
                break;

            case "CLIPBOARD":
                g2.setColor(new Color(146, 64, 14));
                g2.fillRoundRect(r.x, r.y, r.width, r.height, 5, 5);
                g2.setColor(new Color(248, 250, 252));
                g2.fillRect(r.x + 6, r.y + 8, r.width - 12, r.height - 14);
                g2.setColor(new Color(148, 163, 184));
                g2.fillRect(r.x + r.width / 2 - 8, r.y + 2, 16, 6);
                g2.setColor(new Color(71, 85, 105));
                g2.drawLine(r.x + 10, r.y + 15, r.x + r.width - 10, r.y + 15);
                g2.drawLine(r.x + 10, r.y + 22, r.x + r.width - 12, r.y + 22);
                g2.drawLine(r.x + 10, r.y + 29, r.x + r.width - 16, r.y + 29);
                break;

            case "MONITOR":
                g2.setColor(new Color(15, 23, 42));
                g2.fillRoundRect(r.x, r.y, r.width, r.height, 6, 6);
                g2.setColor(new Color(8, 145, 178));
                g2.fillRoundRect(r.x + 5, r.y + 5, r.width - 10, r.height - 12, 4, 4);
                g2.setColor(new Color(165, 243, 252));
                g2.drawLine(r.x + 10, r.y + 13, r.x + r.width - 12, r.y + 13);
                g2.drawLine(r.x + 10, r.y + 20, r.x + r.width - 18, r.y + 20);
                break;

            case "LED_BOARD":
                g2.setColor(new Color(17, 24, 39));
                g2.fillRoundRect(r.x, r.y, r.width, r.height, 6, 6);
                g2.setColor(new Color(250, 204, 21));
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(r.x, r.y, r.width, r.height, 6, 6);
                g2.setStroke(new BasicStroke(1f));
                g2.setFont(new Font("Monospaced", Font.BOLD, 11));
                g2.drawString(obj.getName().toUpperCase(), r.x + 10, r.y + 18);
                g2.setColor(new Color(74, 222, 128));
                g2.fillRect(r.x + 10, r.y + 25, r.width - 20, 4);
                g2.setColor(new Color(250, 204, 21));
                g2.fillRect(r.x + 10, r.y + 33, r.width - 42, 4);
                break;

            case "STATUS_PANEL":
                drawLiveStatusPanel(g2, r, room);
                break;

            case "WINDOW_PLANE":
                drawWindowWithPlane(g2, r);
                break;

            case "LEVER":
                if (obj instanceof LeverObject) {
                    drawLever(g2, (LeverObject) obj);
                }
                break;

            case "SWITCH":
                if (obj instanceof SwitchObject) {
                    drawSwitch(g2, (SwitchObject) obj);
                }
                break;

            case "DOOR":
            case "JETWAY_DOOR":
                if (obj instanceof DoorObject) {
                    drawDoor(g2, (DoorObject) obj);
                }
                break;

            default:
                g2.setColor(Color.CYAN);
                g2.fillRect(r.x, r.y, r.width, r.height);
                break;
        }

        // Subtle pulse indicator for undiscovered journal clues
        if (obj instanceof ClueObject && ((ClueObject) obj).countsInJournal() && !obj.isDiscovered()) {
            int pulse = (int) (3 + Math.sin(animTick * 0.14) * 2);
            g2.setColor(new Color(250, 204, 21));
            g2.fillOval(r.x + r.width - 7, r.y - 5, 10, 10);
            g2.setColor(new Color(250, 204, 21, 90));
            g2.drawOval(r.x + r.width - 7 - pulse / 2, r.y - 5 - pulse / 2, 10 + pulse, 10 + pulse);
        }
    }

    private void drawLiveStatusPanel(Graphics2D g2, Rectangle r, Room room) {
        g2.setColor(new Color(15, 23, 42));
        g2.fillRoundRect(r.x, r.y, r.width, r.height, 8, 8);
        g2.setColor(new Color(148, 163, 184));
        g2.drawRoundRect(r.x, r.y, r.width, r.height, 8, 8);

        g2.setFont(new Font("Monospaced", Font.BOLD, 10));
        g2.setColor(new Color(226, 232, 240));
        g2.drawString("BELT STATUS INDICATORS", r.x + 12, r.y + 14);

        List<LeverObject> levers = room.getLevers();
        int xStart = r.x + 26;
        for (int i = 0; i < levers.size(); i++) {
            LeverObject lever = levers.get(i);
            int lx = xStart + i * 52;
            g2.setColor(lever.isUp() ? new Color(34, 197, 94) : new Color(239, 68, 68));
            g2.fillOval(lx, r.y + 20, 14, 14);
            g2.setColor(Color.WHITE);
            g2.drawString(lever.getCodeLetter(), lx + 20, r.y + 31);
        }
    }

    private void drawWindowWithPlane(Graphics2D g2, Rectangle r) {
        // Night/twilight sky & tarmac
        g2.setColor(new Color(15, 23, 42));
        g2.fillRoundRect(r.x, r.y, r.width, r.height, 6, 6);
        g2.setColor(new Color(51, 65, 85));
        g2.fillRect(r.x + 4, r.y + r.height / 2 + 2, r.width - 8, r.height / 2 - 4);

        // Window panes
        g2.setColor(new Color(148, 163, 184));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(r.x, r.y, r.width, r.height, 6, 6);
        g2.drawLine(r.x + r.width / 3, r.y, r.x + r.width / 3, r.y + r.height);
        g2.drawLine(r.x + 2 * r.width / 3, r.y, r.x + 2 * r.width / 3, r.y + r.height);
        g2.setStroke(new BasicStroke(1f));

        // 2D Airplane silhouette parked on apron
        int px = r.x + 120;
        int py = r.y + 20;
        g2.setColor(new Color(226, 232, 240));
        g2.fillRoundRect(px, py, 95, 11, 8, 8); // fuselage
        Polygon wing = new Polygon(
                new int[]{px + 34, px + 56, px + 44, px + 26},
                new int[]{py + 4, py + 4, py - 10, py - 10},
                4);
        g2.fillPolygon(wing);
        Polygon lowerWing = new Polygon(
                new int[]{px + 34, px + 56, px + 44, px + 26},
                new int[]{py + 8, py + 8, py + 17, py + 17},
                4);
        g2.fillPolygon(lowerWing);
        Polygon tail = new Polygon(
                new int[]{px + 6, px + 18, px + 8},
                new int[]{py + 2, py + 2, py - 11},
                3);
        g2.setColor(new Color(37, 99, 235));
        g2.fillPolygon(tail);

        // Blinking navigation beacon on wing/tail
        if ((animTick / 20) % 2 == 0) {
            g2.setColor(new Color(239, 68, 68));
            g2.fillOval(px + 6, py - 12, 5, 5);
        }
    }

    private void drawLever(Graphics2D g2, LeverObject lever) {
        Rectangle r = lever.getBounds();
        g2.setColor(new Color(30, 41, 59));
        g2.fillRoundRect(r.x, r.y, r.width, r.height, 8, 8);
        g2.setColor(new Color(148, 163, 184));
        g2.drawRoundRect(r.x, r.y, r.width, r.height, 8, 8);

        // Slot track
        int slotX = r.x + r.width / 2 - 4;
        g2.setColor(new Color(15, 23, 42));
        g2.fillRoundRect(slotX, r.y + 10, 8, r.height - 20, 4, 4);

        // Lever knob (top = UP, bottom = DOWN)
        int knobY = lever.isUp() ? r.y + 7 : r.y + r.height - 21;
        g2.setColor(lever.isUp() ? new Color(34, 197, 94) : new Color(239, 68, 68));
        g2.fillRoundRect(r.x + 10, knobY, r.width - 20, 14, 6, 6);
        g2.setColor(Color.WHITE);
        g2.drawRoundRect(r.x + 10, knobY, r.width - 20, 14, 6, 6);

        g2.setFont(new Font("SansSerif", Font.BOLD, 11));
        g2.setColor(Color.WHITE);
        g2.drawString(lever.getCodeLetter() + ":" + (lever.isUp() ? "UP" : "DN"), r.x + 7, r.y + r.height + 13);
    }

    private void drawSwitch(Graphics2D g2, SwitchObject sw) {
        Rectangle r = sw.getBounds();
        g2.setColor(new Color(30, 41, 59));
        g2.fillRoundRect(r.x, r.y, r.width, r.height, 8, 8);
        g2.setColor(sw.isArmed() ? new Color(34, 197, 94) : new Color(245, 158, 11));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(r.x, r.y, r.width, r.height, 8, 8);
        g2.setStroke(new BasicStroke(1f));

        g2.setColor(sw.isArmed() ? new Color(22, 163, 74) : new Color(185, 28, 28));
        g2.fillOval(r.x + 11, r.y + 9, 24, 24);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 10));
        g2.drawString(sw.isArmed() ? "ARMED" : "SAFE", r.x + 6, r.y + r.height + 13);
    }

    private void drawDoor(Graphics2D g2, DoorObject door) {
        Rectangle r = door.getBounds();
        boolean locked = door.isLocked();

        if (locked) {
            g2.setColor(door.isFinalExit() ? new Color(180, 83, 9) : new Color(71, 85, 105));
            g2.fillRect(r.x, r.y, r.width, r.height);
            g2.setColor(new Color(226, 232, 240));
            g2.drawRect(r.x, r.y, r.width, r.height);
        } else {
            // Open threshold glow
            g2.setColor(new Color(34, 197, 94, 140));
            g2.fillRect(r.x, r.y, r.width, r.height);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            g2.drawString("GO", r.x + 5, r.y + r.height / 2 + 4);
        }

        // Status LED bar
        g2.setColor(locked ? new Color(239, 68, 68) : new Color(34, 197, 94));
        g2.fillOval(r.x - 10, r.y + r.height / 2 - 7, 14, 14);
        g2.setColor(Color.WHITE);
        g2.drawOval(r.x - 10, r.y + r.height / 2 - 7, 14, 14);

        // Door label
        drawSmallTag(g2,
                (door.isFinalExit() ? "JETWAY" : "EXIT") + (locked ? " [LOCKED]" : " [OPEN]"),
                r.x - 36,
                r.y - 8);
    }

    private void drawPlayer(Graphics2D g2, Player player) {
        int px = (int) Math.round(player.getX());
        int py = (int) Math.round(player.getY());
        int w = player.getWidth();
        int h = player.getHeight();
        int bob = player.isMoving() ? (int) Math.round(Math.sin(player.getWalkPhase()) * 2.0) : 0;

        // Shadow
        g2.setColor(new Color(0, 0, 0, 55));
        g2.fillOval(px + 2, py + h - 4, w - 4, 8);

        // Carry-on backpack / jacket shoulders
        g2.setColor(new Color(30, 64, 175));
        g2.fillRoundRect(px + 2, py + 6 + bob, w - 4, h - 8, 10, 10);

        // Head
        g2.setColor(new Color(253, 224, 178));
        g2.fillOval(px + 5, py + 2 + bob, w - 10, h - 10);
        g2.setColor(new Color(15, 23, 42));
        g2.drawOval(px + 5, py + 2 + bob, w - 10, h - 10);

        // Directional eyes / visor indicator
        Direction dir = player.getFacing();
        int ex = px + w / 2;
        int ey = py + h / 2 - 2 + bob;
        g2.setColor(new Color(15, 23, 42));
        if (dir == Direction.RIGHT) {
            g2.fillOval(ex + 2, ey - 3, 3, 3);
            g2.fillOval(ex + 2, ey + 2, 3, 3);
        } else if (dir == Direction.LEFT) {
            g2.fillOval(ex - 5, ey - 3, 3, 3);
            g2.fillOval(ex - 5, ey + 2, 3, 3);
        } else if (dir == Direction.UP) {
            g2.fillOval(ex - 4, ey - 5, 3, 3);
            g2.fillOval(ex + 1, ey - 5, 3, 3);
        } else {
            g2.fillOval(ex - 4, ey + 2, 3, 3);
            g2.fillOval(ex + 1, ey + 2, 3, 3);
        }
    }

    private void drawRoomBanner(Graphics2D g2, GameState state, Room room) {
        String text = "Room " + room.getRoomNumber() + " of " + state.getTotalRooms() + ": " + room.getName();
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        FontMetrics fm = g2.getFontMetrics();
        int boxW = fm.stringWidth(text) + 22;

        g2.setColor(new Color(15, 23, 42, 220));
        g2.fillRoundRect(38, 36, boxW, 28, 12, 12);
        g2.setColor(new Color(56, 189, 248));
        g2.drawRoundRect(38, 36, boxW, 28, 12, 12);
        g2.setColor(Color.WHITE);
        g2.drawString(text, 49, 55);
    }

    private void drawInteractionPrompt(Graphics2D g2, Room room) {
        InteractiveObject nearest = controller.findNearestInteractable();
        InteractiveObject hovered = controller.findHoveredInteractable();

        InteractiveObject target = nearest != null ? nearest : hovered;
        if (target == null) {
            return;
        }

        String prefix = (nearest == target) ? "[Click or Press E] " : "[Click] ";
        String prompt = prefix + target.getPromptLabel();

        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        FontMetrics fm = g2.getFontMetrics();
        int pillW = fm.stringWidth(prompt) + 32;
        int pillX = (room.getWidth() - pillW) / 2;
        int pillY = room.getHeight() - 68;

        g2.setColor(new Color(15, 23, 42, 235));
        g2.fillRoundRect(pillX, pillY, pillW, 34, 16, 16);
        g2.setColor(room.getTheme().getPromptHighlight());
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(pillX, pillY, pillW, 34, 16, 16);
        g2.setStroke(new BasicStroke(1f));

        g2.setColor(Color.WHITE);
        g2.drawString(prompt, pillX + 16, pillY + 22);
    }

    private void drawSmallTag(Graphics2D g2, String label, int centerX, int y) {
        g2.setFont(new Font("SansSerif", Font.BOLD, 10));
        FontMetrics fm = g2.getFontMetrics();
        int w = fm.stringWidth(label) + 10;
        int x = Math.max(30, Math.min(790 - w, centerX - w / 2));
        g2.setColor(new Color(15, 23, 42, 210));
        g2.fillRoundRect(x, y - 11, w, 15, 6, 6);
        g2.setColor(new Color(226, 232, 240));
        g2.drawString(label, x + 5, y);
    }
}
