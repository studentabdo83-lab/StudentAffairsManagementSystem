package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.AbstractTableModel;
import model.Course;
import model.Grade;
import model.GradeScale;
import model.Role;
import model.Student;
import model.StudentStatus;
import service.AttendanceService;
import service.DashboardService;
import service.Directory;
import service.GradeService;
import service.ProfileService;
import service.StudentService;
import ui.Avatar;
import ui.Card;
import ui.Chip;
import ui.EmptyState;
import ui.ProgressBar;
import ui.Select;
import ui.StatCard;
import ui.Tables;
import ui.Theme;
import ui.Ui;

public class RecordsPanel extends Screen {
    private final GradeService grades = new GradeService();
    private final AttendanceService attendance = new AttendanceService();
    private final StudentService students = new StudentService();
    private final DashboardService dash = new DashboardService();
    private final Directory directory = new Directory();
    private final Select studentSelect = new Select("Choose a student");
    private final JPanel profile = new JPanel();
    private final JPanel attendanceCard = new JPanel(new BorderLayout(0, 8));
    private final JPanel transcriptCard = new JPanel(new BorderLayout(0, 8));
    private final JPanel stats = new JPanel(new GridLayout(1, 4, 14, 0));
    private final boolean self;
    private String selectedId;

    public RecordsPanel(MainFrame frame) {
        super(frame);
        self = frame.user().getRole() == Role.STUDENT;
        build();
    }

    private void build() {
        if (self) {
            Student own = new ProfileService().currentStudent();
            selectedId = own == null ? null : own.getId();
            column.add(Chrome.header("Records", "My record",
                    "Your transcript, grades and attendance history across every term."));
        } else {
            List<Student> all = students.search("", 0, "", "", null);
            for (Student student : all) {
                studentSelect.add(student.fullName() + " · " + student.getId(), student.getId());
            }
            studentSelect.setPreferredSize(new Dimension(320, 40));
            studentSelect.onChange(() -> {
                selectedId = (String) studentSelect.value();
                reload();
            });
            column.add(Chrome.header("Records", "Student records",
                    "Open any student's transcript, grade history and attendance in one place.", studentSelect));
            if (!all.isEmpty()) {
                selectedId = all.get(0).getId();
                studentSelect.setValue(selectedId);
            }
        }

        stats.setOpaque(false);
        column.add(stats);
        column.add(Box.createVerticalStrut(14));

        profile.setOpaque(false);
        profile.setLayout(new BoxLayout(profile, BoxLayout.Y_AXIS));
        Card profileCard = new Card(new BorderLayout(0, 10));
        profileCard.add(Chrome.section("Student", "Profile details on file"), BorderLayout.NORTH);
        profileCard.add(profile, BorderLayout.CENTER);

        attendanceCard.setOpaque(false);
        Card att = new Card(new BorderLayout());
        att.add(attendanceCard, BorderLayout.CENTER);
        att.setPreferredSize(new Dimension(0, 300));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        profileCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        att.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(profileCard);
        left.add(Box.createVerticalStrut(14));
        left.add(att);

        transcriptCard.setOpaque(false);
        Card transcript = new Card(new BorderLayout());
        transcript.add(transcriptCard, BorderLayout.CENTER);
        transcript.setPreferredSize(new Dimension(0, 520));

        column.add(Chrome.split(1, 1.9, left, transcript));
        reload();
    }

    public void focusStudent(String studentId) {
        if (self || studentId == null) {
            return;
        }
        selectedId = studentId;
        studentSelect.setValue(studentId);
        reload();
    }

