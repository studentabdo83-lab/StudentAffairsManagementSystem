package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.AbstractTableModel;
import model.Course;
import model.Department;
import model.Instructor;
import model.Role;
import service.CourseService;
import service.DepartmentService;
import service.ServiceException;
import service.Term;
import ui.Card;
import ui.Chip;
import ui.Field;
import ui.Modal;
import ui.PillButton;
import ui.ProgressBar;
import ui.SearchBox;
import ui.Segmented;
import ui.Select;
import ui.Tables;
import ui.Theme;
import ui.Ui;

public class CoursesPanel extends Screen {
    private final CourseService service = new CourseService();
    private final DepartmentService departments = new DepartmentService();
    private final SearchBox search = new SearchBox("Search code, title or room");
    private final Select department = new Select("All departments");
    private final Segmented level = new Segmented("All levels", "Level 1", "Level 2", "Level 3", "Level 4");
    private final CourseModel model = new CourseModel();
    private final JTable table = new JTable(model);
    private final JLabel count = new JLabel();
    private final PillButton editButton = new PillButton("Edit", "edit", PillButton.Kind.OUTLINE);
    private final PillButton deleteButton = new PillButton("Delete", "trash", PillButton.Kind.GHOST);
    private final boolean admin;

    public CoursesPanel(MainFrame frame) {
        super(frame);
        admin = frame.user().getRole() == Role.ADMIN;
        build();
    }

