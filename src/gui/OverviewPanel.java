package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.time.LocalTime;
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
import model.Department;
import model.Grade;
import model.Instructor;
import model.Registration;
import model.Role;
import model.Student;
import service.AttendanceService;
import service.CourseService;
import service.DashboardService;
import service.Directory;
import service.GradeService;
import service.ProfileService;
import service.StudentService;
import service.Term;
import ui.Avatar;
import ui.Images;
import ui.Icons;
import ui.PillButton;
import ui.BarChart;
import ui.Card;
import ui.Chip;
import ui.Donut;
import ui.EmptyState;
import ui.ProgressBar;
import ui.Tables;
import ui.Theme;
import ui.TwoLine;
import ui.Ui;

public class OverviewPanel extends Screen {
    private static final int CARD_INSET = 103;
    private final DashboardService dash = new DashboardService();
    private final Directory directory = new Directory();

    private static void fit(javax.swing.JComponent card, int height) {
        card.setPreferredSize(new Dimension(0, height));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
    }

    public OverviewPanel(MainFrame frame) {
        super(frame);
    }

    @Override
    public void refresh() {
        column.removeAll();
        Role role = frame.user().getRole();
        if (role == Role.ADMIN) {
            buildAdmin();
        } else if (role == Role.INSTRUCTOR) {
            buildInstructor();
        } else {
            buildStudent();
        }
        column.revalidate();
        column.repaint();
    }

    private String greeting() {
        int hour = LocalTime.now().getHour();
        if (hour < 12) {
            return "Good morning";
        }
        if (hour < 17) {
            return "Good afternoon";
        }
        return "Good evening";
    }

    private String firstName() {
        String name = frame.user().getDisplayName();
        return name == null ? "" : name.split(" ")[0];
    }

