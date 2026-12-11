package repository;

import java.util.ArrayList;
import java.util.List;
import model.Department;

public class DepartmentRepository {
    private static final String FILE = "departments.txt";

    public List<Department> findAll() {
        List<Department> list = new ArrayList<>();
        for (String[] row : TxtStore.read(FILE)) {
            Department d = new Department();
            d.setCode(TxtStore.at(row, 0));
            d.setName(TxtStore.at(row, 1));
            d.setFaculty(TxtStore.at(row, 2));
            d.setHead(TxtStore.at(row, 3));
            d.setEstablished(TxtStore.intAt(row, 4, 2000));
            d.setImage(TxtStore.at(row, 5));
            d.setBlurb(TxtStore.at(row, 6));
            list.add(d);
        }
        return list;
    }

    public Department findByCode(String code) {
        for (Department d : findAll()) {
            if (d.getCode().equalsIgnoreCase(code)) {
                return d;
            }
        }
        return null;
    }

    public void save(Department department) {
        List<String[]> rows = TxtStore.read(FILE);
        String[] row = new String[]{department.getCode(), department.getName(), department.getFaculty(),
            department.getHead(), String.valueOf(department.getEstablished()), department.getImage(),
            department.getBlurb()};
        boolean replaced = false;
        for (int i = 0; i < rows.size(); i++) {
            if (TxtStore.at(rows.get(i), 0).equalsIgnoreCase(department.getCode())) {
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
