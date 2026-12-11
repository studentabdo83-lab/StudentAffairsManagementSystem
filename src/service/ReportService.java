package service;

import java.util.ArrayList;
import java.util.List;
import model.Course;
import model.Role;
import model.Student;
import model.StudentStatus;
import repository.CourseRepository;
import repository.StudentRepository;

public class ReportService {
    public static class StudentRow {
        private final Student student;
        private final int registrations;
        private final int credits;
        private final double gpa;
        private final int attendanceRate;

        public StudentRow(Student student, int registrations, int credits, double gpa, int attendanceRate) {
            this.student = student;
            this.registrations = registrations;
            this.credits = credits;
            this.gpa = gpa;
            this.attendanceRate = attendanceRate;
        }

        public Student getStudent() {
            return student;
        }

        public int getRegistrations() {
            return registrations;
        }

        public int getCredits() {
            return credits;
        }

        public double getGpa() {
            return gpa;
        }

        public int getAttendanceRate() {
            return attendanceRate;
        }
    }

    public static class GradeReport {
        private final Course course;
        private final List<GradeService.Row> rows;
        private final double average;
        private final double highest;
        private final double lowest;
        private final int passRate;
        private final int[] distribution;

        public GradeReport(Course course, List<GradeService.Row> rows, double average, double highest,
                double lowest, int passRate, int[] distribution) {
            this.course = course;
            this.rows = rows;
            this.average = average;
            this.highest = highest;
            this.lowest = lowest;
            this.passRate = passRate;
            this.distribution = distribution;
        }

        public Course getCourse() {
            return course;
        }

        public List<GradeService.Row> getRows() {
            return rows;
        }

        public double getAverage() {
            return average;
        }

        public double getHighest() {
            return highest;
        }

        public double getLowest() {
            return lowest;
        }

        public int getPassRate() {
            return passRate;
        }

        public int[] getDistribution() {
            return distribution;
        }
    }

    public static class AttendanceReport {
        private final Course course;
        private final List<AttendanceService.SummaryRow> rows;
        private final int sessions;
        private final int averageRate;

        public AttendanceReport(Course course, List<AttendanceService.SummaryRow> rows, int sessions, int averageRate) {
            this.course = course;
            this.rows = rows;
            this.sessions = sessions;
            this.averageRate = averageRate;
        }

        public Course getCourse() {
            return course;
        }

        public List<AttendanceService.SummaryRow> getRows() {
            return rows;
        }

        public int getSessions() {
            return sessions;
        }

        public int getAverageRate() {
            return averageRate;
        }
    }

    private final StudentRepository students = new StudentRepository();
    private final CourseRepository courses = new CourseRepository();
    private final GradeService grades = new GradeService();
    private final AttendanceService attendance = new AttendanceService();

    public List<StudentRow> studentReport(int level, String departmentCode, String programCode, StudentStatus status) {
        Access.require(Role.ADMIN, Role.INSTRUCTOR);
        List<StudentRow> rows = new ArrayList<>();
        for (Student student : students.findAll()) {
            if (level > 0 && student.getLevel() != level) {
                continue;
            }
            if (departmentCode != null && !departmentCode.isEmpty()
                    && !student.getDepartmentCode().equalsIgnoreCase(departmentCode)) {
                continue;
            }
            if (programCode != null && !programCode.isEmpty()
                    && !student.getProgramCode().equalsIgnoreCase(programCode)) {
                continue;
            }
            if (status != null && student.getStatus() != status) {
                continue;
            }
            List<GradeService.HistoryRow> history = grades.history(student.getId());
            int registrations = 0;
            for (model.Registration r : new repository.RegistrationRepository().findAll()) {
                if (r.getStudentId().equalsIgnoreCase(student.getId())) {
                    registrations++;
                }
            }
            rows.add(new StudentRow(student, registrations, grades.earnedCredits(history),
                    grades.gpa(history), attendance.overallRate(student.getId())));
        }
        return rows;
    }

    public GradeReport gradeReport(String courseCode, String semester) {
        Course course = courses.findByCode(courseCode);
        if (course == null) {
            throw new ServiceException("Course " + courseCode + " was not found.");
        }
        List<GradeService.Row> rows = grades.roster(courseCode, semester);
        double sum = 0;
        double highest = 0;
        double lowest = 100;
        int graded = 0;
        int passed = 0;
        int[] distribution = new int[5];
        for (GradeService.Row row : rows) {
            if (row.getGrade() == null) {
                continue;
            }
            double total = row.getGrade().total();
            sum += total;
            highest = Math.max(highest, total);
            lowest = Math.min(lowest, total);
            graded++;
            if (model.GradeScale.passing(total)) {
                passed++;
            }
            if (total >= 85) {
                distribution[0]++;
            } else if (total >= 75) {
                distribution[1]++;
            } else if (total >= 65) {
                distribution[2]++;
            } else if (total >= 50) {
                distribution[3]++;
            } else {
                distribution[4]++;
            }
        }
        double average = graded == 0 ? 0 : sum / graded;
        int passRate = graded == 0 ? 0 : Math.round((passed * 100f) / graded);
        return new GradeReport(course, rows, average, graded == 0 ? 0 : highest,
                graded == 0 ? 0 : lowest, passRate, distribution);
    }

    public AttendanceReport attendanceReport(String courseCode, String semester) {
        Course course = courses.findByCode(courseCode);
        if (course == null) {
            throw new ServiceException("Course " + courseCode + " was not found.");
        }
        List<AttendanceService.SummaryRow> rows = attendance.summary(courseCode, semester);
        int sessions = attendance.sessionDates(courseCode).size();
        int sum = 0;
        for (AttendanceService.SummaryRow row : rows) {
            sum += row.rate();
        }
        int average = rows.isEmpty() ? 0 : Math.round((float) sum / rows.size());
        return new AttendanceReport(course, rows, sessions, average);
    }
}
