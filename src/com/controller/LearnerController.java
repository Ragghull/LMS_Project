package com.controller;

import com.dao.LearnerDao;
import com.dao.impl.LearnerDaoImpl;
import com.dto.CourseDto;
import com.dto.CourseInstructorStatDto;
import com.dto.EnrolledCourseDto;
import com.exception.EnrollmentException;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

// [Concept] Controller for the LEARNER menu: shows options, reads input, calls LearnerDao, prints results.
public class LearnerController {
    Scanner sc = new Scanner(System.in);
    // [Concept] Interface reference -> implementation object (polymorphism)
    LearnerDao learnerDao = new LearnerDaoImpl();

    // username is passed from AuthController.login(), so the learner menu knows WHO logged in
    public void process(String username) {
        // [Concept] Menu loop: repeat until the learner types 0 (logout), then 'break' returns to the login menu
        while(true){
            IO.println("--------------Learner Dashboard-----------");
            IO.println("1 to see all enrolled courses");
            IO.println("2 to enroll in a course");
            IO.println("3. View Courses by Instructor"); // done
            IO.println("4. View Courses & Instructor Stat"); //done
            IO.println("5 to update my profile");
            IO.println("0 to logout");
            IO.println("------------------------------------------");
            int input = sc.nextInt();
            // nextInt() reads only the number and leaves the Enter key ("\n") in the scanner.
            // If we don't remove it, the next sc.nextLine() returns "" immediately. So we consume it here.
            sc.nextLine();
            if(input == 0) break;

            switch(input){
                /*
                 * Feature : See my enrolled courses
                 * Menu    : Learner option 1
                 * Flow    : LearnerController -> LearnerDao.getMyCourses -> LearnerDaoImpl
                 *           -> LearnerRepository.getMyCourses -> SELECT ... JOIN ... WHERE u.username = ?
                 */
                case 1->{
                    List<EnrolledCourseDto> list = learnerDao.getMyCourses(username);
                    if (list.isEmpty()) {                       // no rows came back from the DB
                        IO.println("You have not enrolled in any course yet");
                    } else {
                        list.forEach(System.out :: println);    // record's toString() prints all fields
                    }
                }
                /*
                 * Feature : Enroll in a course
                 * Menu    : Learner option 2
                 * Flow    : LearnerController -> LearnerDao.enroll -> LearnerDaoImpl
                 *           -> LearnerRepository.enroll -> {CALL enroll(?,?,?,?)} stored procedure
                 */
                case 2->{
                    IO.println("Enter course id: ");
                    // to read the full line and convert it, instead of nextInt(),
                    // to avoid the nextInt()/nextLine() leftover-newline bug.
                    int courseId = Integer.parseInt(sc.nextLine().trim());
                    IO.println("Enter coupon code (NEW10 / LMS20 / NONE): ");
                    String coupon = sc.nextLine().trim().toUpperCase(); // toUpperCase so "lms20" also works
                    if (coupon.equals("NONE") || coupon.isEmpty()) {
                        coupon = null; // no coupon -> send NULL to the procedure, so no discount is applied
                    }
                    try {
                        double amountPaid = learnerDao.enroll(username, courseId, coupon);
                        IO.println("Enrolled successfully! Amount paid: " + amountPaid);
                    // [Concept] catch our custom exception: the procedure's error message is shown instead of crashing the app
                    } catch (EnrollmentException e) {
                        // message comes from the procedure's SIGNAL: Course not found / Already enrolled in this course ...
                        IO.println("Enrollment failed: " + e.getMessage());
                    }
                }
                case 3->{
                    // [Concept] Map<key, value>: here key = instructor name, value = list of that instructor's courses
                    Map<String, List<CourseDto>> map = learnerDao.viewCoursesByInstructorV1();
                    // [Concept] keySet() gives all keys of the map; the for-each loop visits each instructor name
                    for(String key :map.keySet()){ // key is instructor_name
                        IO.println("Instructor: " + key.toUpperCase());
                        List<CourseDto> list = map.get(key);
                        IO.println("--courses taught by instructor " + key);
                        list.forEach(System.out :: println);
                    }
                }
                case 4->{
                    // Option 4: instructor name + number of courses, counted by SQL GROUP BY (see AdminRepository.getCourseInstructorStat)
                    List<CourseInstructorStatDto> listDto = learnerDao.viewCoursesByInstructorV2();
                    listDto.forEach(System.out :: println);
                }
                /*
                 * Feature : Update my profile
                 * Menu    : Learner option 5
                 * Flow    : LearnerController -> LearnerDao.updateProfile -> LearnerDaoImpl (validation)
                 *           -> LearnerRepository.updateProfile -> UPDATE learner JOIN user JOIN contact
                 */
                case 5->{
                    // sc.nextLine() reads the whole line (names can have spaces, e.g. "Harry Potter")
                    IO.println("Enter new name: ");
                    String name = sc.nextLine().trim();
                    IO.println("Enter new phone: ");
                    String phone = sc.nextLine().trim();
                    IO.println("Enter new email: ");
                    String email = sc.nextLine().trim();
                    boolean isUpdated = learnerDao.updateProfile(username, name, phone, email);
                    if (isUpdated) {
                        IO.println("Profile updated");
                    } else {
                        IO.println("Profile not updated");
                    }
                }
                // [Concept] default: runs when no case matches (any other number)
                default->{IO.println("Invalid input");}
            }
        }


    }
}
