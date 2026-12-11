package model;

public enum StudentStatus {
    ACTIVE("Active"),
    PROBATION("Probation"),
    GRADUATED("Graduated"),
    WITHDRAWN("Withdrawn");

    private final String label;

    StudentStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public static StudentStatus parse(String value) {
        for (StudentStatus s : values()) {
            if (s.name().equalsIgnoreCase(value)) {
                return s;
            }
        }
        return ACTIVE;
    }
}
