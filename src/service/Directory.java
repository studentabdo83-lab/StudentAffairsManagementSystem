package service;

import model.Course;
import model.Department;
import model.Instructor;
import model.Program;
import model.Student;
import repository.CourseRepository;
import repository.DepartmentRepository;
import repository.InstructorRepository;
import repository.ProgramRepository;
import repository.StudentRepository;

public class Directory {
    private final StudentRepository students = new StudentRepository();
    private final DepartmentRepository departments = new DepartmentRepository();
    private final ProgramRepository programs = new ProgramRepository();
    private final CourseRepository courses = new CourseRepository();
    private final InstructorRepository instructors = new InstructorRepository();

    public String departmentName(String code) {
        Department d = departments.findByCode(code);
        return d == null ? code : d.getName();
    }

    public String programName(String code) {
        Program p = programs.findByCode(code);
        return p == null ? code : p.getName();
    }

    public String instructorName(String id) {
        Instructor i = instructors.findById(id);
        return i == null ? id : i.fullName();
    }

    public String studentName(String id) {
        Student s = students.findById(id);
        return s == null ? id : s.fullName();
    }

    public String courseTitle(String code) {
        Course c = courses.findByCode(code);
        return c == null ? code : c.getTitle();
    }
}
