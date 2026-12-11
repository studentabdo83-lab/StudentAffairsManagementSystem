package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class Modal extends JDialog {
    private final JPanel form = new JPanel();
    private final JLabel error = new JLabel(" ");
    private final PillButton primary;
    private Runnable onAccept;
    private boolean accepted;

    public Modal(Window owner, String eyebrow, String title, String subtitle) {
        super(owner, ModalityType.APPLICATION_MODAL);
        setUndecorated(true);
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.CANVAS);
        root.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        Card card = new Card(new BorderLayout(0, 16));
        card.padding(26, 28, 22, 28);

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel top = new JLabel(Ui.spaced(eyebrow.toUpperCase(), 1));
        top.setFont(Theme.mono(9.5f));
        top.setForeground(Theme.VIOLET);
        top.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel heading = new JLabel(title);
        heading.setFont(Theme.displayBold(23));
        heading.setForeground(Theme.INK);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        heading.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        JLabel sub = new JLabel(subtitle == null ? " " : subtitle);
        sub.setFont(Theme.body(12));
        sub.setForeground(Theme.MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
        header.add(top);
        header.add(heading);
        header.add(sub);

        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(460, 40));

        JPanel footer = new JPanel(new BorderLayout(0, 10));
        footer.setOpaque(false);
        error.setFont(Theme.body(11.5f));
        error.setForeground(Theme.CORAL);
        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.X_AXIS));
        PillButton cancel = new PillButton("Cancel", null, PillButton.Kind.OUTLINE);
        cancel.addActionListener(e -> dispose());
        primary = new PillButton("Save", null, PillButton.Kind.LIME);
        primary.addActionListener(e -> {
            if (onAccept != null) {
                try {
                    onAccept.run();
                } catch (RuntimeException ex) {
                    error.setText(ex.getMessage() == null ? "Something went wrong." : ex.getMessage());
                    return;
                }
            }
            accepted = true;
            dispose();
        });
        buttons.add(Box.createHorizontalGlue());
        buttons.add(cancel);
        buttons.add(Box.createHorizontalStrut(10));
        buttons.add(primary);
        footer.add(error, BorderLayout.NORTH);
        footer.add(buttons, BorderLayout.SOUTH);

        card.add(header, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        root.add(card, BorderLayout.CENTER);
        setContentPane(root);
        getRootPane().registerKeyboardAction(e -> dispose(),
                javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    public JPanel form() {
        return form;
    }

    public void addRow(JComponent component) {
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        component.setMaximumSize(new Dimension(Integer.MAX_VALUE, component.getPreferredSize().height));
        form.add(component);
        form.add(Box.createVerticalStrut(10));
        form.setPreferredSize(null);
    }

    public void addRow(JComponent left, JComponent right) {
        JPanel row = new JPanel();
        row.setOpaque(false);
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
        left.setAlignmentY(Component.TOP_ALIGNMENT);
        right.setAlignmentY(Component.TOP_ALIGNMENT);
        row.add(left);
        row.add(Box.createHorizontalStrut(12));
        row.add(right);
        addRow(row);
    }

    public void primaryText(String text) {
        primary.setText(text);
        primary.revalidate();
    }

    public void primaryKind(PillButton.Kind kind) {
        primary.kind(kind);
    }

    public void addText(String text) {
        JLabel label = new JLabel("<html><div style='width:420px'>" + text + "</div></html>");
        label.setFont(Theme.body(12.5f));
        label.setForeground(Theme.MUTED);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        form.add(label);
    }

    public void onAccept(Runnable action) {
        this.onAccept = action;
    }

    public boolean open() {
        pack();
        if (getWidth() < 580) {
            setSize(580, getHeight());
        }
        setLocationRelativeTo(getOwner());
        setVisible(true);
        return accepted;
    }

    public void showError(String message) {
        error.setText(message);
        SwingUtilities.invokeLater(this::pack);
    }
}
