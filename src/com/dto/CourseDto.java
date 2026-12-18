package com.dto;

// [Concept] record (Java 16+): a short immutable data class. Java auto-creates the constructor,
// getters (e.g. name(), not getName()), equals(), hashCode() and toString(). Fields are final (cannot change).
// [Concept] DTO (Data Transfer Object): carries exactly the columns a screen needs from the DB to the controller.
public record CourseDto(
        int courseId,
        String courseName,
        double fee,
        String instructorName,
        String departmentName
) { }