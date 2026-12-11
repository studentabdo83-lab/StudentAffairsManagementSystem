package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class SearchBox extends JPanel {
    private final JTextField field = new JTextField();
    private final String placeholder;
    private boolean focused;

    public SearchBox(String placeholder) {
        super(new BorderLayout());
        this.placeholder = placeholder;
        setOpaque(false);
        setPreferredSize(new Dimension(240, 40));
        field.setOpaque(false);
        field.setBorder(BorderFactory.createEmptyBorder(0, 34, 0, 12));
        field.setFont(Theme.body(13));
        field.setForeground(Theme.INK);
        field.setCaretColor(Theme.VIOLET);
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                focused = true;
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                focused = false;
                repaint();
            }
        });
        add(field, BorderLayout.CENTER);
    }

    public String getText() {
        return field.getText();
    }

    public void setText(String value) {
        field.setText(value);
    }

    public void onChange(Runnable action) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                action.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                action.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                action.run();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = Ui.smooth(graphics);
        int w = getWidth();
        int h = getHeight();
        Ui.fillRound(g, Theme.SURFACE, 0, 0, w, h, h);
        Ui.drawRound(g, focused ? Theme.VIOLET : Theme.LINE, focused ? 1.6f : 1f, 0, 0, w, h, h);
        Icons.paint(g, "search", 11, (h - 16) / 2.0, 16, focused ? Theme.VIOLET : Theme.MUTED_LIGHT);
        if (field.getText().isEmpty() && !placeholder.isEmpty()) {
            g.setFont(Theme.body(12.5f));
            g.setColor(Theme.MUTED_LIGHT);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(placeholder, 34, (h - fm.getHeight()) / 2 + fm.getAscent());
        }
        g.dispose();
        super.paintComponent(graphics);
    }
}