    private void buildAdmin() {
        int total = dash.totalStudents();
        int courses = dash.currentCourses().size();
        column.add(Chrome.header("Registrar office", greeting() + ", " + firstName(),
                total + " students on the register · " + courses + " courses running in " + Term.CURRENT));

        JPanel stats = Chrome.grid(4, 14, 0,
                new StatCardPanel("Students", String.valueOf(total),
                        dash.activeStudents() + " active · " + dash.probationStudents() + " on probation", Theme.VIOLET),
                new StatCardPanel("Registrations", String.valueOf(dash.currentRegistrations()),
                        "across " + courses + " courses", Theme.TEAL),
                new StatCardPanel("Courses", String.valueOf(courses),
                        dash.fullCourses().size() + " at capacity", Theme.AMBER),
                new StatCardPanel("Attendance", dash.overallAttendanceRate() + "%",
                        dash.sessionCount() + " sessions recorded", Theme.CORAL));
        column.add(stats);
        column.add(Box.createVerticalStrut(14));

        List<Department> departments = dash.departments();
        int[] values = dash.studentsByDepartment(departments);
        String[] labels = new String[departments.size()];
        for (int i = 0; i < departments.size(); i++) {
            labels[i] = departments.get(i).getCode();
        }
        Card chartCard = new Card(new BorderLayout(0, 12));
        chartCard.add(Chrome.section("Students by department", "Enrolment in " + Term.CURRENT), BorderLayout.NORTH);
        BarChart chart = new BarChart(toDouble(values), labels);
        chartCard.add(chart, BorderLayout.CENTER);
        chartCard.setPreferredSize(new Dimension(0, 250));

        int below = 0;
        StudentService students = new StudentService();
        for (Student student : students.search("", 0, "", "", null)) {
            if (dash.currentAttendance(student.getId()) < 75) {
                below++;
            }
        }
        Card attendanceCard = new Card(new BorderLayout(0, 8));
        attendanceCard.add(Chrome.section("Attendance this term", "Present or late, all sessions"), BorderLayout.NORTH);
        JPanel donutHolder = new JPanel();
        donutHolder.setOpaque(false);
        donutHolder.setLayout(new BoxLayout(donutHolder, BoxLayout.Y_AXIS));
        Donut donut = new Donut(dash.overallAttendanceRate(), "THIS TERM", Theme.TEAL, 158);
        donut.setAlignmentX(Component.CENTER_ALIGNMENT);
        donutHolder.add(donut);
        donutHolder.add(Box.createVerticalStrut(10));
        JLabel sessions = new JLabel(dash.sessionCount() + " class sessions recorded");
        sessions.setFont(Theme.body(11.5f));
        sessions.setForeground(Theme.MUTED);
        sessions.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel warning = new JLabel(below + " students below 75%");
        warning.setFont(Theme.bodyBold(11.5f));
        warning.setForeground(below > 0 ? Theme.CORAL : Theme.TEAL);
        warning.setAlignmentX(Component.CENTER_ALIGNMENT);
        donutHolder.add(sessions);
        donutHolder.add(Box.createVerticalStrut(4));
        donutHolder.add(warning);
        attendanceCard.add(donutHolder, BorderLayout.CENTER);
        attendanceCard.setPreferredSize(new Dimension(0, 250));

        column.add(Chrome.split(2.05, 1, chartCard, attendanceCard));
        column.add(Box.createVerticalStrut(14));

        Card attention = new Card(new BorderLayout(0, 10));
        attention.add(Chrome.section("Needs attention", "Students and courses that need a decision"), BorderLayout.NORTH);
        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        for (Student student : dash.probationList()) {
            list.add(attentionRow(student.getFirstName() + " " + student.getLastName(),
                    "Probation · Level " + student.getLevel() + " · " + student.getDepartmentCode(),
                    student.getPhoto(), "Probation", Theme.CORAL, Theme.TINT_CORAL));
        }
        for (Course course : dash.fullCourses()) {
            list.add(attentionRow(course.getCode() + " " + course.getTitle(),
                    "Full at " + dash.enrolled(course.getCode()) + "/" + course.getCapacity() + " seats",
                    null, "Full", Theme.AMBER, Theme.TINT_AMBER));
        }
        for (Course course : dash.nearlyFullCourses()) {
            list.add(attentionRow(course.getCode() + " " + course.getTitle(),
                    dash.enrolled(course.getCode()) + " of " + course.getCapacity() + " seats taken",
                    null, "80%+", Theme.VIOLET, Theme.TINT_VIOLET));
        }
        if (list.getComponentCount() == 0) {
            list.add(new EmptyState("check", "Everything is in order", "No student on probation and no course at capacity."));
        }
        attention.add(list, BorderLayout.CENTER);
        attention.setPreferredSize(new Dimension(0, 296));

        Card latest = new Card(new BorderLayout(0, 10));
        latest.add(Chrome.section("Latest registrations", "Newest first", 
                linkButton("Open registration", "registration")), BorderLayout.NORTH);
        latest.add(registrationTable(), BorderLayout.CENTER);
        latest.setPreferredSize(new Dimension(0, 296));

        column.add(Chrome.split(1, 1.15, attention, latest));
    }

    private javax.swing.JComponent linkButton(String text, String screen) {
        PillButton button = new PillButton(text, "arrow-right", PillButton.Kind.GHOST);
        button.compact();
        button.addActionListener(e -> frame.navigate(screen));
        return button;
    }

    private double[] toDouble(int[] values) {
        double[] result = new double[values.length];
        for (int i = 0; i < values.length; i++) {
            result[i] = values[i];
        }
        return result;
    }

