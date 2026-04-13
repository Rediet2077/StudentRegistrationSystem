package singleton;

import java.util.ArrayList;
import model.Student;

public class RegistrationSystem {

    private static RegistrationSystem instance;
    private ArrayList<Student> students;

    private RegistrationSystem() {
        students = new ArrayList<>();
    }

    public static RegistrationSystem getInstance() {
        if (instance == null) {
            instance = new RegistrationSystem();
        }
        return instance;
    }

    public void addStudent(Student student) {
        students.add(student);
    }

    public ArrayList<Student> getStudents() {
        return students;
    }

    public int getTotalStudents() {
        return students.size();
    }
}