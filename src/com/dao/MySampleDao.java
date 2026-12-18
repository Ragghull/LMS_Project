package com.dao;

import com.dto.CourseDto;
import com.enums.SortDirection;
import com.model.Student;

import java.util.List;

// [Concept] Sample interface made only to practise JUnit testing (not part of the LMS menus).
// [Concept] Interface: a contract. It lists WHAT methods exist (no body).
// The DaoImpl class 'implements' it and writes HOW they work. Controllers use only this interface (loose coupling).
public interface MySampleDao {
    int sum(int x,int y);

    String computeGrade(List<Double> list);

    List<String> getCityFromStudentList(List<Student> list);
    long countStudentsByCity(List<Student> list, String city);
    List<Student>  sortStudentByAge(List<Student> list, SortDirection direction);
}
