package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import model.Instructor;
import model.Role;
import model.Student;
import model.User;
import service.Directory;
import service.ProfileService;
import service.ServiceException;
import service.Term;
import ui.Avatar;
import ui.Card;
import ui.Chip;
import ui.Field;
import ui.PillButton;
import ui.Theme;
import ui.Ui;

public class ProfilePanel extends Screen {
    private final ProfileService service = new ProfileService();
    private final Directory directory = new Directory();
    private final Field firstName = new Field("First name", "First name", false);
    private final Field lastName = new Field("Last name", "Last name", false);
    private final Field email = new Field("Email", "name@example.com", false);
    private final Field phone = new Field("Phone", "+20 10 0000 0000", false);
    private final Field detail = new Field("City", "Cairo", false);
    private final Field identifier = new Field("Student ID", "", false);
    private final Field username = new Field("Username", "", false);
    private final Field currentPassword = new Field("Current password", "Your password now", true);
    private final Field newPassword = new Field("New password", "At least 6 characters", true);
    private final Field confirmPassword = new Field("Repeat new password", "Type it again", true);
    private final JLabel detailsMessage = new JLabel(" ");
    private final JLabel passwordMessage = new JLabel(" ");
    private final JPanel head = new JPanel(new BorderLayout(16, 0));

    public ProfilePanel(MainFrame frame) {
        super(frame);
        build();
    }

