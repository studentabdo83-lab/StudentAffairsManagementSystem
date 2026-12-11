package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.AbstractTableModel;
import model.Course;
import model.Department;
import model.Grade;
import model.GradeScale;
import model.Role;
import model.Student;
import model.StudentStatus;
import service.AttendanceService;
import service.CourseService;
import service.DashboardService;
import service.DepartmentService;
import service.Directory;
import service.GradeService;
import service.ReportService;
import service.ServiceException;
import service.Term;
import ui.BarChart;
import ui.Card;
import ui.Chip;
import ui.EmptyState;
import ui.ProgressBar;
import ui.Segmented;
import ui.Select;
import ui.StatCard;
import ui.Tables;
import ui.Theme;
import ui.Ui;

public class ReportsPanel extends Screen {
    private final ReportService reports = new ReportService();
    private final DepartmentService departments = new DepartmentService();
    private final CourseService courses = new CourseService();
    private final DashboardService dash = new DashboardService();
    private final Directory directory = new Directory();
    private final Segmented chooser = new Segmented("Student report", "Grade report", "Attendance report");
    private final JPanel body = new JPanel();
    private final boolean admin;

    public ReportsPanel(MainFrame frame) {
        super(frame);
        admin = frame.user().getRole() == Role.ADMIN;
        chooser.setPreferredSize(new Dimension(430, 40));
        chooser.onChange(this::rebuild);
        column.add(Chrome.header("Reporting", "Reports",
                "Three reports built from the live records. Every figure is calculated from what is stored now.",
                chooser));
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        column.add(body);
        rebuild();
    }

    @Override
    public void refresh() {
        rebuild();
    }

    private void rebuild() {
        body.removeAll();
        int index = chooser.selected();
        if (index == 0) {
            studentReport();
        } else if (index == 1) {
            gradeReport();
        } else {
            attendanceReport();
        }
        body.revalidate();
        body.repaint();
    }

    private List<Course> courseOptions() {
        List<Course> list = new ArrayList<>();
        if (admin) {
            list.addAll(courses.all());
        } else {
            for (Course course : courses.all()) {
                if (course.getInstructorId().equalsIgnoreCase(frame.user().getLinkedId())) {
                    list.add(course);
                }
            }
        }
        return list;
    }

    private void studentReport() {
        Segmented level = new Segmented("All levels", "Level 1", "Level 2", "Level 3", "Level 4");
        Select department = new Select("All departments");
        Select status = new Select("All statuses");
        department.add("All departments", "");
        for (Department d : departments.departments()) {
            department.add(d.getCode() + " · " + d.getName(), d.getCode());
        }
        status.add("All statuses", "");
        for (StudentStatus s : StudentStatus.values()) {
            status.add(s.label(), s);
        }

        JPanel stats = new JPanel(new GridLayout(1, 4, 14, 0));
        stats.setOpaque(false);
        JPanel tableHolder = new JPanel(new BorderLayout());
        tableHolder.setOpaque(false);

        Runnable compute = () -> {
            int levelValue = level.selected();
            Object chosen = status.value();
            StudentStatus statusValue = chosen instanceof StudentStatus ? (StudentStatus) chosen : null;
            List<ReportService.StudentRow> rows = reports.studentReport(levelValue, (String) department.value(),
                    "", statusValue);
            double gpaSum = 0;
            int probation = 0;
            int attendanceSum = 0;
            for (ReportService.StudentRow row : rows) {
                gpaSum += row.getGpa();
                attendanceSum += row.getAttendanceRate();
                if (row.getStudent().getStatus() == StudentStatus.PROBATION) {
                    probation++;
                }
            }
            stats.removeAll();
            stats.add(new StatCard("Students", String.valueOf(rows.size()), "matching the filters", Theme.VIOLET));
            stats.add(new StatCard("Average GPA", rows.isEmpty() ? "-" : String.format("%.2f", gpaSum / rows.size()),
                    "across matching students", Theme.TEAL));
            stats.add(new StatCard("On probation", String.valueOf(probation), "status set by the registrar",
                    Theme.CORAL));
            stats.add(new StatCard("Average attendance",
                    rows.isEmpty() ? "-" : (attendanceSum / rows.size()) + "%", "all recorded sessions",
                    Theme.LIME_DEEP));
            stats.revalidate();
            stats.repaint();

            JTable table = new JTable(new StudentReportModel(rows));
            Tables.style(table);
            int[] widths = {250, 130, 70, 70, 90, 80, 70, 130};
            for (int i = 0; i < widths.length; i++) {
                table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
                table.getColumnModel().getColumn(i).setCellRenderer(new StudentReportCell(i));
            }
            tableHolder.removeAll();
            if (rows.isEmpty()) {
                tableHolder.add(new EmptyState("filter", "No students match",
                        "Widen the filters to see students again."), BorderLayout.CENTER);
            } else {
                tableHolder.add(Tables.scroll(table), BorderLayout.CENTER);
            }
            tableHolder.revalidate();
            tableHolder.repaint();
        };

        level.onChange(compute);
        department.onChange(compute);
        status.onChange(compute);

        body.add(toolbar(level, department, status));
        body.add(Box.createVerticalStrut(14));
        body.add(stats);
        body.add(Box.createVerticalStrut(14));
        Card card = new Card(new BorderLayout(0, 8));
        card.add(Chrome.section("Student report", "Courses counts every registration, including dropped ones"),
                BorderLayout.NORTH);
        card.add(tableHolder, BorderLayout.CENTER);
        card.setPreferredSize(new Dimension(0, 430));
        body.add(card);
        compute.run();
    }

