package com.model;

// [Concept] Model / POJO class: a Java object that represents one row of the 'address' idea in the DB.
// [Concept] Encapsulation: fields are private, and are read/changed only through public getters and setters.
public class Address {
    private long id;
    private String city;
    private String state;
    private String pincode;

    // [Concept] No-argument (default) constructor: creates an empty object, then we fill it with setters
    public Address() {
    }

    // [Concept] Parameterized constructor: creates the object with all values at once.
    // [Concept] this.x = x: 'this' means the current object's field, the right side is the parameter
    public Address(long id, String city, String state, String pincode) {
        this.id = id;
        this.city = city;
        this.state = state;
        this.pincode = pincode;
    }

    // [Concept] Getters return a field's value, setters change it (this is how other classes reach private fields)
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }

    // [Concept] toString() overridden: decides what is printed when we print this object (instead of ClassName@hashcode)
    @Override
    public String toString() {
        return "Address{" +
                "id=" + id +
                ", city='" + city + '\'' +
                ", state='" + state + '\'' +
                ", pincode='" + pincode + '\'' +
                '}';
    }
}

