package service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.Course;
import model.Grade;
import model.Registration;
import model.RegistrationStatus;
import model.Role;
import model.Student;
import model.StudentStatus;
import repository.CourseRepository;
import repository.GradeRepository;
import repository.RegistrationRepository;
import repository.StudentRepository;

public class RegistrationService {
    public static class Option {
        private final Course course;
        private final boolean eligible;
        private final String reason;

        public Option(Course course, boolean eligible, String reason) {
            this.course = course;
            this.eligible = eligible;
            this.reason = reason;
        }

        public Course getCourse() {
            return course;
        }

        public boolean isEligible() {
            return eligible;
        }

        public String getReason() {
            return reason;
        }
    }

    private final RegistrationRepository registrations = new RegistrationRepository();
    private final CourseRepository courses = new CourseRepository();
    private final StudentRepository students = new StudentRepository();
    private final GradeRepository grades = new GradeRepository();

    public List<Registration> currentFor(String studentId) {
        List<Registration> list = new ArrayList<>();
        for (Registration r : registrations.findAll()) {
            if (r.getStudentId().equalsIgnoreCase(studentId) && r.getSemester().equals(Term.CURRENT)
                    && r.getStatus() == RegistrationStatus.REGISTERED) {
                list.add(r);
            }
        }
        return list;
    }

    public List<Option> catalogue(String studentId) {
        Student student = students.findById(studentId);
        if (student == null) {
            throw new ServiceException("Student " + studentId + " was not found.");
        }
        List<Option> options = new ArrayList<>();
        for (Course course : courses.findAll()) {
            if (!course.getSemester().equals(Term.CURRENT)) {
                continue;
            }
            String problem = check(student, course);
            options.add(new Option(course, problem == null, problem));
        }
        return options;
    }

    public String check(Student student, Course course) {
        if (student.getStatus() != StudentStatus.ACTIVE) {
            return "Student status is " + student.getStatus().label();
        }
        if (registrations.find(student.getId(), course.getCode(), Term.CURRENT) != null) {
            return "Already registered";
        }
        if (course.getLevel() > student.getLevel()) {
            return "Course is above level " + student.getLevel();
        }
        int enrolled = 0;
        for (Registration r : registrations.findAll()) {
            if (r.getCourseCode().equalsIgnoreCase(course.getCode())
                    && r.getSemester().equals(Term.CURRENT)
                    && r.getStatus() == RegistrationStatus.REGISTERED) {
                enrolled++;
            }
        }
        if (enrolled >= course.getCapacity()) {
            return "Full " + enrolled + "/" + course.getCapacity();
        }
        for (String prerequisite : course.getPrerequisites()) {
            if (prerequisite.trim().isEmpty()) {
                continue;
            }
            if (!hasPassed(student.getId(), prerequisite)) {
                return "Missing prerequisite " + prerequisite;
            }
        }
        return null;
    }

    public Registration register(String studentId, String courseCode) {
        Access.require(Role.ADMIN);
        Student student = students.findById(studentId);
        if (student == null) {
            throw new ServiceException("Student " + studentId + " was not found.");
        }
        Course course = courses.findByCode(courseCode);
        if (course == null) {
            throw new ServiceException("Course " + courseCode + " was not found.");
        }
        if (!course.getSemester().equals(Term.CURRENT)) {
            throw new ServiceException(course.getCode() + " is not open in " + Term.CURRENT + ".");
        }
        String problem = check(student, course);
        if (problem != null) {
            if (problem.startsWith("Missing prerequisite")) {
                throw new ServiceException(student.fullName() + " cannot register for " + course.getCode()
                        + ": " + problem + ".");
            }
            if (problem.startsWith("Full")) {
                throw new ServiceException(course.getCode() + " has reached its capacity of "
                        + course.getCapacity() + " students.");
            }
            throw new ServiceException(student.fullName() + " cannot register for " + course.getCode()
                    + ": " + problem.toLowerCase() + ".");
        }
        Registration registration = new Registration();
        registration.setId(registrations.nextId());
        registration.setStudentId(student.getId());
        registration.setCourseCode(course.getCode());
        registration.setSemester(Term.CURRENT);
        registration.setStatus(RegistrationStatus.REGISTERED);
        registration.setRegisteredOn(LocalDate.now());
        registrations.save(registration);
        return registration;
    }

    public String drop(String studentId, String courseCode) {
        Access.require(Role.ADMIN);
        Registration registration = registrations.find(studentId, courseCode, Term.CURRENT);
        if (registration == null || registration.getStatus() != RegistrationStatus.REGISTERED) {
            throw new ServiceException("There is no active registration for " + courseCode + ".");
        }
        Grade grade = grades.find(studentId, courseCode, Term.CURRENT);
        if (grade != null) {
            throw new ServiceException(courseCode + " already has grades recorded. Ask the instructor to clear them first.");
        }
        registration.setStatus(RegistrationStatus.DROPPED);
        registrations.save(registration);
        return courseCode + " dropped for " + students.findById(studentId).fullName() + ".";
    }

    public boolean hasPassed(String studentId, String courseCode) {
        Grade grade = grades.find(studentId, courseCode, Term.PREVIOUS);
        if (grade == null) {
            grade = grades.find(studentId, courseCode, Term.CURRENT);
        }
        return grade != null && model.GradeScale.passing(grade.total());
    }
}
