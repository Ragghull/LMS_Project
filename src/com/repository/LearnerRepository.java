package com.repository;

import com.dto.EnrolledCourseDto;
import com.exception.EnrollmentException;
import com.utility.DBConnection;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

// [Concept] Repository layer: the ONLY layer that writes SQL and uses JDBC.
// Upper layers (DAO, controller) never see SQL, they just get Java objects / lists back.
public class LearnerRepository {

    /*
     * Feature : See my enrolled courses
     * Menu    : Learner option 1
     * Flow    : LearnerController.process(username) -> LearnerDao.getMyCourses(username)
     *           -> LearnerDaoImpl -> LearnerRepository.getMyCourses(username) -> SELECT with JOINs
     */
    public List<EnrolledCourseDto> getMyCourses(String username) {
        List<EnrolledCourseDto> list = new ArrayList<>(); // empty list, we fill it row by row from the DB

        // try-with-resources: connection is closed automatically at the end of try
        // [Concept] try-with-resources: try(Connection con = ...) closes the connection AUTOMATICALLY at the end,
        // even if an exception happens (no need to call con.close() ourselves).
        try (Connection con = DBConnection.dbConnect()) {
            // learner_course has learner_id, learner has user_id, user has username -> so we JOIN to reach username.
            // We also JOIN course to get the course name.
            // COALESCE(x, y) returns y when x is NULL, so we show 'None' / 0 instead of null for no-coupon rows.
            // [Concept] Text block (""" ... """): multi-line SQL string
            String sql = """
                    select c.id as course_id,
                    c.name as course_name,
                    lc.date_of_enroll,
                    lc.amount_paid,
                    COALESCE(lc.coupon, 'None') as coupon,
                    COALESCE(lc.discount, 0) as discount
                    from learner_course lc
                    JOIN learner l ON lc.learner_id = l.id
                    JOIN user u ON l.user_id = u.id
                    JOIN course c ON lc.course_id = c.id
                    WHERE u.username = ?
                    """;
            PreparedStatement stmt = con.prepareStatement(sql); // PreparedStatement pre-compiles SQL and prevents SQL injection
            stmt.setString(1, username);                       // fill the 1st ? with the logged-in username
            ResultSet rst = stmt.executeQuery();               // executeQuery is used for SELECT, it returns a ResultSet (rows)
            while (rst.next()) {                               // rst.next() moves to the next row, returns false when no rows left
                EnrolledCourseDto dto = new EnrolledCourseDto(
                        rst.getInt("course_id"),
                        rst.getString("course_name"),
                        rst.getDate("date_of_enroll").toLocalDate(), // java.sql.Date -> java.time.LocalDate
                        rst.getDouble("amount_paid"),
                        rst.getString("coupon"),
                        rst.getInt("discount")
                );
                list.add(dto); // add each row (as a DTO) to the list
            }
        // [Concept] SQLException: thrown by JDBC when anything goes wrong with the DB (bad SQL, no connection, constraint error)
        } catch (SQLException e) {
            IO.println("Operation denied " + e.getMessage()); // DB problem: print it, and return whatever we have (empty list)
        }
        return list;
    }

    /*
     * Feature : Enroll in a course
     * Menu    : Learner option 2
     * Flow    : LearnerController.process(username) -> LearnerDao.enroll(username, courseId, coupon)
     *           -> LearnerDaoImpl -> LearnerRepository.enroll(...) -> stored procedure enroll(?,?,?,?)
     */
    public double enroll(String username, int courseId, String coupon) {
        try (Connection con = DBConnection.dbConnect()) {
            // {CALL proc(...)} is the JDBC syntax to call a stored procedure. 4 ? = 3 IN params + 1 OUT param.
            String sql = "{CALL enroll(?,?,?,?)}";
            CallableStatement cs = con.prepareCall(sql); // CallableStatement is used to call stored procedures
            cs.setString(1, username);                   // IN p_username
            cs.setInt(2, courseId);                      // IN p_course_id
            cs.setString(3, coupon);                     // IN p_coupon (null when learner has no coupon)
            cs.registerOutParameter(4, Types.DOUBLE);    // OUT p_amount_paid: tell JDBC the 4th param comes back as DOUBLE
            cs.execute();                                // run the procedure (it validates, calculates discount and inserts)
            return cs.getDouble(4);                      // read the OUT value: final amount paid after discount
        } catch (SQLException e) {
            // The procedure uses SIGNAL SQLSTATE '45000' for 'Learner not found', 'Course not found',
            // 'Already enrolled in this course'. JDBC turns that into SQLException; we wrap its message in our custom exception.
            throw new EnrollmentException(e.getMessage());
        }
    }

    /*
     * Feature : Update my profile
     * Menu    : Learner option 5
     * Flow    : LearnerController.process(username) -> LearnerDao.updateProfile(username, name, phone, email)
     *           -> LearnerDaoImpl (validation) -> LearnerRepository.updateProfile(...) -> UPDATE with JOINs
     */
    public boolean updateProfile(String username, String name, String phone, String email) {
        try (Connection con = DBConnection.dbConnect()) {
            // MySQL allows UPDATE with JOIN: one statement updates the learner table (name)
            // and the contact table (phone, email) for the learner whose user has this username.
            String sql = """
                    UPDATE learner l
                    JOIN user u ON l.user_id = u.id
                    JOIN contact c ON l.contact_id = c.id
                    SET l.name = ?, c.primary_contact = ?, c.main_email = ?
                    WHERE u.username = ?
                    """;
            PreparedStatement pstmt = con.prepareStatement(sql);
            pstmt.setString(1, name);     // new name  -> learner.name
            pstmt.setString(2, phone);    // new phone -> contact.primary_contact
            pstmt.setString(3, email);    // new email -> contact.main_email
            pstmt.setString(4, username); // which learner: the logged-in user
            // executeUpdate is used for INSERT/UPDATE/DELETE, it returns number of rows affected.
            // > 0 means at least one row was updated, so the update worked.
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            IO.println("Operation denied " + e.getMessage());
            return false;
        }
    }
}
