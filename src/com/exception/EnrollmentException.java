package com.exception;

// Custom exception for learner option 2 "enroll in a course".
// It extends RuntimeException (unchecked exception), same as InvalidCredentialsException,
// so the compiler does not force try-catch everywhere; we catch it only in the controller where we print the message.
public class EnrollmentException extends RuntimeException {
    public EnrollmentException(String message) {
        super(message); // pass the message to RuntimeException so that getMessage() returns it
    }
}
