package com.model;

// [Concept] Model / POJO class: a Java object that represents one row of the 'review' idea in the DB.
// [Concept] Encapsulation: fields are private, and are read/changed only through public getters and setters.
public class Review {
    private long id;
    private double rating;
    private String reviewText;
    // [Concept] HAS-A (composition): we keep a Learner OBJECT here instead of a learner_id number (object-oriented foreign key)
    private Learner learner;
    // [Concept] HAS-A (composition): we keep a Course OBJECT here instead of a course_id number (object-oriented foreign key)
    private Course course;

    // [Concept] No-argument (default) constructor: creates an empty object, then we fill it with setters
    public Review() {
    }

    // [Concept] Parameterized constructor: creates the object with all values at once.
    // [Concept] this.x = x: 'this' means the current object's field, the right side is the parameter
    public Review(long id, double rating, String reviewText, Learner learner, Course course) {
        this.id = id;
        this.rating = rating;
        this.reviewText = reviewText;
        this.learner = learner;
        this.course = course;
    }

    // [Concept] Getters return a field's value, setters change it (this is how other classes reach private fields)
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public String getReviewText() {
        return reviewText;
    }

    public void setReviewText(String reviewText) {
        this.reviewText = reviewText;
    }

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

    // [Concept] toString() overridden: decides what is printed when we print this object (instead of ClassName@hashcode)
    @Override
    public String toString() {
        return "Review{" +
                "id=" + id +
                ", rating=" + rating +
                ", reviewText='" + reviewText + '\'' +
                ", learner=" + learner +
                ", course=" + course +
                '}';
    }
}
