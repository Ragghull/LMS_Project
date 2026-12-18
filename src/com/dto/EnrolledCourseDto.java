package com.dto;

import java.time.LocalDate;

// DTO (Data Transfer Object) for learner option 1 "see my enrolled courses".
// A record is an immutable class: Java auto-generates constructor, getters (courseId(), courseName() ...),
// equals(), hashCode() and toString() for us, so we don't write them by hand.
// [Concept] DTO (Data Transfer Object): carries exactly the columns a screen needs from the DB to the controller.
public record EnrolledCourseDto(
        int courseId,           // id of the course from course table
        String courseName,      // name of the course from course table
        LocalDate dateOfEnroll, // date_of_enroll from learner_course (converted from sql Date to LocalDate)
        double amountPaid,      // amount_paid from learner_course (fee after discount)
        String coupon,          // coupon used, "None" if no coupon (COALESCE in SQL)
        int discount            // discount % applied, 0 if no coupon (COALESCE in SQL)
) {
}
