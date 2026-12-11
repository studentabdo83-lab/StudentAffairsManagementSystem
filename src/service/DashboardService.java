package service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import model.AttendanceRecord;
import model.AttendanceStatus;
import model.Course;
import model.Department;
import model.Grade;
import model.Registration;
import model.RegistrationStatus;
import model.Role;
import model.Student;
import model.StudentStatus;
import repository.AttendanceRepository;
import repository.CourseRepository;
import repository.DepartmentRepository;
import repository.GradeRepository;
import repository.RegistrationRepository;
import repository.StudentRepository;

public class DashboardService {
    private final StudentRepository students = new StudentRepository();
    private final CourseRepository courses = new CourseRepository();
    private final RegistrationRepository registrations = new RegistrationRepository();
    private final AttendanceRepository attendance = new AttendanceRepository();
    private final GradeRepository grades = new GradeRepository();
    private final DepartmentRepository departments = new DepartmentRepository();
    private final GradeService gradeService = new GradeService();

    public int totalStudents() {
        return students.findAll().size();
    }

    public int activeStudents() {
        int count = 0;
        for (Student s : students.findAll()) {
            if (s.getStatus() == StudentStatus.ACTIVE) {
                count++;
            }
        }
        return count;
    }

    public int probationStudents() {
        int count = 0;
        for (Student s : students.findAll()) {
            if (s.getStatus() == StudentStatus.PROBATION) {
                count++;
            }
        }
        return count;
    }

    public List<Course> currentCourses() {
        List<Course> list = new ArrayList<>();
        for (Course c : courses.findAll()) {
            if (c.getSemester().equals(Term.CURRENT)) {
                list.add(c);
            }
        }
        return list;
    }

    public int currentRegistrations() {
        int count = 0;
        for (Registration r : registrations.findAll()) {
            if (r.getSemester().equals(Term.CURRENT) && r.getStatus() == RegistrationStatus.REGISTERED) {
                count++;
            }
        }
        return count;
    }

    public int enrolled(String courseCode) {
        int count = 0;
        for (Registration r : registrations.findAll()) {
            if (r.getCourseCode().equalsIgnoreCase(courseCode)
                    && r.getSemester().equals(Term.CURRENT)
                    && r.getStatus() == RegistrationStatus.REGISTERED) {
                count++;
            }
        }
        return count;
    }

    public List<Course> fullCourses() {
        List<Course> list = new ArrayList<>();
        for (Course c : currentCourses()) {
            if (enrolled(c.getCode()) >= c.getCapacity()) {
                list.add(c);
            }
        }
        return list;
    }

    public List<Course> nearlyFullCourses() {
        List<Course> list = new ArrayList<>();
        for (Course c : currentCourses()) {
            int count = enrolled(c.getCode());
            if (count > 0 && count < c.getCapacity() && count >= c.getCapacity() * 0.8) {
                list.add(c);
            }
        }
        return list;
    }

    public int overallAttendanceRate() {
        int total = 0;
        int attended = 0;
        for (AttendanceRecord a : attendance.findAll()) {
            total++;
            if (a.getStatus() == AttendanceStatus.PRESENT || a.getStatus() == AttendanceStatus.LATE) {
                attended++;
            }
        }
        return total == 0 ? 0 : Math.round((attended * 100f) / total);
    }

    public int sessionCount() {
        Set<String> keys = new LinkedHashSet<>();
        for (AttendanceRecord a : attendance.findAll()) {
            keys.add(a.getCourseCode() + "@" + a.getDate());
        }
        return keys.size();
    }

    public List<Department> departments() {
        return departments.findAll();
    }

    public int[] studentsByDepartment(List<Department> list) {
        int[] values = new int[list.size()];
        for (Student s : students.findAll()) {
            for (int i = 0; i < list.size(); i++) {
                if (s.getDepartmentCode().equalsIgnoreCase(list.get(i).getCode())) {
                    values[i]++;
                }
            }
        }
        return values;
    }

    public List<Student> probationList() {
        List<Student> list = new ArrayList<>();
        for (Student s : students.findAll()) {
            if (s.getStatus() == StudentStatus.PROBATION) {
                list.add(s);
            }
        }
        return list;
    }

    public List<Registration> latestRegistrations(int limit) {
        List<Registration> list = new ArrayList<>();
        for (Registration r : registrations.findAll()) {
            if (r.getSemester().equals(Term.CURRENT)) {
                list.add(r);
            }
        }
        list.sort(Comparator.comparing(Registration::getRegisteredOn).reversed());
        return list.size() > limit ? new ArrayList<>(list.subList(0, limit)) : list;
    }

