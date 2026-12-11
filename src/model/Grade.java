package model;

public class Grade {
    private String studentId;
    private String courseCode;
    private String semester;
    private double midterm;
    private double coursework;
    private double finalExam;

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public double getMidterm() {
        return midterm;
    }

    public void setMidterm(double midterm) {
        this.midterm = midterm;
    }

    public double getCoursework() {
        return coursework;
    }

    public void setCoursework(double coursework) {
        this.coursework = coursework;
    }

    public double getFinalExam() {
        return finalExam;
    }

    public void setFinalExam(double finalExam) {
        this.finalExam = finalExam;
    }

    public double total() {
        return midterm + coursework + finalExam;
    }

    public String letter() {
        return GradeScale.letter(total());
    }

    public double points() {
        return GradeScale.points(total());
    }
}
