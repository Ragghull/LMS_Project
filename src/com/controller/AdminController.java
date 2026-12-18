package com.controller;

import com.dao.AdminDao;
import com.dao.impl.AdminDaoImpl;
import com.dto.CourseDto;
import com.dto.InstructorDto;
import com.dto.LearnerDto;
import com.enums.Role;
import com.model.Contact;
import com.model.Instructor;
import com.model.User;

import java.util.List;
import java.util.Scanner;
import java.util.stream.Stream;

// [Concept] Controller for the ADMIN menu. It reads input and calls AdminDao; the admin loop itself is in AuthController.
public class AdminController {

    Scanner sc = new Scanner(System.in);
    // [Concept] Interface reference -> implementation object (polymorphism)
    AdminDao adminDao = new AdminDaoImpl();

    public void displayMenu(){
        IO.println("----------ADMIN------------");
        IO.println("1 to onboard instructor"); // done
        IO.println("2 to view course info"); // done
        IO.println("3 to view learner info"); // done
        IO.println("4 to view instructor info"); // done
        IO.println("5 to view course info for specific department"); // done
        IO.println("6 to view course info with sorting options");
        IO.println("7 to delete a learner"); // new option
        IO.println("8 to view courses sorted by fee");
        IO.println("0 to Exit"); //done
        IO.println("---------------------------");
    }

    /*
     * Feature : Onboard instructor
     * Menu    : Admin option 1
     * Flow    : AuthController (case 1) -> AdminController.instructorSignUp() -> AdminDao.onboardInstructor(instructor)
     *           -> AdminDaoImpl -> AdminRepository.onboardInstructor(instructor)
     *           -> INSERT user, INSERT contact, INSERT instructor (one transaction)
     */
    public void instructorSignUp() {
        // We use sc.nextLine() (and parse it for numbers) instead of nextInt()/nextDouble(),
        // to avoid the leftover-newline bug where the next nextLine() returns "" immediately.
        IO.println("Enter instructor name: ");
        String name = sc.nextLine().trim();
        IO.println("Enter username: ");
        String username = sc.nextLine().trim();
        IO.println("Enter password: ");
        String password = sc.nextLine().trim();
        IO.println("Enter primary contact: ");
        String phone = sc.nextLine().trim();
        IO.println("Enter main email: ");
        String email = sc.nextLine().trim();
        IO.println("Enter salary: ");
        double salary = Double.parseDouble(sc.nextLine().trim()); // text -> double, e.g. "50000" -> 50000.0

        // prepare model objects (same way AuthController.signUp() does for Learner) and give them to dao
        User user = new User(username, password, Role.INSTRUCTOR, true); // role INSTRUCTOR, active = true
        Contact contact = new Contact();
        contact.setPrimaryContact(phone);
        contact.setPrimaryEmail(email);

        Instructor instructor = new Instructor();
        instructor.setName(name);
        instructor.setSalary(salary);
        instructor.setUser(user);       // instructor HAS-A user (object reference instead of user_id)
        instructor.setContact(contact); // instructor HAS-A contact

        boolean isSaved = adminDao.onboardInstructor(instructor);
        if (isSaved) {
            IO.println("Instructor onboarded successfully");
        } else {
            IO.println("Instructor onboarding failed");
        }
    }

    /*
     * Feature : View instructor info
     * Menu    : Admin option 4
     * Flow    : AuthController (case 4) -> AdminController.getInstructorInfo() -> AdminDao -> AdminDaoImpl
     *           -> AdminRepository.getInstructorInfo() -> SELECT instructor LEFT JOIN user LEFT JOIN contact
     */
    public List<InstructorDto> getInstructorInfo() {
        return adminDao.getInstructorInfo();
    }

    /*
     * Feature : Delete a learner
     * Menu    : Admin option 7
     * Flow    : AuthController (case 7) -> AdminController.deleteLearner() -> AdminDao.deleteLearner(learnerId)
     *           -> AdminDaoImpl -> AdminRepository.deleteLearner(learnerId) -> 4 DELETEs in one transaction
     */
    public void deleteLearner() {
        IO.println("Enter learner id to delete: ");
        // read the whole line and convert to int, instead of nextInt(), to avoid the leftover-newline bug
        int learnerId = Integer.parseInt(sc.nextLine().trim());
        boolean isDeleted = adminDao.deleteLearner(learnerId);
        if (isDeleted) {
            IO.println("Learner deleted");
        } else {
            IO.println("Learner not found / delete failed");
        }
    }

    public List<CourseDto> getCoursesSortedByFee() {
        return adminDao.getCourseSortedbyFee();
    }

    // [Concept] List<CourseDto>: a generic List that can hold ONLY CourseDto objects (type safety, no casting)
    public List<CourseDto> getCoursesInfo() {
        return adminDao.getCourseInfo();
    }

    public List<LearnerDto> getLearnerInfo() {
        return adminDao.getLearnerInfo();
    }

    public List<CourseDto> getCourseInfoByDepartment() {
        return adminDao.getCourseInfoByDepartment();


    }

    public List<CourseDto> getCourseInfoWithSorting() {
        return adminDao.getCourseInfoWithSorting();
    }
}