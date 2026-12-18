package com.dao;

import com.enums.Role;
import com.exception.InvalidCredentialsException;
import com.model.Learner;

// [Concept] Interface: a contract. It lists WHAT methods exist (no body).
// The DaoImpl class 'implements' it and writes HOW they work. Controllers use only this interface (loose coupling).
public interface AuthDao {
    // [Concept] throws: tells the caller this method can throw InvalidCredentialsException (wrong username/password)
    Role login(String username, String password) throws InvalidCredentialsException;
    // takes ONE Learner object (it already holds User and Contact inside)
    void signUp(Learner learner);
}
// if the method does not give you what u desire, just throw the exception

/*
 * Checked Exception
 * -- force try-catch instantly
 * -- make handling optional *************** RuntimeException
 * */