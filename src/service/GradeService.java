package service;

import java.util.ArrayList;
import java.util.List;
import model.Course;
import model.Grade;
import model.GradeScale;
import model.Registration;
import model.RegistrationStatus;
import model.Role;
import model.Student;
import repository.CourseRepository;
import repository.GradeRepository;
import repository.RegistrationRepository;
import repository.StudentRepository;

public class GradeService {
    public static class Row {
        private final Student student;
        private final Grade grade;

        public Row(Student student, Grade grade) {
            this.student = student;
            this.grade = grade;
        }

        public Student getStudent() {
            return student;
        }

        public Grade getGrade() {
            return grade;
        }
    }

    public static class HistoryRow {
        private final Course course;
        private final Grade grade;

        public HistoryRow(Course course, Grade grade) {
            this.course = course;
            this.grade = grade;
        }

        public Course getCourse() {
            return course;
        }

        public Grade getGrade() {
            return grade;
        }
    }

    private final GradeRepository grades = new GradeRepository();
    private final CourseRepository courses = new CourseRepository();
    private final StudentRepository students = new StudentRepository();
    private final RegistrationRepository registrations = new RegistrationRepository();

    public List<Row> roster(String courseCode, String semester) {
        Course course = courses.findByCode(courseCode);
        if (course == null) {
            throw new ServiceException("Course " + courseCode + " was not found.");
        }
        if (Session.is(Role.INSTRUCTOR)) {
            Access.requireCourseOwner(course);
        } else {
            Access.require(Role.ADMIN, Role.INSTRUCTOR);
        }
        List<Row> rows = new ArrayList<>();
        for (Registration r : registrations.findAll()) {
            if (r.getCourseCode().equalsIgnoreCase(courseCode) && r.getSemester().equals(semester)
                    && r.getStatus() != RegistrationStatus.DROPPED) {
                Student student = students.findById(r.getStudentId());
                if (student != null) {
                    rows.add(new Row(student, grades.find(student.getId(), courseCode, semester)));
                }
            }
        }
        return rows;
    }

    public void saveGrade(String courseCode, String studentId, String semester,
            double midterm, double coursework, double finalExam) {
        Course course = courses.findByCode(courseCode);
        if (course == null) {
            throw new ServiceException("Course " + courseCode + " was not found.");
        }
        Access.require(Role.INSTRUCTOR);
        Access.requireCourseOwner(course);
        if (midterm < 0 || midterm > GradeScale.MIDTERM_MAX) {
            throw new ServiceException("Midterm must be between 0 and " + (int) GradeScale.MIDTERM_MAX + ".");
        }
        if (coursework < 0 || coursework > GradeScale.COURSEWORK_MAX) {
            throw new ServiceException("Coursework must be between 0 and " + (int) GradeScale.COURSEWORK_MAX + ".");
        }
        if (finalExam < 0 || finalExam > GradeScale.FINAL_MAX) {
            throw new ServiceException("Final exam must be between 0 and " + (int) GradeScale.FINAL_MAX + ".");
        }
        Registration registration = registrations.find(studentId, courseCode, semester);
        if (registration == null || registration.getStatus() == RegistrationStatus.DROPPED) {
            throw new ServiceException(students.findById(studentId).fullName()
                    + " is not registered for " + courseCode + " in " + semester + ".");
        }
        Grade grade = grades.find(studentId, courseCode, semester);
        if (grade == null) {
            grade = new Grade();
            grade.setStudentId(studentId);
            grade.setCourseCode(courseCode);
            grade.setSemester(semester);
        }
        grade.setMidterm(midterm);
        grade.setCoursework(coursework);
        grade.setFinalExam(finalExam);
        grades.save(grade);
    }

    public List<HistoryRow> history(String studentId) {
        Student student = students.findById(studentId);
        if (student == null) {
            throw new ServiceException("Student " + studentId + " was not found.");
        }
        if (Session.is(Role.STUDENT) && !studentId.equalsIgnoreCase(Session.current().getLinkedId())) {
            throw new ServiceException("You can only view your own academic history.");
        }
        Access.require(Role.ADMIN, Role.INSTRUCTOR, Role.STUDENT);
        List<HistoryRow> rows = new ArrayList<>();
        for (Grade g : grades.findAll()) {
            if (g.getStudentId().equalsIgnoreCase(studentId)) {
                Course course = courses.findByCode(g.getCourseCode());
                if (course != null) {
                    rows.add(new HistoryRow(course, g));
                }
            }
        }
        rows.sort((a, b) -> a.getGrade().getSemester().compareTo(b.getGrade().getSemester()));
        return rows;
    }

    public double gpa(List<HistoryRow> rows) {
        double points = 0;
        int credits = 0;
        for (HistoryRow row : rows) {
            points += row.getGrade().points() * row.getCourse().getCredits();
            credits += row.getCourse().getCredits();
        }
        return credits == 0 ? 0 : points / credits;
    }

    public int earnedCredits(List<HistoryRow> rows) {
        int credits = 0;
        for (HistoryRow row : rows) {
            if (GradeScale.passing(row.getGrade().total())) {
                credits += row.getCourse().getCredits();
            }
        }
        return credits;
    }
}
