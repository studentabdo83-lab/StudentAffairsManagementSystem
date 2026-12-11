package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import model.Course;
import model.Grade;
import model.GradeScale;
import model.Role;
import model.Student;
import service.CourseService;
import service.DashboardService;
import service.GradeService;
import service.ReportService;
import service.ServiceException;
import service.Term;
import ui.Avatar;
import ui.Card;
import ui.Chip;
import ui.EmptyState;
import ui.PillButton;
import ui.Select;
import ui.StatCard;
import ui.Tables;
import ui.Theme;
import ui.TwoLine;
import ui.Ui;

public class GradesPanel extends Screen {
    private final GradeService service = new GradeService();
    private final DashboardService dash = new DashboardService();
    private final CourseService courses = new CourseService();
    private final Select courseSelect = new Select("Choose a course");
    private final JPanel roster = new JPanel();
    private final JPanel statsPanel = new JPanel(new GridLayout(1, 4, 14, 0));
    private final boolean admin;
    private final boolean student;
    private final HistoryModel currentModel = new HistoryModel(true);
    private final HistoryModel pastModel = new HistoryModel(false);
    private String selectedCourse;
    private boolean hasCourses;

    public GradesPanel(MainFrame frame) {
        super(frame);
        admin = frame.user().getRole() == Role.ADMIN;
        student = frame.user().getRole() == Role.STUDENT;
        build();
    }

    private void build() {
        if (student) {
            buildStudent();
        } else {
            buildStaff();
        }
    }

    private void buildStaff() {
        List<Course> available = new ArrayList<>();
        if (admin) {
            available.addAll(dash.currentCourses());
        } else {
            available.addAll(dash.coursesOf(frame.user().getLinkedId()));
        }
        for (Course course : available) {
            courseSelect.add(course.getCode() + " · " + course.getTitle(), course.getCode());
        }
        courseSelect.setPreferredSize(new Dimension(300, 40));
        courseSelect.onChange(() -> {
            selectedCourse = (String) courseSelect.value();
            loadRoster();
        });
        PillButton explain = new PillButton("How grading works", "info", PillButton.Kind.OUTLINE);
        explain.addActionListener(e -> frame.warn("Total = midterm (" + (int) GradeScale.MIDTERM_MAX + ") + coursework ("
                + (int) GradeScale.COURSEWORK_MAX + ") + final (" + (int) GradeScale.FINAL_MAX
                + "). Pass mark is " + (int) GradeScale.PASS_MARK + "."));
        if (admin) {
            column.add(Chrome.header("Grades", "Grade book",
                    "Read-only for the registrar. Grades are entered by the instructor teaching each course.",
                    courseSelect, explain));
        } else {
            column.add(Chrome.header("Grades", "Grade entry",
                    "Enter marks for the students registered in your course. The total and letter update as you type.",
                    courseSelect, explain));
        }

        statsPanel.setOpaque(false);
        column.add(statsPanel);
        column.add(Box.createVerticalStrut(14));

        roster.setOpaque(false);
        roster.setLayout(new BoxLayout(roster, BoxLayout.Y_AXIS));
        JScrollPane scroll = new JScrollPane(roster);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setOpaque(false);
        scroll.setOpaque(false);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        Ui.styleScroll(scroll);
        scroll.setPreferredSize(new Dimension(0, 470));

        Card card = new Card(new BorderLayout(0, 10));
        card.add(Chrome.section("Class list", "Marks are saved per student as soon as you press Save"),
                BorderLayout.NORTH);
        JPanel body = new JPanel(new BorderLayout(0, 0));
        body.setOpaque(false);
        body.add(headRow(), BorderLayout.NORTH);
        body.add(scroll, BorderLayout.CENTER);
        card.add(body, BorderLayout.CENTER);
        column.add(card);

        hasCourses = !available.isEmpty();
        if (available.isEmpty()) {
            column.add(Box.createVerticalStrut(14));
            column.add(new EmptyState("cap", "No courses assigned",
                    "An administrator has not assigned a course to you for " + Term.CURRENT + "."));
        } else {
            courseSelect.selectFirst();
            selectedCourse = (String) courseSelect.value();
            loadRoster();
        }
    }

