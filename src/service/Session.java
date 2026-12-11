package service;

import model.Role;
import model.User;

public final class Session {
    private static User current;

    private Session() {
    }

    public static void start(User user) {
        current = user;
    }

    public static void end() {
        current = null;
    }

    public static User current() {
        return current;
    }

    public static boolean active() {
        return current != null;
    }

    public static Role role() {
        return current == null ? null : current.getRole();
    }

    public static boolean is(Role role) {
        return current != null && current.getRole() == role;
    }
}
