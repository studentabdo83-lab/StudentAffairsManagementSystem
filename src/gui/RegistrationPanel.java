package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.AbstractTableModel;
import model.Course;
import model.Registration;
import model.Role;
import model.Student;
import model.StudentStatus;
import service.CourseService;
import service.DashboardService;
import service.Directory;
import service.ProfileService;
import service.RegistrationService;
import service.ServiceException;
import service.StudentService;
import service.Term;
import ui.Avatar;
import ui.Card;
import ui.Chip;
import ui.EmptyState;
import ui.Modal;
import ui.PillButton;
import ui.SearchBox;
import ui.Tables;
import ui.Theme;
import ui.TwoLine;
import ui.Ui;

public class RegistrationPanel extends Screen {
    private static final int STUDENT_ROW = 56;
    private static final int REGISTERED_ROW = 56;
    private final RegistrationService service = new RegistrationService();
    private final StudentService students = new StudentService();
    private final CourseService courses = new CourseService();
    private final DashboardService dash = new DashboardService();
    private final Directory directory = new Directory();
    private final boolean admin;
    private final SearchBox search = new SearchBox("Find a student");
    private final JPanel studentList = new JPanel();
    private final JPanel summary = new JPanel(new BorderLayout(16, 0));
    private final JPanel registered = new JPanel() {
        @Override
        public java.awt.Dimension getPreferredSize() {
            java.awt.Dimension size = super.getPreferredSize();
            if (getParent() != null && getParent().getWidth() > 0) {
                size.width = getParent().getWidth();
            }
            return size;
        }
    };
    private JPanel rightColumn;
    private JScrollPane studentScroll;
    private JScrollPane registeredScroll;
    private Card registeredCard;
    private final OptionModel model = new OptionModel();
    private final JTable table = new JTable(model);
    private final JLabel credits = new JLabel();
    private String selectedId;

    public RegistrationPanel(MainFrame frame) {
        super(frame);
        admin = frame.user().getRole() == Role.ADMIN;
        if (!admin) {
            Student own = new ProfileService().currentStudent();
            selectedId = own == null ? null : own.getId();
        } else {
            List<Student> all = students.search("", 0, "", "", null);
            selectedId = all.isEmpty() ? null : all.get(0).getId();
        }
        build();
    }

