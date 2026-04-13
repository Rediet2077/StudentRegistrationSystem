package com.mycompany.studentregistrationsystem.patterns;

import com.mycompany.studentregistrationsystem.model.Student;
import java.util.ArrayList;
import java.util.List;

/**
 * Applies the Singleton Creational Design Pattern
 */
public class RegistrationSystemManager {
    // Shared System Instance
    private static RegistrationSystemManager instance;
    private List<Student> students;

    private RegistrationSystemManager() {
        students = new ArrayList<>();
    }

    public static RegistrationSystemManager getInstance() {
        if (instance == null) {
            instance = new RegistrationSystemManager();
        }
        return instance;
    }

    public void addStudent(Student student) {
        students.add(student);
    }

    public List<Student> getStudents() {
        return students;
    }

    public int getTotalRegisteredStudents() {
        return students.size();
    }
}
