package repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.AttendanceRecord;
import model.AttendanceStatus;

public class AttendanceRepository {
    private static final String FILE = "attendance.txt";

    public List<AttendanceRecord> findAll() {
        List<AttendanceRecord> list = new ArrayList<>();
        for (String[] row : TxtStore.read(FILE)) {
            AttendanceRecord a = new AttendanceRecord();
            a.setId(TxtStore.at(row, 0));
            a.setStudentId(TxtStore.at(row, 1));
            a.setCourseCode(TxtStore.at(row, 2));
            String date = TxtStore.at(row, 3);
            a.setDate(date.isEmpty() ? LocalDate.now() : LocalDate.parse(date));
            a.setStatus(AttendanceStatus.parse(TxtStore.at(row, 4)));
            a.setRecordedBy(TxtStore.at(row, 5));
            list.add(a);
        }
        return list;
    }

    public List<AttendanceRecord> find(String courseCode, LocalDate date) {
        List<AttendanceRecord> list = new ArrayList<>();
        for (AttendanceRecord a : findAll()) {
            if (a.getCourseCode().equalsIgnoreCase(courseCode) && a.getDate().equals(date)) {
                list.add(a);
            }
        }
        return list;
    }

    public void saveAll(List<AttendanceRecord> records) {
        List<String[]> rows = TxtStore.read(FILE);
        for (AttendanceRecord record : records) {
            String[] row = new String[]{record.getId(), record.getStudentId(), record.getCourseCode(),
                record.getDate().toString(), record.getStatus().name(), record.getRecordedBy()};
            boolean replaced = false;
            for (int i = 0; i < rows.size(); i++) {
                if (TxtStore.at(rows.get(i), 1).equalsIgnoreCase(record.getStudentId())
                        && TxtStore.at(rows.get(i), 2).equalsIgnoreCase(record.getCourseCode())
                        && TxtStore.at(rows.get(i), 3).equals(record.getDate().toString())) {
                    rows.set(i, row);
                    replaced = true;
                    break;
                }
            }
            if (!replaced) {
                rows.add(row);
            }
        }
        TxtStore.write(FILE, rows);
    }

    public String nextId() {
        int max = 0;
        for (AttendanceRecord a : findAll()) {
            String digits = a.getId().replaceAll("[^0-9]", "");
            try {
                max = Math.max(max, Integer.parseInt(digits));
            } catch (NumberFormatException ignored) {
            }
        }
        return String.format("ATT-%05d", max + 1);
    }
}
