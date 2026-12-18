package com.dao;

import com.dao.impl.LearnerDaoImpl;
import com.dto.CourseDto;
import com.repository.AdminRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.*;

// [Concept] @ExtendWith(MockitoExtension.class): switches Mockito ON for this class, so @Mock and @InjectMocks work
@ExtendWith(MockitoExtension.class)
public class LearnerDaoTest {

    // [Concept] @InjectMocks: the REAL object we are testing; Mockito puts the @Mock objects into its fields
    @InjectMocks
    LearnerDao learnerDao = new LearnerDaoImpl();

    // [Concept] @Mock: a FAKE object. Its methods don't touch the DB; they return what we set with when(...).thenReturn(...) (default: empty list / 0 / null)
    @Mock
    AdminRepository adminRepository = new AdminRepository();

    // [Concept] @Test: marks a test case. JUnit finds it and runs it automatically (method must be void).
    @Test
    public void viewCoursesByInstructorV1(){
        Map<String, List<CourseDto>> testMap = new HashMap<>();

        CourseDto dto1 = new CourseDto(1,"course 1", 1000, "instructor 1", "department 1");
        CourseDto dto2 = new CourseDto(3,"course 2", 9000, "instructor 2", "department 2");
        CourseDto dto3 = new CourseDto(2,"course 3", 5000, "instructor 1", "department 1");

        // expected result: what groupingBy SHOULD build from the 3 fake courses
        testMap.put("instructor 1", Arrays.asList(dto1,dto3));
        testMap.put("instructor 2", List.of(dto2));

        // [Concept] when(...).thenReturn(...): 'stubbing' - when this method is called on the fake, give back this data
        when(adminRepository.getCourseInfo()).thenReturn(Arrays.asList(dto1,dto2,dto3));

        // [Concept] Assertions.assertEquals(expected, actual): test passes only if both are equal
        Assertions.assertEquals(testMap , learnerDao.viewCoursesByInstructorV1());

        // [Concept] verify(mock, times(1)): checks the fake method was called exactly ONE time
        verify(adminRepository, times(1)).getCourseInfo();
    }
}
