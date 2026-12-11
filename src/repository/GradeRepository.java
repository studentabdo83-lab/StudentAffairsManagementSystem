package repository;

import java.util.ArrayList;
import java.util.List;
import model.Grade;

public class GradeRepository {
    private static final String FILE = "grades.txt";

    public List<Grade> findAll() {
        List<Grade> list = new ArrayList<>();
        for (String[] row : TxtStore.read(FILE)) {
            Grade g = new Grade();
            g.setStudentId(TxtStore.at(row, 0));
            g.setCourseCode(TxtStore.at(row, 1));
            g.setSemester(TxtStore.at(row, 2));
            g.setMidterm(TxtStore.doubleAt(row, 3, 0));
            g.setCoursework(TxtStore.doubleAt(row, 4, 0));
            g.setFinalExam(TxtStore.doubleAt(row, 5, 0));
            list.add(g);
        }
        return list;
    }

    public Grade find(String studentId, String courseCode, String semester) {
        for (Grade g : findAll()) {
            if (g.getStudentId().equalsIgnoreCase(studentId)
                    && g.getCourseCode().equalsIgnoreCase(courseCode)
                    && g.getSemester().equalsIgnoreCase(semester)) {
                return g;
            }
        }
        return null;
    }

    public void save(Grade grade) {
        List<String[]> rows = TxtStore.read(FILE);
        String[] row = new String[]{grade.getStudentId(), grade.getCourseCode(), grade.getSemester(),
            trim(grade.getMidterm()), trim(grade.getCoursework()), trim(grade.getFinalExam())};
        boolean replaced = false;
        for (int i = 0; i < rows.size(); i++) {
            if (TxtStore.at(rows.get(i), 0).equalsIgnoreCase(grade.getStudentId())
                    && TxtStore.at(rows.get(i), 1).equalsIgnoreCase(grade.getCourseCode())
                    && TxtStore.at(rows.get(i), 2).equalsIgnoreCase(grade.getSemester())) {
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

    private String trim(double value) {
        if (value == Math.rint(value)) {
            return String.valueOf((long) value);
        }
        return String.valueOf(value);
    }
}
