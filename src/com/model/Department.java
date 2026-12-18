package com.model;

// [Concept] Model / POJO class: a Java object that represents one row of the 'department' idea in the DB.
// [Concept] Encapsulation: fields are private, and are read/changed only through public getters and setters.
public class Department {
    private long id;
    private String name;

    // [Concept] No-argument (default) constructor: creates an empty object, then we fill it with setters
    public Department() {
    }

    // [Concept] Parameterized constructor: creates the object with all values at once.
    // [Concept] this.x = x: 'this' means the current object's field, the right side is the parameter
    public Department(long id, String name) {
        this.id = id;
        this.name = name;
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

    // [Concept] toString() overridden: decides what is printed when we print this object (instead of ClassName@hashcode)
    @Override
    public String toString() {
        return "Department{" +
                "id=" + id +
                ", name='" + name + '\'' +
                '}';
    }
}
