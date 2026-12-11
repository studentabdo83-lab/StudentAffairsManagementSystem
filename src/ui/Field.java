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
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class Field extends JPanel {
    private final JTextField input;
    private final String placeholder;
    private final JLabel message;
    private final JLabel caption;
    private boolean focused;
    private boolean invalid;

    public Field(String label, String placeholder, boolean password) {
        super(new BorderLayout());
        this.placeholder = placeholder == null ? "" : placeholder;
        setOpaque(false);
        caption = new JLabel(Ui.spaced(label.toUpperCase(), 1));
        caption.setFont(Theme.mono(10));
        caption.setForeground(Theme.MUTED);
        caption.setBorder(BorderFactory.createEmptyBorder(0, 2, 6, 0));
        input = password ? new JPasswordField() : new JTextField();
        input.setOpaque(false);
        input.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
        input.setFont(Theme.body(13));
        input.setForeground(Theme.INK);
        input.setCaretColor(Theme.VIOLET);
        input.setSelectionColor(Theme.TINT_VIOLET);
        input.setSelectedTextColor(Theme.INK);
        input.addFocusListener(new FocusAdapter() {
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
        message = new JLabel(" ");
        message.setFont(Theme.body(11));
        message.setForeground(Theme.CORAL);
        message.setBorder(BorderFactory.createEmptyBorder(5, 2, 0, 0));
        add(caption, BorderLayout.NORTH);
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(input, BorderLayout.CENTER);
        holder.setPreferredSize(new Dimension(120, 42));
        add(holder, BorderLayout.CENTER);
        add(message, BorderLayout.SOUTH);
    }

    public String getText() {
        return input.getText();
    }

    public void setText(String value) {
        input.setText(value == null ? "" : value);
    }

    public void setLabel(String label) {
        caption.setText(Ui.spaced(label.toUpperCase(), 1));
    }

    public void setEditable(boolean editable) {
        input.setEditable(editable);
        input.setForeground(editable ? Theme.INK : Theme.MUTED);
    }

    public void setError(String error) {
        invalid = error != null;
        message.setText(error == null ? " " : error);
        repaint();
    }

    public void clearError() {
        setError(null);
    }

    public JTextField input() {
        return input;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = Ui.smooth(graphics);
        int w = getWidth();
        int top = 22;
        int h = 42;
        Color fill = input.isEditable() ? Theme.SURFACE : Theme.CANVAS;
        Ui.fillRound(g, fill, 0, top, w, h, 11);
        Color border = invalid ? Theme.CORAL : (focused ? Theme.VIOLET : Theme.LINE);
        Ui.drawRound(g, border, focused || invalid ? 1.6f : 1f, 0, top, w, h, 11);
        if (input.getText().isEmpty() && !placeholder.isEmpty()) {
            g.setFont(Theme.body(13));
            g.setColor(Theme.MUTED_LIGHT);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(placeholder, 15, top + (h - fm.getHeight()) / 2 + fm.getAscent());
        }
        g.dispose();
        super.paintComponent(graphics);
    }
}
