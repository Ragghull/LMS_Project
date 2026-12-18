package com.repository;

import com.dto.CourseDto;
import com.dto.CourseInstructorStatDto;
import com.dto.InstructorDto;
import com.dto.LearnerDto;
import com.model.Contact;
import com.model.Instructor;
import com.model.User;
import com.utility.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// [Concept] Repository layer: the ONLY layer that writes SQL and uses JDBC.
// Upper layers (DAO, controller) never see SQL, they just get Java objects / lists back.
public class AdminRepository {

    public List<CourseDto> getCourseInfo() {
        List<CourseDto> list = new ArrayList<>();
        // [Concept] try-with-resources: try(Connection con = ...) closes the connection AUTOMATICALLY at the end,
        // even if an exception happens (no need to call con.close() ourselves).
        try(Connection con = DBConnection.dbConnect()){
            // [Concept] JOIN: combines rows of two tables where the ON condition matches (foreign key = primary key)
            // [Concept] Text block (""" ... """): lets us write multi-line SQL neatly, without + and \n
            String sql = """
                    select c.id as course_id,
                    c.name as course_name,
                    c.fee,
                    i.name as instructor_name,
                    d.name as department_name
                    from course c
                    JOIN instructor i ON c.instructor_id = i.id
                    JOIN department d ON c.department_id = d.id
                    """;

            // [Concept] PreparedStatement: sends the SQL to MySQL; ? placeholders (if any) are filled with setXxx()
            PreparedStatement stmt = con.prepareStatement(sql);
            // [Concept] executeQuery(): used for SELECT, returns a ResultSet = the table of rows that came back
            ResultSet rst = stmt.executeQuery();
            // [Concept] rst.next(): moves the cursor to the next row; returns false when there are no more rows
            while(rst.next()){
                CourseDto dto = new CourseDto(
                        // [Concept] rst.getInt / getString / getDouble("column"): read one column value from the current row
                        rst.getInt("course_id"),
                        rst.getString("course_name"),
                        rst.getDouble("fee"),
                        rst.getString("instructor_name"),
                        rst.getString("department_name")
                );
                // [Concept] each DB row becomes ONE DTO object, added to the list
                list.add(dto);
            }
        }
        catch(SQLException e){
            System.out.println("Operation denied");
            // e.printStackTrace();
        }
        return list;
    }

    public List<LearnerDto> getLearnerInfo() {
        List<LearnerDto> list = new ArrayList<>();

        try(Connection con = DBConnection.dbConnect()){
            // [Concept] LEFT JOIN: keeps ALL learners, even those without user/contact/address (missing parts come back as NULL)
            // [Concept] COALESCE(a.city, 'Not Provided'): if city is NULL, show 'Not Provided' instead
            String sql= """
                    select l.id as id,
                    l.name as name,
                    u.username as username,
                    c.main_email as email,
                    coalesce(a.city , 'Not Provided') as city
                    from learner l
                    LEFT JOIN user u ON l.user_id = u.id
                    LEFT JOIN contact c ON l.contact_id = c.id
                    LEFT JOIN address a ON l.address_id = a.id;
                    """;
            // (trainer's code) prepareCall also works for a normal SELECT; prepareStatement is the usual choice
            PreparedStatement stmt = con.prepareCall(sql);
            ResultSet rst =  stmt.executeQuery();
            while(rst.next()){
                LearnerDto dto = new LearnerDto(
                        rst.getInt("id"),
                        rst.getString("name"),
                        rst.getString("username"),
                        rst.getString("email"),
                        rst.getString("city")
                );
                list.add(dto);
            }
        }
        catch(SQLException e){
            System.out.println("Operation denied");
            e.printStackTrace();

        }
        return list;
    }

