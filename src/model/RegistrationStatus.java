package model;

public enum RegistrationStatus {
    REGISTERED("Registered"),
    COMPLETED("Completed"),
    DROPPED("Dropped");

    private final String label;

    RegistrationStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public static RegistrationStatus parse(String value) {
        for (RegistrationStatus s : values()) {
            if (s.name().equalsIgnoreCase(value)) {
                return s;
            }
        }
        return REGISTERED;
    }
}
