package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import model.User;
import service.AuthService;
import service.ServiceException;
import ui.Card;
import ui.Field;
import ui.Icons;
import ui.Images;
import ui.Logo;
import ui.PillButton;
import ui.Theme;
import ui.Ui;

public class LoginFrame extends JFrame {
    private final Field username = new Field("Username", "Your username", false);
    private final Field password = new Field("Password", "Your account password", true);
    private final JLabel error = new JLabel(" ");
    private final PillButton submit = new PillButton("Sign in", "arrow-right", PillButton.Kind.LIME);

    public LoginFrame() {
        setUndecorated(true);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setTitle("Aula - Sign in");
        setSize(1180, 742);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.CANVAS);
        root.add(new Hero(), BorderLayout.WEST);
        root.add(buildForm(), BorderLayout.CENTER);
        root.add(buildClose(), BorderLayout.EAST);
        setContentPane(root);
        getRootPane().setDefaultButton(submit);
        submit.addActionListener(e -> signIn());
        username.input().addActionListener(e -> signIn());
        password.input().addActionListener(e -> signIn());
        javax.swing.SwingUtilities.invokeLater(username.input()::requestFocusInWindow);
    }

    private JPanel buildForm() {
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(Theme.CANVAS);
        right.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 60));

        Card card = new Card();
        card.padding(34, 36, 28, 36);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(420, 470));

        JLabel eyebrow = new JLabel(Ui.spaced("SIGN IN", 2));
        eyebrow.setFont(Theme.mono(9.5f));
        eyebrow.setForeground(Theme.VIOLET);
        eyebrow.setAlignmentX(LEFT_ALIGNMENT);
        JLabel title = new JLabel("Welcome back");
        title.setFont(Theme.displayBold(32));
        title.setForeground(Theme.INK);
        title.setAlignmentX(LEFT_ALIGNMENT);
        title.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        JLabel sub = new JLabel("<html>Use the account issued by the registrar's office.</html>");
        sub.setFont(Theme.body(12));
        sub.setForeground(Theme.MUTED);
        sub.setAlignmentX(LEFT_ALIGNMENT);
        sub.setBorder(BorderFactory.createEmptyBorder(8, 0, 22, 0));

        username.setAlignmentX(LEFT_ALIGNMENT);
        password.setAlignmentX(LEFT_ALIGNMENT);
        username.setMaximumSize(new Dimension(Integer.MAX_VALUE, 78));
        password.setMaximumSize(new Dimension(Integer.MAX_VALUE, 78));

        error.setFont(Theme.body(11.5f));
        error.setForeground(Theme.CORAL);
        error.setAlignmentX(LEFT_ALIGNMENT);
        error.setBorder(BorderFactory.createEmptyBorder(6, 2, 6, 0));

        submit.setAlignmentX(LEFT_ALIGNMENT);
        submit.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        submit.setPreferredSize(new Dimension(300, 46));

        JLabel hint = new JLabel("<html>Forgot your password? Ask the registrar's office to reset it.</html>");
        hint.setFont(Theme.body(11));
        hint.setForeground(Theme.MUTED_LIGHT);
        hint.setAlignmentX(LEFT_ALIGNMENT);
        hint.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));

        card.add(eyebrow);
        card.add(title);
        card.add(sub);
        card.add(username);
        card.add(Box.createVerticalStrut(4));
        card.add(password);
        card.add(error);
        card.add(submit);
        card.add(Box.createVerticalGlue());
        card.add(hint);
        right.add(card);
        return right;
    }

    private JComponent buildClose() {
        JComponent close = new JComponent() {
            private boolean hovered;

            {
                setPreferredSize(new Dimension(46, 46));
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hovered = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        hovered = false;
                        repaint();
                    }

                    @Override
                    public void mousePressed(MouseEvent e) {
                        System.exit(0);
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = Ui.smooth(graphics);
                if (hovered) {
                    Ui.fillRound(g, Theme.LINE, 4, 8, 34, 34, 10);
                }
                Icons.paint(g, "close", 12, 16, 18, Theme.MUTED);
                g.dispose();
            }
        };
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(close, BorderLayout.NORTH);
        holder.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
        return holder;
    }

    private void signIn() {
        error.setText(" ");
        username.clearError();
        password.clearError();
        try {
            User user = new AuthService().login(username.getText(), password.getText());
            dispose();
            new MainFrame(user).setVisible(true);
        } catch (ServiceException ex) {
            error.setText(ex.getMessage());
            if (username.getText().trim().isEmpty()) {
                username.setError("Required");
            } else {
                password.setError("Check your password");
            }
        }
    }

    private static class Hero extends JComponent {
        private final BufferedImage image = Images.load("hero-lecture.jpg");

        Hero() {
            setPreferredSize(new Dimension(600, 742));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = Ui.smooth(graphics);
            int w = getWidth();
            int h = getHeight();
            BufferedImage cover = Images.cover(image, w, h);
            if (cover != null) {
                g.drawImage(cover, 0, 0, null);
            } else {
                g.setColor(Theme.INK);
                g.fillRect(0, 0, w, h);
            }
            g.setPaint(new GradientPaint(0, 0, Ui.alpha(Theme.INK, 0.55f), 0, h, Ui.alpha(Theme.INK, 0.94f)));
            g.fillRect(0, 0, w, h);
            g.setPaint(new GradientPaint(0, 0, Ui.alpha(Theme.VIOLET, 0.30f), w, h, Ui.alpha(Theme.INK, 0.05f)));
            g.fillRect(0, 0, w, h);

            Logo logo = new Logo(34, Theme.LIME, Theme.INK);
            logo.setBounds(44, 40, 34, 34);
            logo.paint(g);
            g.setFont(Theme.displayBold(19));
            g.setColor(Color.WHITE);
            g.drawString("AULA", 90, 63);
            g.setFont(Theme.mono(8.5f));
            g.setColor(Ui.alpha(Color.WHITE, 0.6f));
            g.drawString(Ui.spaced("STUDENT AFFAIRS", 1), 90, 78);

            int left = 46;
            g.setFont(Theme.mono(9.5f));
            g.setColor(Theme.LIME);
            g.drawString(Ui.spaced("FACULTY OF COMPUTERS AND AI", 1), left, h - 250);

            g.setFont(Theme.displayBold(44));
            g.setColor(Color.WHITE);
            g.drawString("Every record,", left, h - 190);
            g.drawString("in one place.", left, h - 138);

            g.setFont(Theme.body(13));
            g.setColor(Ui.alpha(Color.WHITE, 0.72f));
            List<String> lines = Ui.wrap("Registrations, grades, attendance and reports for the whole faculty, "
                    + "without the paperwork.", g.getFontMetrics(), w - 110);
            int y = h - 108;
            for (String line : lines) {
                g.drawString(line, left, y);
                y += 20;
            }

            g.setColor(Ui.alpha(Color.WHITE, 0.16f));
            g.fillRect(left, h - 58, w - 100, 1);
            g.setFont(Theme.mono(9.5f));
            g.setColor(Ui.alpha(Color.WHITE, 0.6f));
            g.drawString("FALL 2026   ·   34 STUDENTS   ·   19 COURSES", left, h - 32);
            g.dispose();
        }
    }
}
