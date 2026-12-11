package gui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.AbstractTableModel;
import model.Department;
import model.Program;
import service.DepartmentService;
import service.ServiceException;
import ui.Card;
import ui.Chip;
import ui.Field;
import ui.Images;
import ui.Modal;
import ui.PillButton;
import ui.Select;
import ui.Tables;
import ui.Theme;
import ui.TwoLine;
import ui.Ui;

public class DepartmentsPanel extends Screen {
    private final DepartmentService service = new DepartmentService();
    private final ProgramModel model = new ProgramModel();
    private final JTable table = new JTable(model);
    private final JPanel cards = new JPanel();
    private final PillButton editProgram = new PillButton("Edit", "edit", PillButton.Kind.OUTLINE);
    private final PillButton deleteProgram = new PillButton("Delete", "trash", PillButton.Kind.GHOST);

    public DepartmentsPanel(MainFrame frame) {
        super(frame);
        build();
    }

    private void build() {
        PillButton addDepartment = new PillButton("Add department", "plus", PillButton.Kind.OUTLINE);
        addDepartment.addActionListener(e -> openDepartmentDialog(null));
        PillButton addProgram = new PillButton("Add programme", "plus", PillButton.Kind.LIME);
        addProgram.addActionListener(e -> openProgramDialog(null));
        column.add(Chrome.header("Administrative", "Departments and programmes",
                "Four departments, six programmes and the courses each one offers.", addDepartment, addProgram));

        cards.setOpaque(false);
        cards.setLayout(new java.awt.GridLayout(2, 2, 14, 14));
        column.add(cards);
        column.add(Box.createVerticalStrut(16));

        Tables.style(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(110);
        table.getColumnModel().getColumn(1).setPreferredWidth(240);
        table.getColumnModel().getColumn(2).setPreferredWidth(120);
        table.getColumnModel().getColumn(3).setPreferredWidth(80);
        table.getColumnModel().getColumn(4).setPreferredWidth(90);
        table.getColumnModel().getColumn(5).setPreferredWidth(180);
        table.getSelectionModel().addListSelectionListener(e -> {
            boolean has = table.getSelectedRow() >= 0;
            editProgram.setEnabled(has);
            deleteProgram.setEnabled(has);
        });
        editProgram.compact();
        deleteProgram.compact();
        editProgram.setEnabled(false);
        deleteProgram.setEnabled(false);
        editProgram.addActionListener(e -> {
            if (table.getSelectedRow() >= 0) {
                openProgramDialog(model.rows.get(table.getSelectedRow()));
            }
        });
        deleteProgram.addActionListener(e -> deleteProgram());

        Card card = new Card(new BorderLayout(0, 8));
        card.add(Chrome.section("Programmes", "Each programme belongs to one department", editProgram, deleteProgram),
                BorderLayout.NORTH);
        card.add(Tables.scroll(table), BorderLayout.CENTER);
        card.setPreferredSize(new Dimension(0, 330));
        column.add(card);
    }

    @Override
    public void refresh() {
        cards.removeAll();
        for (Department department : service.departments()) {
            cards.add(departmentCard(department));
        }
        model.set(service.programs());
        cards.revalidate();
        cards.repaint();
    }

    private Card departmentCard(Department department) {
        Card card = new Card(new BorderLayout(0, 10));
        card.padding(0, 0, 18, 0);
        BufferedImage image = Images.load(department.getImage());
        JPanel photo = new JPanel() {
            @Override
            protected void paintComponent(java.awt.Graphics graphics) {
                Graphics2D g = Ui.smooth(graphics);
                BufferedImage cover = Images.cover(image, getWidth(), getHeight());
                if (cover != null) {
                    g.drawImage(cover, 0, 0, null);
                } else {
                    g.setColor(Theme.INK);
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
                g.setColor(Ui.alpha(Theme.INK, 0.35f));
                g.fillRect(0, 0, getWidth(), getHeight());
                g.dispose();
            }
        };
        photo.setOpaque(false);
        photo.setPreferredSize(new Dimension(0, 96));
        photo.setLayout(new BorderLayout());
        Chip code = new Chip(department.getCode(), Theme.INK, Theme.LIME);
        code.mono(true);
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.setBorder(BorderFactory.createEmptyBorder(12, 12, 0, 0));
        holder.add(code, BorderLayout.WEST);
        photo.add(holder, BorderLayout.NORTH);
        card.add(photo, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 18));
        TwoLine title = new TwoLine(department.getName(), department.getHead());
        title.setPreferredSize(new Dimension(220, 40));
        title.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        body.add(title);
        body.add(Box.createVerticalStrut(8));
        JLabel stats = new JLabel(service.studentCount(department.getCode()) + " students · "
                + service.courseCount(department.getCode()) + " courses");
        stats.setFont(Theme.mono(9.5f));
        stats.setForeground(Theme.MUTED);
        body.add(stats);
        body.add(Box.createVerticalStrut(10));
        JLabel blurb = new JLabel("<html><div style='width:420px'>" + department.getBlurb() + "</div></html>");
        blurb.setFont(Theme.body(11));
        blurb.setForeground(Theme.MUTED);
        body.add(blurb);
        body.add(Box.createVerticalStrut(10));
        PillButton edit = new PillButton("Edit", "edit", PillButton.Kind.GHOST);
        edit.compact();
        edit.addActionListener(e -> openDepartmentDialog(department));
        JPanel actions = new JPanel();
        actions.setOpaque(false);
        actions.setLayout(new BoxLayout(actions, BoxLayout.X_AXIS));
        actions.add(edit);
        actions.add(Box.createHorizontalGlue());
        PillButton remove = new PillButton("Delete", "trash", PillButton.Kind.GHOST);
        remove.compact();
        remove.addActionListener(e -> deleteDepartment(department));
        actions.add(remove);
        body.add(actions);
        for (java.awt.Component component : body.getComponents()) {
            if (component instanceof javax.swing.JComponent) {
                ((javax.swing.JComponent) component).setAlignmentX(Component.LEFT_ALIGNMENT);
            }
        }
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private void openDepartmentDialog(Department existing) {
        boolean creating = existing == null;
        Modal modal = new Modal(frame, creating ? "New department" : "Edit department",
                creating ? "Add a department" : existing.getName(),
                "Departments group programmes, courses and students.");
        Field code = new Field("Code", "CS", false);
        Field name = new Field("Name", "Computer Science", false);
        Field faculty = new Field("Faculty", "Faculty of Computers and AI", false);
        Field head = new Field("Head of department", "Dr. Hala Mansour", false);
        Field year = new Field("Established", "1995", false);
        Field image = new Field("Image file", "dept-computer-lab.jpg", false);
        Field blurb = new Field("Short description", "Algorithms, systems and theory", false);
        if (!creating) {
            code.setText(existing.getCode());
            name.setText(existing.getName());
            faculty.setText(existing.getFaculty());
            head.setText(existing.getHead());
            year.setText(String.valueOf(existing.getEstablished()));
            image.setText(existing.getImage());
            blurb.setText(existing.getBlurb());
        }
        code.setPreferredSize(new Dimension(216, 78));
        name.setPreferredSize(new Dimension(216, 78));
        faculty.setPreferredSize(new Dimension(216, 78));
        head.setPreferredSize(new Dimension(216, 78));
        year.setPreferredSize(new Dimension(216, 78));
        image.setPreferredSize(new Dimension(216, 78));
        blurb.setPreferredSize(new Dimension(444, 78));
        modal.addRow(code, name);
        modal.addRow(head, year);
        modal.addRow(faculty);
        modal.addRow(image);
        modal.addRow(blurb);
        modal.primaryText(creating ? "Add department" : "Save changes");
        modal.onAccept(() -> {
            Department department = creating ? new Department() : existing;
            department.setCode(code.getText().trim().toUpperCase());
            department.setName(name.getText().trim());
            department.setFaculty(faculty.getText().trim());
            department.setHead(head.getText().trim());
            try {
                department.setEstablished(Integer.parseInt(year.getText().trim()));
            } catch (NumberFormatException ex) {
                throw new ServiceException("Established must be a year, for example 1995.");
            }
            department.setImage(image.getText().trim());
            department.setBlurb(blurb.getText().trim());
            if (creating) {
                service.createDepartment(department);
            } else {
                service.updateDepartment(department);
            }
        });
        if (modal.open()) {
            refresh();
            frame.ok(creating ? "Department added." : "Department updated.");
        }
    }

    private void deleteDepartment(Department department) {
        Modal modal = new Modal(frame, "Delete", "Delete " + department.getName() + "?", "This cannot be undone.");
        modal.addText("A department can only be deleted when it has no programmes, courses or students.");
        modal.primaryText("Delete department");
        modal.primaryKind(PillButton.Kind.DANGER);
        String[] message = new String[1];
        modal.onAccept(() -> message[0] = service.deleteDepartment(department.getCode()));
        if (modal.open()) {
            refresh();
            frame.ok(message[0]);
        }
    }

    private void openProgramDialog(Program existing) {
        boolean creating = existing == null;
        Modal modal = new Modal(frame, creating ? "New programme" : "Edit programme",
                creating ? "Add a programme" : existing.getName(),
                "Programmes sit inside a department and set the levels and credits.");
        Field code = new Field("Code", "CS-BS", false);
        Field name = new Field("Name", "Computer Science", false);
        Select department = new Select("Department");
        for (Department d : service.departments()) {
            department.add(d.getCode() + " · " + d.getName(), d.getCode());
        }
        Field levels = new Field("Levels", "4", false);
        Field credits = new Field("Credits", "136", false);
        Field coordinator = new Field("Coordinator", "Dr. Hala Mansour", false);
        if (!creating) {
            code.setText(existing.getCode());
            name.setText(existing.getName());
            department.setValue(existing.getDepartmentCode());
            levels.setText(String.valueOf(existing.getLevels()));
            credits.setText(String.valueOf(existing.getCredits()));
            coordinator.setText(existing.getCoordinator());
        }
        code.setPreferredSize(new Dimension(216, 78));
        name.setPreferredSize(new Dimension(216, 78));
        levels.setPreferredSize(new Dimension(216, 78));
        credits.setPreferredSize(new Dimension(216, 78));
        coordinator.setPreferredSize(new Dimension(216, 78));
        department.setPreferredSize(new Dimension(216, 42));
        modal.addRow(code, name);
        modal.addRow(department, coordinator);
        modal.addRow(levels, credits);
        modal.primaryText(creating ? "Add programme" : "Save changes");
        modal.onAccept(() -> {
            Program program = creating ? new Program() : existing;
            program.setCode(code.getText().trim().toUpperCase());
            program.setName(name.getText().trim());
            program.setDepartmentCode((String) department.value());
            program.setCoordinator(coordinator.getText().trim());
            try {
                program.setLevels(Integer.parseInt(levels.getText().trim()));
                program.setCredits(Integer.parseInt(credits.getText().trim()));
            } catch (NumberFormatException ex) {
                throw new ServiceException("Levels and credits must be numbers.");
            }
            if (creating) {
                service.createProgram(program);
            } else {
                service.updateProgram(program);
            }
        });
        if (modal.open()) {
            refresh();
            frame.ok(creating ? "Programme added." : "Programme updated.");
        }
    }

    private void deleteProgram() {
        int index = table.getSelectedRow();
        if (index < 0) {
            return;
        }
        Program program = model.rows.get(index);
        Modal modal = new Modal(frame, "Delete", "Delete " + program.getName() + "?", "This cannot be undone.");
        modal.addText("A programme can only be deleted when no student is enrolled in it.");
        modal.primaryText("Delete programme");
        modal.primaryKind(PillButton.Kind.DANGER);
        String[] message = new String[1];
        modal.onAccept(() -> message[0] = service.deleteProgram(program.getCode()));
        if (modal.open()) {
            refresh();
            frame.ok(message[0]);
        }
    }

    private static class ProgramModel extends AbstractTableModel {
        private final List<Program> rows = new java.util.ArrayList<>();
        private final String[] columns = {"Code", "Programme", "Department", "Levels", "Credits", "Coordinator"};

        void set(List<Program> values) {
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
            Program p = rows.get(rowIndex);
            switch (columnIndex) {
                case 0:
                    return p.getCode();
                case 1:
                    return p.getName();
                case 2:
                    return p.getDepartmentCode();
                case 3:
                    return p.getLevels();
                case 4:
                    return p.getCredits();
                default:
                    return p.getCoordinator();
            }
        }
    }
}
