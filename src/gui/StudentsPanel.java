package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.AbstractTableModel;
import model.Department;
import model.Program;
import model.Student;
import model.StudentStatus;
import service.DashboardService;
import service.DepartmentService;
import service.Directory;
import service.ServiceException;
import service.StudentService;
import ui.Card;
import ui.Chip;
import ui.Field;
import ui.Icons;
import ui.Images;
import ui.Modal;
import ui.PillButton;
import ui.ProgressBar;
import ui.SearchBox;
import ui.Segmented;
import ui.Select;
import ui.Tables;
import ui.Theme;
import ui.Ui;

public class StudentsPanel extends Screen {
    private static class Row {
        Student student;
        double gpa;
        int attendance;
    }

    private final StudentService students = new StudentService();
    private final DashboardService dash = new DashboardService();
    private final DepartmentService departments = new DepartmentService();
    private final Directory directory = new Directory();

    private final SearchBox search = new SearchBox("Search by name, ID or email");
    private final Select department = new Select("All departments");
    private final Segmented level = new Segmented("All levels", "Level 1", "Level 2", "Level 3", "Level 4");
    private final Select status = new Select("Any status");
    private final JLabel count = new JLabel();
    private final StudentModel model = new StudentModel();
    private final JTable table = new JTable(model);
    private final PillButton openButton = new PillButton("Open record", "cap", PillButton.Kind.OUTLINE);
    private final PillButton editButton = new PillButton("Edit", "edit", PillButton.Kind.OUTLINE);
    private final PillButton deleteButton = new PillButton("Delete", "trash", PillButton.Kind.GHOST);

    public StudentsPanel(MainFrame frame) {
        super(frame);
        build();
    }

