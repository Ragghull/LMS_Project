package com.enums;

// [Concept] enum: a fixed set of constants. A role can ONLY be LEARNER, INSTRUCTOR or ADMIN,
// so a typo like "ADMN" is caught at compile time (safer than plain Strings).
public enum Role {
    LEARNER, INSTRUCTOR, ADMIN
}