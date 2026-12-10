package com.escaperoom.ui;

import com.escaperoom.world.MapCatalogEntry;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import java.util.function.Consumer;

/**
 * Start screen presenting the 3 map choices (Small Airport playable now;
 * Police Station and Firehouse listed cleanly for upcoming expansions).
 */
public class MapSelectPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    public MapSelectPanel(List<MapCatalogEntry> catalog, Consumer<String> onSelectMap) {
        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(15, 23, 42));
        setBorder(BorderFactory.createEmptyBorder(34, 42, 30, 42));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("2D MINI ESCAPE ROOM");
        title.setFont(new Font("SansSerif", Font.BOLD, 30));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Choose a location to begin your single-player escape");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 16));
        subtitle.setForeground(new Color(148, 163, 184));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        header.add(title);
        header.add(Box.createVerticalStrut(6));
        header.add(subtitle);
        add(header, BorderLayout.NORTH);

        JPanel cardsGrid = new JPanel(new GridLayout(1, catalog.size(), 22, 0));
        cardsGrid.setOpaque(false);

        for (MapCatalogEntry entry : catalog) {
            cardsGrid.add(buildMapCard(entry, onSelectMap));
        }
        add(cardsGrid, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(new Color(30, 41, 59));
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(51, 65, 85), 1),
                BorderFactory.createEmptyBorder(12, 18, 12, 18)));

        JLabel controls = new JLabel(
                "Controls:  Arrow Keys = Move   |   Left-Click or E / Space = Inspect Clues, Flip Levers & Unlock Doors",
                SwingConstants.CENTER);
        controls.setFont(new Font("SansSerif", Font.PLAIN, 13));
        controls.setForeground(new Color(203, 213, 225));
        footer.add(controls, BorderLayout.CENTER);

        add(footer, BorderLayout.SOUTH);
    }

    private JPanel buildMapCard(MapCatalogEntry entry, Consumer<String> onSelectMap) {
        JPanel card = new JPanel(new BorderLayout(12, 12));
        card.setBackground(new Color(30, 41, 59));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        entry.isPlayable() ? new Color(56, 189, 248) : new Color(71, 85, 105),
                        entry.isPlayable() ? 2 : 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        JPanel topBanner = new JPanel();
        topBanner.setLayout(new BoxLayout(topBanner, BoxLayout.Y_AXIS));
        topBanner.setOpaque(false);

        JLabel badge = new JLabel(entry.isPlayable() ? "  PLAYABLE NOW  " : "  COMING SOON  ");
        badge.setOpaque(true);
        badge.setBackground(entry.isPlayable() ? new Color(22, 163, 74) : new Color(71, 85, 105));
        badge.setForeground(Color.WHITE);
        badge.setFont(new Font("SansSerif", Font.BOLD, 11));
        badge.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        badge.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel nameLabel = new JLabel(entry.getTitle());
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel metaLabel = new JLabel(
                entry.getRoomCount() + (entry.getRoomCount() == 1 ? " Room" : " Rooms")
                        + "  •  Est. " + entry.getEstimatedDuration());
        metaLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        metaLabel.setForeground(entry.isPlayable() ? new Color(56, 189, 248) : new Color(148, 163, 184));
        metaLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        topBanner.add(badge);
        topBanner.add(Box.createVerticalStrut(12));
        topBanner.add(nameLabel);
        topBanner.add(Box.createVerticalStrut(6));
        topBanner.add(metaLabel);
        card.add(topBanner, BorderLayout.NORTH);

        JLabel desc = new JLabel(
                "<html><body style='width:220px; line-height:1.4'>" + entry.getDescription() + "</body></html>");
        desc.setFont(new Font("SansSerif", Font.PLAIN, 14));
        desc.setForeground(new Color(203, 213, 225));
        desc.setVerticalAlignment(SwingConstants.TOP);
        card.add(desc, BorderLayout.CENTER);

        JButton playBtn = new JButton(entry.isPlayable() ? "Start " + entry.getTitle() : "In Development");
        playBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        playBtn.setPreferredSize(new Dimension(200, 44));
        playBtn.setFocusPainted(false);
        if (entry.isPlayable()) {
            playBtn.setBackground(entry.getThemeColor());
            playBtn.setForeground(Color.WHITE);
            playBtn.addActionListener(e -> onSelectMap.accept(entry.getId()));
        } else {
            playBtn.setBackground(new Color(51, 65, 85));
            playBtn.setForeground(new Color(148, 163, 184));
            playBtn.setEnabled(false);
        }
        card.add(playBtn, BorderLayout.SOUTH);

        return card;
    }
}