    private void build() {
        User user = service.currentUser();
        boolean student = user.getRole() == Role.STUDENT;
        detail.setPreferredSize(new Dimension(216, 78));
        column.add(Chrome.header("Account", "My profile",
                "Change your own contact details and password. Your "
                        + (student ? "student ID" : "staff ID") + " stays the same."));

        Card details = new Card(new BorderLayout(0, 12));
        details.add(Chrome.section("Personal details", "These details appear on class lists and reports"),
                BorderLayout.NORTH);
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        head.setOpaque(false);
        head.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));
        head.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(head);
        form.add(Box.createVerticalStrut(12));
        form.add(row(firstName, lastName));
        form.add(row(email, phone));
        form.add(row(detail, identifier));
        form.add(Box.createVerticalStrut(4));
        JPanel actions = new JPanel(new BorderLayout());
        actions.setOpaque(false);
        actions.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        actions.setAlignmentX(Component.LEFT_ALIGNMENT);
        detailsMessage.setFont(Theme.body(11.5f));
        detailsMessage.setForeground(Theme.TEAL);
        actions.add(detailsMessage, BorderLayout.WEST);
        PillButton save = new PillButton("Save changes", "check", PillButton.Kind.LIME);
        save.addActionListener(e -> saveDetails());
        JPanel holder = new JPanel();
        holder.setOpaque(false);
        holder.add(save);
        actions.add(holder, BorderLayout.EAST);
        form.add(actions);
        details.add(form, BorderLayout.CENTER);
        details.setPreferredSize(new Dimension(0, 470));

        Card security = new Card(new BorderLayout(0, 12));
        security.add(Chrome.section("Password", "Use at least 6 characters"), BorderLayout.NORTH);
        JPanel passwordForm = new JPanel();
        passwordForm.setOpaque(false);
        passwordForm.setLayout(new BoxLayout(passwordForm, BoxLayout.Y_AXIS));
        passwordForm.add(row(currentPassword));
        passwordForm.add(row(newPassword));
        passwordForm.add(row(confirmPassword));
        passwordMessage.setFont(Theme.body(11.5f));
        passwordMessage.setForeground(Theme.TEAL);
        passwordMessage.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordForm.add(passwordMessage);
        passwordForm.add(Box.createVerticalStrut(4));
        PillButton update = new PillButton("Update password", "lock", PillButton.Kind.DARK);
        update.addActionListener(e -> savePassword());
        JPanel updateHolder = new JPanel(new BorderLayout());
        updateHolder.setOpaque(false);
        updateHolder.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel updateRight = new JPanel();
        updateRight.setOpaque(false);
        updateRight.add(update);
        updateHolder.add(updateRight, BorderLayout.EAST);
        passwordForm.add(updateHolder);
        security.add(passwordForm, BorderLayout.CENTER);
        security.setPreferredSize(new Dimension(0, 380));

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        security.setAlignmentX(Component.LEFT_ALIGNMENT);
        right.add(security);
        right.add(Box.createVerticalStrut(14));
        right.add(accountCard(user));

        column.add(Chrome.split(1.25, 1, details, right));
        reload();
    }

    private Card accountCard(User user) {
        Card card = new Card(new BorderLayout(0, 10));
        card.add(Chrome.section("Account", "Managed by the registrar"), BorderLayout.NORTH);
        JPanel rows = new JPanel();
        rows.setOpaque(false);
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
        rows.add(line("Username", user.getUsername()));
        rows.add(line("Role", user.getRole().label()));
        rows.add(line("Record", user.getRole() == Role.ADMIN ? "Administrator account" : user.getLinkedId()));
        rows.add(line("Term", Term.CURRENT));
        rows.add(line("Access", user.getRole() == Role.ADMIN ? "Full administrative access"
                : user.getRole() == Role.INSTRUCTOR ? "Teaching, grading and attendance"
                : "Own registration, grades and attendance"));
        card.add(rows, BorderLayout.CENTER);
        return card;
    }

    private JPanel line(String label, String value) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE_SOFT),
                BorderFactory.createEmptyBorder(8, 0, 8, 0)));
        JLabel key = new JLabel(label);
        key.setFont(Theme.body(11.5f));
        key.setForeground(Theme.MUTED);
        key.setPreferredSize(new Dimension(90, 18));
        row.add(key, BorderLayout.WEST);
        JLabel val = new JLabel(value);
        val.setFont(Theme.bodyBold(12));
        val.setForeground(Theme.INK);
        row.add(val, BorderLayout.CENTER);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        return row;
    }

    private JPanel row(Field left, Field right) {
        JPanel row = new JPanel(new BorderLayout(14, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.setPreferredSize(new Dimension(216, 78));
        right.setPreferredSize(new Dimension(216, 78));
        row.add(left, BorderLayout.WEST);
        row.add(right, BorderLayout.CENTER);
        return row;
    }

    private JPanel row(Field field) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setPreferredSize(new Dimension(300, 78));
        row.add(field, BorderLayout.WEST);
        return row;
    }

    private void reload() {
        User user = service.currentUser();
        head.removeAll();
        String photo = null;
        String first = user.getDisplayName();
        String last = "";
        if (user.getRole() == Role.STUDENT) {
            Student student = service.currentStudent();
            if (student != null) {
                photo = student.getPhoto();
                first = student.getFirstName();
                last = student.getLastName();
                firstName.setText(student.getFirstName());
                lastName.setText(student.getLastName());
                email.setText(student.getEmail());
                phone.setText(student.getPhone());
                detail.setText(student.getCity());
                detail.setLabel("City");
                identifier.setText(student.getId());
                identifier.setLabel("Student ID");
            }
        } else if (user.getRole() == Role.INSTRUCTOR) {
            Instructor instructor = service.currentInstructor();
            if (instructor != null) {
                photo = instructor.getPhoto();
                first = instructor.getFirstName();
                last = instructor.getLastName();
                firstName.setText(instructor.getFirstName());
                lastName.setText(instructor.getLastName());
                email.setText(instructor.getEmail());
                phone.setText(instructor.getPhone());
                detail.setText(instructor.getOffice());
                detail.setLabel("Office");
                identifier.setText(instructor.getId());
                identifier.setLabel("Staff ID");
            }
        } else {
            String[] parts = user.getDisplayName().split(" ", 2);
            firstName.setText(parts[0]);
            lastName.setText(parts.length > 1 ? parts[1] : "");
            email.setText("registrar@aula.edu.eg");
            phone.setText("+20 100 000 0000");
            detail.setText("Administration building");
            detail.setLabel("Office");
            identifier.setText(user.getUsername().toUpperCase());
            identifier.setLabel("Staff ID");
        }
        identifier.setEditable(false);
        username.setText(user.getUsername());
        username.setEditable(false);
        head.add(new Avatar(photo, first, last, 64), BorderLayout.WEST);
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel name = new JLabel(user.getDisplayName());
        name.setFont(Theme.displayBold(20));
        name.setForeground(Theme.INK);
        JLabel meta = new JLabel(user.getUsername() + " · " + user.getRole().label());
        meta.setFont(Theme.mono(10.5f));
        meta.setForeground(Theme.MUTED);
        JPanel chips = new JPanel();
        chips.setOpaque(false);
        chips.setLayout(new BoxLayout(chips, BoxLayout.X_AXIS));
        chips.add(new Chip("Signed in", Theme.TEAL, Theme.TINT_TEAL));
        chips.add(Box.createHorizontalStrut(6));
        chips.add(new Chip(Term.CURRENT, Theme.VIOLET, Theme.TINT_VIOLET));
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        meta.setAlignmentX(Component.LEFT_ALIGNMENT);
        chips.setAlignmentX(Component.LEFT_ALIGNMENT);
        text.add(name);
        text.add(Box.createVerticalStrut(3));
        text.add(meta);
        text.add(Box.createVerticalStrut(8));
        text.add(chips);
        head.add(text, BorderLayout.CENTER);
        head.revalidate();
        head.repaint();
    }

    private void saveDetails() {
        detailsMessage.setForeground(Theme.CORAL);
        detailsMessage.setText(" ");
        firstName.clearError();
        lastName.clearError();
        email.clearError();
        phone.clearError();
        boolean valid = true;
        if (firstName.getText().trim().isEmpty()) {
            firstName.setError("First name is required");
            valid = false;
        }
        if (lastName.getText().trim().isEmpty()) {
            lastName.setError("Last name is required");
            valid = false;
        }
        if (!email.getText().contains("@") || !email.getText().contains(".")) {
            email.setError("Enter a valid email");
            valid = false;
        }
        if (phone.getText().trim().isEmpty()) {
            phone.setError("Phone is required");
            valid = false;
        }
        if (!valid) {
            detailsMessage.setText("Fix the highlighted fields");
            return;
        }
        try {
            service.updateProfile(firstName.getText(), lastName.getText(), email.getText(), phone.getText(),
                    detail.getText());
            frame.identityChanged();
            reload();
            detailsMessage.setForeground(Theme.TEAL);
            detailsMessage.setText("Saved");
            frame.ok("Profile updated.");
        } catch (ServiceException ex) {
            detailsMessage.setText(ex.getMessage());
        }
    }

    private void savePassword() {
        passwordMessage.setForeground(Theme.CORAL);
        passwordMessage.setText(" ");
        currentPassword.clearError();
        newPassword.clearError();
        confirmPassword.clearError();
        boolean valid = true;
        if (currentPassword.getText().isEmpty()) {
            currentPassword.setError("Enter your current password");
            valid = false;
        }
        if (newPassword.getText().length() < 6) {
            newPassword.setError("At least 6 characters");
            valid = false;
        }
        if (!newPassword.getText().equals(confirmPassword.getText())) {
            confirmPassword.setError("Passwords do not match");
            valid = false;
        }
        if (!valid) {
            passwordMessage.setText("Fix the highlighted fields");
            return;
        }
        try {
            service.changePassword(currentPassword.getText(), newPassword.getText(), confirmPassword.getText());
            currentPassword.setText("");
            newPassword.setText("");
            confirmPassword.setText("");
            passwordMessage.setForeground(Theme.TEAL);
            passwordMessage.setText("Password changed");
            frame.ok("Password changed.");
        } catch (ServiceException ex) {
            passwordMessage.setText(ex.getMessage());
        }
    }

    @Override
    public void refresh() {
        reload();
    }
}
