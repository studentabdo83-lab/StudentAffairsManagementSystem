package service;

import model.Instructor;
import model.Role;
import model.Student;
import model.User;
import repository.InstructorRepository;
import repository.StudentRepository;
import repository.TxtStore;
import repository.UserRepository;

public class ProfileService {
    private final UserRepository users = new UserRepository();
    private final StudentRepository students = new StudentRepository();
    private final InstructorRepository instructors = new InstructorRepository();

    public void updateProfile(String firstName, String lastName, String email, String phone, String detail) {
        User user = Session.current();
        if (user == null) {
            throw new ServiceException("You are not signed in.");
        }
        if (isBlank(firstName) || isBlank(lastName)) {
            throw new ServiceException("First name and last name are required.");
        }
        if (isBlank(email) || !email.contains("@") || !email.contains(".")) {
            throw new ServiceException("Enter a valid email address.");
        }
        if (isBlank(phone)) {
            throw new ServiceException("Phone number is required.");
        }
        if (user.getRole() == Role.STUDENT) {
            Student student = students.findById(user.getLinkedId());
            if (student == null) {
                throw new ServiceException("No student record is linked to your account.");
            }
            student.setFirstName(firstName.trim());
            student.setLastName(lastName.trim());
            student.setEmail(email.trim());
            student.setPhone(phone.trim());
            student.setCity(detail == null ? student.getCity() : detail.trim());
            students.save(student);
        } else if (user.getRole() == Role.INSTRUCTOR) {
            Instructor instructor = instructors.findById(user.getLinkedId());
            if (instructor == null) {
                throw new ServiceException("No instructor record is linked to your account.");
            }
            instructor.setFirstName(firstName.trim());
            instructor.setLastName(lastName.trim());
            instructor.setEmail(email.trim());
            instructor.setPhone(phone.trim());
            instructor.setOffice(detail == null ? instructor.getOffice() : detail.trim());
            saveInstructor(instructor);
        }
        user.setDisplayName(firstName.trim() + " " + lastName.trim());
        users.save(user);
    }

    public void changePassword(String current, String next, String confirm) {
        User user = Session.current();
        if (user == null) {
            throw new ServiceException("You are not signed in.");
        }
        if (!user.getPassword().equals(current)) {
            throw new ServiceException("The current password is not correct.");
        }
        if (next == null || next.length() < 6) {
            throw new ServiceException("The new password needs at least 6 characters.");
        }
        if (!next.equals(confirm)) {
            throw new ServiceException("The two new passwords do not match.");
        }
        user.setPassword(next);
        users.save(user);
    }

    public User currentUser() {
        return Session.current();
    }

    public Student currentStudent() {
        return students.findById(Session.current().getLinkedId());
    }

    public Instructor currentInstructor() {
        return instructors.findById(Session.current().getLinkedId());
    }

    private void saveInstructor(Instructor instructor) {
        java.util.List<String[]> rows = TxtStore.read("instructors.txt");
        for (int i = 0; i < rows.size(); i++) {
            if (TxtStore.at(rows.get(i), 0).equalsIgnoreCase(instructor.getId())) {
                rows.set(i, new String[]{instructor.getId(), instructor.getFirstName(), instructor.getLastName(),
                    instructor.getEmail(), instructor.getPhone(), instructor.getDepartmentCode(),
                    instructor.getRank(), instructor.getPhoto(), instructor.getOffice()});
            }
        }
        TxtStore.write("instructors.txt", rows);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
