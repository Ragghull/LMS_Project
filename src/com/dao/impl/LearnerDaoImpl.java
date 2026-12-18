package com.dao.impl;

import com.dao.LearnerDao;
import com.dto.CourseDto;
import com.dto.CourseInstructorStatDto;
import com.dto.EnrolledCourseDto;
import com.repository.AdminRepository;
import com.repository.LearnerRepository;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// [Concept] implements: this class promises to write the body of EVERY method in the interface.
// DaoImpl = business-logic (service) layer: validations / stream logic here, SQL stays in the repository.
public class LearnerDaoImpl implements LearnerDao {
    AdminRepository adminRepository = new AdminRepository();
    LearnerRepository learnerRepository = new LearnerRepository(); // new: repository for learner features (options 1, 2, 5)

    // [Concept] @Override: tells the compiler 'this method comes from the interface'; a typo in the name becomes a compile error.
    @Override
    public Map<String, List<CourseDto>> viewCoursesByInstructorV1() { // group by using streams
        List<CourseDto> listCourses = adminRepository.getCourseInfo();

        return listCourses.stream()
                // [Concept] Collectors.groupingBy: puts the courses into groups, one group per instructor name -> Map<name, List<course>>
                .collect(Collectors.groupingBy(CourseDto::instructorName));
    }

    @Override
    public List<CourseInstructorStatDto> viewCoursesByInstructorV2() { // group by using SQL
        List<CourseInstructorStatDto> list =  adminRepository.getCourseInstructorStat();
        return list;
    }
    // do one group by using sql

    /*
     * Feature : See my enrolled courses
     * Menu    : Learner option 1
     * Flow    : LearnerController -> LearnerDao -> LearnerDaoImpl -> LearnerRepository.getMyCourses -> SELECT JOIN
     */
    @Override
    public List<EnrolledCourseDto> getMyCourses(String username) {
        return learnerRepository.getMyCourses(username); // no business logic needed, just pass to repository
    }

    // call enroll proc
    /*
     * Feature : Enroll in a course
     * Menu    : Learner option 2
     * Flow    : LearnerController -> LearnerDao -> LearnerDaoImpl -> LearnerRepository.enroll -> CALL enroll(?,?,?,?)
     */
    @Override
    public double enroll(String username, int courseId, String coupon) {
        // validation (learner exists, course exists, not already enrolled) is done inside the stored procedure,
        // and any failure comes back as EnrollmentException, which the controller catches
        return learnerRepository.enroll(username, courseId, coupon);
    }

    /*
     * Feature : Update my profile
     * Menu    : Learner option 5
     * Flow    : LearnerController -> LearnerDao -> LearnerDaoImpl (validation here) -> LearnerRepository.updateProfile -> UPDATE JOIN
     */
    @Override
    public boolean updateProfile(String username, String name, String phone, String email) {
        // Business-logic layer: check the data BEFORE going to the DB, so we never save bad data.
        if (name.isBlank()) {                 // isBlank() is true for "" or only spaces
            IO.println("Name cannot be empty");
            return false;
        }
        if (phone.isBlank()) {
            IO.println("Phone cannot be empty");
            return false;
        }
        if (!email.contains("@")) {           // a simple email check: it must have '@'
            IO.println("Invalid email, it must contain @");
            return false;
        }
        // data is valid -> ask the repository to update the DB
        return learnerRepository.updateProfile(username, name, phone, email);
    }
}
