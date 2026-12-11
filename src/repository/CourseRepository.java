package repository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import model.Course;

public class CourseRepository {
    private static final String FILE = "courses.txt";

    public List<Course> findAll() {
        List<Course> list = new ArrayList<>();
        for (String[] row : TxtStore.read(FILE)) {
            Course c = new Course();
            c.setCode(TxtStore.at(row, 0));
            c.setTitle(TxtStore.at(row, 1));
            c.setDepartmentCode(TxtStore.at(row, 2));
            c.setLevel(TxtStore.intAt(row, 3, 1));
            c.setCredits(TxtStore.intAt(row, 4, 3));
            c.setCapacity(TxtStore.intAt(row, 5, 30));
            c.setInstructorId(TxtStore.at(row, 6));
            String prereq = TxtStore.at(row, 7).trim();
            if (!prereq.isEmpty() && !prereq.equals("-")) {
                c.setPrerequisites(new ArrayList<>(Arrays.asList(prereq.split(";"))));
            }
            c.setDay(TxtStore.at(row, 8));
            c.setTime(TxtStore.at(row, 9));
            c.setRoom(TxtStore.at(row, 10));
            c.setSemester(TxtStore.at(row, 11));
            c.setSummary(TxtStore.at(row, 12));
            list.add(c);
        }
        return list;
    }

    public Course findByCode(String code) {
        for (Course c : findAll()) {
            if (c.getCode().equalsIgnoreCase(code)) {
                return c;
            }
        }
        return null;
    }

    public void save(Course course) {
        List<String[]> rows = TxtStore.read(FILE);
        String[] row = new String[]{course.getCode(), course.getTitle(), course.getDepartmentCode(),
            String.valueOf(course.getLevel()), String.valueOf(course.getCredits()),
            String.valueOf(course.getCapacity()), course.getInstructorId(),
            course.getPrerequisites().isEmpty() ? "-" : String.join(";", course.getPrerequisites()),
            course.getDay(), course.getTime(), course.getRoom(), course.getSemester(), course.getSummary()};
        boolean replaced = false;
        for (int i = 0; i < rows.size(); i++) {
            if (TxtStore.at(rows.get(i), 0).equalsIgnoreCase(course.getCode())) {
                rows.set(i, row);
                replaced = true;
                break;
            }
        }
        if (!replaced) {
            rows.add(row);
        }
        TxtStore.write(FILE, rows);
    }

    public void delete(String code) {
        List<String[]> rows = TxtStore.read(FILE);
        rows.removeIf(row -> TxtStore.at(row, 0).equalsIgnoreCase(code));
        TxtStore.write(FILE, rows);
    }
}
