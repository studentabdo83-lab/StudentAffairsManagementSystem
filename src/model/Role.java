package model;

public enum Role {
    ADMIN("Registrar", "Full access to records, registration and reports"),
    INSTRUCTOR("Instructor", "Grades, attendance and course reports"),
    STUDENT("Student", "Own academic record and profile");

    private final String label;
    private final String summary;

    Role(String label, String summary) {
        this.label = label;
        this.summary = summary;
    }

    public String label() {
        return label;
    }

    public String summary() {
        return summary;
    }
}
