package com.model;

// [Concept] Model / POJO class: a Java object that represents one row of the 'course_track' idea in the DB.
// [Concept] Encapsulation: fields are private, and are read/changed only through public getters and setters.
public class CourseTrack {
    private long id;
    // [Concept] HAS-A (composition): we keep a Course OBJECT here instead of a course_id number (object-oriented foreign key)
    private Course course;
    // [Concept] HAS-A (composition): we keep a Track OBJECT here instead of a track_id number (object-oriented foreign key)
    private Track track;

    // [Concept] No-argument (default) constructor: creates an empty object, then we fill it with setters
    public CourseTrack() {
    }

    // [Concept] Parameterized constructor: creates the object with all values at once.
    // [Concept] this.x = x: 'this' means the current object's field, the right side is the parameter
    public CourseTrack(long id, Course course, Track track) {
        this.id = id;
        this.course = course;
        this.track = track;
    }

    // [Concept] Getters return a field's value, setters change it (this is how other classes reach private fields)
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    public Track getTrack() {
        return track;
    }

    public void setTrack(Track track) {
        this.track = track;
    }

    // [Concept] toString() overridden: decides what is printed when we print this object (instead of ClassName@hashcode)
    @Override
    public String toString() {
        return "CourseTrack{" +
                "id=" + id +
                ", course=" + course +
                ", track=" + track +
                '}';
    }
}