    private void build() {
        column.add(Chrome.header("Registration", admin ? "Register students" : "My registration",
                admin ? "Register a student in a course, or drop a course from their registration. "
                        + "Prerequisites and capacity are checked before anything is saved."
                        : "Your registered courses for " + Term.CURRENT + "."));

        if (admin) {
            Card picker = new Card(new BorderLayout(0, 10));
            picker.add(Chrome.section("Student", "Choose who you are registering"), BorderLayout.NORTH);
            search.onChange(this::refreshList);
            search.setPreferredSize(new Dimension(260, 40));
            JPanel searchHolder = new JPanel(new BorderLayout());
            searchHolder.setOpaque(false);
            searchHolder.add(search, BorderLayout.CENTER);
            searchHolder.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
            JPanel holder = new JPanel(new BorderLayout(0, 6));
            holder.setOpaque(false);
            holder.add(searchHolder, BorderLayout.NORTH);
            studentList.setOpaque(false);
            studentList.setLayout(new BoxLayout(studentList, BoxLayout.Y_AXIS));
            JScrollPane scroll = new JScrollPane(studentList);
            studentScroll = scroll;
            scroll.setBorder(BorderFactory.createEmptyBorder());
            scroll.getViewport().setOpaque(false);
            scroll.setOpaque(false);
            scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            Ui.styleScroll(scroll);
            scroll.setPreferredSize(new Dimension(300, STUDENT_ROW * 5));
            holder.add(scroll, BorderLayout.CENTER);
            picker.add(holder, BorderLayout.CENTER);
            fit(picker, 400, 439);

            summary.setOpaque(false);
            Card summaryCard = new Card(new BorderLayout(0, 4));
            summaryCard.add(Chrome.section("Selected student", null), BorderLayout.NORTH);
            summaryCard.add(summary, BorderLayout.CENTER);
            fit(summaryCard, 400, 155);

            registeredCard = new Card(new BorderLayout(0, 8));
            registeredCard.add(Chrome.section("Registered this term", "Drop a course to free the seat"),
                    BorderLayout.NORTH);
            registered.setOpaque(false);
            registered.setLayout(new BoxLayout(registered, BoxLayout.Y_AXIS));
            registeredScroll = new JScrollPane(registered);
            registeredScroll.setBorder(BorderFactory.createEmptyBorder());
            registeredScroll.getViewport().setOpaque(false);
            registeredScroll.setOpaque(false);
            registeredScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            Ui.styleScroll(registeredScroll);
            registeredCard.add(registeredScroll, BorderLayout.CENTER);
            fit(registeredCard, 0, 271);

            JPanel left = new JPanel();
            left.setOpaque(false);
            left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
            JPanel right = new JPanel();
            rightColumn = right;
            right.setOpaque(false);
            right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
            picker.setAlignmentX(Component.LEFT_ALIGNMENT);
            summaryCard.setAlignmentX(Component.LEFT_ALIGNMENT);
            registeredCard.setAlignmentX(Component.CENTER_ALIGNMENT);
            left.add(picker);
            left.add(Box.createVerticalStrut(14));
            left.add(summaryCard);
            column.add(Chrome.split(0.62, 2.1, left, right));
        } else {
            summary.setOpaque(false);
            Card summaryCard = new Card(new BorderLayout(0, 4));
            summaryCard.add(Chrome.section("My details", "Registration status for " + Term.CURRENT), BorderLayout.NORTH);
            summaryCard.add(summary, BorderLayout.CENTER);
            column.add(summaryCard);
            column.add(Box.createVerticalStrut(14));
            Card registeredCard = new Card(new BorderLayout(0, 8));
            registeredCard.add(Chrome.section("Registered this term", "Ask the registrar to change a registration"),
                    BorderLayout.NORTH);
            registered.setOpaque(false);
            registered.setLayout(new BoxLayout(registered, BoxLayout.Y_AXIS));
            registeredCard.add(registered, BorderLayout.CENTER);
            column.add(registeredCard);
            column.add(Box.createVerticalStrut(14));
        }

        if (!admin) {
            return;
        }
        Tables.style(table);
        int[] widths = {190, 98, 156, 86, 155};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
            table.getColumnModel().getColumn(i).setMinWidth(widths[i]);
        }
        table.getColumnModel().getColumn(0).setCellRenderer(new OptionCell(0));
        table.getColumnModel().getColumn(1).setCellRenderer(new OptionCell(1));
        table.getColumnModel().getColumn(2).setCellRenderer(new OptionCell(2));
        table.getColumnModel().getColumn(3).setCellRenderer(new OptionCell(3));
        table.getColumnModel().getColumn(4).setCellRenderer(new OptionCell(4));
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    registerSelected();
                }
            }
        });

        Card available = new Card(new BorderLayout(0, 8));
        PillButton register = new PillButton("Register selected course", "plus", PillButton.Kind.LIME);
        register.addActionListener(e -> registerSelected());
        credits.setFont(Theme.mono(9.5f));
        credits.setForeground(Theme.MUTED);
        available.add(Chrome.section("Available courses",
                "Every course open in " + Term.CURRENT + ". Ineligible rows explain why.", credits, register),
                BorderLayout.NORTH);
        JScrollPane courseScroll = Tables.scroll(table);
        courseScroll.setPreferredSize(new Dimension(0, table.getTableHeader().getPreferredSize().height
                + table.getRowHeight() * 3));
        final boolean[] snapping = new boolean[1];
        courseScroll.getVerticalScrollBar().addAdjustmentListener(event -> {
            if (snapping[0]) {
                return;
            }
            int row = table.getRowHeight();
            int snapped = Math.round(event.getValue() / (float) row) * row;
            if (snapped != event.getValue()) {
                snapping[0] = true;
                courseScroll.getVerticalScrollBar().setValue(snapped);
                snapping[0] = false;
            }
        });
        final JPanel tableHolder = new JPanel(new BorderLayout());
        tableHolder.setOpaque(false);
        tableHolder.add(courseScroll, BorderLayout.CENTER);
        final JPanel tableTail = new JPanel();
        tableTail.setOpaque(false);
        tableHolder.add(tableTail, BorderLayout.SOUTH);
        tableHolder.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent event) {
                int row = table.getRowHeight();
                int header = table.getTableHeader().getPreferredSize().height;
                int height = tableHolder.getHeight();
                int rows = Math.max(1, (height - header) / row);
                int pad = height - (header + rows * row);
                if (tableTail.getHeight() != pad) {
                    tableTail.setPreferredSize(new Dimension(0, pad));
                    tableHolder.revalidate();
                }
            }
        });
        available.add(tableHolder, BorderLayout.CENTER);
        fit(available, 0, 323);
        if (rightColumn != null) {
            rightColumn.add(registeredCard);
            rightColumn.add(Box.createVerticalStrut(14));
            rightColumn.add(available);
            rightColumn.revalidate();
        } else {
            column.add(available);
        }
    }

    @Override
    public void refresh() {
        if (admin) {
            refreshList();
        }
        refreshDetail();
    }

    private void refreshList() {
        studentList.removeAll();
        List<Student> found = students.search(search.getText(), 0, "", "", null);
        for (Student student : found) {
            studentList.add(studentRow(student));
        }
        if (found.isEmpty()) {
            studentList.add(new EmptyState("users", "No students found", "Try another name or clear the search."));
        }
        if (studentScroll != null) {
            padToRows(studentList, studentScroll, STUDENT_ROW);
        }
        studentList.revalidate();
        studentList.repaint();
        if (studentScroll != null) {
            studentScroll.getViewport().setViewPosition(new java.awt.Point(0, 0));
        }
    }

    private static void padToRows(JPanel list, JScrollPane pane, int rowHeight) {
        int viewport = pane.getViewport().getHeight();
        if (viewport <= 0 || list.getPreferredSize().height <= viewport) {
            return;
        }
        int remainder = viewport % rowHeight;
        if (remainder == 0) {
            return;
        }
        JPanel filler = new JPanel();
        filler.setOpaque(false);
        filler.setPreferredSize(new Dimension(0, rowHeight - remainder));
        filler.setMaximumSize(new Dimension(Integer.MAX_VALUE, rowHeight - remainder));
        list.add(filler);
    }

    private static void fit(javax.swing.JComponent card, int width, int height) {
        card.setPreferredSize(new Dimension(width, height));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
    }

    private JPanel studentRow(Student student) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        boolean active = student.getId().equals(selectedId);
        JPanel inner = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(java.awt.Graphics graphics) {
                Graphics2D g = Ui.smooth(graphics);
                if (active) {
                    Ui.fillRound(g, Theme.TINT_VIOLET, 0, 0, getWidth(), getHeight(), 12);
                }
                g.dispose();
            }
        };
        inner.setOpaque(false);
        inner.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        Avatar avatar = new Avatar(student.getPhoto(), student.getFirstName(), student.getLastName(), 30);
        JPanel left = new JPanel(new BorderLayout(10, 0));
        left.setOpaque(false);
        left.add(avatar, BorderLayout.WEST);
        TwoLine text = new TwoLine(student.fullName(), "Level " + student.getLevel() + " · " + student.getProgramCode());
        text.setPreferredSize(new Dimension(190, 34));
        left.add(text, BorderLayout.CENTER);
        inner.add(left, BorderLayout.CENTER);
        row.add(inner, BorderLayout.CENTER);
        row.setPreferredSize(new Dimension(0, STUDENT_ROW));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, STUDENT_ROW));
        row.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        row.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                selectedId = student.getId();
                refreshList();
                refreshDetail();
            }
        });
        return row;
    }

    private void refreshDetail() {
        summary.removeAll();
        registered.removeAll();
        if (selectedId == null) {
            summary.add(new EmptyState("users", "No student selected", "Choose a student from the list."), BorderLayout.CENTER);
            summary.revalidate();
            return;
        }
        Student student = students.get(selectedId);
        JPanel left = new JPanel(new BorderLayout(14, 0));
        left.setOpaque(false);
        Avatar avatar = new Avatar(student.getPhoto(), student.getFirstName(), student.getLastName(), 54);
        left.add(avatar, BorderLayout.WEST);
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel name = new JLabel(student.fullName());
        name.setFont(Theme.displayBold(19));
        name.setForeground(Theme.INK);
        JLabel meta = new JLabel(student.getId() + " · Level " + student.getLevel() + " · "
                + directory.programName(student.getProgramCode()));
        meta.setFont(Theme.body(11.5f));
        meta.setForeground(Theme.MUTED);
        JPanel chips = new JPanel();
        chips.setOpaque(false);
        chips.setLayout(new BoxLayout(chips, BoxLayout.X_AXIS));
        Color statusColor = student.getStatus() == StudentStatus.ACTIVE ? Theme.TEAL : Theme.CORAL;
        Color statusTint = student.getStatus() == StudentStatus.ACTIVE ? Theme.TINT_TEAL : Theme.TINT_CORAL;
        chips.add(new Chip(student.getStatus().label(), statusColor, statusTint));
        chips.add(Box.createHorizontalStrut(6));
        chips.add(new Chip(dash.currentCourseCount(student.getId()) + " courses", Theme.VIOLET, Theme.TINT_VIOLET));
        chips.add(Box.createHorizontalStrut(6));
        chips.add(new Chip(dash.currentCredits(student.getId()) + " credits", Theme.MUTED, Theme.LINE_SOFT));
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        meta.setAlignmentX(Component.LEFT_ALIGNMENT);
        chips.setAlignmentX(Component.LEFT_ALIGNMENT);
        text.add(name);
        text.add(Box.createVerticalStrut(3));
        text.add(meta);
        text.add(Box.createVerticalStrut(8));
        text.add(chips);
        left.add(text, BorderLayout.CENTER);
        summary.add(left, BorderLayout.CENTER);
        summary.revalidate();
        summary.repaint();

        List<Registration> current = service.currentFor(selectedId);
        for (Registration registration : current) {
            Course course = courses.get(registration.getCourseCode());
            registered.add(registeredRow(course));
        }
        if (current.isEmpty()) {
            registered.add(new EmptyState("clipboard", "No courses registered",
                    admin ? "Pick a course below to register this student." : "The registrar has not registered you yet."));
        }
        if (registeredScroll != null) {
            padToRows(registered, registeredScroll, REGISTERED_ROW);
        }
        registered.revalidate();
        registered.repaint();

        List<RegistrationService.Option> options = service.catalogue(selectedId);
        model.set(options);
        int eligible = 0;
        for (RegistrationService.Option option : options) {
            if (option.isEligible()) {
                eligible++;
            }
        }
        credits.setText(Ui.spaced(eligible + " OF " + options.size() + " OPEN", 1));
    }

    private JPanel registeredRow(Course course) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE_SOFT),
                BorderFactory.createEmptyBorder(8, 0, 8, 0)));
        JPanel left = new JPanel(new BorderLayout(12, 0));
        left.setOpaque(false);
        Chip code = new Chip(course.getCode(), Theme.VIOLET, Theme.TINT_VIOLET);
        code.mono(true);
        left.add(code, BorderLayout.WEST);
        TwoLine text = new TwoLine(course.getTitle(),
                course.getDay() + " " + course.getTime() + " · " + course.getCredits() + " credits · " + course.getRoom());
        text.setPreferredSize(new Dimension(340, 40));
        left.add(text, BorderLayout.CENTER);
        row.add(left, BorderLayout.CENTER);
        if (admin) {
            PillButton drop = new PillButton("Drop", "close", PillButton.Kind.GHOST);
            drop.compact();
            drop.addActionListener(e -> drop(course));
            row.add(drop, BorderLayout.EAST);
        } else {
            row.add(new Chip("Registered", Theme.TEAL, Theme.TINT_TEAL), BorderLayout.EAST);
        }
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, REGISTERED_ROW));
        return row;
    }

    private void drop(Course course) {
        Modal confirm = new Modal(frame, "Drop course", "Drop " + course.getCode() + "?",
                "The seat is released for another student.");
        confirm.addText("This removes " + course.getTitle() + " from "
                + students.get(selectedId).fullName() + "'s registration for " + Term.CURRENT + ".");
        confirm.primaryText("Drop course");
        confirm.primaryKind(PillButton.Kind.DANGER);
        String[] message = new String[1];
        confirm.onAccept(() -> message[0] = service.drop(selectedId, course.getCode()));
        if (confirm.open()) {
            refresh();
            frame.ok(message[0]);
        }
    }

    private void registerSelected() {
        if (!admin) {
            return;
        }
        int index = table.getSelectedRow();
        if (index < 0) {
            frame.warn("Select a course in the list first.");
            return;
        }
        RegistrationService.Option option = model.rows.get(index);
        if (!option.isEligible()) {
            frame.warn(option.getCourse().getCode() + " cannot be added: " + option.getReason() + ".");
            return;
        }
        try {
            service.register(selectedId, option.getCourse().getCode());
            refresh();
            frame.ok(option.getCourse().getCode() + " registered for " + students.get(selectedId).fullName() + ".");
        } catch (ServiceException ex) {
            frame.warn(ex.getMessage());
        }
    }

    private static class OptionModel extends AbstractTableModel {
        private final List<RegistrationService.Option> rows = new ArrayList<>();
        private final String[] columns = {"Course", "Credits", "Schedule", "Prereq", "Eligibility"};

        void set(List<RegistrationService.Option> values) {
            rows.clear();
            rows.addAll(values);
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return rows.size();
        }

        @Override
        public int getColumnCount() {
            return columns.length;
        }

        @Override
        public String getColumnName(int column) {
            return columns[column];
        }

        @Override
        public boolean isCellEditable(int rowIndex, int columnIndex) {
            return false;
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            return rows.get(rowIndex);
        }
    }

    private static class OptionCell extends Tables.Cell {
        private final int column;
        private RegistrationService.Option option;

        OptionCell(int column) {
            this.column = column;
        }

        @Override
        protected void configure(Object value, int row) {
            option = (RegistrationService.Option) value;
        }

        private String shortReason(String reason) {
            if (reason == null) {
                return "";
            }
            if (reason.startsWith("Missing prerequisite")) {
                return "Needs " + reason.substring("Missing prerequisite".length()).trim();
            }
            if (reason.toLowerCase().contains("above level")) {
                return reason.replace("Course is above level", "Above level");
            }
            if (reason.startsWith("Already registered")) {
                return "Registered";
            }
            return reason;
        }

        @Override
        protected void paintContent(Graphics2D g, int width, int height) {
            Course course = option.getCourse();
            switch (column) {
                case 0:
                    g.setFont(Theme.mono(10.5f));
                    g.setColor(Theme.VIOLET);
                    g.drawString(course.getCode(), 14, height / 2 - 2);
                    g.setFont(Theme.bodyBold(12.5f));
                    g.setColor(Theme.INK);
                    g.drawString(Ui.ellipsis(course.getTitle(), Theme.bodyBold(12.5f), width - 28, g.getFontMetrics()),
                            14, height / 2 + 15);
                    break;
                case 1:
                    g.setFont(Theme.body(12));
                    g.setColor(Theme.INK);
                    g.drawString(course.getCredits() + " cr", 14, height / 2 + 4);
                    break;
                case 2:
                    g.setFont(Theme.body(11.5f));
                    g.setColor(Theme.INK);
                    g.drawString(course.getDay(), 14, height / 2 - 2);
                    g.setFont(Theme.mono(9.5f));
                    g.setColor(Theme.MUTED);
                    g.drawString(Ui.ellipsis(course.getTime() + " · " + course.getRoom(), Theme.mono(9.5f),
                            width - 24, g.getFontMetrics()), 14, height / 2 + 15);
                    break;
                case 3:
                    g.setFont(Theme.body(11.5f));
                    g.setColor(course.getPrerequisites().isEmpty() ? Theme.MUTED : Theme.INK);
                    g.drawString(Ui.ellipsis(course.prerequisiteText(), Theme.body(11.5f), width - 28,
                            g.getFontMetrics()), 14, height / 2 + 4);
                    break;
                default:
                    int room = Math.max(70, width - 20);
                    String text = option.isEligible() ? "Eligible" : shortReason(option.getReason());
                    java.awt.FontMetrics metrics = g.getFontMetrics(Theme.bodyBold(11));
                    String fitted = Ui.ellipsis(text, Theme.bodyBold(11), room - 24, metrics);
                    Chip chip = option.isEligible()
                            ? new Chip(fitted, Theme.TEAL, Theme.TINT_TEAL)
                            : new Chip(fitted, Theme.CORAL, Theme.TINT_CORAL);
                    int chipWidth = Math.min(chip.getPreferredSize().width + 2, room);
                    chip.setSize(chipWidth, 24);
                    chip.setBounds(8, (height - 24) / 2, chipWidth, 24);
                    chip.paint(g);
                    break;
            }
        }
    }
}
