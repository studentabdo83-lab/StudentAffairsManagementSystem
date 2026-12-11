package service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.Course;
import model.Grade;
import model.Program;
import model.Registration;
import model.RegistrationStatus;
import model.Role;
import model.Student;
import model.StudentStatus;
import repository.AttendanceRepository;
import repository.CourseRepository;
import repository.DepartmentRepository;
import repository.GradeRepository;
import repository.ProgramRepository;
import repository.RegistrationRepository;
import repository.StudentRepository;
import repository.TxtStore;

public class StudentService {
    private final StudentRepository students = new StudentRepository();
    private final DepartmentRepository departments = new DepartmentRepository();
    private final ProgramRepository programs = new ProgramRepository();
    private final RegistrationRepository registrations = new RegistrationRepository();
    private final GradeRepository grades = new GradeRepository();
    private final AttendanceRepository attendance = new AttendanceRepository();
    private final CourseRepository courses = new CourseRepository();

    public List<Student> search(String query, int level, String departmentCode, String programCode, StudentStatus status) {
        Access.require(Role.ADMIN, Role.INSTRUCTOR);
        List<Student> result = new ArrayList<>();
        String needle = query == null ? "" : query.trim().toLowerCase();
        for (Student s : students.findAll()) {
            if (level > 0 && s.getLevel() != level) {
                continue;
            }
            if (departmentCode != null && !departmentCode.isEmpty() && !s.getDepartmentCode().equalsIgnoreCase(departmentCode)) {
                continue;
            }
            if (programCode != null && !programCode.isEmpty() && !s.getProgramCode().equalsIgnoreCase(programCode)) {
                continue;
            }
            if (status != null && s.getStatus() != status) {
                continue;
            }
            if (!needle.isEmpty()) {
                String haystack = (s.getId() + " " + s.fullName() + " " + s.getEmail() + " "
                        + s.getProgramCode() + " " + s.getCity()).toLowerCase();
                if (!haystack.contains(needle)) {
                    continue;
                }
            }
            result.add(s);
        }
        return result;
    }

    public Student get(String id) {
        Student s = students.findById(id);
        if (s == null) {
            throw new ServiceException("Student " + id + " was not found.");
        }
        return s;
    }

    public Student getForCurrentUser() {
        Access.require(Role.STUDENT);
        Student s = students.findById(Session.current().getLinkedId());
        if (s == null) {
            throw new ServiceException("No student record is linked to your account.");
        }
        return s;
    }

    public Student create(Student student) {
        Access.require(Role.ADMIN);
        validate(student);
        student.setId(students.nextId());
        if (student.getStatus() == null) {
            student.setStatus(StudentStatus.ACTIVE);
        }
        if (student.getEnrolledOn() == null) {
            student.setEnrolledOn(LocalDate.now());
        }
        students.save(student);
        return student;
    }

    public Student update(Student student) {
        Access.require(Role.ADMIN);
        Student existing = students.findById(student.getId());
        if (existing == null) {
            throw new ServiceException("Student " + student.getId() + " was not found.");
        }
        validate(student);
        students.save(student);
        return student;
    }

    public String delete(String id) {
        Access.require(Role.ADMIN);
        Student student = students.findById(id);
        if (student == null) {
            throw new ServiceException("Student " + id + " was not found.");
        }
        int removedRegistrations = 0;
        List<String[]> regRows = new ArrayList<>();
        for (Registration r : registrations.findAll()) {
            if (r.getStudentId().equalsIgnoreCase(id)) {
                removedRegistrations++;
            } else {
                regRows.add(new String[]{r.getId(), r.getStudentId(), r.getCourseCode(), r.getSemester(),
                    r.getStatus().name(), r.getRegisteredOn().toString()});
            }
        }
        TxtStore.write("registrations.txt", regRows);
        int removedGrades = 0;
        List<String[]> gradeRows = new ArrayList<>();
        for (Grade g : grades.findAll()) {
            if (g.getStudentId().equalsIgnoreCase(id)) {
                removedGrades++;
            } else {
                gradeRows.add(new String[]{g.getStudentId(), g.getCourseCode(), g.getSemester(),
                    String.valueOf(g.getMidterm()), String.valueOf(g.getCoursework()), String.valueOf(g.getFinalExam())});
            }
        }
        TxtStore.write("grades.txt", gradeRows);
        List<String[]> attRows = new ArrayList<>();
        for (model.AttendanceRecord a : attendance.findAll()) {
            if (!a.getStudentId().equalsIgnoreCase(id)) {
                attRows.add(new String[]{a.getId(), a.getStudentId(), a.getCourseCode(), a.getDate().toString(),
                    a.getStatus().name(), a.getRecordedBy()});
            }
        }
        TxtStore.write("attendance.txt", attRows);
        students.delete(id);
        return "Student " + student.fullName() + " deleted, with " + removedRegistrations
                + " registrations and " + removedGrades + " grade records.";
    }

    public int activeRegistrations(String studentId) {
        int count = 0;
        for (Registration r : registrations.findAll()) {
            if (r.getStudentId().equalsIgnoreCase(studentId)
                    && r.getStatus() == RegistrationStatus.REGISTERED
                    && r.getSemester().equals(Term.CURRENT)) {
                count++;
            }
        }
        return count;
    }

    public int registeredCredits(String studentId) {
        int credits = 0;
        for (Registration r : registrations.findAll()) {
            if (r.getStudentId().equalsIgnoreCase(studentId)
                    && r.getStatus() == RegistrationStatus.REGISTERED
                    && r.getSemester().equals(Term.CURRENT)) {
                Course c = courses.findByCode(r.getCourseCode());
                if (c != null) {
                    credits += c.getCredits();
                }
            }
        }
        return credits;
    }

    private void validate(Student student) {
        if (isBlank(student.getFirstName()) || isBlank(student.getLastName())) {
            throw new ServiceException("First name and last name are required.");
        }
        if (isBlank(student.getEmail()) || !student.getEmail().contains("@") || !student.getEmail().contains(".")) {
            throw new ServiceException("Enter a valid email address.");
        }
        if (student.getLevel() < 1 || student.getLevel() > 4) {
            throw new ServiceException("Level must be between 1 and 4.");
        }
        if (departments.findByCode(student.getDepartmentCode()) == null) {
            throw new ServiceException("Choose a department.");
        }
        Program program = programs.findByCode(student.getProgramCode());
        if (program == null) {
            throw new ServiceException("Choose a program.");
        }
        if (!program.getDepartmentCode().equalsIgnoreCase(student.getDepartmentCode())) {
            throw new ServiceException("Program " + program.getName() + " belongs to the "
                    + departments.findByCode(program.getDepartmentCode()).getName() + " department.");
        }
        for (Student other : students.findAll()) {
            if (!other.getId().equalsIgnoreCase(student.getId() == null ? "" : student.getId())
                    && other.getEmail().equalsIgnoreCase(student.getEmail())) {
                throw new ServiceException("Another student already uses " + student.getEmail() + ".");
            }
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
