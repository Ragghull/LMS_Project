package com.model;

import java.time.LocalDate;

// [Concept] Model / POJO class: a Java object that represents one row of the 'learner_course' idea in the DB.
// [Concept] Encapsulation: fields are private, and are read/changed only through public getters and setters.
public class LearnerCourse { // Enroll
    // [Concept] HAS-A (composition): we keep a Learner OBJECT here instead of a learner_id number (object-oriented foreign key)
    private Learner learner;
    // [Concept] HAS-A (composition): we keep a Course OBJECT here instead of a course_id number (object-oriented foreign key)
    private Course course;
    private LocalDate dateOfEnroll;
    private double amountPaid;
    private String coupon;
    private int discount;

    // [Concept] No-argument (default) constructor: creates an empty object, then we fill it with setters
    public LearnerCourse() {
    }

    // [Concept] Parameterized constructor: creates the object with all values at once.
    // [Concept] this.x = x: 'this' means the current object's field, the right side is the parameter
    public LearnerCourse(Learner learner, LocalDate dateOfEnroll, Course course, double amountPaid, String coupon, int discount) {
        this.learner = learner;
        this.dateOfEnroll = dateOfEnroll;
        this.course = course;
        this.amountPaid = amountPaid;
        this.coupon = coupon;
        this.discount = discount;
    }

    // [Concept] Getters return a field's value, setters change it (this is how other classes reach private fields)
    public Learner getLearner() {
        return learner;
    }

    public void setLearner(Learner learner) {
        this.learner = learner;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    public double getAmountPaid() {
        return amountPaid;
    }

    public void setAmountPaid(double amountPaid) {
        this.amountPaid = amountPaid;
    }

    public LocalDate getDateOfEnroll() {
        return dateOfEnroll;
    }

    public void setDateOfEnroll(LocalDate dateOfEnroll) {
        this.dateOfEnroll = dateOfEnroll;
    }

    public String getCoupon() {
        return coupon;
    }

    public void setCoupon(String coupon) {
        this.coupon = coupon;
    }

    public int getDiscount() {
        return discount;
    }

    public void setDiscount(int discount) {
        this.discount = discount;
    }

    // [Concept] toString() overridden: decides what is printed when we print this object (instead of ClassName@hashcode)
    @Override
    public String toString() {
        return "LearnerCourse{" +
                "learner=" + learner +
                ", course=" + course +
                ", dateOfEnroll=" + dateOfEnroll +
                ", amountPaid=" + amountPaid +
                ", coupon='" + coupon + '\'' +
                ", discount=" + discount +
                '}';
    }
}