    private JPanel headRow() {
        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.X_AXIS));
        head.setBorder(BorderFactory.createEmptyBorder(0, 14, 8, 14));
        head.add(heading("Student", 264));
        head.add(heading("Midterm", 104));
        head.add(heading("Coursework", 124));
        head.add(heading("Final", 104));
        head.add(heading("Total", 84));
        head.add(heading("Grade", 92));
        head.add(heading("Status", 130));
        return head;
    }

    private JLabel heading(String text, int width) {
        JLabel label = new JLabel(Ui.spaced(text.toUpperCase(), 1));
        label.setFont(Theme.mono(9.5f));
        label.setForeground(Theme.MUTED);
        label.setPreferredSize(new Dimension(width, 18));
        label.setMaximumSize(new Dimension(width, 18));
        return label;
    }

    private void showStats(String graded, String average, String pass, String top) {
        statsPanel.removeAll();
        statsPanel.add(new StatCard("Students graded", graded, "with marks saved", Theme.VIOLET));
        statsPanel.add(new StatCard("Class average", average, "total out of 100", Theme.TEAL));
        statsPanel.add(new StatCard("Pass rate", pass, "total of 50 or more", Theme.LIME_DEEP));
        statsPanel.add(new StatCard("Highest total", top, "best in the class", Theme.CORAL));
        statsPanel.revalidate();
        statsPanel.repaint();
    }

    private void loadRoster() {
        roster.removeAll();
        if (selectedCourse == null) {
            roster.add(new EmptyState("cap", "Pick a course", "Choose a course to see its class list."));
            roster.revalidate();
            roster.repaint();
            return;
        }
        List<GradeService.Row> rows = service.roster(selectedCourse, Term.CURRENT);
        for (GradeService.Row row : rows) {
            roster.add(new GradeRow(row));
        }
        if (rows.isEmpty()) {
            roster.add(new EmptyState("users", "Nobody registered yet",
                    "Students appear here once they are registered in " + selectedCourse + "."));
        }
        roster.revalidate();
        roster.repaint();
        refreshStats();
    }

    private void refreshStats() {
        if (selectedCourse == null) {
            return;
        }
        try {
            ReportService.GradeReport report = new ReportService().gradeReport(selectedCourse, Term.CURRENT);
            int graded = 0;
            for (GradeService.Row row : report.getRows()) {
                if (row.getGrade() != null) {
                    graded++;
                }
            }
            showStats(graded + " / " + report.getRows().size(),
                    report.getRows().isEmpty() ? "-" : String.format("%.1f", report.getAverage()),
                    report.getPassRate() + "%",
                    report.getRows().isEmpty() ? "-" : String.format("%.1f", report.getHighest()));
        } catch (ServiceException ex) {
            showStats("-", "-", "-", "-");
        }
    }

    private void buildStudent() {
        String studentId = frame.user().getLinkedId();
        column.add(Chrome.header("Grades", "My grades",
                "Marks and letter grades for " + Term.CURRENT + " and every term before it."));

        statsPanel.setOpaque(false);
        statsPanel.add(new StatCard("GPA", String.format("%.2f", dash.gpa(studentId)), "out of 4.00", Theme.VIOLET));
        statsPanel.add(new StatCard("Credits earned", String.valueOf(dash.creditsEarned(studentId)),
                "passed courses only", Theme.TEAL));
        statsPanel.add(new StatCard("Attendance", dash.currentAttendance(studentId) + "%",
                "current term", Theme.LIME_DEEP));
        statsPanel.add(new StatCard("Courses now", String.valueOf(dash.currentCourseCount(studentId)),
                "registered this term", Theme.CORAL));
        column.add(statsPanel);
        column.add(Box.createVerticalStrut(14));

        List<GradeService.HistoryRow> history = service.history(studentId);
        currentModel.set(filter(history, true));
        pastModel.set(filter(history, false));

        column.add(historyCard("This term", "Marks released so far for " + Term.CURRENT, currentModel,
                "No marks yet", "Your instructors have not published marks for this term."));
        column.add(Box.createVerticalStrut(14));
        column.add(historyCard("Grade history", "Every completed term, newest first", pastModel,
                "No history yet", "Completed terms appear here with their marks and letter grades."));
    }

    private List<GradeService.HistoryRow> filter(List<GradeService.HistoryRow> rows, boolean current) {
        List<GradeService.HistoryRow> out = new ArrayList<>();
        for (GradeService.HistoryRow row : rows) {
            boolean isCurrent = Term.CURRENT.equals(row.getCourse().getSemester());
            if (isCurrent == current) {
                out.add(row);
            }
        }
        return out;
    }

    private JLabel value(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.displayBold(24));
        label.setForeground(Theme.INK);
        return label;
    }

    private Card historyCard(String title, String subtitle, HistoryModel model, String emptyTitle, String emptyBody) {
        JTable table = new JTable(model);
        Tables.style(table);
        int[] widths = {300, 120, 90, 100, 90, 90, 90};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        for (int i = 0; i < 7; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(new HistoryCell(i));
        }
        Card card = new Card(new BorderLayout(0, 8));
        card.add(Chrome.section(title, subtitle), BorderLayout.NORTH);
        if (model.getRowCount() == 0) {
            card.add(new EmptyState("chart", emptyTitle, emptyBody), BorderLayout.CENTER);
        } else {
            card.add(Tables.scroll(table), BorderLayout.CENTER);
        }
        card.setPreferredSize(new Dimension(0, model.getRowCount() == 0 ? 180 : 60 + model.getRowCount() * 46));
        return card;
    }

    @Override
    public void refresh() {
        if (student) {
            return;
        }
        if (!hasCourses) {
            return;
        }
        selectedCourse = (String) courseSelect.value();
        loadRoster();
    }

    private class GradeRow extends JPanel {
        private final GradeService.Row row;
        private final NumField midterm = new NumField();
        private final NumField coursework = new NumField();
        private final NumField finalExam = new NumField();
        private final JLabel total = new JLabel("0");
        private final JPanel gradeBox = new JPanel(new BorderLayout());
        private final JLabel message = new JLabel(" ");

        GradeRow(GradeService.Row row) {
            this.row = row;
            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE_SOFT),
                    BorderFactory.createEmptyBorder(8, 14, 8, 14)));
            Student student = row.getStudent();
            JPanel who = new JPanel(new BorderLayout(10, 0));
            who.setOpaque(false);
            who.add(new Avatar(student.getPhoto(), student.getFirstName(), student.getLastName(), 30),
                    BorderLayout.WEST);
            TwoLine text = new TwoLine(student.fullName(), student.getId() + " · Level " + student.getLevel());
            text.setPreferredSize(new Dimension(190, 34));
            who.add(text, BorderLayout.CENTER);
            add(cell(who, 264));

            Grade grade = row.getGrade();
            if (grade != null) {
                midterm.setText(number(grade.getMidterm()));
                coursework.setText(number(grade.getCoursework()));
                finalExam.setText(number(grade.getFinalExam()));
            }
            midterm.hint("0-" + (int) GradeScale.MIDTERM_MAX);
            coursework.hint("0-" + (int) GradeScale.COURSEWORK_MAX);
            finalExam.hint("0-" + (int) GradeScale.FINAL_MAX);
            add(cell(midterm, 104));
            add(cell(coursework, 124));
            add(cell(finalExam, 104));

            total.setFont(Theme.mono(13));
            total.setForeground(Theme.INK);
            total.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 0));
            add(cell(total, 84));

            gradeBox.setOpaque(false);
            add(cell(gradeBox, 92));

            message.setFont(Theme.body(11));
            message.setForeground(Theme.TEAL);
            add(cell(message, 130));

            if (!admin) {
                PillButton save = new PillButton("Save", "check", PillButton.Kind.DARK);
                save.compact();
                save.addActionListener(e -> save());
                add(save);
            }
            setAlignmentX(LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));

            DocumentListener listener = new DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent e) {
                    recalc();
                }

                @Override
                public void removeUpdate(DocumentEvent e) {
                    recalc();
                }

                @Override
                public void changedUpdate(DocumentEvent e) {
                    recalc();
                }
            };
            midterm.getDocument().addDocumentListener(listener);
            coursework.getDocument().addDocumentListener(listener);
            finalExam.getDocument().addDocumentListener(listener);
            recalc();
            if (grade != null) {
                message.setText("Saved");
            }
        }

        private JPanel cell(JComponent component, int width) {
            JPanel holder = new JPanel(new BorderLayout());
            holder.setOpaque(false);
            holder.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
            holder.setPreferredSize(new Dimension(width, 34));
            holder.setMaximumSize(new Dimension(width, 34));
            holder.add(component, BorderLayout.CENTER);
            return holder;
        }

        private String number(double value) {
            return value == Math.rint(value) ? String.valueOf((int) value) : String.format("%.1f", value);
        }

        private void recalc() {
            double mid = read(midterm);
            double work = read(coursework);
            double exam = read(finalExam);
            double sum = mid + work + exam;
            boolean empty = midterm.getText().trim().isEmpty() && coursework.getText().trim().isEmpty()
                    && finalExam.getText().trim().isEmpty();
            total.setText(empty ? "-" : String.format("%.1f", sum));
            gradeBox.removeAll();
            if (!empty) {
                Color color = GradeScale.passing(sum) ? Theme.TEAL : Theme.CORAL;
                Color tint = GradeScale.passing(sum) ? Theme.TINT_TEAL : Theme.TINT_CORAL;
                Chip chip = new Chip(GradeScale.letter(sum), color, tint);
                chip.mono(true);
                gradeBox.add(chip, BorderLayout.WEST);
            }
            gradeBox.revalidate();
            gradeBox.repaint();
        }

        private double read(NumField field) {
            String text = field.getText().trim();
            if (text.isEmpty()) {
                return 0;
            }
            try {
                return Double.parseDouble(text);
            } catch (NumberFormatException ex) {
                return 0;
            }
        }

        private void save() {
            message.setText(" ");
            message.setForeground(Theme.CORAL);
            midterm.invalid(false);
            coursework.invalid(false);
            finalExam.invalid(false);
            Double mid = parse(midterm, GradeScale.MIDTERM_MAX, "0-" + (int) GradeScale.MIDTERM_MAX);
            Double work = parse(coursework, GradeScale.COURSEWORK_MAX, "0-" + (int) GradeScale.COURSEWORK_MAX);
            Double exam = parse(finalExam, GradeScale.FINAL_MAX, "0-" + (int) GradeScale.FINAL_MAX);
            if (mid == null || work == null || exam == null) {
                message.setText("Check the marks");
                return;
            }
            try {
                service.saveGrade(selectedCourse, row.getStudent().getId(), Term.CURRENT, mid, work, exam);
                message.setForeground(Theme.TEAL);
                message.setText("Saved");
                refreshStats();
            } catch (ServiceException ex) {
                message.setText(ex.getMessage());
            }
        }

        private Double parse(NumField field, double max, String range) {
            String text = field.getText().trim();
            if (text.isEmpty()) {
                return 0.0;
            }
            try {
                double value = Double.parseDouble(text);
                if (value < 0 || value > max) {
                    field.invalid(true);
                    return null;
                }
                return value;
            } catch (NumberFormatException ex) {
                field.invalid(true);
                return null;
            }
        }
    }

    private static class NumField extends JTextField {
        private boolean invalid;

        private String hint = "";

        NumField() {
            setOpaque(false);
            setHorizontalAlignment(CENTER);
            setFont(Theme.mono(12));
            setForeground(Theme.INK);
            setCaretColor(Theme.VIOLET);
            setSelectionColor(Theme.TINT_VIOLET);
            setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
            setToolTipText("Enter a whole or decimal mark");
        }

        void invalid(boolean value) {
            invalid = value;
            repaint();
        }

        void hint(String text) {
            hint = text;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = Ui.smooth(graphics);
            Ui.fillRound(g, Theme.CANVAS, 0, 0, getWidth(), getHeight(), 9);
            Ui.drawRound(g, invalid ? Theme.CORAL : Theme.LINE, invalid ? 1.6f : 1f, 0, 0, getWidth(), getHeight(), 9);
            if (getText().isEmpty() && !hint.isEmpty()) {
                g.setFont(Theme.mono(11));
                g.setColor(Theme.MUTED_LIGHT);
                java.awt.FontMetrics fm = g.getFontMetrics();
                g.drawString(hint, (getWidth() - fm.stringWidth(hint)) / 2, (getHeight() - fm.getHeight()) / 2
                        + fm.getAscent());
            }
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static class HistoryModel extends AbstractTableModel {
        private final List<GradeService.HistoryRow> rows = new ArrayList<>();
        private final boolean current;
        private final String[] columns = {"Course", "Term", "Midterm", "Coursework", "Final", "Total", "Grade"};

        HistoryModel(boolean current) {
            this.current = current;
        }

        void set(List<GradeService.HistoryRow> values) {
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

    private static class HistoryCell extends Tables.Cell {
        private final int column;
        private GradeService.HistoryRow row;

        HistoryCell(int column) {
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
                    g.setFont(Theme.bodyBold(12.5f));
                    g.setColor(Theme.INK);
                    g.drawString(Ui.ellipsis(course.getTitle(), Theme.bodyBold(12.5f), width - 28, g.getFontMetrics()),
                            14, height / 2 + 15);
                    break;
                case 1:
                    g.setFont(Theme.body(11.5f));
                    g.setColor(Theme.MUTED);
                    g.drawString(course.getSemester(), 14, height / 2 + 4);
                    break;
                case 2:
                case 3:
                case 4:
                case 5:
                    g.setFont(Theme.mono(11.5f));
                    g.setColor(grade == null ? Theme.MUTED_LIGHT : Theme.INK);
                    String text = grade == null ? "Not graded" : String.valueOf((int) Math.round(
                            column == 2 ? grade.getMidterm() : column == 3 ? grade.getCoursework()
                                    : column == 4 ? grade.getFinalExam() : grade.total()));
                    g.drawString(text, 14, height / 2 + 4);
                    break;
                default:
                    if (grade == null) {
                        g.setFont(Theme.body(11));
                        g.setColor(Theme.MUTED_LIGHT);
                        g.drawString("Pending", 14, height / 2 + 4);
                    } else {
                        Color color = GradeScale.passing(grade.total()) ? Theme.TEAL : Theme.CORAL;
                        Color tint = GradeScale.passing(grade.total()) ? Theme.TINT_TEAL : Theme.TINT_CORAL;
                        Chip chip = new Chip(grade.letter(), color, tint);
                        chip.mono(true);
                        chip.setBounds(10, (height - 24) / 2, chip.getPreferredSize().width, 24);
                        chip.paint(g);
                    }
                    break;
            }
        }
    }
}