    // Learner option 4 (trainer's code): number of courses per instructor using SQL GROUP BY
    // [Concept] GROUP BY i.name: makes one group per instructor; COUNT(c.id) counts the course rows in each group
    public List<CourseInstructorStatDto> getCourseInstructorStat()  {
        List<CourseInstructorStatDto> list = new ArrayList<>();

        try(Connection con = DBConnection.dbConnect()) {
            String sql = """
                    select i.name, count(c.id) as num_of_courses
                    from course c
                    JOIN instructor i ON c.instructor_id = i.id
                    group by i.name
                    """;
            PreparedStatement stmt = con.prepareStatement(sql);
            ResultSet rst =  stmt.executeQuery();
            while(rst.next()){
                CourseInstructorStatDto dto = new CourseInstructorStatDto(
                        rst.getString("name"),
                        rst.getInt("num_of_courses")
                );
                list.add(dto);
            }

        }
        // [Concept] catch(Exception e): catches ANY exception (Exception is the parent of SQLException and others)
        catch(Exception e){
            e.printStackTrace();
            System.out.println(e.getMessage());
        }
        return list;
    }

    /*
     * Feature : View instructor info
     * Menu    : Admin option 4
     * Flow    : AuthController (case 4) -> AdminController.getInstructorInfo() -> AdminDao.getInstructorInfo()
     *           -> AdminDaoImpl -> AdminRepository.getInstructorInfo() -> SELECT with LEFT JOIN
     */
    public List<InstructorDto> getInstructorInfo() {
        List<InstructorDto> list = new ArrayList<>();

        try(Connection con = DBConnection.dbConnect()){
            // LEFT JOIN (not JOIN): old instructors have NULL user_id / contact_id.
            // A normal JOIN would drop those rows; LEFT JOIN keeps ALL instructors and gives NULL for missing user/contact.
            // COALESCE replaces those NULLs with readable text.
            String sql = """
                    select i.id as id,
                    i.name as name,
                    i.salary as salary,
                    COALESCE(u.username, 'No login') as username,
                    COALESCE(c.main_email, 'Not Provided') as email
                    from instructor i
                    LEFT JOIN user u ON i.user_id = u.id
                    LEFT JOIN contact c ON i.contact_id = c.id
                    """;
            PreparedStatement stmt = con.prepareStatement(sql);
            ResultSet rst = stmt.executeQuery(); // SELECT -> executeQuery -> ResultSet
            while(rst.next()){                  // one loop per instructor row
                InstructorDto dto = new InstructorDto(
                        rst.getInt("id"),
                        rst.getString("name"),
                        rst.getDouble("salary"),
                        rst.getString("username"),
                        rst.getString("email")
                );
                list.add(dto);
            }
        }
        catch(SQLException e){
            System.out.println("Operation denied");
        }
        return list;
    }

    /*
     * Feature : Onboard instructor
     * Menu    : Admin option 1
     * Flow    : AuthController (case 1) -> AdminController.instructorSignUp() -> AdminDao.onboardInstructor(instructor)
     *           -> AdminDaoImpl -> AdminRepository.onboardInstructor(instructor)
     *           -> TRANSACTION: INSERT user -> INSERT contact -> INSERT instructor -> commit
     */
    public boolean onboardInstructor(Instructor instructor) {
        try(Connection con = DBConnection.dbConnect()){
            try {
                // Step 0. autocommit off: the 3 inserts become ONE transaction (all succeed or none are saved)
                con.setAutoCommit(false);

                // Step 1. insert user and read its id given by DB
                String sql = "insert into user(username, password, role, is_active) " +
                        "values (?, ?, ?, ?)";
                // RETURN_GENERATED_KEYS: ask JDBC to give back the AUTO_INCREMENT id that MySQL created
                PreparedStatement pstmt = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
                User user = instructor.getUser();
                pstmt.setString(1, user.getUsername());
                pstmt.setString(2, user.getPassword());
                pstmt.setString(3, user.getRole().toString()); // "INSTRUCTOR"
                pstmt.setBoolean(4, user.isActive());
                pstmt.executeUpdate();                        // executeUpdate is used for INSERT/UPDATE/DELETE
                ResultSet rst = pstmt.getGeneratedKeys();     // ResultSet holding the new id
                rst.next();                                   // move to the first (only) row
                long userId = rst.getLong(1);                 // the new user.id

                // Step 2. insert contact and read its id given by DB
                sql = "insert into contact(primary_contact, main_email) " +
                        "values (?, ?)";
                pstmt = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
                Contact contact = instructor.getContact();
                pstmt.setString(1, contact.getPrimaryContact());
                pstmt.setString(2, contact.getPrimaryEmail());
                pstmt.executeUpdate();
                rst = pstmt.getGeneratedKeys();
                rst.next();
                long contactId = rst.getLong(1);              // the new contact.id

                // Step 3. insert instructor using the ids of user and contact (foreign keys)
                sql = "insert into instructor(name, salary, user_id, contact_id) " +
                        "values (?, ?, ?, ?)";
                pstmt = con.prepareStatement(sql);
                pstmt.setString(1, instructor.getName());
                pstmt.setDouble(2, instructor.getSalary());
                pstmt.setLong(3, userId);
                pstmt.setLong(4, contactId);
                pstmt.executeUpdate();

                con.commit();   // all 3 inserts worked -> save them permanently
                return true;
            }
            catch(SQLException e){
                // rollback: if any insert fails (e.g. duplicate username), undo the earlier inserts,
                // so we never keep a user or contact without its instructor
                con.rollback();
                IO.println("Onboarding failed: " + e.getMessage());
                return false;
            }
        }
        catch(SQLException e){
            IO.println("Operation denied " + e.getMessage()); // problem with the connection / rollback itself
            return false;
        }
    }

