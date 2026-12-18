package com.exception;

// [Concept] Custom exception: our own exception class with a clear name for one kind of problem.
// [Concept] extends RuntimeException = UNCHECKED exception: the compiler does not force try-catch,
// we catch it only where we want to show the message.
public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException(String message) {
        // [Concept] super(message): calls the parent (RuntimeException) constructor, so getMessage() returns this text
        super(message);
    }
}