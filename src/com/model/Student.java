package com.model;

// [Concept] Model / POJO class: a simple Java object used only in the JUnit practice tests (no DB table).
// [Concept] Encapsulation: fields are private, and are read/changed only through public getters and setters.
public class Student {
    private long id;
    private String name;
    private int age;
    private String city;

    // [Concept] No-argument (default) constructor: creates an empty object, then we fill it with setters
    public Student() {
    }

    // [Concept] Parameterized constructor: creates the object with all values at once.
    // [Concept] this.x = x: 'this' means the current object's field, the right side is the parameter
    public Student(long id, int age, String name, String city) {
        this.id = id;
        this.age = age;
        this.name = name;
        this.city = city;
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

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    // [Concept] toString() overridden: decides what is printed when we print this object (instead of ClassName@hashcode)
    @Override
    public String toString() {
        return "Student{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", age=" + age +
                ", city='" + city + '\'' +
                '}';
    }
}
