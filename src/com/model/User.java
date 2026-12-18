package com.model;


import com.enums.Role;

// [Concept] Model / POJO class: a Java object that represents one row of the 'user' idea in the DB.
// [Concept] Encapsulation: fields are private, and are read/changed only through public getters and setters.
public class User {
    private long id;
    private String username;
    private String password;
    // [Concept] enum field: role can only be one of Role.LEARNER / INSTRUCTOR / ADMIN
    private Role role;
    // boolean: true = account can be used, false = disabled (is_active column)
    private boolean isActive;

    // [Concept] No-argument (default) constructor: creates an empty object, then we fill it with setters
    public User() {
    }

    // [Concept] Parameterized constructor: creates the object with all values at once.
    // [Concept] this.x = x: 'this' means the current object's field, the right side is the parameter
    public User(long id, String username, Role role, String password, boolean isActive) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.password = password;
        this.isActive = isActive;
    }

    // [Concept] Parameterized constructor: creates the object with all values at once.
    // [Concept] this.x = x: 'this' means the current object's field, the right side is the parameter
    public User(String username, String password, Role role, boolean isActive) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.isActive = isActive;
    }

    // [Concept] Getters return a field's value, setters change it (this is how other classes reach private fields)
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    // [Concept] toString() overridden: decides what is printed when we print this object (instead of ClassName@hashcode)
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", password='" + password + '\'' +
                ", role=" + role +
                ", isActive=" + isActive +
                '}';
    }
}