    private void build() {
        PillButton add = new PillButton("Add course", "plus", PillButton.Kind.LIME);
        add.addActionListener(e -> openDialog(null));
        editButton.compact();
        deleteButton.compact();
        editButton.setEnabled(false);
        deleteButton.setEnabled(false);
        editButton.addActionListener(e -> {
            Course c = selected();
            if (c != null) {
                openDialog(c);
            }
        });
        deleteButton.addActionListener(e -> delete());
        if (admin) {
            column.add(Chrome.header("Administrative", "Courses",
                    "Every course in " + Term.CURRENT + ", who teaches it and how full it is.", editButton, deleteButton, add));
        } else {
            column.add(Chrome.header("Instructor", "My courses",
                    "The courses assigned to you in " + Term.CURRENT + "."));
        }

        department.add("All departments", "");
        for (Department d : departments.departments()) {
            department.add(d.getCode() + " · " + d.getName(), d.getCode());
        }
        search.onChange(this::reload);
        department.onChange(this::reload);
        level.onChange(this::reload);

        Card toolbar = new Card(new BorderLayout(12, 0));
        toolbar.padding(14, 18, 14, 18);
        JPanel filters = new JPanel();
        filters.setOpaque(false);
        filters.setLayout(new BoxLayout(filters, BoxLayout.X_AXIS));
        search.setPreferredSize(new Dimension(280, 40));
        filters.add(search);
        filters.add(Box.createHorizontalStrut(10));
        department.setPreferredSize(new Dimension(210, 40));
        filters.add(department);
        filters.add(Box.createHorizontalStrut(10));
        filters.add(level);
        toolbar.add(filters, BorderLayout.WEST);
        count.setFont(Theme.mono(9.5f));
        count.setForeground(Theme.MUTED);
        toolbar.add(count, BorderLayout.EAST);
        column.add(toolbar);
        column.add(Box.createVerticalStrut(14));

        Tables.style(table);
        int[] widths = {230, 100, 70, 150, 170, 130, 150};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        for (int i = 0; i < 7; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(new CourseCell(i));
        }
        table.getSelectionModel().addListSelectionListener(e -> {
            boolean has = table.getSelectedRow() >= 0;
            editButton.setEnabled(has);
            deleteButton.setEnabled(has);
        });
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && admin && selected() != null) {
                    openDialog(selected());
                }
            }
        });
        Card card = new Card(new BorderLayout(0, 8));
        card.add(Chrome.section(admin ? "Course catalogue" : "Teaching this term",
                "Capacity counts only students registered in " + Term.CURRENT), BorderLayout.NORTH);
        card.add(Tables.scroll(table), BorderLayout.CENTER);
        card.setPreferredSize(new Dimension(0, 470));
        column.add(card);
    }

    @Override
    public void refresh() {
        reload();
    }

    private void reload() {
        List<Course> found = new ArrayList<>();
        String dept = (String) department.value();
        for (Course course : service.search(search.getText(), dept, level.selected(), Term.CURRENT)) {
            if (!admin && !course.getInstructorId().equalsIgnoreCase(frame.user().getLinkedId())) {
                continue;
            }
            found.add(course);
        }
        model.set(found);
        count.setText(Ui.spaced(found.size() + " COURSES", 1));
        editButton.setEnabled(false);
        deleteButton.setEnabled(false);
    }

    private Course selected() {
        int index = table.getSelectedRow();
        return index < 0 ? null : model.rows.get(index);
    }

    private void delete() {
        Course course = selected();
        if (course == null) {
            return;
        }
        Modal modal = new Modal(frame, "Delete", "Delete " + course.getCode() + "?", "This cannot be undone.");
        modal.addText("A course can only be deleted when no student is registered in it.");
        modal.primaryText("Delete course");
        modal.primaryKind(PillButton.Kind.DANGER);
        String[] message = new String[1];
        modal.onAccept(() -> message[0] = service.delete(course.getCode()));
        if (modal.open()) {
            reload();
            frame.ok(message[0]);
        }
    }

    private void openDialog(Course existing) {
        boolean creating = existing == null;
        Modal modal = new Modal(frame, creating ? "New course" : "Edit course",
                creating ? "Add a course" : existing.getCode() + " · " + existing.getTitle(),
                "Prerequisites must be codes of existing courses, separated by commas.");
        Field code = new Field("Course code", "CS301", false);
        Field title = new Field("Title", "Algorithms", false);
        Select dept = new Select("Department");
        for (Department d : departments.departments()) {
            dept.add(d.getCode() + " · " + d.getName(), d.getCode());
        }
        Select instructor = new Select("Instructor");
        for (Instructor i : service.instructors()) {
            instructor.add(i.fullName(), i.getId());
        }
        Field credits = new Field("Credits", "3", false);
        Field capacity = new Field("Capacity", "35", false);
        Field levelField = new Field("Level", "3", false);
        Field prerequisites = new Field("Prerequisites", "CS201, CS202", false);
        Field schedule = new Field("Day", "Sunday", false);
        Field time = new Field("Time", "13:00 - 14:30", false);
        Field room = new Field("Room", "B-210", false);
        Field summary = new Field("Summary", "What the course covers", false);
        if (!creating) {
            code.setText(existing.getCode());
            title.setText(existing.getTitle());
            dept.setValue(existing.getDepartmentCode());
            instructor.setValue(existing.getInstructorId());
            credits.setText(String.valueOf(existing.getCredits()));
            capacity.setText(String.valueOf(existing.getCapacity()));
            levelField.setText(String.valueOf(existing.getLevel()));
            prerequisites.setText(existing.getPrerequisites().isEmpty() ? "" : String.join(", ", existing.getPrerequisites()));
            schedule.setText(existing.getDay());
            time.setText(existing.getTime());
            room.setText(existing.getRoom());
            summary.setText(existing.getSummary());
        }
        code.setPreferredSize(new Dimension(216, 78));
        title.setPreferredSize(new Dimension(216, 78));
        credits.setPreferredSize(new Dimension(140, 78));
        capacity.setPreferredSize(new Dimension(140, 78));
        levelField.setPreferredSize(new Dimension(140, 78));
        dept.setPreferredSize(new Dimension(216, 42));
        instructor.setPreferredSize(new Dimension(216, 42));
        schedule.setPreferredSize(new Dimension(140, 78));
        time.setPreferredSize(new Dimension(140, 78));
        room.setPreferredSize(new Dimension(140, 78));
        prerequisites.setPreferredSize(new Dimension(216, 78));
        summary.setPreferredSize(new Dimension(444, 78));
        modal.addRow(code, title);
        modal.addRow(dept, instructor);
        modal.addRow(credits, capacity);
        modal.addRow(levelField, prerequisites);
        modal.addRow(schedule, time);
        modal.addRow(room, summary);
        modal.primaryText(creating ? "Add course" : "Save changes");
        modal.onAccept(() -> {
            Course course = creating ? new Course() : existing;
            course.setCode(code.getText().trim().toUpperCase());
            course.setTitle(title.getText().trim());
            course.setDepartmentCode((String) dept.value());
            course.setInstructorId((String) instructor.value());
            course.setDay(schedule.getText().trim());
            course.setTime(time.getText().trim());
            course.setRoom(room.getText().trim());
            course.setSummary(summary.getText().trim());
            course.setSemester(Term.CURRENT);
            try {
                course.setCredits(Integer.parseInt(credits.getText().trim()));
                course.setCapacity(Integer.parseInt(capacity.getText().trim()));
                course.setLevel(Integer.parseInt(levelField.getText().trim()));
            } catch (NumberFormatException ex) {
                throw new ServiceException("Credits, capacity and level must be numbers.");
            }
            List<String> prereqs = new ArrayList<>();
            for (String part : prerequisites.getText().split(",")) {
                if (!part.trim().isEmpty()) {
                    prereqs.add(part.trim().toUpperCase());
                }
            }
            course.setPrerequisites(prereqs);
            if (creating) {
                service.create(course);
            } else {
                service.update(course);
            }
        });
        if (modal.open()) {
            reload();
            frame.ok(creating ? "Course added to the catalogue." : "Course updated.");
        }
    }

    private class CourseCell extends Tables.Cell {
        private final int column;
        private Course course;

        CourseCell(int column) {
            this.column = column;
        }

        @Override
        protected void configure(Object value, int row) {
            course = (Course) value;
        }

        @Override
        protected void paintContent(Graphics2D g, int width, int height) {
            int enrolled = service.enrolled(course.getCode());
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
                    g.setColor(Theme.MUTED);
                    g.drawString(course.getDepartmentCode(), 14, height / 2 + 4);
                    break;
                case 2:
                    g.setFont(Theme.body(12));
                    g.setColor(Theme.INK);
                    g.drawString("Level " + course.getLevel(), 14, height / 2 + 4);
                    break;
                case 3:
                    g.setFont(Theme.bodyBold(12));
                    g.setColor(Theme.INK);
                    g.drawString(String.valueOf(course.getCredits()), 14, height / 2 + 4);
                    break;
                case 4:
                    g.setFont(Theme.body(12));
                    g.setColor(Theme.INK);
                    g.drawString(Ui.ellipsis(new service.Directory().instructorName(course.getInstructorId()),
                            Theme.body(12), width - 28, g.getFontMetrics()), 14, height / 2 + 4);
                    break;
                case 5:
                    int track = Math.max(30, width - 90);
                    ProgressBar bar = new ProgressBar(course.getCapacity() == 0 ? 0
                            : enrolled / (double) course.getCapacity(),
                            enrolled >= course.getCapacity() ? Theme.CORAL : Theme.LIME, 7);
                    bar.setBounds(14, height / 2 - 3, track, 7);
                    bar.paint(g);
                    g.setFont(Theme.mono(10.5f));
                    g.setColor(enrolled >= course.getCapacity() ? Theme.CORAL : Theme.MUTED);
                    g.drawString(enrolled + "/" + course.getCapacity(), 14 + track + 10, height / 2 + 4);
                    break;
                case 6:
                    g.setFont(Theme.body(11.5f));
                    g.setColor(Theme.INK);
                    g.drawString(course.getDay() + " " + course.getTime(), 14, height / 2 - 2);
                    g.setFont(Theme.mono(9.5f));
                    g.setColor(Theme.MUTED);
                    g.drawString(course.getRoom() + " · " + course.prerequisiteText(), 14, height / 2 + 15);
                    break;
                default:
                    break;
            }
        }
    }

    private static class CourseModel extends AbstractTableModel {
        private final List<Course> rows = new ArrayList<>();
        private final String[] columns = {"Course", "Dept", "Level", "Credits", "Instructor", "Enrolled", "Schedule & prerequisites"};

        void set(List<Course> values) {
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
}
