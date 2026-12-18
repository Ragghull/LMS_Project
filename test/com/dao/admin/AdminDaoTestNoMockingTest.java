package com.dao.admin;

import com.dao.AdminDao;
import com.dao.impl.AdminDaoImpl;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

// [Concept] Test WITHOUT mocking: calls the REAL repository and the REAL database.
// EXPECTED TO FAIL now: it expects 6 courses but the DB has 7. When DB data changes, the test breaks -> that's why we mock.
public class AdminDaoTestNoMockingTest {

    AdminDao adminDao = new AdminDaoImpl();

    // [Concept] @Test: marks a test case. JUnit finds it and runs it automatically (method must be void).
    @Test
    public void getCourseInfo(){
        Assertions.assertEquals( 6 , adminDao.getCourseInfo().size());
    }
}