package com.dao.admin;

import com.dao.AdminDao;
import com.dao.impl.AdminDaoImpl;
import com.dto.CourseDto;
import com.repository.AdminRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;

// [Concept] @ExtendWith(MockitoExtension.class): switches Mockito ON for this class, so @Mock and @InjectMocks work
@ExtendWith(MockitoExtension.class) // this loads mockito
public class AdminDaoWithMockingTest {


    // [Concept] @InjectMocks: the REAL object we are testing; Mockito puts the @Mock objects into its fields
    @InjectMocks
    AdminDao adminDao = new AdminDaoImpl();
    // [Concept] @Mock: a FAKE object. Its methods don't touch the DB; they return what we set with when(...).thenReturn(...) (default: empty list / 0 / null)
    @Mock
    AdminRepository adminRepository = new AdminRepository();

    // [Concept] @Test: marks a test case. JUnit finds it and runs it automatically (method must be void).
    @Test
    public void getCourseInfo(){
        CourseDto dto1 = new CourseDto(1,"course 1", 1000, "instructor 1", "department 1");
        CourseDto dto2 = new CourseDto(3,"course 2", 9000, "instructor 2", "department 2");
        CourseDto dto3 = new CourseDto(2,"course 3", 5000, "instructor 1", "department 1");

        List<CourseDto> testList = Arrays.asList(dto1,dto2,dto3);

        // [Concept] when(...).thenReturn(...): 'stubbing' - when this method is called on the fake, give back this data
        when(adminRepository.getCourseInfo()).thenReturn(testList);

        Assertions.assertEquals( 3 , adminDao.getCourseInfo().size());

        // [Concept] verify(mock, times(1)): checks the fake method was called exactly ONE time
        verify(adminRepository, times(1)).getCourseInfo();
    }
}