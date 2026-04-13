package com.mycompany.studentregistrationsystem.model;

/**
 * Applies the Builder Creational Design Pattern
 */
public class Student {
    private String studentId;
    private String name;
    private String gender;
    private String department;
    private String college;
    private String status; // Registration workflow status

    private Student(StudentBuilder builder) {
        this.studentId = builder.studentId;
        this.name = builder.name;
        this.gender = builder.gender;
        this.department = builder.department;
        this.college = builder.college;
        this.status = builder.status;
    }

    // Getters
    public String getStudentId() { return studentId; }
    public String getName() { return name; }
    public String getGender() { return gender; }
    public String getDepartment() { return department; }
    public String getCollege() { return college; }
    public String getStatus() { return status; }
    
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return "ID: " + studentId + " | Name: " + name + " | Dep: " + department + " | Status: " + status;
    }

    // Builder Class
    public static class StudentBuilder {
        private String studentId;
        private String name;
        private String gender;
        private String department;
        private String college;
        private String status = "Pending";

        public StudentBuilder setStudentId(String studentId) {
            this.studentId = studentId; return this;
        }
        public StudentBuilder setName(String name) {
            this.name = name; return this;
        }
        public StudentBuilder setGender(String gender) {
            this.gender = gender; return this;
        }
        public StudentBuilder setDepartment(String department) {
            this.department = department; return this;
        }
        public StudentBuilder setCollege(String college) {
            this.college = college; return this;
        }
        public StudentBuilder setStatus(String status) {
            this.status = status; return this;
        }

        public Student build() {
            return new Student(this);
        }
    }
}
