package factory;

import model.Student;

public class StudentFactory {

    public static Student createStudent(String id, String name,
                                        String gender, String department, String college) {

        return new Student(id, name, gender, department, college);
    }
}