    private void reload() {
        profile.removeAll();
        attendanceCard.removeAll();
        transcriptCard.removeAll();
        stats.removeAll();
        if (selectedId == null) {
            profile.add(new EmptyState("users", "No student selected", "Choose a student above."));
            stats.add(new StatCard("GPA", "-", "", Theme.VIOLET));
            profile.revalidate();
            stats.revalidate();
            return;
        }
        Student student = students.get(selectedId);
        List<GradeService.HistoryRow> history = grades.history(selectedId);
        double gpa = grades.gpa(history);
        int credits = grades.earnedCredits(history);
        int completed = 0;
        for (GradeService.HistoryRow row : history) {
            if (row.getGrade() != null && GradeScale.passing(row.getGrade().total())) {
                completed++;
            }
        }
        stats.add(new StatCard("GPA", String.format("%.2f", gpa), "out of 4.00", Theme.VIOLET));
        stats.add(new StatCard("Credits earned", String.valueOf(credits), "passed courses only", Theme.TEAL));
        stats.add(new StatCard("Courses passed", String.valueOf(completed), history.size() + " attempted",
                Theme.LIME_DEEP));
        stats.add(new StatCard("Attendance", attendance.overallRate(selectedId) + "%", "all recorded sessions",
                Theme.CORAL));
        stats.revalidate();
        stats.repaint();

        profile.add(profileHead(student));
        profile.add(Box.createVerticalStrut(10));
        profile.add(detail("Email", student.getEmail()));
        profile.add(detail("Phone", student.getPhone()));
        profile.add(detail("City", student.getCity()));
        profile.add(detail("Department", directory.departmentName(student.getDepartmentCode())));
        profile.add(detail("Programme", directory.programName(student.getProgramCode())));
        profile.add(detail("Enrolled", student.getEnrolledOn().toString()));
        profile.revalidate();
        profile.repaint();

        attendanceCard.add(Chrome.section("Attendance by course", "Present and late count as attended"),
                BorderLayout.NORTH);
        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        Set<String> codes = new LinkedHashSet<>();
        for (GradeService.HistoryRow row : history) {
            codes.add(row.getCourse().getCode());
        }
        for (String code : codes) {
            list.add(attendanceRow(code, student.getId()));
        }
        if (codes.isEmpty()) {
            list.add(new EmptyState("calendar", "No courses yet",
                    "Attendance appears once the student is registered in a course."));
        }
        attendanceCard.add(list, BorderLayout.CENTER);
        attendanceCard.revalidate();
        attendanceCard.repaint();

        transcriptCard.add(Chrome.section("Transcript",
                "Newest term first. Points are grade points on the 4.00 scale."), BorderLayout.NORTH);
        JTable table = new JTable(new TranscriptModel(history));
        Tables.style(table);
        int[] widths = {205, 95, 80, 75, 85, 80};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
            table.getColumnModel().getColumn(i).setCellRenderer(new TranscriptCell(i));
        }
        if (history.isEmpty()) {
            transcriptCard.add(new EmptyState("cap", "No grades recorded",
                    "Grades appear here as soon as an instructor saves them."), BorderLayout.CENTER);
        } else {
            transcriptCard.add(Tables.scroll(table), BorderLayout.CENTER);
        }
        transcriptCard.revalidate();
        transcriptCard.repaint();
    }

    private JPanel profileHead(Student student) {
        JPanel head = new JPanel(new BorderLayout(14, 0));
        head.setOpaque(false);
        head.add(new Avatar(student.getPhoto(), student.getFirstName(), student.getLastName(), 56),
                BorderLayout.WEST);
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel name = new JLabel(student.fullName());
        name.setFont(Theme.displayBold(19));
        name.setForeground(Theme.INK);
        JLabel meta = new JLabel(student.getId() + " · Level " + student.getLevel());
        meta.setFont(Theme.mono(10.5f));
        meta.setForeground(Theme.MUTED);
        JPanel chips = new JPanel();
        chips.setOpaque(false);
        chips.setLayout(new BoxLayout(chips, BoxLayout.X_AXIS));
        Color color = student.getStatus() == StudentStatus.ACTIVE ? Theme.TEAL : Theme.CORAL;
        Color tint = student.getStatus() == StudentStatus.ACTIVE ? Theme.TINT_TEAL : Theme.TINT_CORAL;
        chips.add(new Chip(student.getStatus().label(), color, tint));
        chips.add(Box.createHorizontalStrut(6));
        chips.add(new Chip(dash.currentCourseCount(student.getId()) + " courses now", Theme.VIOLET,
                Theme.TINT_VIOLET));
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        meta.setAlignmentX(Component.LEFT_ALIGNMENT);
        chips.setAlignmentX(Component.LEFT_ALIGNMENT);
        text.add(name);
        text.add(Box.createVerticalStrut(3));
        text.add(meta);
        text.add(Box.createVerticalStrut(8));
        text.add(chips);
        head.add(text, BorderLayout.CENTER);
        head.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));
        return head;
    }

    private JPanel detail(String label, String value) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE_SOFT),
                BorderFactory.createEmptyBorder(7, 0, 7, 0)));
        JLabel key = new JLabel(label);
        key.setFont(Theme.body(11.5f));
        key.setForeground(Theme.MUTED);
        key.setPreferredSize(new Dimension(110, 18));
        row.add(key, BorderLayout.WEST);
        JLabel val = new JLabel(value == null || value.isEmpty() ? "-" : value);
        val.setFont(Theme.bodyBold(12));
        val.setForeground(Theme.INK);
        row.add(val, BorderLayout.CENTER);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        return row;
    }

    private JPanel attendanceRow(String courseCode, String studentId) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE_SOFT),
                BorderFactory.createEmptyBorder(7, 0, 7, 0)));
        JLabel code = new JLabel(courseCode);
        code.setFont(Theme.mono(11));
        code.setForeground(Theme.VIOLET);
        code.setPreferredSize(new Dimension(80, 18));
        row.add(code, BorderLayout.WEST);
        int rate = attendance.rateFor(studentId, courseCode);
        ProgressBar bar = new ProgressBar(rate / 100.0,
                rate >= 75 ? Theme.TEAL : rate >= 50 ? Theme.AMBER : Theme.CORAL, 7);
        bar.setPreferredSize(new Dimension(120, 7));
        JPanel middle = new JPanel(new BorderLayout(8, 0));
        middle.setOpaque(false);
        middle.add(bar, BorderLayout.CENTER);
        JLabel value = new JLabel(rate + "%");
        value.setFont(Theme.mono(10.5f));
        value.setForeground(Theme.INK);
        value.setPreferredSize(new Dimension(44, 18));
        middle.add(value, BorderLayout.EAST);
        middle.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 90));
        row.add(middle, BorderLayout.CENTER);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        return row;
    }

    @Override
    public void refresh() {
        if (self) {
            reload();
            return;
        }
        if (selectedId == null) {
            return;
        }
        selectedId = (String) studentSelect.value();
        reload();
    }

    private static class TranscriptModel extends AbstractTableModel {
        private final List<GradeService.HistoryRow> rows;
        private final String[] columns = {"Course", "Term", "Credits", "Total", "Grade", "Points"};

        TranscriptModel(List<GradeService.HistoryRow> rows) {
            this.rows = new ArrayList<>(rows);
            this.rows.sort((a, b) -> b.getCourse().getSemester().compareTo(a.getCourse().getSemester()));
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

    private static class TranscriptCell extends Tables.Cell {
        private final int column;
        private GradeService.HistoryRow row;

        TranscriptCell(int column) {
            this.column = column;
        }

        @Override
        protected void configure(Object value, int rowIndex) {
            row = (GradeService.HistoryRow) value;
        }

        @Override
        protected void paintContent(Graphics2D g, int width, int height) {
            Grade grade = row.getGrade();
            Course course = row.getCourse();
            switch (column) {
                case 0:
                    g.setFont(Theme.mono(10.5f));
                    g.setColor(Theme.VIOLET);
                    g.drawString(course.getCode(), 14, height / 2 - 2);
                    g.setFont(Theme.bodyBold(12));
                    g.setColor(Theme.INK);
                    g.drawString(Ui.ellipsis(course.getTitle(), Theme.bodyBold(12), width - 28, g.getFontMetrics()),
                            14, height / 2 + 14);
                    break;
                case 1:
                    g.setFont(Theme.body(11));
                    g.setColor(Theme.MUTED);
                    g.drawString(course.getSemester(), 10, height / 2 + 4);
                    break;
                case 2:
                    g.setFont(Theme.mono(11));
                    g.setColor(Theme.INK);
                    g.drawString(String.valueOf(course.getCredits()), 14, height / 2 + 4);
                    break;
                case 3:
                    g.setFont(Theme.mono(11));
                    g.setColor(grade == null ? Theme.MUTED_LIGHT : Theme.INK);
                    g.drawString(grade == null ? "-" : String.valueOf((int) Math.round(grade.total())), 14,
                            height / 2 + 4);
                    break;
                case 4:
                    if (grade == null) {
                        g.setFont(Theme.body(11));
                        g.setColor(Theme.MUTED_LIGHT);
                        g.drawString("Pending", 10, height / 2 + 4);
                    } else {
                        Color color = GradeScale.passing(grade.total()) ? Theme.TEAL : Theme.CORAL;
                        Color tint = GradeScale.passing(grade.total()) ? Theme.TINT_TEAL : Theme.TINT_CORAL;
                        Chip chip = new Chip(grade.letter(), color, tint);
                        chip.mono(true);
                        chip.setBounds(8, (height - 24) / 2, chip.getPreferredSize().width, 24);
                        chip.paint(g);
                    }
                    break;
                default:
                    g.setFont(Theme.mono(11));
                    g.setColor(grade == null ? Theme.MUTED_LIGHT : Theme.INK);
                    g.drawString(grade == null ? "-" : String.format("%.2f", grade.points()), 14, height / 2 + 4);
                    break;
            }
        }
    }
}
