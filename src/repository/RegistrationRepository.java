package repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.Registration;
import model.RegistrationStatus;

public class RegistrationRepository {
    private static final String FILE = "registrations.txt";

    public List<Registration> findAll() {
        List<Registration> list = new ArrayList<>();
        for (String[] row : TxtStore.read(FILE)) {
            Registration r = new Registration();
            r.setId(TxtStore.at(row, 0));
            r.setStudentId(TxtStore.at(row, 1));
            r.setCourseCode(TxtStore.at(row, 2));
            r.setSemester(TxtStore.at(row, 3));
            r.setStatus(RegistrationStatus.parse(TxtStore.at(row, 4)));
            String date = TxtStore.at(row, 5);
            r.setRegisteredOn(date.isEmpty() ? LocalDate.now() : LocalDate.parse(date));
            list.add(r);
        }
        return list;
    }

    public Registration find(String studentId, String courseCode, String semester) {
        for (Registration r : findAll()) {
            if (r.getStudentId().equalsIgnoreCase(studentId)
                    && r.getCourseCode().equalsIgnoreCase(courseCode)
                    && r.getSemester().equalsIgnoreCase(semester)) {
                return r;
            }
        }
        return null;
    }

    public void save(Registration registration) {
        List<String[]> rows = TxtStore.read(FILE);
        String[] row = new String[]{registration.getId(), registration.getStudentId(), registration.getCourseCode(),
            registration.getSemester(), registration.getStatus().name(),
            registration.getRegisteredOn() == null ? LocalDate.now().toString() : registration.getRegisteredOn().toString()};
        boolean replaced = false;
        for (int i = 0; i < rows.size(); i++) {
            if (TxtStore.at(rows.get(i), 0).equalsIgnoreCase(registration.getId())) {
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

    public String nextId() {
        int max = 0;
        for (Registration r : findAll()) {
            String digits = r.getId().replaceAll("[^0-9]", "");
            try {
                max = Math.max(max, Integer.parseInt(digits));
            } catch (NumberFormatException ignored) {
            }
        }
        return String.format("REG-%04d", max + 1);
    }
}
