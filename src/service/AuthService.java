package service;

import model.User;
import repository.UserRepository;

public class AuthService {
    private final UserRepository users = new UserRepository();

    public User login(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            throw new ServiceException("Enter your username.");
        }
        if (password == null || password.isEmpty()) {
            throw new ServiceException("Enter your password.");
        }
        User user = users.findByUsername(username.trim());
        if (user == null || !user.getPassword().equals(password)) {
            throw new ServiceException("The username or password is not correct.");
        }
        Session.start(user);
        return user;
    }

    public void logout() {
        Session.end();
    }
}
