package service;

import java.util.ArrayList;
import java.util.List;
import model.Course;
import model.Department;
import model.Program;
import model.Role;
import model.Student;
import repository.CourseRepository;
import repository.DepartmentRepository;
import repository.ProgramRepository;
import repository.StudentRepository;

public class DepartmentService {
    private final DepartmentRepository departments = new DepartmentRepository();
    private final ProgramRepository programs = new ProgramRepository();
    private final CourseRepository courses = new CourseRepository();
    private final StudentRepository students = new StudentRepository();

    public List<Department> departments() {
        return departments.findAll();
    }

    public List<Program> programs() {
        return programs.findAll();
    }

    public List<Program> programsOf(String departmentCode) {
        List<Program> result = new ArrayList<>();
        for (Program p : programs.findAll()) {
            if (p.getDepartmentCode().equalsIgnoreCase(departmentCode)) {
                result.add(p);
            }
        }
        return result;
    }

    public int studentCount(String departmentCode) {
        int count = 0;
        for (Student s : students.findAll()) {
            if (s.getDepartmentCode().equalsIgnoreCase(departmentCode)) {
                count++;
            }
        }
        return count;
    }

    public int courseCount(String departmentCode) {
        int count = 0;
        for (Course c : courses.findAll()) {
            if (c.getDepartmentCode().equalsIgnoreCase(departmentCode)) {
                count++;
            }
        }
        return count;
    }

    public Department createDepartment(Department department) {
        Access.require(Role.ADMIN);
        validateDepartment(department, true);
        departments.save(department);
        return department;
    }

    public Department updateDepartment(Department department) {
        Access.require(Role.ADMIN);
        if (departments.findByCode(department.getCode()) == null) {
            throw new ServiceException("Department " + department.getCode() + " was not found.");
        }
        validateDepartment(department, false);
        departments.save(department);
        return department;
    }

    public String deleteDepartment(String code) {
        Access.require(Role.ADMIN);
        if (!programsOf(code).isEmpty()) {
            throw new ServiceException("Remove the programs of " + code + " before deleting the department.");
        }
        if (courseCount(code) > 0) {
            throw new ServiceException(code + " still has " + courseCount(code) + " courses. Move or delete them first.");
        }
        if (studentCount(code) > 0) {
            throw new ServiceException(code + " still has " + studentCount(code) + " students enrolled.");
        }
        departments.delete(code);
        return "Department " + code + " deleted.";
    }

    public Program createProgram(Program program) {
        Access.require(Role.ADMIN);
        validateProgram(program, true);
        programs.save(program);
        return program;
    }

    public Program updateProgram(Program program) {
        Access.require(Role.ADMIN);
        if (programs.findByCode(program.getCode()) == null) {
            throw new ServiceException("Program " + program.getCode() + " was not found.");
        }
        validateProgram(program, false);
        programs.save(program);
        return program;
    }

    public String deleteProgram(String code) {
        Access.require(Role.ADMIN);
        int enrolled = 0;
        for (Student s : students.findAll()) {
            if (s.getProgramCode().equalsIgnoreCase(code)) {
                enrolled++;
            }
        }
        if (enrolled > 0) {
            throw new ServiceException("Program " + code + " still has " + enrolled + " students.");
        }
        programs.delete(code);
        return "Program " + code + " deleted.";
    }

    private void validateDepartment(Department department, boolean creating) {
        if (department.getCode() == null || department.getCode().trim().isEmpty()) {
            throw new ServiceException("Department code is required.");
        }
        if (department.getName() == null || department.getName().trim().isEmpty()) {
            throw new ServiceException("Department name is required.");
        }
        if (creating && departments.findByCode(department.getCode()) != null) {
            throw new ServiceException("Department code " + department.getCode() + " is already used.");
        }
    }

    private void validateProgram(Program program, boolean creating) {
        if (program.getCode() == null || program.getCode().trim().isEmpty()) {
            throw new ServiceException("Program code is required.");
        }
        if (program.getName() == null || program.getName().trim().isEmpty()) {
            throw new ServiceException("Program name is required.");
        }
        if (departments.findByCode(program.getDepartmentCode()) == null) {
            throw new ServiceException("Choose the department that owns this program.");
        }
        if (creating && programs.findByCode(program.getCode()) != null) {
            throw new ServiceException("Program code " + program.getCode() + " is already used.");
        }
        if (program.getLevels() < 1 || program.getLevels() > 6) {
            throw new ServiceException("Levels must be between 1 and 6.");
        }
        if (program.getCredits() < 30) {
            throw new ServiceException("Total credits must be at least 30.");
        }
    }
}
