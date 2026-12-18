package com.dao;

import com.dto.CourseDto;
import com.dto.CourseInstructorStatDto;
import com.dto.EnrolledCourseDto;

import java.util.List;
import java.util.Map;

// [Concept] Interface: a contract. It lists WHAT methods exist (no body).
// The DaoImpl class 'implements' it and writes HOW they work. Controllers use only this interface (loose coupling).
public interface LearnerDao {
    // V1: group courses by instructor using Java streams (returns a Map)
    Map<String, List<CourseDto>> viewCoursesByInstructorV1();
    // V2: count courses per instructor using SQL GROUP BY (returns a List of DTOs)
    List<CourseInstructorStatDto> viewCoursesByInstructorV2();

    // Learner option 1: list of courses the logged-in learner has enrolled in
    List<EnrolledCourseDto> getMyCourses(String username);

    // Learner option 2: enroll the logged-in learner in a course, returns the amount paid after coupon discount
    double enroll(String username, int courseId, String coupon);

    // Learner option 5: update name, phone and email of the logged-in learner, returns true if updated
    boolean updateProfile(String username, String name, String phone, String email);
}
