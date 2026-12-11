package service;

import model.Course;
import model.Role;
import model.User;

public final class Access {
    private Access() {
    }

    public static void require(Role... roles) {
        User user = Session.current();
        if (user == null) {
            throw new ServiceException("You are not signed in.");
        }
        for (Role role : roles) {
            if (user.getRole() == role) {
                return;
            }
        }
        StringBuilder allowed = new StringBuilder();
        for (Role role : roles) {
            if (allowed.length() > 0) {
                allowed.append(" or ");
            }
            allowed.append(role.label());
        }
        throw new ServiceException("Only " + allowed + " can do this. You are signed in as "
                + user.getRole().label() + ".");
    }

    public static void requireCourseOwner(Course course) {
        User user = Session.current();
        if (user == null) {
            throw new ServiceException("You are not signed in.");
        }
        if (user.getRole() == Role.ADMIN) {
            return;
        }
        if (user.getRole() == Role.INSTRUCTOR && course != null
                && course.getInstructorId().equalsIgnoreCase(user.getLinkedId())) {
            return;
        }
        throw new ServiceException("Only the instructor assigned to "
                + (course == null ? "this course" : course.getCode()) + " can change its grades or attendance.");
    }
}
