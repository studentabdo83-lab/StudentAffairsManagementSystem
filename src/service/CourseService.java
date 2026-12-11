package service;

import java.util.ArrayList;
import java.util.List;
import model.Course;
import model.Instructor;
import model.Registration;
import model.RegistrationStatus;
import model.Role;
import repository.CourseRepository;
import repository.DepartmentRepository;
import repository.InstructorRepository;
import repository.RegistrationRepository;

public class CourseService {
    private final CourseRepository courses = new CourseRepository();
    private final DepartmentRepository departments = new DepartmentRepository();
    private final InstructorRepository instructors = new InstructorRepository();
    private final RegistrationRepository registrations = new RegistrationRepository();

    public List<Course> search(String query, String departmentCode, int level, String semester) {
        List<Course> result = new ArrayList<>();
        String needle = query == null ? "" : query.trim().toLowerCase();
        for (Course c : courses.findAll()) {
            if (departmentCode != null && !departmentCode.isEmpty() && !c.getDepartmentCode().equalsIgnoreCase(departmentCode)) {
                continue;
            }
            if (level > 0 && c.getLevel() != level) {
                continue;
            }
            if (semester != null && !semester.isEmpty() && !c.getSemester().equalsIgnoreCase(semester)) {
                continue;
            }
            if (!needle.isEmpty()) {
                String haystack = (c.getCode() + " " + c.getTitle() + " " + c.getRoom() + " "
                        + c.getDay() + " " + c.prerequisiteText()).toLowerCase();
                if (!haystack.contains(needle)) {
                    continue;
                }
            }
            result.add(c);
        }
        return result;
    }

    public List<Course> all() {
        return courses.findAll();
    }

    public Course get(String code) {
        Course c = courses.findByCode(code);
        if (c == null) {
            throw new ServiceException("Course " + code + " was not found.");
        }
        return c;
    }

    public List<Course> taughtBy(String instructorId) {
        List<Course> result = new ArrayList<>();
        for (Course c : courses.findAll()) {
            if (c.getInstructorId().equalsIgnoreCase(instructorId)) {
                result.add(c);
            }
        }
        return result;
    }

    public int enrolled(String courseCode) {
        int count = 0;
        for (Registration r : registrations.findAll()) {
            if (r.getCourseCode().equalsIgnoreCase(courseCode) && r.getStatus() == RegistrationStatus.REGISTERED) {
                count++;
            }
        }
        return count;
    }

    public Course create(Course course) {
        Access.require(Role.ADMIN);
        validate(course, true);
        courses.save(course);
        return course;
    }

    public Course update(Course course) {
        Access.require(Role.ADMIN);
        if (courses.findByCode(course.getCode()) == null) {
            throw new ServiceException("Course " + course.getCode() + " was not found.");
        }
        validate(course, false);
        courses.save(course);
        return course;
    }

    public String delete(String code) {
        Access.require(Role.ADMIN);
        int enrolled = enrolled(code);
        if (enrolled > 0) {
            throw new ServiceException(code + " has " + enrolled
                    + " students registered. Drop them before deleting the course.");
        }
        courses.delete(code);
        return "Course " + code + " deleted.";
    }

    public List<Instructor> instructors() {
        return instructors.findAll();
    }

    private void validate(Course course, boolean creating) {
        if (course.getCode() == null || course.getCode().trim().isEmpty()) {
            throw new ServiceException("Course code is required.");
        }
        if (course.getTitle() == null || course.getTitle().trim().isEmpty()) {
            throw new ServiceException("Course title is required.");
        }
        if (creating && courses.findByCode(course.getCode()) != null) {
            throw new ServiceException("Course code " + course.getCode() + " is already used.");
        }
        if (departments.findByCode(course.getDepartmentCode()) == null) {
            throw new ServiceException("Choose the department that offers this course.");
        }
        if (course.getCredits() < 1 || course.getCredits() > 6) {
            throw new ServiceException("Credits must be between 1 and 6.");
        }
        if (course.getCapacity() < 1 || course.getCapacity() > 300) {
            throw new ServiceException("Capacity must be between 1 and 300.");
        }
        if (course.getLevel() < 1 || course.getLevel() > 4) {
            throw new ServiceException("Level must be between 1 and 4.");
        }
        if (instructors.findById(course.getInstructorId()) == null) {
            throw new ServiceException("Choose the instructor who teaches this course.");
        }
        for (String prerequisite : course.getPrerequisites()) {
            if (prerequisite.trim().isEmpty()) {
                continue;
            }
            if (prerequisite.equalsIgnoreCase(course.getCode())) {
                throw new ServiceException("A course cannot be its own prerequisite.");
            }
            if (courses.findByCode(prerequisite) == null) {
                throw new ServiceException("Prerequisite " + prerequisite + " does not exist.");
            }
        }
    }
}
