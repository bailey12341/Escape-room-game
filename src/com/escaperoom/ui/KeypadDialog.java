package com.escaperoom.ui;

import com.escaperoom.model.DoorObject;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.KeyEvent;
import java.util.function.Function;

/**
 * Interactive keypad modal supporting both mouse button taps and keyboard entry.
 */
public class KeypadDialog extends JDialog {
    private static final long serialVersionUID = 1L;
    private final JTextField codeField;
    private final JLabel feedbackLabel;
    private final Function<String, Boolean> submitHandler;

    public KeypadDialog(
            JFrame owner,
            DoorObject door,
            boolean includeGateLetters,
            Function<String, Boolean> submitHandler) {
        super(owner, door.getKeypadTitle(), true);
        this.submitHandler = submitHandler;
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(new Color(15, 23, 42));
        root.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JPanel top = new JPanel(new BorderLayout(6, 6));
        top.setOpaque(false);

        JLabel title = new JLabel(door.getKeypadTitle());
        title.setFont(new Font("SansSerif", Font.BOLD, 17));
        title.setForeground(new Color(56, 189, 248));
        top.add(title, BorderLayout.NORTH);

        JLabel subtitle = new JLabel("<html><body style='width:340px'>" + door.getKeypadSubtitle() + "</body></html>");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(new Color(203, 213, 225));
        top.add(subtitle, BorderLayout.CENTER);

        codeField = new JTextField();
        codeField.setFont(new Font("Monospaced", Font.BOLD, 24));
        codeField.setHorizontalAlignment(SwingConstants.CENTER);
        codeField.setBackground(new Color(30, 41, 59));
        codeField.setForeground(new Color(250, 204, 21));
        codeField.setCaretColor(Color.WHITE);
        codeField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(71, 85, 105), 2),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        top.add(codeField, BorderLayout.SOUTH);

        root.add(top, BorderLayout.NORTH);

        JPanel padContainer = new JPanel(new BorderLayout(8, 8));
        padContainer.setOpaque(false);

        if (includeGateLetters) {
            JPanel lettersRow = new JPanel(new GridLayout(1, 4, 8, 8));
            lettersRow.setOpaque(false);
            for (String letter : new String[]{"A", "B", "C", "D"}) {
                lettersRow.add(createPadButton(letter, new Color(51, 65, 85), new Color(250, 204, 21)));
            }
            padContainer.add(lettersRow, BorderLayout.NORTH);
        }

        JPanel numGrid = new JPanel(new GridLayout(4, 3, 8, 8));
        numGrid.setOpaque(false);
        String[] keys = {"1", "2", "3", "4", "5", "6", "7", "8", "9", "CLR", "0", "DEL"};
        for (String key : keys) {
            if ("CLR".equals(key)) {
                JButton clearBtn = createActionButton("CLR", new Color(127, 29, 29));
                clearBtn.addActionListener(e -> {
                    codeField.setText("");
                    codeField.requestFocusInWindow();
                });
                numGrid.add(clearBtn);
            } else if ("DEL".equals(key)) {
                JButton delBtn = createActionButton("DEL", new Color(71, 85, 105));
                delBtn.addActionListener(e -> {
                    String cur = codeField.getText();
                    if (!cur.isEmpty()) {
                        codeField.setText(cur.substring(0, cur.length() - 1));
                    }
                    codeField.requestFocusInWindow();
                });
                numGrid.add(delBtn);
            } else {
                numGrid.add(createPadButton(key, new Color(30, 41, 59), Color.WHITE));
            }
        }
        padContainer.add(numGrid, BorderLayout.CENTER);
        root.add(padContainer, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(8, 8));
        bottom.setOpaque(false);

        feedbackLabel = new JLabel("Enter code and click Unlock (or press Enter).");
        feedbackLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        feedbackLabel.setForeground(new Color(148, 163, 184));
        bottom.add(feedbackLabel, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new GridLayout(1, 2, 10, 0));
        buttons.setOpaque(false);

        JButton cancelBtn = createActionButton("Cancel", new Color(51, 65, 85));
        cancelBtn.addActionListener(e -> dispose());

        JButton unlockBtn = createActionButton("Unlock Door", new Color(22, 163, 74));
        unlockBtn.addActionListener(e -> attemptSubmit());

        buttons.add(cancelBtn);
        buttons.add(unlockBtn);
        bottom.add(buttons, BorderLayout.SOUTH);

        root.add(bottom, BorderLayout.SOUTH);
        setContentPane(root);

        getRootPane().setDefaultButton(unlockBtn);
        getRootPane().registerKeyboardAction(
                e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JPanel.WHEN_IN_FOCUSED_WINDOW);

        pack();
        setLocationRelativeTo(owner);
        codeField.requestFocusInWindow();
    }

    private JButton createPadButton(String label, Color bg, Color fg) {
        JButton btn = new JButton(label);
        btn.setFont(new Font("Monospaced", Font.BOLD, 16));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(76, 42));
        btn.addActionListener(e -> {
            if (codeField.getText().length() < 8) {
                codeField.setText(codeField.getText() + label);
            }
            codeField.requestFocusInWindow();
        });
        return btn;
    }

    private JButton createActionButton(String label, Color bg) {
        JButton btn = new JButton(label);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(110, 40));
        return btn;
    }

    private void attemptSubmit() {
        String attempt = codeField.getText().trim();
        if (attempt.isEmpty()) {
            feedbackLabel.setText("Please enter a code first.");
            feedbackLabel.setForeground(new Color(251, 191, 36));
            return;
        }
        boolean accepted = submitHandler.apply(attempt);
        if (accepted) {
            dispose();
        } else {
            feedbackLabel.setText("Incorrect code. Re-read your Clue Journal notes and try again!");
            feedbackLabel.setForeground(new Color(248, 113, 113));
            codeField.selectAll();
            codeField.requestFocusInWindow();
        }
    }
}
