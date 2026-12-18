package com.model;

// [Concept] Model / POJO class: a Java object that represents one row of the 'contact' idea in the DB.
// [Concept] Encapsulation: fields are private, and are read/changed only through public getters and setters.
public class Contact {
    private long id;
    private String primaryEmail;
    private String primaryContact;

    // [Concept] No-argument (default) constructor: creates an empty object, then we fill it with setters
    public Contact() {
    }

    // [Concept] Parameterized constructor: creates the object with all values at once.
    // [Concept] this.x = x: 'this' means the current object's field, the right side is the parameter
    public Contact(long id, String primaryEmail, String primaryContact) {
        this.id = id;
        this.primaryEmail = primaryEmail;
        this.primaryContact = primaryContact;
    }

    // [Concept] Getters return a field's value, setters change it (this is how other classes reach private fields)
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getPrimaryEmail() {
        return primaryEmail;
    }

    public void setPrimaryEmail(String primaryEmail) {
        this.primaryEmail = primaryEmail;
    }

    public String getPrimaryContact() {
        return primaryContact;
    }

    public void setPrimaryContact(String primaryContact) {
        this.primaryContact = primaryContact;
    }

    // [Concept] toString() overridden: decides what is printed when we print this object (instead of ClassName@hashcode)
    @Override
    public String toString() {
        return "Contact{" +
                "id=" + id +
                ", primaryEmail='" + primaryEmail + '\'' +
                ", primaryContact='" + primaryContact + '\'' +
                '}';
    }
}