    public List<Course> coursesOf(String instructorId) {
        List<Course> list = new ArrayList<>();
        for (Course c : courses.findAll()) {
            if (c.getInstructorId().equalsIgnoreCase(instructorId) && c.getSemester().equals(Term.CURRENT)) {
                list.add(c);
            }
        }
        return list;
    }

    public int distinctStudentsOf(String instructorId) {
        Set<String> ids = new LinkedHashSet<>();
        for (Course c : coursesOf(instructorId)) {
            for (Registration r : registrations.findAll()) {
                if (r.getCourseCode().equalsIgnoreCase(c.getCode())
                        && r.getSemester().equals(Term.CURRENT)
                        && r.getStatus() == RegistrationStatus.REGISTERED) {
                    ids.add(r.getStudentId());
                }
            }
        }
        return ids.size();
    }

    public int sessionsRecorded(String instructorId) {
        Set<String> keys = new LinkedHashSet<>();
        for (AttendanceRecord a : attendance.findAll()) {
            for (Course c : coursesOf(instructorId)) {
                if (a.getCourseCode().equalsIgnoreCase(c.getCode())) {
                    keys.add(a.getCourseCode() + "@" + a.getDate());
                }
            }
        }
        return keys.size();
    }

    public int gradedCount(String courseCode) {
        int count = 0;
        for (Grade g : grades.findAll()) {
            if (g.getCourseCode().equalsIgnoreCase(courseCode) && g.getSemester().equals(Term.CURRENT)) {
                count++;
            }
        }
        return count;
    }

    public int finalisedCount(String courseCode) {
        int count = 0;
        for (Grade g : grades.findAll()) {
            if (g.getCourseCode().equalsIgnoreCase(courseCode) && g.getSemester().equals(Term.CURRENT)
                    && g.getFinalExam() > 0) {
                count++;
            }
        }
        return count;
    }

    public int averageAttendance(String courseCode) {
        int total = 0;
        int attended = 0;
        for (AttendanceRecord a : attendance.findAll()) {
            if (a.getCourseCode().equalsIgnoreCase(courseCode)) {
                total++;
                if (a.getStatus() == AttendanceStatus.PRESENT || a.getStatus() == AttendanceStatus.LATE) {
                    attended++;
                }
            }
        }
        return total == 0 ? 0 : Math.round((attended * 100f) / total);
    }

    public double gpa(String studentId) {
        return gradeService.gpa(gradeService.history(studentId));
    }

    public int creditsEarned(String studentId) {
        return gradeService.earnedCredits(gradeService.history(studentId));
    }

    public int currentCredits(String studentId) {
        int credits = 0;
        for (Registration r : registrations.findAll()) {
            if (r.getStudentId().equalsIgnoreCase(studentId)
                    && r.getSemester().equals(Term.CURRENT)
                    && r.getStatus() == RegistrationStatus.REGISTERED) {
                Course c = courses.findByCode(r.getCourseCode());
                if (c != null) {
                    credits += c.getCredits();
                }
            }
        }
        return credits;
    }

    public int currentCourseCount(String studentId) {
        int count = 0;
        for (Registration r : registrations.findAll()) {
            if (r.getStudentId().equalsIgnoreCase(studentId)
                    && r.getSemester().equals(Term.CURRENT)
                    && r.getStatus() == RegistrationStatus.REGISTERED) {
                count++;
            }
        }
        return count;
    }

    public List<Registration> currentFor(String studentId) {
        List<Registration> list = new ArrayList<>();
        for (Registration r : registrations.findAll()) {
            if (r.getStudentId().equalsIgnoreCase(studentId)
                    && r.getSemester().equals(Term.CURRENT)
                    && r.getStatus() == RegistrationStatus.REGISTERED) {
                list.add(r);
            }
        }
        return list;
    }

    public int currentAttendance(String studentId) {
        int total = 0;
        int attended = 0;
        for (AttendanceRecord a : attendance.findAll()) {
            if (a.getStudentId().equalsIgnoreCase(studentId)) {
                total++;
                if (a.getStatus() == AttendanceStatus.PRESENT || a.getStatus() == AttendanceStatus.LATE) {
                    attended++;
                }
            }
        }
        return total == 0 ? 0 : Math.round((attended * 100f) / total);
    }

    public void requireStaff() {
        Access.require(Role.ADMIN, Role.INSTRUCTOR);
    }
}
