package com.escaperoom.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.KeyEvent;

/**
 * Clean, stylized modal viewer for memos, wall boards, terminals, and signs.
 */
public class ClueDialog extends JDialog {
    private static final long serialVersionUID = 1L;

    public ClueDialog(JFrame owner, String title, String body, String style) {
        super(owner, title, true);
        setLayout(new BorderLayout(12, 12));
        setResizable(false);

        Color bgColor;
        Color cardBg;
        Color fgColor;
        Color headerColor;

        if ("LED_BOARD".equals(style)) {
            bgColor = new Color(15, 23, 42);
            cardBg = new Color(17, 24, 39);
            fgColor = new Color(250, 204, 21);
            headerColor = new Color(56, 189, 248);
        } else if ("MONITOR".equals(style)) {
            bgColor = new Color(15, 23, 42);
            cardBg = new Color(10, 32, 46);
            fgColor = new Color(165, 243, 252);
            headerColor = new Color(34, 211, 238);
        } else if ("PLAQUE".equals(style)) {
            bgColor = new Color(30, 41, 59);
            cardBg = new Color(241, 245, 249);
            fgColor = new Color(15, 23, 42);
            headerColor = new Color(226, 232, 240);
        } else {
            // PAPER / CLIPBOARD / TICKET
            bgColor = new Color(30, 41, 59);
            cardBg = new Color(254, 252, 238);
            fgColor = new Color(30, 41, 59);
            headerColor = new Color(253, 230, 138);
        }

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(bgColor);
        root.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 17));
        titleLabel.setForeground(headerColor);
        root.add(titleLabel, BorderLayout.NORTH);

        JTextArea textArea = new JTextArea(body);
        textArea.setEditable(false);
        textArea.setLineWrap(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        textArea.setBackground(cardBg);
        textArea.setForeground(fgColor);
        textArea.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        textArea.setCaretPosition(0);

        JScrollPane scroll = new JScrollPane(textArea);
        scroll.setPreferredSize(new Dimension(540, 290));
        scroll.setBorder(BorderFactory.createLineBorder(new Color(71, 85, 105), 1));
        root.add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);

        JLabel hintLabel = new JLabel("Saved to Notes & Clues Journal (when applicable). Press Enter or Esc to close.");
        hintLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        hintLabel.setForeground(new Color(148, 163, 184));
        footer.add(hintLabel, BorderLayout.WEST);

        JButton closeBtn = new JButton("Close");
        closeBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        closeBtn.setFocusPainted(false);
        closeBtn.addActionListener(e -> dispose());
        footer.add(closeBtn, BorderLayout.EAST);

        root.add(footer, BorderLayout.SOUTH);
        setContentPane(root);

        getRootPane().setDefaultButton(closeBtn);
        getRootPane().registerKeyboardAction(
                e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JPanel.WHEN_IN_FOCUSED_WINDOW);

        pack();
        setLocationRelativeTo(owner);
    }
}
