package com.main;

import com.controller.AuthController;
import com.dao.AuthDao;
import com.dao.impl.AuthDaoImpl;
import com.enums.Role;
import com.exception.InvalidCredentialsException;

import java.util.Scanner;

// [Concept] Entry point: this is the class we RUN. It shows the first menu (Login / SignUp / Exit).
public class LMSApp {
    // [Concept] Java 25 instance main: 'void main()' without 'public static' and without String[] args is allowed now.
    // Java creates an object of LMSApp and calls main() for us.
    void main(){
        // [Concept] Scanner: reads what the user types on the keyboard (System.in = keyboard input).
        Scanner sc = new Scanner(System.in);
        // [Concept] Object creation: 'new' creates an AuthController object so we can call its methods.
        AuthController authController = new AuthController();
        // [Concept] Infinite loop: keep showing the menu again and again, until the user types 0 (then 'break').
        while(true){
            authController.displayMenu();
            // nextInt() reads a number typed by the user
            int input = sc.nextInt();
            // [Concept] break: 0 means exit, so we jump out of the while loop
            if(input == 0 )
                break;
            // [Concept] Arrow switch (case 1 -> { }): new switch style, no 'break' needed, no fall-through to the next case.
            switch(input){
                case 1-> {
                    authController.login();
                }
                case 2-> {
                    authController.signUp();
                    IO.println("SignUp success , please login");
                }
                default-> {}
            }
        }
        // close the Scanner when the program ends (good practice: release the resource)
        sc.close();
    }
}