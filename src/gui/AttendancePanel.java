package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.AbstractTableModel;
import model.AttendanceRecord;
import model.AttendanceStatus;
import model.Course;
import model.Registration;
import model.Role;
import model.Student;
import service.AttendanceService;
import service.CourseService;
import service.DashboardService;
import service.ServiceException;
import service.Term;
import ui.Avatar;
import ui.Card;
import ui.Chip;
import ui.EmptyState;
import ui.Field;
import ui.PillButton;
import ui.ProgressBar;
import ui.Segmented;
import ui.Select;
import ui.StatCard;
import ui.Tables;
import ui.Theme;
import ui.TwoLine;
import ui.Ui;

public class AttendancePanel extends Screen {
    private final AttendanceService service = new AttendanceService();
    private final DashboardService dash = new DashboardService();
    private final CourseService courses = new CourseService();
    private final Select courseSelect = new Select("Choose a course");
    private final Select sessionSelect = new Select("Recorded session");
    private final Field dateField = new Field("Session date", "2026-12-11", false);
    private final JPanel roster = new JPanel();
    private final JLabel savedMessage = new JLabel(" ");
    private final List<Row> rows = new ArrayList<>();
    private final boolean student;
    private Card summaryCard;
    private boolean hasCourses;
    private String selectedCourse;
    private boolean loading;

    public AttendancePanel(MainFrame frame) {
        super(frame);
        student = frame.user().getRole() == Role.STUDENT;
        if (student) {
            buildStudent();
        } else {
            buildStaff();
        }
    }

