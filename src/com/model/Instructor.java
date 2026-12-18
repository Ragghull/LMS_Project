package com.model;

// [Concept] Model / POJO class: a Java object that represents one row of the 'instructor' idea in the DB.
// [Concept] Encapsulation: fields are private, and are read/changed only through public getters and setters.
public class Instructor {
    private long id;
    private String name;
    private double salary;
    // [Concept] HAS-A (composition): we keep a User OBJECT here instead of a user_id number (object-oriented foreign key)
    private User user;
    // [Concept] HAS-A (composition): we keep a Contact OBJECT here instead of a contact_id number (object-oriented foreign key)
    private Contact contact;
    // [Concept] HAS-A (composition): we keep an Address OBJECT here instead of an address_id number (object-oriented foreign key)
    private Address address;

    // [Concept] No-argument (default) constructor: creates an empty object, then we fill it with setters
    public Instructor() {
    }

    // [Concept] Parameterized constructor: creates the object with all values at once.
    // [Concept] this.x = x: 'this' means the current object's field, the right side is the parameter
    public Instructor(long id, String name, double salary, User user, Contact contact, Address address) {
        this.id = id;
        this.name = name;
        this.salary = salary;
        this.user = user;
        this.contact = contact;
        this.address = address;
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

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }

    public Contact getContact() {
        return contact;
    }

    public void setContact(Contact contact) {
        this.contact = contact;
    }

    // [Concept] toString() overridden: decides what is printed when we print this object (instead of ClassName@hashcode)
    @Override
    public String toString() {
        return "Instructor{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", salary=" + salary +
                ", user=" + user +
                ", contact=" + contact +
                ", address=" + address +
                '}';
    }
}
