package com.dao;

import com.dto.CourseDto;
import com.dto.InstructorDto;
import com.dto.LearnerDto;
import com.model.Instructor;

import java.util.List;

// [Concept] Interface: a contract. It lists WHAT methods exist (no body).
// The DaoImpl class 'implements' it and writes HOW they work. Controllers use only this interface (loose coupling).
public interface AdminDao {
    List<CourseDto> getCourseInfo();

    List<LearnerDto> getLearnerInfo();

    List<CourseDto> getCourseInfoByDepartment();

    List<CourseDto> getCourseInfoWithSorting();

    // Admin option 4: list of all instructors with their login username and email
    List<InstructorDto> getInstructorInfo();

    // Admin option 1: save a new instructor (user + contact + instructor), returns true if saved
    boolean onboardInstructor(Instructor instructor);

    // Admin option 7: delete a learner and all its rows, returns true if deleted
    boolean deleteLearner(int learnerId);

    List<CourseDto> getCourseSortedbyFee();
}