    private JPanel toolbar(javax.swing.JComponent... items) {
        Card toolbar = new Card(new BorderLayout(12, 0));
        toolbar.padding(14, 18, 14, 18);
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.X_AXIS));
        boolean first = true;
        for (javax.swing.JComponent item : items) {
            if (!first) {
                left.add(Box.createHorizontalStrut(10));
            }
            first = false;
            item.setPreferredSize(new Dimension(item instanceof Segmented ? 380 : 220, 40));
            left.add(item);
        }
        toolbar.add(left, BorderLayout.WEST);
        return toolbar;
    }

    private void gradeReport() {
        List<Course> options = courseOptions();
        Select course = new Select("Choose a course");
        for (Course c : options) {
            course.add(c.getCode() + " · " + c.getTitle() + " (" + c.getSemester() + ")", c.getCode());
        }
        JPanel stats = new JPanel(new GridLayout(1, 4, 14, 0));
        stats.setOpaque(false);
        JPanel chartHolder = new JPanel(new BorderLayout());
        chartHolder.setOpaque(false);
        JPanel tableHolder = new JPanel(new BorderLayout());
        tableHolder.setOpaque(false);
        JLabel term = new JLabel(" ");
        term.setFont(Theme.mono(9.5f));
        term.setForeground(Theme.MUTED);

        Runnable compute = () -> {
            Object value = course.value();
            stats.removeAll();
            chartHolder.removeAll();
            tableHolder.removeAll();
            if (value == null) {
                stats.revalidate();
                return;
            }
            Course selected = courses.get((String) value);
            try {
                ReportService.GradeReport report = reports.gradeReport(selected.getCode(), selected.getSemester());
                term.setText(Ui.spaced(selected.getSemester().toUpperCase() + " · " + report.getRows().size()
                        + " STUDENTS", 1));
                stats.add(new StatCard("Class average",
                        report.getRows().isEmpty() ? "-" : String.format("%.1f", report.getAverage()),
                        "out of 100", Theme.VIOLET));
                stats.add(new StatCard("Highest", report.getRows().isEmpty() ? "-"
                        : String.format("%.1f", report.getHighest()), "best total", Theme.TEAL));
                stats.add(new StatCard("Lowest", report.getRows().isEmpty() ? "-"
                        : String.format("%.1f", report.getLowest()), "weakest total", Theme.CORAL));
                stats.add(new StatCard("Pass rate", report.getPassRate() + "%", "total of "
                        + (int) GradeScale.PASS_MARK + " or more", Theme.LIME_DEEP));
                stats.revalidate();
                stats.repaint();

                int[] distribution = report.getDistribution();
                double[] values = new double[distribution.length];
                for (int i = 0; i < distribution.length; i++) {
                    values[i] = distribution[i];
                }
                BarChart chart = new BarChart(values, new String[]{"A", "B", "C", "D", "F"});
                chart.colors(Theme.VIOLET, Theme.LIME);
                chartHolder.add(chart, BorderLayout.CENTER);
                chartHolder.revalidate();
                chartHolder.repaint();

                JTable table = new JTable(new GradeReportModel(report.getRows()));
                Tables.style(table);
                int[] widths = {260, 90, 110, 90, 80, 90};
                for (int i = 0; i < widths.length; i++) {
                    table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
                    table.getColumnModel().getColumn(i).setCellRenderer(new GradeReportCell(i));
                }
                if (report.getRows().isEmpty()) {
                    tableHolder.add(new EmptyState("users", "Nobody registered",
                            "This course has no registered students in " + selected.getSemester() + "."),
                            BorderLayout.CENTER);
                } else {
                    tableHolder.add(Tables.scroll(table), BorderLayout.CENTER);
                }
                tableHolder.revalidate();
                tableHolder.repaint();
            } catch (ServiceException ex) {
                stats.add(new StatCard("Report", "-", ex.getMessage(), Theme.CORAL));
                stats.revalidate();
            }
        };
        course.onChange(compute);

        JPanel toolbar = toolbar(course);
        body.add(toolbar);
        body.add(Box.createVerticalStrut(14));
        body.add(stats);
        body.add(Box.createVerticalStrut(14));

        Card chartCard = new Card(new BorderLayout(0, 8));
        chartCard.add(Chrome.section("Grade distribution", "How many students reached each letter", term),
                BorderLayout.NORTH);
        chartCard.add(chartHolder, BorderLayout.CENTER);
        chartCard.setPreferredSize(new Dimension(0, 240));
        body.add(chartCard);
        body.add(Box.createVerticalStrut(14));

        Card card = new Card(new BorderLayout(0, 8));
        card.add(Chrome.section("Students in the course", "Marks come straight from the grade book"),
                BorderLayout.NORTH);
        card.add(tableHolder, BorderLayout.CENTER);
        card.setPreferredSize(new Dimension(0, 340));
        body.add(card);

        if (options.isEmpty()) {
            body.add(new EmptyState("chart", "No courses to report",
                    "Courses appear here once they are created for a term."));
        } else {
            course.selectFirst();
            compute.run();
        }
    }

    private void attendanceReport() {
        List<Course> options = courseOptions();
        Select course = new Select("Choose a course");
        for (Course c : options) {
            course.add(c.getCode() + " · " + c.getTitle() + " (" + c.getSemester() + ")", c.getCode());
        }
        JPanel stats = new JPanel(new GridLayout(1, 4, 14, 0));
        stats.setOpaque(false);
        JPanel tableHolder = new JPanel(new BorderLayout());
        tableHolder.setOpaque(false);
        JLabel note = new JLabel(" ");
        note.setFont(Theme.mono(9.5f));
        note.setForeground(Theme.MUTED);

        Runnable compute = () -> {
            Object value = course.value();
            stats.removeAll();
            tableHolder.removeAll();
            if (value == null) {
                stats.revalidate();
                return;
            }
            Course selected = courses.get((String) value);
            try {
                ReportService.AttendanceReport report = reports.attendanceReport(selected.getCode(),
                        selected.getSemester());
                int atRisk = 0;
                int perfect = 0;
                for (AttendanceService.SummaryRow row : report.getRows()) {
                    if (row.rate() < 75) {
                        atRisk++;
                    }
                    if (row.rate() == 100) {
                        perfect++;
                    }
                }
                note.setText(Ui.spaced(selected.getSemester().toUpperCase() + " · " + report.getRows().size()
                        + " STUDENTS", 1));
                stats.add(new StatCard("Sessions", String.valueOf(report.getSessions()), "recorded this term",
                        Theme.VIOLET));
                stats.add(new StatCard("Average attendance", report.getAverageRate() + "%", "present or late",
                        Theme.TEAL));
                stats.add(new StatCard("Below 75%", String.valueOf(atRisk), "students at risk", Theme.CORAL));
                stats.add(new StatCard("Perfect", String.valueOf(perfect), "never missed a session", Theme.LIME_DEEP));
                stats.revalidate();
                stats.repaint();

                JTable table = new JTable(new AttendanceReportModel(report.getRows()));
                Tables.style(table);
                int[] widths = {280, 90, 80, 70, 80, 80, 170};
                for (int i = 0; i < widths.length; i++) {
                    table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
                    table.getColumnModel().getColumn(i).setCellRenderer(new AttendanceReportCell(i));
                }
                if (report.getRows().isEmpty()) {
                    tableHolder.add(new EmptyState("calendar", "No attendance recorded",
                            "Mark a session on the attendance sheet and it appears here."), BorderLayout.CENTER);
                } else {
                    tableHolder.add(Tables.scroll(table), BorderLayout.CENTER);
                }
                tableHolder.revalidate();
                tableHolder.repaint();
            } catch (ServiceException ex) {
                stats.add(new StatCard("Report", "-", ex.getMessage(), Theme.CORAL));
                stats.revalidate();
            }
        };
        course.onChange(compute);

        body.add(toolbar(course));
        body.add(Box.createVerticalStrut(14));
        body.add(stats);
        body.add(Box.createVerticalStrut(14));
        Card card = new Card(new BorderLayout(0, 8));
        card.add(Chrome.section("Attendance report", "Present and late count as attended", note),
                BorderLayout.NORTH);
        card.add(tableHolder, BorderLayout.CENTER);
        card.setPreferredSize(new Dimension(0, 480));
        body.add(card);

        if (options.isEmpty()) {
            body.add(new EmptyState("chart", "No courses to report",
                    "Courses appear here once they are created for a term."));
        } else {
            course.selectFirst();
            compute.run();
        }
    }

    private static class StudentReportModel extends AbstractTableModel {
        private final List<ReportService.StudentRow> rows;
        private final String[] columns = {"Student", "ID", "Level", "Dept", "Courses", "Credits", "GPA", "Attendance"};

        StudentReportModel(List<ReportService.StudentRow> rows) {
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

    private static class StudentReportCell extends Tables.Cell {
        private final int column;
        private ReportService.StudentRow row;

        StudentReportCell(int column) {
            this.column = column;
        }

        @Override
        protected void configure(Object value, int rowIndex) {
            row = (ReportService.StudentRow) value;
        }

        @Override
        protected void paintContent(Graphics2D g, int width, int height) {
            Student student = row.getStudent();
            switch (column) {
                case 0:
                    g.setFont(Theme.bodyBold(12.5f));
                    g.setColor(Theme.INK);
                    g.drawString(Ui.ellipsis(student.fullName(), Theme.bodyBold(12.5f), width - 28,
                            g.getFontMetrics()), 14, height / 2 + 4);
                    break;
                case 1:
                    g.setFont(Theme.mono(10.5f));
                    g.setColor(Theme.MUTED);
                    g.drawString(student.getId(), 10, height / 2 + 4);
                    break;
                case 2:
                    g.setFont(Theme.body(12));
                    g.setColor(Theme.INK);
                    g.drawString("L" + student.getLevel(), 14, height / 2 + 4);
                    break;
                case 3:
                    g.setFont(Theme.mono(10.5f));
                    g.setColor(Theme.MUTED);
                    g.drawString(student.getDepartmentCode(), 14, height / 2 + 4);
                    break;
                case 4:
                    g.setFont(Theme.mono(11));
                    g.setColor(Theme.INK);
                    g.drawString(String.valueOf(row.getRegistrations()), 14, height / 2 + 4);
                    break;
                case 5:
                    g.setFont(Theme.mono(11));
                    g.setColor(Theme.INK);
                    g.drawString(String.valueOf(row.getCredits()), 14, height / 2 + 4);
                    break;
                case 6:
                    g.setFont(Theme.mono(11));
                    g.setColor(row.getGpa() >= 2 ? Theme.INK : Theme.CORAL);
                    g.drawString(String.format("%.2f", row.getGpa()), 14, height / 2 + 4);
                    break;
                default:
                    int rate = row.getAttendanceRate();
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

    private static class GradeReportModel extends AbstractTableModel {
        private final List<GradeService.Row> rows;
        private final String[] columns = {"Student", "Midterm", "Coursework", "Final", "Total", "Grade"};

        GradeReportModel(List<GradeService.Row> rows) {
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

    private static class GradeReportCell extends Tables.Cell {
        private final int column;
        private GradeService.Row row;

        GradeReportCell(int column) {
            this.column = column;
        }

        @Override
        protected void configure(Object value, int rowIndex) {
            row = (GradeService.Row) value;
        }

        @Override
        protected void paintContent(Graphics2D g, int width, int height) {
            Grade grade = row.getGrade();
            if (column == 0) {
                g.setFont(Theme.bodyBold(12.5f));
                g.setColor(Theme.INK);
                g.drawString(Ui.ellipsis(row.getStudent().fullName(), Theme.bodyBold(12.5f), width - 28,
                        g.getFontMetrics()), 14, height / 2 - 2);
                g.setFont(Theme.mono(9.5f));
                g.setColor(Theme.MUTED);
                g.drawString(row.getStudent().getId(), 14, height / 2 + 14);
                return;
            }
            if (column == 5) {
                if (grade == null) {
                    g.setFont(Theme.body(11));
                    g.setColor(Theme.MUTED_LIGHT);
                    g.drawString("Not graded", 10, height / 2 + 4);
                } else {
                    Color color = GradeScale.passing(grade.total()) ? Theme.TEAL : Theme.CORAL;
                    Color tint = GradeScale.passing(grade.total()) ? Theme.TINT_TEAL : Theme.TINT_CORAL;
                    Chip chip = new Chip(grade.letter(), color, tint);
                    chip.mono(true);
                    chip.setBounds(10, (height - 24) / 2, chip.getPreferredSize().width, 24);
                    chip.paint(g);
                }
                return;
            }
            g.setFont(Theme.mono(11.5f));
            g.setColor(grade == null ? Theme.MUTED_LIGHT : Theme.INK);
            String text = grade == null ? "-" : String.valueOf((int) Math.round(column == 1 ? grade.getMidterm()
                    : column == 2 ? grade.getCoursework() : column == 3 ? grade.getFinalExam() : grade.total()));
            g.drawString(text, 14, height / 2 + 4);
        }
    }

    private static class AttendanceReportModel extends AbstractTableModel {
        private final List<AttendanceService.SummaryRow> rows;
        private final String[] columns = {"Student", "Sessions", "Present", "Late", "Excused", "Absent", "Rate"};

        AttendanceReportModel(List<AttendanceService.SummaryRow> rows) {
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

    private static class AttendanceReportCell extends Tables.Cell {
        private final int column;
        private AttendanceService.SummaryRow row;

        AttendanceReportCell(int column) {
            this.column = column;
        }

        @Override
        protected void configure(Object value, int rowIndex) {
            row = (AttendanceService.SummaryRow) value;
        }

        @Override
        protected void paintContent(Graphics2D g, int width, int height) {
            if (column == 0) {
                g.setFont(Theme.bodyBold(12.5f));
                g.setColor(Theme.INK);
                g.drawString(Ui.ellipsis(row.getStudent().fullName(), Theme.bodyBold(12.5f), width - 28,
                        g.getFontMetrics()), 14, height / 2 + 4);
                return;
            }
            if (column == 6) {
                int rate = row.rate();
                int track = Math.max(30, width - 96);
                ProgressBar bar = new ProgressBar(rate / 100.0,
                        rate >= 75 ? Theme.TEAL : rate >= 50 ? Theme.AMBER : Theme.CORAL, 7);
                bar.setBounds(14, height / 2 - 3, track, 7);
                bar.paint(g);
                g.setFont(Theme.mono(10.5f));
                g.setColor(rate < 75 ? Theme.CORAL : Theme.MUTED);
                g.drawString(rate + "%", 14 + track + 10, height / 2 + 4);
                return;
            }
            g.setFont(Theme.mono(11.5f));
            g.setColor(column == 5 && row.getAbsent() > 2 ? Theme.CORAL : Theme.INK);
            int value = column == 1 ? row.getSessions() : column == 2 ? row.getPresent()
                    : column == 3 ? row.getLate() : column == 4 ? row.getExcused() : row.getAbsent();
            g.drawString(String.valueOf(value), 14, height / 2 + 4);
        }
    }
}
