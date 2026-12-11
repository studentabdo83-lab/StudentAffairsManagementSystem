package repository;

import java.util.ArrayList;
import java.util.List;
import model.Program;

public class ProgramRepository {
    private static final String FILE = "programs.txt";

    public List<Program> findAll() {
        List<Program> list = new ArrayList<>();
        for (String[] row : TxtStore.read(FILE)) {
            Program p = new Program();
            p.setCode(TxtStore.at(row, 0));
            p.setName(TxtStore.at(row, 1));
            p.setDepartmentCode(TxtStore.at(row, 2));
            p.setLevels(TxtStore.intAt(row, 3, 4));
            p.setCredits(TxtStore.intAt(row, 4, 132));
            p.setCoordinator(TxtStore.at(row, 5));
            list.add(p);
        }
        return list;
    }

    public Program findByCode(String code) {
        for (Program p : findAll()) {
            if (p.getCode().equalsIgnoreCase(code)) {
                return p;
            }
        }
        return null;
    }

    public void save(Program program) {
        List<String[]> rows = TxtStore.read(FILE);
        String[] row = new String[]{program.getCode(), program.getName(), program.getDepartmentCode(),
            String.valueOf(program.getLevels()), String.valueOf(program.getCredits()), program.getCoordinator()};
        boolean replaced = false;
        for (int i = 0; i < rows.size(); i++) {
            if (TxtStore.at(rows.get(i), 0).equalsIgnoreCase(program.getCode())) {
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
