package model;

public class Student {
    private String id;
    private String name;
    private String gender;
    private String department;
    private String college;
    private String status;

    public Student(String id, String name, String gender, String department, String college) {
        this.id = id;
        this.name = name;
        this.gender = gender;
        this.department = department;
        this.college = college;
        this.status = "Registered";
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getGender() { return gender; }
    public String getDepartment() { return department; }
    public String getCollege() { return college; }
    public String getStatus() { return status; }

    public void setStatus(String status) { this.status = status; }
}