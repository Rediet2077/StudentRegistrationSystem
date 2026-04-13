package com.mycompany.studentregistrationsystem.patterns;

import com.mycompany.studentregistrationsystem.model.Student;

/**
 * Applies the Factory Method / Factory Creational Design Pattern
 */
public class ActorFactory {
    public static SystemActor getActor(String actorType) {
        if (actorType == null) return null;
        switch (actorType.toUpperCase()) {
            case "REGISTRAR": return new RegistrarActor();
            case "ACADEMIC_VICE": return new AcademicViceActor();
            case "STUDENT_DEAN": return new StudentDeanActor();
            case "DEPARTMENT": return new DepartmentActor();
            case "COLLEGE": return new CollegeActor();
            case "STUDENT": return new StudentActor();
            default: return null;
        }
    }
}

class RegistrarActor implements SystemActor {
    @Override
    public String getActorName() { return "Registrar"; }
    @Override
    public void process(Student student) {
        student.setStatus("Registered");
        RegistrationSystemManager.getInstance().addStudent(student);
    }
}

class AcademicViceActor implements SystemActor {
    @Override
    public String getActorName() { return "Academic Vice"; }
    @Override
    public void process(Student student) {
        if ("Registered".equals(student.getStatus())) {
            student.setStatus("Academic Vice Approved");
        }
    }
}

class StudentDeanActor implements SystemActor {
    @Override
    public String getActorName() { return "Student Dean"; }
    @Override
    public void process(Student student) {
        if ("Academic Vice Approved".equals(student.getStatus())) {
            student.setStatus("Dean Approved (Final)");
        }
    }
}

class DepartmentActor implements SystemActor {
    @Override
    public String getActorName() { return "Department"; }
    @Override
    public void process(Student student) {
        // Accepts or reviews students assigned to the department
    }
}

class CollegeActor implements SystemActor {
    @Override
    public String getActorName() { return "College"; }
    @Override
    public void process(Student student) {
        // Manages departments and receives student registration records
    }
}

class StudentActor implements SystemActor {
    @Override
    public String getActorName() { return "Student"; }
    @Override
    public void process(Student student) {
        // Provides personal information / Requests registration
    }
}