    private void build() {
        PillButton add = new PillButton("Add student", "plus", PillButton.Kind.LIME);
        add.addActionListener(e -> openDialog(null));
        openButton.compact();
        editButton.compact();
        deleteButton.compact();
        openButton.setEnabled(false);
        editButton.setEnabled(false);
        deleteButton.setEnabled(false);
        openButton.addActionListener(e -> openSelected());
        editButton.addActionListener(e -> editSelected());
        deleteButton.addActionListener(e -> deleteSelected());

        column.add(Chrome.header("Administrative", "Students",
                "Every student on the register, with their programme, standing and attendance.",
                openButton, editButton, deleteButton, add));

        department.add("All departments", "");
        for (Department d : departments.departments()) {
            department.add(d.getCode() + " · " + d.getName(), d.getCode());
        }
        status.add("Any status", "");
        for (StudentStatus s : StudentStatus.values()) {
            status.add(s.label(), s.name());
        }
        search.onChange(this::reload);
        department.onChange(this::reload);
        status.onChange(this::reload);
        level.onChange(this::reload);

        Card toolbar = new Card(new BorderLayout(12, 0));
        toolbar.padding(14, 18, 14, 18);
        JPanel filters = new JPanel();
        filters.setOpaque(false);
        filters.setLayout(new BoxLayout(filters, BoxLayout.X_AXIS));
        search.setPreferredSize(new Dimension(280, 40));
        filters.add(search);
        filters.add(Box.createHorizontalStrut(10));
        department.setPreferredSize(new Dimension(200, 40));
        filters.add(department);
        filters.add(Box.createHorizontalStrut(10));
        filters.add(level);
        filters.add(Box.createHorizontalStrut(10));
        status.setPreferredSize(new Dimension(150, 40));
        filters.add(status);
        toolbar.add(filters, BorderLayout.WEST);
        count.setFont(Theme.mono(9.5f));
        count.setForeground(Theme.MUTED);
        toolbar.add(count, BorderLayout.EAST);
        column.add(toolbar);
        column.add(Box.createVerticalStrut(14));

        Tables.style(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(250);
        table.getColumnModel().getColumn(1).setPreferredWidth(80);
        table.getColumnModel().getColumn(2).setPreferredWidth(220);
        table.getColumnModel().getColumn(3).setPreferredWidth(110);
        table.getColumnModel().getColumn(4).setPreferredWidth(70);
        table.getColumnModel().getColumn(5).setPreferredWidth(140);
        table.getColumnModel().getColumn(6).setPreferredWidth(90);
        table.getColumnModel().getColumn(0).setCellRenderer(new NameCell());
        table.getColumnModel().getColumn(1).setCellRenderer(new LevelCell());
        table.getColumnModel().getColumn(2).setCellRenderer(new ProgrammeCell());
        table.getColumnModel().getColumn(3).setCellRenderer(new StatusCell());
        table.getColumnModel().getColumn(4).setCellRenderer(new NumberCell());
        table.getColumnModel().getColumn(5).setCellRenderer(new AttendanceCell());
        table.getColumnModel().getColumn(6).setCellRenderer(new ActionCell());
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> selectionChanged());
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    openSelected();
                }
            }
        });

        Card card = new Card(new BorderLayout(0, 8));
        JPanel cardHeader = Chrome.section("All students", "Select a row to edit it or open the academic record");
        card.add(cardHeader, BorderLayout.NORTH);
        card.add(Tables.scroll(table), BorderLayout.CENTER);
        card.setPreferredSize(new Dimension(0, 560));
        column.add(card);
    }

    @Override
    public void refresh() {
        reload();
    }

    private void reload() {
        String query = search.getText();
        int levelValue = level.selected();
        String dept = (String) department.value();
        String statusValue = (String) status.value();
        StudentStatus filter = statusValue == null || statusValue.isEmpty() ? null : StudentStatus.valueOf(statusValue);
        List<Student> found = students.search(query, levelValue, dept, "", filter);
        List<Row> rows = new ArrayList<>();
        for (Student student : found) {
            Row row = new Row();
            row.student = student;
            row.gpa = dash.gpa(student.getId());
            row.attendance = dash.currentAttendance(student.getId());
            rows.add(row);
        }
        model.set(rows);
        int total = students.search("", 0, "", "", null).size();
        count.setText(Ui.spaced("SHOWING " + rows.size() + " OF " + total, 1));
        selectionChanged();
    }

    private Row selectedRow() {
        int index = table.getSelectedRow();
        return index < 0 || index >= model.rows.size() ? null : model.rows.get(index);
    }

    private void selectionChanged() {
        boolean has = selectedRow() != null;
        openButton.setEnabled(has);
        editButton.setEnabled(has);
        deleteButton.setEnabled(has);
    }

    private void openSelected() {
        Row row = selectedRow();
        if (row != null) {
            frame.openRecord(row.student.getId());
        }
    }

    private void editSelected() {
        Row row = selectedRow();
        if (row != null) {
            openDialog(row.student);
        }
    }

    private void deleteSelected() {
        Row row = selectedRow();
        if (row == null) {
            return;
        }
        Student student = row.student;
        Modal modal = new Modal(frame, "Delete", "Delete " + student.fullName() + "?",
                "This cannot be undone.");
        modal.addText("Deleting this student also removes their " + students.activeRegistrations(student.getId())
                + " active registrations, all recorded grades and all attendance rows.");
        modal.primaryText("Delete student");
        modal.primaryKind(PillButton.Kind.DANGER);
        String[] message = new String[1];
        modal.onAccept(() -> message[0] = students.delete(student.getId()));
        if (modal.open()) {
            reload();
            frame.ok(message[0]);
        }
    }

    private void openDialog(Student existing) {
        boolean creating = existing == null;
        Modal modal = new Modal(frame, creating ? "New student" : "Edit student",
                creating ? "Add a student" : "Update " + existing.fullName(),
                creating ? "A student ID is generated automatically and cannot be edited."
                        : "The student ID " + existing.getId() + " is permanent.");
        Field first = new Field("First name", "Mariam", false);
        Field last = new Field("Last name", "Hassan", false);
        Field email = new Field("Email", "name@student.aula.edu.eg", false);
        Field phone = new Field("Phone", "+20 12 0000 0000", false);
        Field city = new Field("City", "Cairo", false);
        Select levelSelect = new Select("Level");
        for (int i = 1; i <= 4; i++) {
            levelSelect.add("Level " + i, i);
        }
        Select deptSelect = new Select("Department");
        for (Department d : departments.departments()) {
            deptSelect.add(d.getCode() + " · " + d.getName(), d.getCode());
        }
        Select programSelect = new Select("Programme");
        Select statusSelect = new Select("Status");
        for (StudentStatus s : StudentStatus.values()) {
            statusSelect.add(s.label(), s.name());
        }
        Select photoSelect = new Select("Photo");
        photoSelect.add("No photo (initials)", "");
        for (String file : Images.list("student-")) {
            photoSelect.add(file.replace(".jpg", "").replace("-", " "), file);
        }

        if (!creating) {
            first.setText(existing.getFirstName());
            last.setText(existing.getLastName());
            email.setText(existing.getEmail());
            phone.setText(existing.getPhone());
            city.setText(existing.getCity());
            levelSelect.setValue(existing.getLevel());
            deptSelect.setValue(existing.getDepartmentCode());
            statusSelect.setValue(existing.getStatus().name());
            photoSelect.setValue(existing.getPhoto() == null ? "" : existing.getPhoto());
        } else {
            levelSelect.setValue(1);
            statusSelect.setValue(StudentStatus.ACTIVE.name());
        }
        Runnable fillPrograms = () -> {
            Object selected = programSelect.value();
            programSelect.clear();
            String dept = (String) deptSelect.value();
            for (Program p : departments.programs()) {
                if (dept == null || p.getDepartmentCode().equalsIgnoreCase(dept)) {
                    programSelect.add(p.getCode() + " · " + p.getName(), p.getCode());
                }
            }
            if (selected != null) {
                programSelect.setValue(selected);
            }
        };
        deptSelect.onChange(fillPrograms);
        if (creating) {
            deptSelect.setValue(departments.departments().isEmpty() ? "" : departments.departments().get(0).getCode());
        }
        fillPrograms.run();
        if (!creating) {
            programSelect.setValue(existing.getProgramCode());
        }

        first.setPreferredSize(new Dimension(216, 78));
        last.setPreferredSize(new Dimension(216, 78));
        email.setPreferredSize(new Dimension(216, 78));
        phone.setPreferredSize(new Dimension(216, 78));
        levelSelect.setPreferredSize(new Dimension(140, 42));
        statusSelect.setPreferredSize(new Dimension(180, 42));
        city.setPreferredSize(new Dimension(216, 78));
        deptSelect.setPreferredSize(new Dimension(216, 42));
        programSelect.setPreferredSize(new Dimension(216, 42));
        photoSelect.setPreferredSize(new Dimension(216, 42));

        modal.addRow(first, last);
        modal.addRow(email, phone);
        modal.addRow(levelSelect, statusSelect);
        modal.addRow(deptSelect, programSelect);
        modal.addRow(city, photoSelect);
        modal.primaryText(creating ? "Add student" : "Save changes");
        modal.onAccept(() -> {
            first.clearError();
            last.clearError();
            email.clearError();
            boolean invalid = false;
            if (first.getText().trim().isEmpty()) {
                first.setError("Required");
                invalid = true;
            }
            if (last.getText().trim().isEmpty()) {
                last.setError("Required");
                invalid = true;
            }
            if (!email.getText().contains("@")) {
                email.setError("Enter a valid email");
                invalid = true;
            }
            if (invalid) {
                throw new ServiceException("Check the highlighted fields.");
            }
            Student student = creating ? new Student() : existing;
            student.setFirstName(first.getText().trim());
            student.setLastName(last.getText().trim());
            student.setEmail(email.getText().trim());
            student.setPhone(phone.getText().trim());
            student.setCity(city.getText().trim());
            student.setLevel((Integer) levelSelect.value());
            student.setDepartmentCode((String) deptSelect.value());
            student.setProgramCode((String) programSelect.value());
            student.setStatus(StudentStatus.valueOf((String) statusSelect.value()));
            student.setPhoto((String) photoSelect.value());
            if (creating) {
                students.create(student);
            } else {
                students.update(student);
            }
        });
        if (modal.open()) {
            reload();
            frame.ok(creating ? "Student added to the register." : "Student record updated.");
        }
    }

    private static class StudentModel extends AbstractTableModel {
        private final List<Row> rows = new ArrayList<>();
        private final String[] columns = {"Student", "Level", "Programme", "Status", "GPA", "Attendance", ""};

        void set(List<Row> values) {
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

    private static class NameCell extends Tables.Cell {
        private Row row;

        @Override
        protected void configure(Object value, int index) {
            row = (Row) value;
        }

        @Override
        protected void paintContent(Graphics2D g, int width, int height) {
            Student s = row.student;
            Ui.avatar(g, 14, (height - 34) / 2.0, 34, Images.load(s.getPhoto()),
                    Ui.initials(s.getFirstName(), s.getLastName()),
                    Ui.avatarColor(s.getFirstName() + s.getLastName()));
            g.setFont(Theme.bodyBold(12.5f));
            g.setColor(Theme.INK);
            g.drawString(Ui.ellipsis(s.fullName(), Theme.bodyBold(12.5f), width - 66, g.getFontMetrics()), 58, height / 2 - 2);
            g.setFont(Theme.mono(9));
            g.setColor(Theme.MUTED);
            g.drawString(s.getId(), 58, height / 2 + 13);
        }
    }

    private static class LevelCell extends Tables.Cell {
        private Row row;

        @Override
        protected void configure(Object value, int index) {
            row = (Row) value;
        }

        @Override
        protected void paintContent(Graphics2D g, int width, int height) {
            g.setFont(Theme.body(12));
            g.setColor(Theme.INK);
            g.drawString("Level " + row.student.getLevel(), 14, height / 2 + 4);
        }
    }

    private static class ProgrammeCell extends Tables.Cell {
        private Row row;

        @Override
        protected void configure(Object value, int index) {
            row = (Row) value;
        }

        @Override
        protected void paintContent(Graphics2D g, int width, int height) {
            g.setFont(Theme.bodyBold(12));
            g.setColor(Theme.INK);
            g.drawString(Ui.ellipsis(row.student.getProgramCode(), Theme.bodyBold(12), width - 28, g.getFontMetrics()), 14,
                    height / 2 - 2);
            g.setFont(Theme.body(11));
            g.setColor(Theme.MUTED);
            g.drawString(Ui.ellipsis(row.student.getDepartmentCode(), Theme.body(11), width - 28, g.getFontMetrics()), 14,
                    height / 2 + 15);
        }
    }

    private static class StatusCell extends Tables.Cell {
        private Row row;

        @Override
        protected void configure(Object value, int index) {
            row = (Row) value;
        }

        @Override
        protected void paintContent(Graphics2D g, int width, int height) {
            Color fg;
            Color bg;
            switch (row.student.getStatus()) {
                case PROBATION:
                    fg = Theme.CORAL;
                    bg = Theme.TINT_CORAL;
                    break;
                case WITHDRAWN:
                    fg = Theme.MUTED;
                    bg = Theme.LINE_SOFT;
                    break;
                case GRADUATED:
                    fg = Theme.VIOLET;
                    bg = Theme.TINT_VIOLET;
                    break;
                default:
                    fg = Theme.TEAL;
                    bg = Theme.TINT_TEAL;
            }
            Chip chip = new Chip(row.student.getStatus().label(), fg, bg);
            chip.setBounds(10, (height - 24) / 2, chip.getPreferredSize().width, 24);
            chip.paint(g);
        }
    }

    private static class NumberCell extends Tables.Cell {
        private Row row;

        @Override
        protected void configure(Object value, int index) {
            row = (Row) value;
        }

        @Override
        protected void paintContent(Graphics2D g, int width, int height) {
            g.setFont(Theme.displayBold(14));
            g.setColor(row.gpa >= 2 ? Theme.INK : Theme.CORAL);
            g.drawString(String.format("%.2f", row.gpa), 14, height / 2 + 5);
        }
    }

    private static class AttendanceCell extends Tables.Cell {
        private Row row;

        @Override
        protected void configure(Object value, int index) {
            row = (Row) value;
        }

        @Override
        protected void paintContent(Graphics2D g, int width, int height) {
            ProgressBar bar = new ProgressBar(row.attendance / 100.0,
                    row.attendance >= 75 ? Theme.TEAL : Theme.CORAL, 6);
            bar.setBounds(14, height / 2 - 3, Math.max(30, width - 66), 6);
            bar.paint(g);
            g.setFont(Theme.mono(10));
            g.setColor(row.attendance >= 75 ? Theme.TEAL : Theme.CORAL);
            g.drawString(row.attendance + "%", width - 46, height / 2 + 4);
        }
    }

    private static class ActionCell extends Tables.Cell {
        @Override
        protected void configure(Object value, int index) {
        }

        @Override
        protected void paintContent(Graphics2D g, int width, int height) {
            g.setFont(Theme.bodyBold(11.5f));
            g.setColor(selected ? Theme.VIOLET : Theme.MUTED);
            g.drawString("Open", 14, height / 2 + 4);
            Icons.paint(g, "chevron-right", 44, height / 2 - 7, 14, selected ? Theme.VIOLET : Theme.MUTED_LIGHT);
        }
    }
}
