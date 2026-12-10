package com.escaperoom.ui;

import com.escaperoom.model.GameState;
import com.escaperoom.model.JournalEntry;
import com.escaperoom.model.Room;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

/**
 * Right-hand HUD panel displaying current room location, status feedback,
 * Notes & Clues Journal with full re-reading viewer, and Restart / Map controls.
 */
public class HudPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final JLabel locationHeaderLabel;
    private final JLabel roomSubtitleLabel;
    private final JLabel timerAndCluesLabel;
    private final JTextArea statusArea;
    private final DefaultListModel<JournalEntry> journalModel;
    private final JList<JournalEntry> journalList;
    private final JTextArea journalReader;

    public HudPanel(Runnable onRestartRun, Runnable onBackToMaps) {
        setLayout(new BorderLayout(10, 10));
        setPreferredSize(new Dimension(360, 600));
        setBackground(new Color(15, 23, 42));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        // 1. Location & Stats Header
        JPanel headerCard = new JPanel(new GridLayout(3, 1, 2, 4));
        headerCard.setBackground(new Color(30, 41, 59));
        headerCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(51, 65, 85), 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));

        locationHeaderLabel = new JLabel("Small Airport — Room 1 of 3");
        locationHeaderLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        locationHeaderLabel.setForeground(new Color(56, 189, 248));

        roomSubtitleLabel = new JLabel("Check-In Lobby");
        roomSubtitleLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        roomSubtitleLabel.setForeground(Color.WHITE);

        timerAndCluesLabel = new JLabel("Time: 00:00   |   Room Clues: 0 / 4");
        timerAndCluesLabel.setFont(new Font("Monospaced", Font.PLAIN, 12));
        timerAndCluesLabel.setForeground(new Color(203, 213, 225));

        headerCard.add(locationHeaderLabel);
        headerCard.add(roomSubtitleLabel);
        headerCard.add(timerAndCluesLabel);
        add(headerCard, BorderLayout.NORTH);

        // 2. Center: Status Feedback + Notes & Clues Journal
        JPanel centerStack = new JPanel(new BorderLayout(8, 10));
        centerStack.setOpaque(false);

        statusArea = new JTextArea(2, 24);
        statusArea.setEditable(false);
        statusArea.setLineWrap(true);
        statusArea.setWrapStyleWord(true);
        statusArea.setFocusable(false);
        statusArea.setFont(new Font("SansSerif", Font.BOLD, 12));
        statusArea.setBackground(new Color(30, 41, 59));
        statusArea.setForeground(new Color(226, 232, 240));
        statusArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(71, 85, 105), 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        centerStack.add(statusArea, BorderLayout.NORTH);

        JPanel journalPanel = new JPanel(new BorderLayout(6, 6));
        journalPanel.setBackground(new Color(30, 41, 59));
        journalPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(51, 65, 85), 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));

        JLabel journalTitle = new JLabel("NOTES & CLUES JOURNAL (Click to Re-Read)");
        journalTitle.setFont(new Font("SansSerif", Font.BOLD, 11));
        journalTitle.setForeground(new Color(250, 204, 21));
        journalPanel.add(journalTitle, BorderLayout.NORTH);

        journalModel = new DefaultListModel<>();
        journalList = new JList<>(journalModel);
        journalList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        journalList.setBackground(new Color(15, 23, 42));
        journalList.setForeground(new Color(226, 232, 240));
        journalList.setSelectionBackground(new Color(37, 99, 235));
        journalList.setSelectionForeground(Color.WHITE);
        journalList.setFont(new Font("SansSerif", Font.PLAIN, 12));
        journalList.setFocusable(false);

        JScrollPane listScroll = new JScrollPane(journalList);
        listScroll.setPreferredSize(new Dimension(320, 120));
        listScroll.setBorder(BorderFactory.createLineBorder(new Color(51, 65, 85), 1));

        journalReader = new JTextArea();
        journalReader.setEditable(false);
        journalReader.setLineWrap(true);
        journalReader.setWrapStyleWord(true);
        journalReader.setFocusable(false);
        journalReader.setFont(new Font("Monospaced", Font.PLAIN, 11));
        journalReader.setBackground(new Color(254, 252, 238));
        journalReader.setForeground(new Color(30, 41, 59));
        journalReader.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        journalReader.setText("Discovered memos, wall boards, and gate signs will appear here so you never miss a detail.");

        JScrollPane readerScroll = new JScrollPane(journalReader);
        readerScroll.setPreferredSize(new Dimension(320, 185));
        readerScroll.setBorder(BorderFactory.createLineBorder(new Color(51, 65, 85), 1));

        journalList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                JournalEntry selected = journalList.getSelectedValue();
                if (selected != null) {
                    journalReader.setText(selected.getBody());
                    journalReader.setCaretPosition(0);
                }
            }
        });

        JPanel splitJournal = new JPanel(new BorderLayout(0, 8));
        splitJournal.setOpaque(false);
        splitJournal.add(listScroll, BorderLayout.NORTH);
        splitJournal.add(readerScroll, BorderLayout.CENTER);
        journalPanel.add(splitJournal, BorderLayout.CENTER);

        centerStack.add(journalPanel, BorderLayout.CENTER);
        add(centerStack, BorderLayout.CENTER);

        // 3. Controls Hint + Action Buttons
        JPanel footer = new JPanel(new BorderLayout(6, 8));
        footer.setOpaque(false);

        JLabel controlsHint = new JLabel(
                "<html><span style='color:#94a3b8'>Move:</span> <b>Arrow Keys</b> &nbsp;|&nbsp; "
                        + "<span style='color:#94a3b8'>Interact:</span> <b>Click</b> or <b>E / Space</b></html>");
        controlsHint.setFont(new Font("SansSerif", Font.PLAIN, 11));
        controlsHint.setForeground(new Color(226, 232, 240));
        footer.add(controlsHint, BorderLayout.NORTH);

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 8, 0));
        btnRow.setOpaque(false);

        JButton restartBtn = new JButton("New Run / Restart");
        restartBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        restartBtn.setBackground(new Color(37, 99, 235));
        restartBtn.setForeground(Color.WHITE);
        restartBtn.setFocusPainted(false);
        restartBtn.setFocusable(false);
        restartBtn.addActionListener(e -> onRestartRun.run());

        JButton mapsBtn = new JButton("Map Menu");
        mapsBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        mapsBtn.setBackground(new Color(51, 65, 85));
        mapsBtn.setForeground(Color.WHITE);
        mapsBtn.setFocusPainted(false);
        mapsBtn.setFocusable(false);
        mapsBtn.addActionListener(e -> onBackToMaps.run());

        btnRow.add(restartBtn);
        btnRow.add(mapsBtn);
        footer.add(btnRow, BorderLayout.SOUTH);

        add(footer, BorderLayout.SOUTH);
    }

    public void refresh(GameState state) {
        if (state == null) {
            return;
        }
        Room room = state.getCurrentRoom();
        locationHeaderLabel.setText(
                state.getMapTitle() + " — Room " + room.getRoomNumber() + " of " + state.getTotalRooms());
        roomSubtitleLabel.setText(room.getName() + " (" + room.getSubtitle() + ")");

        updateTimerOnly(state);

        statusArea.setText(state.getStatusMessage());
        if (state.isStatusPositive()) {
            statusArea.setBackground(new Color(20, 83, 45));
            statusArea.setForeground(new Color(220, 252, 231));
        } else if (state.isStatusError()) {
            statusArea.setBackground(new Color(127, 29, 29));
            statusArea.setForeground(new Color(254, 226, 226));
        } else {
            statusArea.setBackground(new Color(30, 41, 59));
            statusArea.setForeground(new Color(226, 232, 240));
        }

        List<JournalEntry> entries = state.getJournal();
        if (entries.size() != journalModel.getSize()) {
            journalModel.clear();
            for (JournalEntry entry : entries) {
                journalModel.addElement(entry);
            }
            if (!entries.isEmpty()) {
                int lastIdx = entries.size() - 1;
                journalList.setSelectedIndex(lastIdx);
                journalList.ensureIndexIsVisible(lastIdx);
                journalReader.setText(entries.get(lastIdx).getBody());
                journalReader.setCaretPosition(0);
            } else {
                journalReader.setText(
                        "Discovered memos, wall boards, and gate signs will appear here so you never miss a detail.");
            }
        }
    }

    public void updateTimerOnly(GameState state) {
        if (state == null) {
            return;
        }
        Room room = state.getCurrentRoom();
        long sec = state.getElapsedSeconds();
        long mins = sec / 60;
        long rem = sec % 60;
        timerAndCluesLabel.setText(String.format(
                "Time: %02d:%02d   |   Room Clues: %d / %d",
                mins,
                rem,
                room.getDiscoveredJournalCluesInRoom(),
                room.getTotalJournalCluesInRoom()));
    }
}