    private void buildStaff() {
        List<Course> available = frame.user().getRole() == Role.ADMIN
                ? dash.currentCourses() : dash.coursesOf(frame.user().getLinkedId());
        for (Course course : available) {
            courseSelect.add(course.getCode() + " · " + course.getTitle(), course.getCode());
        }
        courseSelect.setPreferredSize(new Dimension(300, 40));
        courseSelect.onChange(() -> {
            selectedCourse = (String) courseSelect.value();
            loadSessions();
        });
        column.add(Chrome.header("Attendance", "Attendance sheet",
                "Pick a session, mark every student, then save. Saving again updates the same session.",
                courseSelect));

        Card toolbar = new Card(new BorderLayout(12, 0));
        toolbar.padding(14, 18, 14, 18);
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.X_AXIS));
        sessionSelect.setPreferredSize(new Dimension(240, 40));
        sessionSelect.onChange(() -> {
            if (loading || sessionSelect.value() == null) {
                return;
            }
            dateField.setText(sessionSelect.value().toString());
            loadSession(false);
        });
        left.add(sessionSelect);
        left.add(Box.createHorizontalStrut(12));
        dateField.setPreferredSize(new Dimension(180, 78));
        left.add(dateField);
        left.add(Box.createHorizontalStrut(12));
        PillButton load = new PillButton("Load date", "calendar", PillButton.Kind.OUTLINE);
        load.addActionListener(e -> loadSession(true));
        left.add(load);
        toolbar.add(left, BorderLayout.WEST);

        PillButton save = new PillButton("Save session", "check", PillButton.Kind.LIME);
        save.addActionListener(e -> save());
        savedMessage.setFont(Theme.body(11.5f));
        savedMessage.setForeground(Theme.TEAL);
        savedMessage.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 12));
        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.X_AXIS));
        right.add(savedMessage);
        right.add(save);
        toolbar.add(right, BorderLayout.EAST);
        column.add(toolbar);
        column.add(Box.createVerticalStrut(14));

        roster.setOpaque(false);
        roster.setLayout(new BoxLayout(roster, BoxLayout.Y_AXIS));
        JScrollPane scroll = new JScrollPane(roster);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setOpaque(false);
        scroll.setOpaque(false);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        Ui.styleScroll(scroll);
        scroll.setPreferredSize(new Dimension(0, 380));
        Card card = new Card(new BorderLayout(0, 10));
        card.add(Chrome.section("Students registered", "Present and late count towards the attendance rate"),
                BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        column.add(card);
        column.add(Box.createVerticalStrut(14));

        summaryCard = new Card(new BorderLayout(0, 8));
        column.add(summaryCard);

        hasCourses = !available.isEmpty();
        if (hasCourses) {
            courseSelect.selectFirst();
            selectedCourse = (String) courseSelect.value();
            loadSessions();
        } else {
            column.add(new EmptyState("cap", "Nothing to mark",
                    "An administrator has not assigned a course to you for " + Term.CURRENT + "."));
        }
    }

    private void loadSessions() {
        loading = true;
        sessionSelect.clear();
        List<LocalDate> dates = service.sessionDates(selectedCourse);
        int index = dates.size();
        for (LocalDate date : dates) {
            sessionSelect.add("Session " + index + " · " + date, date);
            index--;
        }
        loading = false;
        LocalDate next = dates.isEmpty() ? LocalDate.now() : dates.get(0).plusDays(7);
        if (next.isBefore(LocalDate.now())) {
            next = LocalDate.now();
        }
        dateField.setText(next.toString());
        if (!dates.isEmpty()) {
            sessionSelect.setValue(dates.get(0));
        }
        loadSession(false);
    }

    private void loadSession(boolean announce) {
        savedMessage.setText(" ");
        roster.removeAll();
        rows.clear();
        LocalDate date;
        try {
            date = LocalDate.parse(dateField.getText().trim());
            dateField.clearError();
        } catch (DateTimeParseException ex) {
            dateField.setError("Use the format yyyy-mm-dd");
            roster.add(new EmptyState("calendar", "Date not recognised",
                    "Type the session date as yyyy-mm-dd, for example 2026-12-11."));
            roster.revalidate();
            roster.repaint();
            return;
        }
        if (selectedCourse == null) {
            return;
        }
        List<Student> students = service.roster(selectedCourse, Term.CURRENT);
        Map<String, AttendanceStatus> existing = service.session(selectedCourse, date);
        for (Student student : students) {
            Row row = new Row(student, existing.get(student.getId()));
            rows.add(row);
            roster.add(row);
        }
        if (students.isEmpty()) {
            roster.add(new EmptyState("users", "Nobody registered yet",
                    "Students appear here once they are registered in " + selectedCourse + "."));
        }
        roster.revalidate();
        roster.repaint();
        if (announce) {
            savedMessage.setForeground(Theme.MUTED);
            savedMessage.setText(existing.isEmpty() ? "New session for " + date : "Loaded " + date);
        }
        buildSummary();
    }

    private void buildSummary() {
        summaryCard.removeAll();
        summaryCard.add(Chrome.section("Course summary",
                "Attendance rate per student across every recorded session"), BorderLayout.NORTH);
        List<AttendanceService.SummaryRow> summary = service.summary(selectedCourse, Term.CURRENT);
        JTable table = new JTable(new SummaryModel(summary));
        Tables.style(table);
        int[] widths = {280, 90, 80, 70, 80, 80, 160};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
            table.getColumnModel().getColumn(i).setCellRenderer(new SummaryCell(i));
        }
        if (summary.isEmpty()) {
            summaryCard.add(new EmptyState("chart", "No sessions recorded",
                    "Save a session above and the rate appears here."), BorderLayout.CENTER);
            summaryCard.setPreferredSize(new Dimension(0, 200));
        } else {
            summaryCard.add(Tables.scroll(table), BorderLayout.CENTER);
            summaryCard.setPreferredSize(new Dimension(0, 60 + Math.min(10, summary.size()) * 44));
        }
        summaryCard.revalidate();
        summaryCard.repaint();
    }

    private void save() {
        savedMessage.setForeground(Theme.CORAL);
        LocalDate date;
        try {
            date = LocalDate.parse(dateField.getText().trim());
            dateField.clearError();
        } catch (DateTimeParseException ex) {
            dateField.setError("Use the format yyyy-mm-dd");
            savedMessage.setText("Check the date");
            return;
        }
        if (rows.isEmpty()) {
            savedMessage.setText("Nothing to save");
            return;
        }
        Map<String, AttendanceStatus> statuses = new LinkedHashMap<>();
        for (Row row : rows) {
            statuses.put(row.student.getId(), row.status());
        }
        try {
            service.saveSession(selectedCourse, date, statuses);
            loadSessions();
            savedMessage.setForeground(Theme.TEAL);
            savedMessage.setText("Saved " + statuses.size() + " students for " + date);
        } catch (ServiceException ex) {
            savedMessage.setText(ex.getMessage());
        }
    }

    private void buildStudent() {
        String studentId = frame.user().getLinkedId();
        column.add(Chrome.header("Attendance", "My attendance",
                "How often you attended each course, and the most recent sessions."));
        JPanel stats = new JPanel(new GridLayout(1, 4, 14, 0));
        stats.setOpaque(false);
        List<AttendanceRecord> recent = service.recent(studentId, 400);
        int late = 0;
        int absent = 0;
        for (AttendanceRecord record : recent) {
            if (record.getStatus() == AttendanceStatus.LATE) {
                late++;
            } else if (record.getStatus() == AttendanceStatus.ABSENT) {
                absent++;
            }
        }
        stats.add(stat("Attendance rate", service.overallRate(studentId) + "%", Theme.TEAL));
        stats.add(stat("Sessions recorded", String.valueOf(recent.size()), Theme.VIOLET));
        stats.add(stat("Absences", String.valueOf(absent), Theme.CORAL));
        stats.add(stat("Late arrivals", String.valueOf(late), Theme.AMBER));
        column.add(stats);
        column.add(Box.createVerticalStrut(14));

        Card byCourse = new Card(new BorderLayout(0, 8));
        byCourse.add(Chrome.section("Per course", "Present and late count as attended"), BorderLayout.NORTH);
        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        List<Registration> registrations = dash.currentFor(studentId);
        for (Registration registration : registrations) {
            list.add(courseRow(courses.get(registration.getCourseCode()), studentId));
        }
        if (registrations.isEmpty()) {
            list.add(new EmptyState("clipboard", "No courses registered",
                    "Your attendance appears once the registrar registers you in a course."));
        }
        byCourse.add(list, BorderLayout.CENTER);
        byCourse.setPreferredSize(new Dimension(0, 70 + Math.max(1, registrations.size()) * 54));
        column.add(byCourse);
        column.add(Box.createVerticalStrut(14));

        Card recentCard = new Card(new BorderLayout(0, 8));
        recentCard.add(Chrome.section("Recent sessions", "Newest first, up to 40 sessions"), BorderLayout.NORTH);
        List<AttendanceRecord> shown = recent.size() > 40 ? recent.subList(0, 40) : recent;
        JTable table = new JTable(new RecordModel(shown));
        Tables.style(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(160);
        table.getColumnModel().getColumn(1).setPreferredWidth(320);
        table.getColumnModel().getColumn(2).setPreferredWidth(180);
        for (int i = 0; i < 3; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(new RecordCell(i));
        }
        if (recent.isEmpty()) {
            recentCard.add(new EmptyState("calendar", "No sessions yet",
                    "Sessions appear here as soon as your instructors record them."), BorderLayout.CENTER);
            recentCard.setPreferredSize(new Dimension(0, 200));
        } else {
            recentCard.add(Tables.scroll(table), BorderLayout.CENTER);
            recentCard.setPreferredSize(new Dimension(0, 440));
        }
        column.add(recentCard);
    }

    private StatCard stat(String eyebrow, String value, Color accent) {
        return new StatCard(eyebrow, value, "", accent);
    }

    private JPanel courseRow(Course course, String studentId) {
        JPanel row = new JPanel(new BorderLayout(14, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE_SOFT),
                BorderFactory.createEmptyBorder(8, 0, 8, 0)));
        JPanel left = new JPanel(new BorderLayout(12, 0));
        left.setOpaque(false);
        Chip code = new Chip(course.getCode(), Theme.VIOLET, Theme.TINT_VIOLET);
        code.mono(true);
        left.add(code, BorderLayout.WEST);
        TwoLine text = new TwoLine(course.getTitle(), course.getDay() + " " + course.getTime());
        text.setPreferredSize(new Dimension(300, 34));
        left.add(text, BorderLayout.CENTER);
        row.add(left, BorderLayout.WEST);
        int rate = service.rateFor(studentId, course.getCode());
        ProgressBar bar = new ProgressBar(rate / 100.0,
                rate >= 75 ? Theme.TEAL : rate >= 50 ? Theme.AMBER : Theme.CORAL, 8);
        bar.setPreferredSize(new Dimension(180, 8));
        JPanel middle = new JPanel(new BorderLayout(0, 4));
        middle.setOpaque(false);
        JLabel label = new JLabel(rate + "% attended");
        label.setFont(Theme.bodyBold(11.5f));
        label.setForeground(Theme.INK);
        middle.add(label, BorderLayout.NORTH);
        middle.add(bar, BorderLayout.CENTER);
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 260));
        holder.add(middle, BorderLayout.CENTER);
        row.add(holder, BorderLayout.CENTER);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        return row;
    }

    @Override
    public void refresh() {
        if (student || !hasCourses) {
            return;
        }
        loadSessions();
    }

    private class Row extends JPanel {
        private final Student student;
        private final Segmented segmented = new Segmented("Present", "Late", "Excused", "Absent");
        private final JLabel message = new JLabel(" ");

        Row(Student student, AttendanceStatus existing) {
            this.student = student;
            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE_SOFT),
                    BorderFactory.createEmptyBorder(7, 14, 7, 14)));
            JPanel who = new JPanel(new BorderLayout(10, 0));
            who.setOpaque(false);
            who.add(new Avatar(student.getPhoto(), student.getFirstName(), student.getLastName(), 28),
                    BorderLayout.WEST);
            TwoLine text = new TwoLine(student.fullName(), student.getId() + " · Level " + student.getLevel());
            text.setPreferredSize(new Dimension(230, 32));
            who.add(text, BorderLayout.CENTER);
            who.setPreferredSize(new Dimension(280, 34));
            who.setMaximumSize(new Dimension(280, 34));
            add(who);
            segmented.setPreferredSize(new Dimension(330, 32));
            segmented.setMaximumSize(new Dimension(330, 32));
            segmented.setSelected(existing == null ? 0 : index(existing));
            add(segmented);
            message.setFont(Theme.body(11));
            message.setForeground(Theme.MUTED);
            message.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 0));
            add(message);
            if (existing == null) {
                message.setText("New");
            }
            setAlignmentX(LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        }

        private int index(AttendanceStatus status) {
            switch (status) {
                case LATE:
                    return 1;
                case EXCUSED:
                    return 2;
                case ABSENT:
                    return 3;
                default:
                    return 0;
            }
        }

        AttendanceStatus status() {
            switch (segmented.selected()) {
                case 1:
                    return AttendanceStatus.LATE;
                case 2:
                    return AttendanceStatus.EXCUSED;
                case 3:
                    return AttendanceStatus.ABSENT;
                default:
                    return AttendanceStatus.PRESENT;
            }
        }
    }

    private static class SummaryModel extends AbstractTableModel {
        private final List<AttendanceService.SummaryRow> rows;
        private final String[] columns = {"Student", "Sessions", "Present", "Late", "Excused", "Absent", "Rate"};

        SummaryModel(List<AttendanceService.SummaryRow> rows) {
            this.rows = rows;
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

    private static class SummaryCell extends Tables.Cell {
        private final int column;
        private AttendanceService.SummaryRow row;

        SummaryCell(int column) {
            this.column = column;
        }

        @Override
        protected void configure(Object value, int rowIndex) {
            row = (AttendanceService.SummaryRow) value;
        }

        @Override
        protected void paintContent(Graphics2D g, int width, int height) {
            switch (column) {
                case 0:
                    g.setFont(Theme.bodyBold(12.5f));
                    g.setColor(Theme.INK);
                    g.drawString(Ui.ellipsis(row.getStudent().fullName(), Theme.bodyBold(12.5f), width - 28,
                            g.getFontMetrics()), 14, height / 2 + 4);
                    break;
                case 1:
                    g.setFont(Theme.mono(11.5f));
                    g.setColor(Theme.MUTED);
                    g.drawString(String.valueOf(row.getSessions()), 14, height / 2 + 4);
                    break;
                case 2:
                case 3:
                case 4:
                case 5:
                    g.setFont(Theme.mono(11.5f));
                    g.setColor(column == 5 && row.getAbsent() > 2 ? Theme.CORAL : Theme.INK);
                    int value = column == 2 ? row.getPresent() : column == 3 ? row.getLate()
                            : column == 4 ? row.getExcused() : row.getAbsent();
                    g.drawString(String.valueOf(value), 14, height / 2 + 4);
                    break;
                default:
                    int rate = row.rate();
                    int track = Math.max(30, width - 96);
                    ProgressBar bar = new ProgressBar(rate / 100.0,
                            rate >= 75 ? Theme.TEAL : rate >= 50 ? Theme.AMBER : Theme.CORAL, 7);
                    bar.setBounds(14, height / 2 - 3, track, 7);
                    bar.paint(g);
                    g.setFont(Theme.mono(10.5f));
                    g.setColor(rate < 75 ? Theme.CORAL : Theme.MUTED);
                    g.drawString(rate + "%", 14 + track + 10, height / 2 + 4);
                    break;
            }
        }
    }

    private static class RecordModel extends AbstractTableModel {
        private final List<AttendanceRecord> rows;
        private final String[] columns = {"Date", "Course", "Status"};

        RecordModel(List<AttendanceRecord> rows) {
            this.rows = rows;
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

    private static class RecordCell extends Tables.Cell {
        private final int column;
        private AttendanceRecord record;

        RecordCell(int column) {
            this.column = column;
        }

        @Override
        protected void configure(Object value, int row) {
            record = (AttendanceRecord) value;
        }

        @Override
        protected void paintContent(Graphics2D g, int width, int height) {
            if (column == 0) {
                g.setFont(Theme.mono(11.5f));
                g.setColor(Theme.INK);
                g.drawString(record.getDate().toString(), 14, height / 2 + 4);
            } else if (column == 1) {
                g.setFont(Theme.body(12));
                g.setColor(Theme.INK);
                g.drawString(record.getCourseCode(), 14, height / 2 + 4);
            } else {
                Color color = record.getStatus() == AttendanceStatus.PRESENT ? Theme.TEAL
                        : record.getStatus() == AttendanceStatus.LATE ? Theme.AMBER
                        : record.getStatus() == AttendanceStatus.EXCUSED ? Theme.VIOLET : Theme.CORAL;
                Color tint = record.getStatus() == AttendanceStatus.PRESENT ? Theme.TINT_TEAL
                        : record.getStatus() == AttendanceStatus.LATE ? Theme.TINT_AMBER
                        : record.getStatus() == AttendanceStatus.EXCUSED ? Theme.TINT_VIOLET : Theme.TINT_CORAL;
                Chip chip = new Chip(record.getStatus().label(), color, tint);
                chip.setBounds(10, (height - 24) / 2, chip.getPreferredSize().width, 24);
                chip.paint(g);
            }
        }
    }
}
