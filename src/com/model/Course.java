package com.model;

// [Concept] Model / POJO class: a Java object that represents one row of the 'course' idea in the DB.
// [Concept] Encapsulation: fields are private, and are read/changed only through public getters and setters.
public class Course {
    private long id;
    private String name;
    private double fee;
    // [Concept] HAS-A (composition): we keep an Instructor OBJECT here instead of an instructor_id number (object-oriented foreign key)
    private Instructor instructor;
    // [Concept] HAS-A (composition): we keep a Department OBJECT here instead of a department_id number (object-oriented foreign key)
    private Department department;

    // [Concept] No-argument (default) constructor: creates an empty object, then we fill it with setters
    public Course() {
    }

    // [Concept] Parameterized constructor: creates the object with all values at once.
    // [Concept] this.x = x: 'this' means the current object's field, the right side is the parameter
    public Course(long id, String name, double fee, Instructor instructor, Department department) {
        this.id = id;
        this.name = name;
        this.fee = fee;
        this.instructor = instructor;
        this.department = department;
    }

    // [Concept] Getters return a field's value, setters change it (this is how other classes reach private fields)
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getFee() {
        return fee;
    }

    public void setFee(double fee) {
        this.fee = fee;
    }

    public Instructor getInstructor() {
        return instructor;
    }

    public void setInstructor(Instructor instructor) {
        this.instructor = instructor;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    // [Concept] toString() overridden: decides what is printed when we print this object (instead of ClassName@hashcode)
    @Override
    public String toString() {
        return "Course{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", fee=" + fee +
                ", instructor=" + instructor +
                ", department=" + department +
                '}';
    }
}
