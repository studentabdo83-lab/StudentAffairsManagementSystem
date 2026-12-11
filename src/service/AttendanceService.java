package service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.AttendanceRecord;
import model.AttendanceStatus;
import model.Course;
import model.Registration;
import model.RegistrationStatus;
import model.Role;
import model.Student;
import repository.AttendanceRepository;
import repository.CourseRepository;
import repository.RegistrationRepository;
import repository.StudentRepository;

public class AttendanceService {
    public static class SummaryRow {
        private final Student student;
        private int present;
        private int late;
        private int excused;
        private int absent;

        public SummaryRow(Student student) {
            this.student = student;
        }

        public Student getStudent() {
            return student;
        }

        public void add(AttendanceStatus status) {
            if (status == AttendanceStatus.PRESENT) {
                present++;
            } else if (status == AttendanceStatus.LATE) {
                late++;
            } else if (status == AttendanceStatus.EXCUSED) {
                excused++;
            } else {
                absent++;
            }
        }

        public int getPresent() {
            return present;
        }

        public int getLate() {
            return late;
        }

        public int getExcused() {
            return excused;
        }

        public int getAbsent() {
            return absent;
        }

        public int getSessions() {
            return present + late + excused + absent;
        }

        public int rate() {
            int sessions = getSessions();
            if (sessions == 0) {
                return 0;
            }
            return Math.round(((present + late) * 100f) / sessions);
        }
    }

    private final AttendanceRepository attendance = new AttendanceRepository();
    private final CourseRepository courses = new CourseRepository();
    private final RegistrationRepository registrations = new RegistrationRepository();
    private final StudentRepository students = new StudentRepository();

    public List<LocalDate> sessionDates(String courseCode) {
        List<LocalDate> dates = new ArrayList<>();
        for (AttendanceRecord a : attendance.findAll()) {
            if (a.getCourseCode().equalsIgnoreCase(courseCode) && !dates.contains(a.getDate())) {
                dates.add(a.getDate());
            }
        }
        dates.sort((a, b) -> b.compareTo(a));
        return dates;
    }

    public List<Student> roster(String courseCode, String semester) {
        List<Student> list = new ArrayList<>();
        for (Registration r : registrations.findAll()) {
            if (r.getCourseCode().equalsIgnoreCase(courseCode) && r.getSemester().equals(semester)
                    && r.getStatus() != RegistrationStatus.DROPPED) {
                Student s = students.findById(r.getStudentId());
                if (s != null) {
                    list.add(s);
                }
            }
        }
        return list;
    }

    public Map<String, AttendanceStatus> session(String courseCode, LocalDate date) {
        Map<String, AttendanceStatus> map = new LinkedHashMap<>();
        for (AttendanceRecord a : attendance.find(courseCode, date)) {
            map.put(a.getStudentId(), a.getStatus());
        }
        return map;
    }

    public void saveSession(String courseCode, LocalDate date, Map<String, AttendanceStatus> statuses) {
        Course course = courses.findByCode(courseCode);
        if (course == null) {
            throw new ServiceException("Course " + courseCode + " was not found.");
        }
        Access.require(Role.INSTRUCTOR);
        Access.requireCourseOwner(course);
        if (statuses.isEmpty()) {
            throw new ServiceException("There are no students registered for " + courseCode + ".");
        }
        if (date.isAfter(LocalDate.now())) {
            throw new ServiceException("Attendance cannot be recorded for a future date.");
        }
        List<AttendanceRecord> records = new ArrayList<>();
        for (Map.Entry<String, AttendanceStatus> entry : statuses.entrySet()) {
            AttendanceRecord record = new AttendanceRecord();
            record.setId(attendance.nextId());
            record.setStudentId(entry.getKey());
            record.setCourseCode(courseCode);
            record.setDate(date);
            record.setStatus(entry.getValue());
            record.setRecordedBy(Session.current().getLinkedId());
            records.add(record);
        }
        attendance.saveAll(records);
    }

    public List<SummaryRow> summary(String courseCode, String semester) {
        Course course = courses.findByCode(courseCode);
        if (course == null) {
            throw new ServiceException("Course " + courseCode + " was not found.");
        }
        if (Session.is(Role.INSTRUCTOR)) {
            Access.requireCourseOwner(course);
        } else {
            Access.require(Role.ADMIN, Role.INSTRUCTOR);
        }
        List<SummaryRow> rows = new ArrayList<>();
        for (Student student : roster(courseCode, semester)) {
            SummaryRow row = new SummaryRow(student);
            for (AttendanceRecord a : attendance.findAll()) {
                if (a.getCourseCode().equalsIgnoreCase(courseCode)
                        && a.getStudentId().equalsIgnoreCase(student.getId())) {
                    row.add(a.getStatus());
                }
            }
            rows.add(row);
        }
        return rows;
    }

    public List<AttendanceRecord> recent(String studentId, int limit) {
        List<AttendanceRecord> mine = new ArrayList<>();
        for (AttendanceRecord record : attendance.findAll()) {
            if (record.getStudentId().equalsIgnoreCase(studentId)) {
                mine.add(record);
            }
        }
        mine.sort((a, b) -> b.getDate().compareTo(a.getDate()));
        if (mine.size() > limit) {
            return new ArrayList<>(mine.subList(0, limit));
        }
        return mine;
    }

    public int rateFor(String studentId, String courseCode) {
        int sessions = 0;
        int attended = 0;
        for (AttendanceRecord a : attendance.findAll()) {
            if (a.getCourseCode().equalsIgnoreCase(courseCode) && a.getStudentId().equalsIgnoreCase(studentId)) {
                sessions++;
                if (a.getStatus() == AttendanceStatus.PRESENT || a.getStatus() == AttendanceStatus.LATE) {
                    attended++;
                }
            }
        }
        return sessions == 0 ? 0 : Math.round((attended * 100f) / sessions);
    }

    public int overallRate(String studentId) {
        int sessions = 0;
        int attended = 0;
        for (AttendanceRecord a : attendance.findAll()) {
            if (a.getStudentId().equalsIgnoreCase(studentId)) {
                sessions++;
                if (a.getStatus() == AttendanceStatus.PRESENT || a.getStatus() == AttendanceStatus.LATE) {
                    attended++;
                }
            }
        }
        return sessions == 0 ? 0 : Math.round((attended * 100f) / sessions);
    }
}
