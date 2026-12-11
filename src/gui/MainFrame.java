package gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import model.Role;
import model.User;
import service.AuthService;
import service.Term;
import ui.Avatar;
import ui.Chip;
import ui.Icons;
import ui.Logo;
import ui.PillButton;
import ui.TabStrip;
import ui.Theme;
import ui.Ui;

public class MainFrame extends JFrame {
    private final User user;
    private final CardLayout layout = new CardLayout();
    private final JPanel content = new JPanel(layout);
    private final Map<String, Screen> screens = new LinkedHashMap<>();
    private final TabStrip tabs = new TabStrip();
    private JLabel nameLabel;
    private Point dragAnchor;
    private Point windowAnchor;

    public MainFrame(User user) {
        this.user = user;
        setUndecorated(true);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1440, 900);
        setMinimumSize(new Dimension(1180, 760));
        setLocationRelativeTo(null);
        setTitle("Aula - Student Affairs");

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.CANVAS);
        root.add(buildAppBar(), BorderLayout.NORTH);
        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.add(buildNavStrip(), BorderLayout.NORTH);
        content.setOpaque(false);
        body.add(content, BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);
        setContentPane(root);

        buildScreens();
        String first = screens.keySet().iterator().next();
        tabs.select(first);
    }

    public User user() {
        return user;
    }

    public void navigate(String key) {
        if (!screens.containsKey(key)) {
            return;
        }
        tabs.select(key);
    }

    public void openRecord(String studentId) {
        Screen screen = screens.get("records");
        if (screen instanceof RecordsPanel) {
            ((RecordsPanel) screen).focusStudent(studentId);
            navigate("records");
        }
    }

    public void identityChanged() {
        if (nameLabel != null) {
            nameLabel.setText(displayName());
        }
    }

    public void ok(String message) {
        ui.Toast.success(content, message);
    }

    public void warn(String message) {
        ui.Toast.error(content, message);
    }

    private void show(String key) {
        layout.show(content, key);
        Screen screen = screens.get(key);
        if (screen != null) {
            screen.refresh();
        }
    }

    private void buildScreens() {
        if (user.getRole() == Role.ADMIN) {
            screens.put("overview", new OverviewPanel(this));
            screens.put("students", new StudentsPanel(this));
            screens.put("departments", new DepartmentsPanel(this));
            screens.put("courses", new CoursesPanel(this));
            screens.put("registration", new RegistrationPanel(this));
            screens.put("records", new RecordsPanel(this));
            screens.put("reports", new ReportsPanel(this));
            screens.put("profile", new ProfilePanel(this));
            tabs.add("overview", "Overview", "grid")
                    .add("students", "Students", "users")
                    .add("departments", "Departments", "building")
                    .add("courses", "Courses", "book")
                    .add("registration", "Registration", "clipboard")
                    .add("records", "Records", "cap")
                    .add("reports", "Reports", "chart")
                    .add("profile", "Profile", "user");
        } else if (user.getRole() == Role.INSTRUCTOR) {
            screens.put("overview", new OverviewPanel(this));
            screens.put("courses", new CoursesPanel(this));
            screens.put("grades", new GradesPanel(this));
            screens.put("attendance", new AttendancePanel(this));
            screens.put("records", new RecordsPanel(this));
            screens.put("reports", new ReportsPanel(this));
            screens.put("profile", new ProfilePanel(this));
            tabs.add("overview", "Overview", "grid")
                    .add("courses", "My courses", "book")
                    .add("grades", "Grades", "star")
                    .add("attendance", "Attendance", "calendar")
                    .add("records", "Records", "cap")
                    .add("reports", "Reports", "chart")
                    .add("profile", "Profile", "user");
        } else {
            screens.put("overview", new OverviewPanel(this));
            screens.put("registration", new RegistrationPanel(this));
            screens.put("records", new RecordsPanel(this));
            screens.put("profile", new ProfilePanel(this));
            tabs.add("overview", "Overview", "grid")
                    .add("registration", "My registration", "clipboard")
                    .add("records", "My record", "cap")
                    .add("profile", "Profile", "user");
        }
        for (Map.Entry<String, Screen> entry : screens.entrySet()) {
            content.add(entry.getValue(), entry.getKey());
        }
        tabs.onSelect(this::show);
    }

    private JPanel buildAppBar() {
        JPanel bar = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = Ui.smooth(graphics);
                g.setColor(Theme.INK);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.dispose();
            }
        };
        bar.setOpaque(false);
        bar.setPreferredSize(new Dimension(0, 68));
        bar.setBorder(BorderFactory.createEmptyBorder(0, 22, 0, 16));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.X_AXIS));
        left.add(new Logo(30, Theme.LIME, Theme.INK));
        left.add(Box.createHorizontalStrut(11));
        JLabel wordmark = new JLabel("AULA");
        wordmark.setFont(Theme.displayBold(20));
        wordmark.setForeground(Color.WHITE);
        left.add(wordmark);
        left.add(Box.createHorizontalStrut(14));
        left.add(new Chrome.Divider(Ui.alpha(Color.WHITE, 0.18f)));
        left.add(Box.createHorizontalStrut(14));
        JLabel sub = new JLabel(Ui.spaced("STUDENT AFFAIRS", 1));
        sub.setFont(Theme.mono(9));
        sub.setForeground(Ui.alpha(Color.WHITE, 0.55f));
        left.add(sub);

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.X_AXIS));
        Chip term = new Chip(Term.CURRENT.toUpperCase(), Theme.LIME, Ui.alpha(Color.WHITE, 0.10f));
        term.mono(true);
        right.add(term);
        right.add(Box.createHorizontalStrut(16));
        Avatar avatar = new Avatar(photo(), firstName(), lastName(), 32);
        avatar.ring(Ui.alpha(Color.WHITE, 0.25f));
        right.add(avatar);
        right.add(Box.createHorizontalStrut(10));
        JPanel who = new JPanel();
        who.setOpaque(false);
        who.setLayout(new BoxLayout(who, BoxLayout.Y_AXIS));
        JLabel name = new JLabel(displayName());
        nameLabel = name;
        name.setFont(Theme.bodyBold(12.5f));
        name.setForeground(Color.WHITE);
        name.setAlignmentX(LEFT_ALIGNMENT);
        JLabel role = new JLabel(Ui.spaced(user.getRole().label().toUpperCase(), 1));
        role.setFont(Theme.mono(8.5f));
        role.setForeground(Ui.alpha(Color.WHITE, 0.55f));
        role.setAlignmentX(LEFT_ALIGNMENT);
        who.add(name);
        who.add(role);
        right.add(who);
        right.add(Box.createHorizontalStrut(18));
        PillButton signOut = new PillButton("Sign out", "logout", PillButton.Kind.DARK_GHOST);
        signOut.compact();
        signOut.addActionListener(e -> signOut());
        right.add(signOut);
        right.add(Box.createHorizontalStrut(14));
        right.add(new Chrome.Divider(Ui.alpha(Color.WHITE, 0.18f)));
        right.add(Box.createHorizontalStrut(10));
        right.add(new WindowButton("minus", this));
        right.add(Box.createHorizontalStrut(4));
        right.add(new WindowButton("close", this));

        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        bar.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                dragAnchor = e.getPoint();
                windowAnchor = getLocation();
            }
        });
        bar.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (dragAnchor != null) {
                    setLocation(windowAnchor.x + e.getX() - dragAnchor.x, windowAnchor.y + e.getY() - dragAnchor.y);
                }
            }
        });
        return bar;
    }

    private JPanel buildNavStrip() {
        JPanel strip = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = Ui.smooth(graphics);
                g.setColor(Theme.SURFACE);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(Theme.LINE);
                g.fillRect(0, getHeight() - 1, getWidth(), 1);
                g.dispose();
            }
        };
        strip.setOpaque(false);
        strip.setPreferredSize(new Dimension(0, 64));
        strip.setBorder(BorderFactory.createEmptyBorder(0, 22, 0, 26));
        JPanel holder = new JPanel();
        holder.setOpaque(false);
        holder.setLayout(new BoxLayout(holder, BoxLayout.X_AXIS));
        holder.add(tabs);
        strip.add(holder, BorderLayout.WEST);

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.X_AXIS));
        right.add(Box.createHorizontalGlue());
        JLabel date = new JLabel(java.time.LocalDate.now().format(
                java.time.format.DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy")));
        date.setFont(Theme.mono(9.5f));
        date.setForeground(Theme.MUTED_LIGHT);
        right.add(date);
        strip.add(right, BorderLayout.EAST);
        return strip;
    }

    private String displayName() {
        return user.getDisplayName() == null ? user.getUsername() : user.getDisplayName();
    }

    private String firstName() {
        String[] parts = displayName().split(" ");
        return parts[0];
    }

    private String lastName() {
        String[] parts = displayName().split(" ");
        return parts.length > 1 ? parts[parts.length - 1] : "";
    }

    private String photo() {
        if (user.getRole() == Role.STUDENT) {
            model.Student student = new service.ProfileService().currentStudent();
            return student == null ? null : student.getPhoto();
        }
        if (user.getRole() == Role.INSTRUCTOR) {
            model.Instructor instructor = new service.ProfileService().currentInstructor();
            return instructor == null ? null : instructor.getPhoto();
        }
        return null;
    }

    private void signOut() {
        new AuthService().logout();
        dispose();
        new LoginFrame().setVisible(true);
    }

    private static class WindowButton extends JComponent {
        private final String icon;
        private final JFrame frame;
        private boolean hovered;

        WindowButton(String icon, JFrame frame) {
            this.icon = icon;
            this.frame = frame;
            setPreferredSize(new Dimension(30, 30));
            setMinimumSize(new Dimension(30, 30));
            setMaximumSize(new Dimension(30, 30));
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
                    if ("close".equals(icon)) {
                        System.exit(0);
                    } else {
                        frame.setState(JFrame.ICONIFIED);
                    }
                }
            });
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = Ui.smooth(graphics);
            if (hovered) {
                Ui.fillRound(g, Ui.alpha(Color.WHITE, 0.14f), 0, 0, getWidth(), getHeight(), 9);
            }
            Icons.paint(g, icon, (getWidth() - 15) / 2.0, (getHeight() - 15) / 2.0, 15, Ui.alpha(Color.WHITE, 0.8f));
            g.dispose();
        }
    }
}
