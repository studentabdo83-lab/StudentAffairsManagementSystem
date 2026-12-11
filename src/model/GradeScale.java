package model;

public final class GradeScale {
    private GradeScale() {
    }

    public static final double MIDTERM_MAX = 30;
    public static final double COURSEWORK_MAX = 20;
    public static final double FINAL_MAX = 50;
    public static final double PASS_MARK = 50;

    public static String letter(double total) {
        if (total >= 90) {
            return "A";
        }
        if (total >= 85) {
            return "A-";
        }
        if (total >= 80) {
            return "B+";
        }
        if (total >= 75) {
            return "B";
        }
        if (total >= 70) {
            return "B-";
        }
        if (total >= 65) {
            return "C+";
        }
        if (total >= 60) {
            return "C";
        }
        if (total >= 55) {
            return "D+";
        }
        if (total >= 50) {
            return "D";
        }
        return "F";
    }

    public static double points(double total) {
        if (total >= 90) {
            return 4.0;
        }
        if (total >= 85) {
            return 3.7;
        }
        if (total >= 80) {
            return 3.3;
        }
        if (total >= 75) {
            return 3.0;
        }
        if (total >= 70) {
            return 2.7;
        }
        if (total >= 65) {
            return 2.3;
        }
        if (total >= 60) {
            return 2.0;
        }
        if (total >= 55) {
            return 1.7;
        }
        if (total >= 50) {
            return 1.3;
        }
        return 0.0;
    }

    public static boolean passing(double total) {
        return total >= PASS_MARK;
    }
}
