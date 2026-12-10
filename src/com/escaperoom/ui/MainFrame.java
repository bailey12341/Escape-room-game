package com.escaperoom.ui;

import com.escaperoom.game.GameController;
import com.escaperoom.model.DoorObject;
import com.escaperoom.model.GameState;
import com.escaperoom.world.MapDefinition;
import com.escaperoom.world.MapRegistry;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.KeyboardFocusManager;
import java.awt.event.KeyEvent;

/**
 * Top-level application frame managing screen switching, 60 FPS game loop,
 * and reliable window-wide keyboard handling for Arrow Keys + E / Space.
 */
public class MainFrame extends JFrame implements GameController.UiCallbacks {
    private static final long serialVersionUID = 1L;
    private static final String CARD_MAP_SELECT = "MAP_SELECT";
    private static final String CARD_GAMEPLAY = "GAMEPLAY";
    private static final String CARD_VICTORY = "VICTORY";

    private final MapRegistry mapRegistry = new MapRegistry();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel rootCards = new JPanel(cardLayout);

    private final GameController controller;
    private final GameCanvasPanel canvasPanel;
    private final HudPanel hudPanel;
    private final VictoryPanel victoryPanel;

    private String activeMapId = "small_airport";
    private String activeCard = CARD_MAP_SELECT;
    private long lastFrameNanos;
    private int timerRefreshCounter = 0;
    private Timer loopTimer;

    public MainFrame() {
        super("2D Mini Escape Room — Small Airport");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        this.controller = new GameController(null, this);
        this.canvasPanel = new GameCanvasPanel(controller);
        this.hudPanel = new HudPanel(this::restartCurrentMap, this::showMapSelect);
        this.victoryPanel = new VictoryPanel(this::restartCurrentMap, this::showMapSelect);

        MapSelectPanel mapSelectPanel = new MapSelectPanel(mapRegistry.getCatalog(), this::startMap);

        JPanel gameplayPanel = new JPanel(new BorderLayout());
        gameplayPanel.add(canvasPanel, BorderLayout.CENTER);
        gameplayPanel.add(hudPanel, BorderLayout.EAST);

        rootCards.add(mapSelectPanel, CARD_MAP_SELECT);
        rootCards.add(gameplayPanel, CARD_GAMEPLAY);
        rootCards.add(victoryPanel, CARD_VICTORY);

        setContentPane(rootCards);
        pack();
        setLocationRelativeTo(null);

        installKeyboardDispatcher();
        startLoopTimer();
    }

    private void installKeyboardDispatcher() {
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(e -> {
            if (!CARD_GAMEPLAY.equals(activeCard) || controller.isModalOpen()) {
                return false;
            }
            if (e.getID() == KeyEvent.KEY_PRESSED) {
                int code = e.getKeyCode();
                if (code == KeyEvent.VK_E || code == KeyEvent.VK_SPACE) {
                    controller.interactWithNearest();
                    return true;
                }
                controller.getInputHandler().handleKeyPressed(code);
                if (isMovementKey(code)) {
                    return true;
                }
            } else if (e.getID() == KeyEvent.KEY_RELEASED) {
                int code = e.getKeyCode();
                controller.getInputHandler().handleKeyReleased(code);
                if (isMovementKey(code)) {
                    return true;
                }
            }
            return false;
        });
    }

    private boolean isMovementKey(int keyCode) {
        return keyCode == KeyEvent.VK_UP
                || keyCode == KeyEvent.VK_DOWN
                || keyCode == KeyEvent.VK_LEFT
                || keyCode == KeyEvent.VK_RIGHT
                || keyCode == KeyEvent.VK_W
                || keyCode == KeyEvent.VK_A
                || keyCode == KeyEvent.VK_S
                || keyCode == KeyEvent.VK_D;
    }

    private void startLoopTimer() {
        lastFrameNanos = System.nanoTime();
        loopTimer = new Timer(16, e -> {
            long now = System.nanoTime();
            double deltaSec = Math.min(0.05, (now - lastFrameNanos) / 1_000_000_000.0);
            lastFrameNanos = now;

            if (CARD_GAMEPLAY.equals(activeCard) && controller.getGameState() != null) {
                controller.update(deltaSec);
                canvasPanel.stepAnimationTick();
                canvasPanel.repaint();

                timerRefreshCounter++;
                if (timerRefreshCounter >= 15) {
                    timerRefreshCounter = 0;
                    hudPanel.updateTimerOnly(controller.getGameState());
                }
            }
        });
        loopTimer.start();
    }

    @Override
    public void dispose() {
        if (loopTimer != null) {
            loopTimer.stop();
        }
        super.dispose();
    }

    private void startMap(String mapId) {
        MapDefinition def = mapRegistry.getMapDefinition(mapId);
        if (def == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "This map is planned for a future update. Play Small Airport first!",
                    "Coming Soon",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        this.activeMapId = mapId;
        GameState newState = def.createNewRun();
        controller.setGameState(newState);
        activeCard = CARD_GAMEPLAY;
        cardLayout.show(rootCards, CARD_GAMEPLAY);
        canvasPanel.requestFocusInWindow();
    }

    private void restartCurrentMap() {
        startMap(activeMapId);
    }

    private void showMapSelect() {
        controller.getInputHandler().resetMovementKeys();
        activeCard = CARD_MAP_SELECT;
        cardLayout.show(rootCards, CARD_MAP_SELECT);
    }

    @Override
    public void onHudRefresh() {
        hudPanel.refresh(controller.getGameState());
        canvasPanel.repaint();
    }

    @Override
    public void onShowClueDialog(String title, String body, String style) {
        ClueDialog dialog = new ClueDialog(this, title, body, style);
        dialog.setVisible(true);
    }

    @Override
    public void onRequestKeypad(DoorObject door) {
        boolean includeLetters = door.isFinalExit();
        KeypadDialog dialog = new KeypadDialog(
                this,
                door,
                includeLetters,
                attempt -> controller.submitDoorCode(door, attempt));
        dialog.setVisible(true);
    }

    @Override
    public void onVictory(GameState state) {
        victoryPanel.updateSummary(state);
        activeCard = CARD_VICTORY;
        cardLayout.show(rootCards, CARD_VICTORY);
    }
}
