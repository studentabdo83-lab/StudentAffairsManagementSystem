package repository;

import java.util.ArrayList;
import java.util.List;
import model.Instructor;

public class InstructorRepository {
    private static final String FILE = "instructors.txt";

    public List<Instructor> findAll() {
        List<Instructor> list = new ArrayList<>();
        for (String[] row : TxtStore.read(FILE)) {
            Instructor i = new Instructor();
            i.setId(TxtStore.at(row, 0));
            i.setFirstName(TxtStore.at(row, 1));
            i.setLastName(TxtStore.at(row, 2));
            i.setEmail(TxtStore.at(row, 3));
            i.setPhone(TxtStore.at(row, 4));
            i.setDepartmentCode(TxtStore.at(row, 5));
            i.setRank(TxtStore.at(row, 6));
            i.setPhoto(TxtStore.at(row, 7));
            i.setOffice(TxtStore.at(row, 8));
            list.add(i);
        }
        return list;
    }

    public Instructor findById(String id) {
        for (Instructor i : findAll()) {
            if (i.getId().equalsIgnoreCase(id)) {
                return i;
            }
        }
        return null;
    }
}
