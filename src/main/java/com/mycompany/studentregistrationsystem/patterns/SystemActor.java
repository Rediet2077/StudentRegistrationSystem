package com.mycompany.studentregistrationsystem.patterns;

import com.mycompany.studentregistrationsystem.model.Student;

public interface SystemActor {
    String getActorName();
    void process(Student student);
}
