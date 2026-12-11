package repository;

import java.util.ArrayList;
import java.util.List;
import model.Role;
import model.User;

public class UserRepository {
    private static final String FILE = "users.txt";

    public List<User> findAll() {
        List<User> list = new ArrayList<>();
        for (String[] row : TxtStore.read(FILE)) {
            User u = new User();
            u.setUsername(TxtStore.at(row, 0));
            u.setPassword(TxtStore.at(row, 1));
            u.setRole(parseRole(TxtStore.at(row, 2)));
            u.setLinkedId(TxtStore.at(row, 3));
            u.setDisplayName(TxtStore.at(row, 4));
            list.add(u);
        }
        return list;
    }

    public User findByUsername(String username) {
        for (User u : findAll()) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                return u;
            }
        }
        return null;
    }

    public void save(User user) {
        List<String[]> rows = TxtStore.read(FILE);
        String[] row = new String[]{user.getUsername(), user.getPassword(), user.getRole().name(),
            user.getLinkedId(), user.getDisplayName()};
        boolean replaced = false;
        for (int i = 0; i < rows.size(); i++) {
            if (TxtStore.at(rows.get(i), 0).equalsIgnoreCase(user.getUsername())) {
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

    private Role parseRole(String value) {
        for (Role r : Role.values()) {
            if (r.name().equalsIgnoreCase(value)) {
                return r;
            }
        }
        return Role.STUDENT;
    }
}
