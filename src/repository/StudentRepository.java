package repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.Student;
import model.StudentStatus;

public class StudentRepository {
    private static final String FILE = "students.txt";

    public List<Student> findAll() {
        List<Student> list = new ArrayList<>();
        for (String[] row : TxtStore.read(FILE)) {
            list.add(map(row));
        }
        return list;
    }

    public Student findById(String id) {
        for (Student s : findAll()) {
            if (s.getId().equalsIgnoreCase(id)) {
                return s;
            }
        }
        return null;
    }

    public void save(Student student) {
        List<String[]> rows = TxtStore.read(FILE);
        boolean replaced = false;
        for (int i = 0; i < rows.size(); i++) {
            if (TxtStore.at(rows.get(i), 0).equalsIgnoreCase(student.getId())) {
                rows.set(i, map(student));
                replaced = true;
                break;
            }
        }
        if (!replaced) {
            rows.add(map(student));
        }
        TxtStore.write(FILE, rows);
    }

    public void delete(String id) {
        List<String[]> rows = TxtStore.read(FILE);
        rows.removeIf(row -> TxtStore.at(row, 0).equalsIgnoreCase(id));
        TxtStore.write(FILE, rows);
    }

    public String nextId() {
        int max = 0;
        for (Student s : findAll()) {
            String digits = s.getId().replaceAll("[^0-9]", "");
            if (digits.length() > 3) {
                digits = digits.substring(digits.length() - 3);
            }
            try {
                max = Math.max(max, Integer.parseInt(digits));
            } catch (NumberFormatException ignored) {
            }
        }
        return String.format("STU-%d-%03d", LocalDate.now().getYear(), max + 1);
    }

    private Student map(String[] row) {
        Student s = new Student();
        s.setId(TxtStore.at(row, 0));
        s.setFirstName(TxtStore.at(row, 1));
        s.setLastName(TxtStore.at(row, 2));
        s.setEmail(TxtStore.at(row, 3));
        s.setPhone(TxtStore.at(row, 4));
        s.setLevel(TxtStore.intAt(row, 5, 1));
        s.setDepartmentCode(TxtStore.at(row, 6));
        s.setProgramCode(TxtStore.at(row, 7));
        s.setStatus(StudentStatus.parse(TxtStore.at(row, 8)));
        String date = TxtStore.at(row, 9);
        s.setEnrolledOn(date.isEmpty() ? LocalDate.now() : LocalDate.parse(date));
        s.setCity(TxtStore.at(row, 10));
        s.setPhoto(TxtStore.at(row, 11));
        return s;
    }

    private String[] map(Student s) {
        return new String[]{
            s.getId(), s.getFirstName(), s.getLastName(), s.getEmail(), s.getPhone(),
            String.valueOf(s.getLevel()), s.getDepartmentCode(), s.getProgramCode(),
            s.getStatus() == null ? StudentStatus.ACTIVE.name() : s.getStatus().name(),
            s.getEnrolledOn() == null ? LocalDate.now().toString() : s.getEnrolledOn().toString(),
            s.getCity(), s.getPhoto()
        };
    }
}
