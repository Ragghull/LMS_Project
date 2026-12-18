package com.controller;

import com.dao.AuthDao;
import com.dao.impl.AuthDaoImpl;
import com.dto.CourseDto;
import com.dto.InstructorDto;
import com.dto.LearnerDto;
import com.enums.Role;
import com.exception.InvalidCredentialsException;
import com.model.Contact;
import com.model.Learner;
import com.model.User;

import java.util.List;
import java.util.Scanner;

// [Concept] Controller layer: talks to the user (menus, input, output) and calls the DAO layer.
// It never writes SQL itself. Flow: Controller -> DAO -> DaoImpl -> Repository -> DB
public class AuthController {
    // [Concept] Polymorphism / loose coupling: the variable type is the INTERFACE (AuthDao),
    // the object is the IMPLEMENTATION (AuthDaoImpl). We can swap the implementation without changing this class.
    AuthDao authDao = new AuthDaoImpl();     //polymorphism
    Scanner sc = new Scanner(System.in);
    // [Concept] HAS-A (composition): AuthController uses other controllers to show admin / learner menus.
    AdminController adminController = new AdminController();
    LearnerController learnerController = new LearnerController();
    // [Concept] IO.println (Java 25): a short way to print a line, same as System.out.println
    public void displayMenu(){
        IO.println("----------LOGIN------------");
        IO.println("1 to Login");
        IO.println("2 to SignUp");
        IO.println("0 to Exit");
        IO.println("---------------------------");
    }

    // Login flow: read username/password -> authDao.login() -> stored procedure 'login' -> returns Role
    public void login(){
        IO.println("Username:");
        // sc.next() reads one word (stops at a space)
        String username = sc.next();
        IO.println("Password:");
        String password = sc.next();
        // [Concept] try-catch: login() THROWS InvalidCredentialsException when the password is wrong; we catch it below.
        try{
            Role role = authDao.login(username,password);
            IO.println("Welcome " + username);
            // [Concept] switch on an enum: we go to a different menu depending on the Role (LEARNER / INSTRUCTOR / ADMIN).
            switch(role){
                case Role.LEARNER -> {
                    learnerController.process(username); // pass username so learner menu knows who logged in
                }
                case Role.INSTRUCTOR -> {
                    // instructor role exists in DB; dashboard not built yet, so we just show a message
                    IO.println("Welcome Instructor - dashboard coming soon");
                }
                case Role.ADMIN -> {
                    while(true){
                        adminController.displayMenu();
                        // admin menu choice; loop runs until admin types 0
                        int input = sc.nextInt();
                        if(input == 0)
                            break;
                        switch(input){
                            case 1 ->{
                                // instructor signup
                                adminController.instructorSignUp();
                                break;
                            }
                            case 2 ->{
                                // [Concept] forEach + method reference (System.out::println) on the next line: prints every element of the list,
                                // each element is printed using its toString() (records generate toString automatically)
                                List<CourseDto> list =  adminController.getCoursesInfo();
                                list.forEach(System.out :: println);
                            }
                            case 3->{
                                List<LearnerDto> list =  adminController.getLearnerInfo();
                                list.forEach(System.out :: println);
                            }
                            case 4->{
                                // view instructor info: same way as case 3 prints learners
                                List<InstructorDto> list = adminController.getInstructorInfo();
                                list.forEach(System.out :: println);
                            }
                            case 5->{
                                List<CourseDto> list = adminController.getCourseInfoByDepartment();
                                list.forEach(System.out :: println);
                            }
                            case 6->{
                                List<CourseDto> list = adminController.getCourseInfoWithSorting();
                                list.forEach(System.out :: println);
                            }
                            case 7->{
                                // delete a learner: AdminController reads the learner id and prints the result
                                adminController.deleteLearner();
                            }
                            case 8 -> {
                                List<CourseDto> list = adminController.getCoursesSortedByFee();
                                list.forEach(System.out::println);       // print each course
                            }
                            default -> {
                                IO.println("invalid input, try again");
                            }
                        }
                    }
                }
            }

        }
        // [Concept] catch our custom exception and show its message ('Invalid credentials')
        catch(InvalidCredentialsException e) {
            IO.println(e.getMessage());
        }
    }
    // SignUp flow: read learner details -> build model objects -> authDao.signUp() -> transaction in AuthRepository
    public void signUp(){
        IO.println("Enter name: ");
        // sc.nextLine() reads the WHOLE line (so names with spaces like 'Harry Potter' work)
        String name = sc.nextLine();
        IO.println("Enter username: ");
        String username = sc.nextLine();
        IO.println("Enter password: ");
        String password = sc.nextLine();
        IO.println("Enter primary contact: ");
        String phone = sc.nextLine();
        IO.println("Enter main email: ");
        String email = sc.nextLine();
        // skipping address as address_id can be null

        // prepare objects and give objects to dao
        // [Concept] Model objects: we put the data into objects (User, Contact, Learner) and pass ONE Learner object to the DAO.
        User user = new User(username, password, Role.LEARNER, true);
        Contact contact = new Contact();
        contact.setPrimaryContact(phone);
        contact.setPrimaryEmail(email);

        Learner learner = new Learner();
        learner.setName(name);
        // [Concept] Setter + HAS-A: the learner holds a reference to its User and Contact objects (instead of ids)
        learner.setUser(user);
        learner.setContact(contact);

        authDao.signUp(learner);
    }
}