    private JPanel attentionRow(String title, String subtitle, String photo, String chipText, Color chipColor, Color chipBackground) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(9, 0, 9, 0));
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.X_AXIS));
        Avatar avatar = new Avatar(photo, title, "", 34);
        left.add(avatar);
        left.add(Box.createHorizontalStrut(10));
        TwoLine text = new TwoLine(title, subtitle);
        text.setPreferredSize(new Dimension(200, 36));
        left.add(text);
        row.add(left, BorderLayout.CENTER);
        row.add(new Chip(chipText, chipColor, chipBackground), BorderLayout.EAST);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(row, BorderLayout.CENTER);
        wrapper.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE_SOFT));
        wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        return wrapper;
    }

    private JScrollPane registrationTable() {
        List<Registration> latest = dash.latestRegistrations(4);
        AbstractTableModel model = new AbstractTableModel() {
            @Override
            public int getRowCount() {
                return latest.size();
            }

            @Override
            public int getColumnCount() {
                return 3;
            }

            @Override
            public String getColumnName(int column) {
                return column == 0 ? "Student" : column == 1 ? "Course" : "Registered";
            }

            @Override
            public Object getValueAt(int rowIndex, int columnIndex) {
                Registration r = latest.get(rowIndex);
                if (columnIndex == 0) {
                    return r.getStudentId();
                }
                if (columnIndex == 1) {
                    return r.getCourseCode() + " · " + directory.courseTitle(r.getCourseCode());
                }
                return r.getRegisteredOn().toString();
            }
        };
        JTable table = new JTable(model);
        Tables.style(table);
        table.setRowHeight(52);
        table.getColumnModel().getColumn(0).setPreferredWidth(150);
        table.getColumnModel().getColumn(1).setPreferredWidth(200);
        table.getColumnModel().getColumn(2).setPreferredWidth(90);
        table.getColumnModel().getColumn(0).setCellRenderer(new StudentCell());
        JScrollPane scroll = Tables.scroll(table);
        scroll.setPreferredSize(new Dimension(0, 236));
        return scroll;
    }

    private static class StudentCell extends Tables.Cell {
        private Student student;

        @Override
        protected void configure(Object value, int row) {
            student = new StudentService().get(String.valueOf(value));
        }

        @Override
        protected void paintContent(Graphics2D g, int width, int height) {
            if (student == null) {
                return;
            }
            Ui.avatar(g, 14, (height - 32) / 2.0, 32, Images.load(student.getPhoto()),
                    Ui.initials(student.getFirstName(), student.getLastName()),
                    Ui.avatarColor(student.getFirstName() + student.getLastName()));
            g.setFont(Theme.bodyBold(12.5f));
            g.setColor(Theme.INK);
            g.drawString(Ui.ellipsis(student.fullName(), Theme.bodyBold(12.5f), width - 62, g.getFontMetrics()), 54,
                    height / 2 - 2);
            g.setFont(Theme.mono(9));
            g.setColor(Theme.MUTED);
            g.drawString(student.getId(), 54, height / 2 + 13);
        }
    }

    private void buildInstructor() {
        String id = frame.user().getLinkedId();
        List<Course> courses = dash.coursesOf(id);
        int students = dash.distinctStudentsOf(id);
        int sessions = dash.sessionsRecorded(id);
        int rate = 0;
        for (Course c : courses) {
            rate += dash.averageAttendance(c.getCode());
        }
        rate = courses.isEmpty() ? 0 : rate / courses.size();
        column.add(Chrome.header("Instructor", greeting() + ", " + firstName(),
                courses.size() + " courses · " + students + " students · " + Term.CURRENT));

        JPanel instructorStats = Chrome.grid(4, 14, 0,
                new StatCardPanel("My courses", String.valueOf(courses.size()), "this term", Theme.VIOLET),
                new StatCardPanel("Students", String.valueOf(students), "registered with me", Theme.TEAL),
                new StatCardPanel("Sessions", String.valueOf(sessions), "attendance recorded", Theme.AMBER),
                new StatCardPanel("Attendance", rate + "%", "average across my courses", Theme.CORAL));
        instructorStats.setPreferredSize(new Dimension(0, 128));
        column.add(instructorStats);
        column.add(Box.createVerticalStrut(14));

        Card coursesCard = new Card(new BorderLayout(0, 10));
        coursesCard.add(Chrome.section("My courses", "Tap a course to open its grade sheet",
                linkButton("Open grades", "grades")), BorderLayout.NORTH);
        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        for (Course course : courses) {
            list.add(courseRow(course));
        }
        if (courses.isEmpty()) {
            list.add(new EmptyState("book", "No courses assigned", "The registrar has not assigned you a course this term."));
        }
        coursesCard.add(list, BorderLayout.CENTER);
        fit(coursesCard, CARD_INSET + list.getPreferredSize().height);

        Card grading = new Card(new BorderLayout(0, 10));
        grading.add(Chrome.section("Grade entry", "Marks entered for " + Term.CURRENT), BorderLayout.NORTH);
        JPanel progress = new JPanel();
        progress.setOpaque(false);
        progress.setLayout(new BoxLayout(progress, BoxLayout.Y_AXIS));
        for (Course course : courses) {
            int enrolled = dash.enrolled(course.getCode());
            int graded = dash.finalisedCount(course.getCode());
            JPanel row = new JPanel(new BorderLayout(10, 4));
            row.setOpaque(false);
            row.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
            row.setPreferredSize(new Dimension(0, 58));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
            TwoLine text = new TwoLine(course.getCode() + " · " + course.getTitle(), graded + " of " + enrolled + " finalised");
            text.setPreferredSize(new Dimension(0, 32));
            row.add(text, BorderLayout.NORTH);
            row.add(new ProgressBar(enrolled == 0 ? 0 : graded / (double) enrolled,
                    graded >= enrolled && enrolled > 0 ? Theme.TEAL : Theme.LIME, 7), BorderLayout.CENTER);
            progress.add(row);
        }
        if (courses.isEmpty()) {
            progress.add(new EmptyState("star", "Nothing to grade yet", "Grades appear here once students register."));
        }
        grading.add(progress, BorderLayout.CENTER);
        fit(grading, CARD_INSET + progress.getPreferredSize().height);

        column.add(Chrome.split(1.5, 1, coursesCard, grading));
    }

    private JPanel courseRow(Course course) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE_SOFT),
                BorderFactory.createEmptyBorder(6, 0, 6, 0)));
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.X_AXIS));
        Chip code = new Chip(course.getCode(), Theme.VIOLET, Theme.TINT_VIOLET);
        code.mono(true);
        left.add(code);
        left.add(Box.createHorizontalStrut(12));
        TwoLine text = new TwoLine(course.getTitle(),
                course.getDay() + " " + course.getTime() + " · " + course.getRoom() + " · "
                        + dash.enrolled(course.getCode()) + "/" + course.getCapacity() + " enrolled");
        text.setPreferredSize(new Dimension(320, 38));
        left.add(text);
        row.add(left, BorderLayout.CENTER);
        Donut donut = new Donut(dash.averageAttendance(course.getCode()), "", Theme.TEAL, 40);
        row.add(donut, BorderLayout.EAST);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        return row;
    }

    private void buildStudent() {        Student student = new ProfileService().currentStudent();
        if (student == null) {
            column.add(new EmptyState("user", "No student record", "Your account is not linked to a student record."));
            return;
        }
        DashboardService service = new DashboardService();
        double gpa = service.gpa(student.getId());
        int credits = service.creditsEarned(student.getId());
        int current = service.currentCredits(student.getId());
        int rate = service.currentAttendance(student.getId());
        column.add(Chrome.header("Student", greeting() + ", " + student.getFirstName(),
                "Level " + student.getLevel() + " · " + directory.programName(student.getProgramCode())
                        + " · " + Term.CURRENT));

        column.add(Chrome.grid(4, 14, 0,
                new StatCardPanel("GPA", String.format("%.2f", gpa), "out of 4.00", Theme.VIOLET),
                new StatCardPanel("Credits earned", String.valueOf(credits), "passed courses", Theme.TEAL),
                new StatCardPanel("This term", current + " cr", service.currentCourseCount(student.getId()) + " courses", Theme.AMBER),
                new StatCardPanel("Attendance", rate + "%", "present or late", rate >= 75 ? Theme.TEAL : Theme.CORAL)));
        column.add(Box.createVerticalStrut(14));

        Card termCard = new Card(new BorderLayout(0, 10));
        termCard.add(Chrome.section("This term", "Your registered courses",
                linkButton("My registration", "registration")), BorderLayout.NORTH);
        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        CourseService courses = new CourseService();
        for (Registration r : service.currentFor(student.getId())) {
            Course course = courses.get(r.getCourseCode());
            JPanel row = new JPanel(new BorderLayout(12, 0));
            row.setOpaque(false);
            row.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE_SOFT),
                    BorderFactory.createEmptyBorder(11, 0, 11, 0)));
            JPanel left = new JPanel();
            left.setOpaque(false);
            left.setLayout(new BoxLayout(left, BoxLayout.X_AXIS));
            Chip code = new Chip(course.getCode(), Theme.VIOLET, Theme.TINT_VIOLET);
            code.mono(true);
            left.add(code);
            left.add(Box.createHorizontalStrut(12));
            TwoLine text = new TwoLine(course.getTitle(),
                    course.getDay() + " " + course.getTime() + " · " + course.getRoom() + " · "
                            + directory.instructorName(course.getInstructorId()));
            text.setPreferredSize(new Dimension(340, 38));
            left.add(text);
            row.add(left, BorderLayout.CENTER);
            row.add(new Chip(course.getCredits() + " cr", Theme.MUTED, Theme.LINE_SOFT), BorderLayout.EAST);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
            list.add(row);
        }
        if (list.getComponentCount() == 0) {
            list.add(new EmptyState("clipboard", "No courses yet", "The registrar has not registered you for any course."));
        }
        termCard.add(list, BorderLayout.CENTER);
        termCard.setPreferredSize(new Dimension(0, 330));

        Card gradesCard = new Card(new BorderLayout(0, 10));
        gradesCard.add(Chrome.section("Recent grades", "Most recent first",
                linkButton("My record", "records")), BorderLayout.NORTH);
        JPanel gradeList = new JPanel();
        gradeList.setOpaque(false);
        gradeList.setLayout(new BoxLayout(gradeList, BoxLayout.Y_AXIS));
        List<GradeService.HistoryRow> history = new GradeService().history(student.getId());
        int shown = 0;
        for (int i = history.size() - 1; i >= 0 && shown < 5; i--, shown++) {
            GradeService.HistoryRow row = history.get(i);
            Grade grade = row.getGrade();
            JPanel item = new JPanel(new BorderLayout(10, 0));
            item.setOpaque(false);
            item.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE_SOFT),
                    BorderFactory.createEmptyBorder(10, 0, 10, 0)));
            TwoLine text = new TwoLine(row.getCourse().getCode() + " · " + row.getCourse().getTitle(),
                    grade.getSemester() + " · " + row.getCourse().getCredits() + " credits");
            item.add(text, BorderLayout.CENTER);
            JPanel right = new JPanel();
            right.setOpaque(false);
            right.setLayout(new BoxLayout(right, BoxLayout.X_AXIS));
            JLabel total = new JLabel(String.format("%.0f", grade.total()));
            total.setFont(Theme.displayBold(15));
            total.setForeground(Theme.INK);
            right.add(total);
            right.add(Box.createHorizontalStrut(10));
            right.add(new Chip(grade.letter(), grade.points() >= 2 ? Theme.TEAL : Theme.CORAL,
                    grade.points() >= 2 ? Theme.TINT_TEAL : Theme.TINT_CORAL));
            item.add(right, BorderLayout.EAST);
            item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
            gradeList.add(item);
        }
        if (gradesCard != null && gradeList.getComponentCount() == 0) {
            gradeList.add(new EmptyState("star", "No grades yet", "Grades appear after your instructors submit them."));
        }
        gradesCard.add(gradeList, BorderLayout.CENTER);
        gradesCard.setPreferredSize(new Dimension(0, 330));

        column.add(Chrome.split(1.5, 1, termCard, gradesCard));
        column.add(Box.createVerticalStrut(14));

        Card attendanceCard = new Card(new BorderLayout(0, 10));
        attendanceCard.add(Chrome.section("Attendance by course", "Present or late over all recorded sessions"), BorderLayout.NORTH);
        JPanel rows = new JPanel();
        rows.setOpaque(false);
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
        AttendanceService attendance = new AttendanceService();
        for (Registration r : service.currentFor(student.getId())) {
            int courseRate = attendance.rateFor(student.getId(), r.getCourseCode());
            JPanel row = new JPanel(new BorderLayout(12, 6));
            row.setOpaque(false);
            row.setBorder(BorderFactory.createEmptyBorder(7, 0, 7, 0));
            row.add(new TwoLine(directory.courseTitle(r.getCourseCode()), r.getCourseCode()), BorderLayout.WEST);
            JPanel bar = new JPanel(new BorderLayout(10, 0));
            bar.setOpaque(false);
            bar.add(new ProgressBar(courseRate / 100.0, courseRate >= 75 ? Theme.TEAL : Theme.CORAL, 8), BorderLayout.CENTER);
            JLabel value = new JLabel(courseRate + "%");
            value.setFont(Theme.mono(10.5f));
            value.setForeground(courseRate >= 75 ? Theme.TEAL : Theme.CORAL);
            bar.add(value, BorderLayout.EAST);
            row.add(bar, BorderLayout.CENTER);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            rows.add(row);
        }
        if (rows.getComponentCount() == 0) {
            rows.add(new EmptyState("calendar", "No sessions yet", "Attendance appears once your instructors record a class."));
        }
        attendanceCard.add(rows, BorderLayout.CENTER);
        column.add(attendanceCard);
    }

    private static class StatCardPanel extends ui.StatCard {
        StatCardPanel(String eyebrow, String value, String caption, Color accent) {
            super(eyebrow, value, caption, accent);
        }
    }
}
