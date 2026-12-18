package com.dao.test;

import com.dao.LearnerDao;
import com.dao.impl.LearnerDaoImpl;
import com.dto.CourseDto;
import com.utility.CourseSortUtility;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/*
 * My tests for MY new features. Pure JUnit: no Mockito and no database.
 * - updateProfile(): the validation in LearnerDaoImpl returns false BEFORE calling the repository,
 *   so these tests never open a DB connection. (We do not test the valid path, because that one updates the DB.)
 * - CourseSortUtility.compare(): plain Java logic, no DB at all.
 */
public class LearnerDaoValidationTest {
    LearnerDao learnerDao;           // the interface type (polymorphism), same as the trainer's tests
    CourseSortUtility courseSortUtility;

    @BeforeEach  // before each test case: JUnit runs this method before EVERY @Test, so each test gets fresh objects
    public void init(){
        learnerDao = new LearnerDaoImpl();
        courseSortUtility = new CourseSortUtility();
    }

    // test methods are always void
    @Test  // @Test marks this method as a test case; JUnit finds and runs it automatically
    public void updateProfileValidation(){
        // UC 1: blank name -> validation fails, returns false (DB is never called)
        // [Concept] Assertions.assertFalse(x): test passes only if x is false
        Assertions.assertFalse(learnerDao.updateProfile("harry", "", "9999999999", "harry@gmail.com"));
        // name with only spaces is also blank (isBlank() is true for "   ")
        Assertions.assertFalse(learnerDao.updateProfile("harry", "   ", "9999999999", "harry@gmail.com"));

        // UC 2: blank phone -> validation fails, returns false
        Assertions.assertFalse(learnerDao.updateProfile("harry", "Harry Potter", "", "harry@gmail.com"));

        // UC 3: email without @ -> validation fails, returns false
        Assertions.assertFalse(learnerDao.updateProfile("harry", "Harry Potter", "9999999999", "harrygmail.com"));

        // UC 4 (valid data) is NOT tested here: it would really update the DB.
    }

    @Test
    public void compareCourseByFee(){
        CourseDto dto1 = new CourseDto(1,"course 1", 1000, "instructor 1", "department 1");
        CourseDto dto2 = new CourseDto(3,"course 2", 9000, "instructor 2", "department 2");
        CourseDto dto3 = new CourseDto(2,"course 3", 1000, "instructor 1", "department 1");

        // UC 1: first fee is lower (1000 < 9000) -> negative number (keep the order)
        // [Concept] Assertions.assertTrue(x): test passes only if x is true
        Assertions.assertTrue(courseSortUtility.compare(dto1, dto2) < 0);

        // UC 2: first fee is higher (9000 > 1000) -> positive number (swap them)
        Assertions.assertTrue(courseSortUtility.compare(dto2, dto1) > 0);

        // UC 3: both fees are equal (1000 == 1000) -> 0
        Assertions.assertEquals(0, courseSortUtility.compare(dto1, dto3));
    }

    @AfterEach // after each test case: JUnit runs this after EVERY @Test, to clean up
    public void destroy(){
        // making null makes object eligible for garbage collector
        learnerDao = null;
        courseSortUtility = null;
    }
}
