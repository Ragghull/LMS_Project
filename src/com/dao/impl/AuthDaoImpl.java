package com.dao.impl;

import com.dao.AuthDao;
import com.enums.Role;
import com.exception.InvalidCredentialsException;
import com.model.Learner;
import com.repository.AuthRepository;
import com.utility.DBConnection;

import java.sql.Connection;
import java.sql.SQLException;

// [Concept] implements: this class promises to write the body of EVERY method in the interface.
// DaoImpl = business-logic (service) layer: validations / stream logic here, SQL stays in the repository.
public class AuthDaoImpl implements AuthDao {

    // [Concept] HAS-A: the DaoImpl uses a repository object to reach the database
    AuthRepository authRepository = new AuthRepository();

    // [Concept] @Override: tells the compiler 'this method comes from the interface'; a typo in the name becomes a compile error.
    @Override
    public Role login(String username, String password) throws InvalidCredentialsException {
        Role role = authRepository.login(username, password);
        return role;
    }

    @Override
    public void signUp(Learner learner) {
        try {
            // [Concept] checked exception: signUp() declares 'throws SQLException', so the compiler FORCES us to catch it here
            authRepository.signUp(learner);
        } catch (SQLException e) {
            IO.println("Problem in signing up, contact admin");
        }

    }


}