    /*
     * Feature : Delete a learner
     * Menu    : Admin option 7
     * Flow    : AuthController (case 7) -> AdminController.deleteLearner() -> AdminDao.deleteLearner(learnerId)
     *           -> AdminDaoImpl -> AdminRepository.deleteLearner(learnerId)
     *           -> TRANSACTION: SELECT ids -> DELETE learner_course -> DELETE learner -> DELETE contact -> DELETE user -> commit
     *
     * WHY THIS ORDER? Foreign keys: a child row points to a parent row.
     *   learner_course.learner_id -> learner.id      (learner_course is child of learner)
     *   learner.contact_id -> contact.id, learner.user_id -> user.id (learner is child of contact and user)
     * MySQL does not allow deleting a parent while a child still points to it,
     * so we delete children first: learner_course -> learner -> contact -> user.
     *
     * WHY A TRANSACTION? 4 deletes must happen together. If one fails in the middle,
     * rollback undoes the others, so we never end up with half a learner in the DB.
     */
    public boolean deleteLearner(int learnerId) {
        try(Connection con = DBConnection.dbConnect()){
            try {
                con.setAutoCommit(false); // start the transaction

                // (1) find the user_id and contact_id of this learner (we need them for steps 4 and 5)
                String sql = "select user_id, contact_id from learner where id = ?";
                PreparedStatement pstmt = con.prepareStatement(sql);
                pstmt.setInt(1, learnerId);
                ResultSet rst = pstmt.executeQuery();
                if (!rst.next()) {          // no row -> no learner with this id
                    con.rollback();         // nothing changed, just end the transaction cleanly
                    IO.println("Learner not found");
                    return false;
                }
                // getInt returns 0 if the column is NULL; "where id = 0" then simply deletes nothing
                int userId = rst.getInt("user_id");
                int contactId = rst.getInt("contact_id");

                // (2) delete child rows first: enrollments of this learner
                sql = "delete from learner_course where learner_id = ?";
                pstmt = con.prepareStatement(sql);
                pstmt.setInt(1, learnerId);
                pstmt.executeUpdate(); // returns rows deleted (can be 0 if learner had no enrollments - that's ok)

                // (3) delete the learner itself (now nothing points to it)
                sql = "delete from learner where id = ?";
                pstmt = con.prepareStatement(sql);
                pstmt.setInt(1, learnerId);
                pstmt.executeUpdate();

                // (4) delete the learner's contact (learner no longer points to it)
                sql = "delete from contact where id = ?";
                pstmt = con.prepareStatement(sql);
                pstmt.setInt(1, contactId);
                pstmt.executeUpdate();

                // (5) delete the learner's login user (learner no longer points to it)
                sql = "delete from user where id = ?";
                pstmt = con.prepareStatement(sql);
                pstmt.setInt(1, userId);
                pstmt.executeUpdate();

                con.commit(); // all deletes worked -> make them permanent
                return true;
            }
            catch(SQLException e){
                // rollback: if any delete fails, undo all deletes so DB stays consistent
                con.rollback();
                IO.println("Delete failed: " + e.getMessage());
                return false;
            }
        }
        catch(SQLException e){
            IO.println("Operation denied " + e.getMessage());
            return false;
        }
    }
}