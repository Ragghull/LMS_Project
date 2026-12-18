package com.dto;

// DTO for admin option 4 "view instructor info".
// record = immutable data class; constructor, getters and toString() are generated automatically.
// [Concept] DTO (Data Transfer Object): carries exactly the columns a screen needs from the DB to the controller.
public record InstructorDto(
        int id,          // instructor.id
        String name,     // instructor.name
        double salary,   // instructor.salary
        String username, // user.username, or 'No login' when instructor has no user (COALESCE)
        String email     // contact.main_email, or 'Not Provided' when instructor has no contact (COALESCE)
) {
}
