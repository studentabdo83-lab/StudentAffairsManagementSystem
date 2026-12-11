package gui;

import java.awt.BorderLayout;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import ui.Ui;

public abstract class Screen extends JPanel {
    protected final MainFrame frame;
    protected final JPanel column = new JPanel();

    public Screen(MainFrame frame) {
        super(new BorderLayout());
        this.frame = frame;
        setOpaque(false);
        column.setOpaque(false);
        column.setLayout(new javax.swing.BoxLayout(column, javax.swing.BoxLayout.Y_AXIS));
        column.setBorder(javax.swing.BorderFactory.createEmptyBorder(26, 30, 34, 30));
        JScrollPane scroll = new JScrollPane(column);
        scroll.setBorder(javax.swing.BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        Ui.styleScroll(scroll);
        add(scroll, BorderLayout.CENTER);
    }

    protected void addRow(java.awt.Component component) {
        component.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, component.getPreferredSize().height));
        column.add(component);
    }

    protected void addBlock(java.awt.Component component) {
        column.add(component);
    }

    public abstract void refresh();
}
