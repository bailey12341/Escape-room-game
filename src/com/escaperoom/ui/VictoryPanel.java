package com.escaperoom.ui;

import com.escaperoom.model.GameState;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;

/**
 * Clean victory summary screen shown upon boarding the plane at the end of Room 3.
 */
public class VictoryPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final JLabel flightDetailsLabel;
    private final JLabel statsLabel;

    public VictoryPanel(Runnable onPlayNewRun, Runnable onBackToMaps) {
        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(15, 23, 42));
        setBorder(BorderFactory.createEmptyBorder(36, 56, 36, 56));

        JPanel centerCard = new JPanel();
        centerCard.setLayout(new BoxLayout(centerCard, BoxLayout.Y_AXIS));
        centerCard.setBackground(new Color(30, 41, 59));
        centerCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(34, 197, 94), 2),
                BorderFactory.createEmptyBorder(28, 36, 28, 36)));

        JPanel skyArt = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(new Color(15, 23, 42));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);

                // Stars / runway lights
                g2.setColor(new Color(250, 204, 21));
                for (int i = 0; i < 8; i++) {
                    g2.fillOval(35 + i * 70, 96, 6, 6);
                }
                g2.setColor(new Color(51, 65, 85));
                g2.fillRect(0, 104, getWidth(), 26);

                // Taking-off 2D airplane
                g2.translate(getWidth() / 2 - 60, 56);
                g2.rotate(-0.18);
                g2.setColor(new Color(226, 232, 240));
                g2.fillRoundRect(0, 0, 120, 16, 10, 10);
                g2.fillPolygon(new Polygon(new int[]{42, 72, 54, 30}, new int[]{6, 6, -16, -16}, 4));
                g2.fillPolygon(new Polygon(new int[]{42, 72, 54, 30}, new int[]{10, 10, 26, 26}, 4));
                g2.setColor(new Color(37, 99, 235));
                g2.fillPolygon(new Polygon(new int[]{8, 24, 10}, new int[]{2, 2, -16}, 3));
                g2.setColor(new Color(56, 189, 248));
                g2.fillRoundRect(92, 3, 18, 6, 4, 4);
                g2.dispose();
            }
        };
        skyArt.setPreferredSize(new Dimension(560, 130));
        skyArt.setMaximumSize(new Dimension(560, 130));
        skyArt.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("FLIGHT BOARDED — ESCAPED!");
        title.setFont(new Font("SansSerif", Font.BOLD, 30));
        title.setForeground(new Color(74, 222, 128));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("You cleared Check-In, Security Screening, and the Jetway Override!");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 16));
        subtitle.setForeground(new Color(226, 232, 240));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        flightDetailsLabel = new JLabel("Flight AT-000 to Destination");
        flightDetailsLabel.setFont(new Font("Monospaced", Font.BOLD, 16));
        flightDetailsLabel.setForeground(new Color(250, 204, 21));
        flightDetailsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        statsLabel = new JLabel("Time: 00:00  •  Clues Logged: 0");
        statsLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        statsLabel.setForeground(new Color(148, 163, 184));
        statsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel btnPanel = new JPanel();
        btnPanel.setOpaque(false);

        JButton playAgainBtn = new JButton("Play New Randomized Run");
        playAgainBtn.setFont(new Font("SansSerif", Font.BOLD, 15));
        playAgainBtn.setBackground(new Color(37, 99, 235));
        playAgainBtn.setForeground(Color.WHITE);
        playAgainBtn.setFocusPainted(false);
        playAgainBtn.setPreferredSize(new Dimension(240, 44));
        playAgainBtn.addActionListener(e -> onPlayNewRun.run());

        JButton menuBtn = new JButton("Back to Map Selection");
        menuBtn.setFont(new Font("SansSerif", Font.BOLD, 15));
        menuBtn.setBackground(new Color(51, 65, 85));
        menuBtn.setForeground(Color.WHITE);
        menuBtn.setFocusPainted(false);
        menuBtn.setPreferredSize(new Dimension(210, 44));
        menuBtn.addActionListener(e -> onBackToMaps.run());

        btnPanel.add(playAgainBtn);
        btnPanel.add(Box.createHorizontalStrut(14));
        btnPanel.add(menuBtn);

        centerCard.add(skyArt);
        centerCard.add(Box.createVerticalStrut(20));
        centerCard.add(title);
        centerCard.add(Box.createVerticalStrut(8));
        centerCard.add(subtitle);
        centerCard.add(Box.createVerticalStrut(18));
        centerCard.add(flightDetailsLabel);
        centerCard.add(Box.createVerticalStrut(8));
        centerCard.add(statsLabel);
        centerCard.add(Box.createVerticalStrut(26));
        centerCard.add(btnPanel);

        add(centerCard, BorderLayout.CENTER);
    }

    public void updateSummary(GameState state) {
        long sec = state.getElapsedSeconds();
        long mins = sec / 60;
        long rem = sec % 60;
        flightDetailsLabel.setText(String.format(
                "Flight %s  |  Gate %s  |  Destination: %s",
                state.getEscapeFlightSummary(),
                state.getEscapeGateSummary(),
                state.getEscapeDestination()));
        statsLabel.setText(String.format(
                "Total Escape Time: %02d:%02d   •   Rooms Cleared: %d / %d   •   Clues Discovered: %d",
                mins,
                rem,
                state.getTotalRooms(),
                state.getTotalRooms(),
                state.getJournal().size()));
    }
}
