package com.dao.impl;

import com.dao.AdminDao;
import com.dto.CourseDto;
import com.dto.InstructorDto;
import com.dto.LearnerDto;
import com.model.Instructor;
import com.repository.AdminRepository;
import com.utility.CourseSortUtility;

import java.util.Comparator;
import java.util.List;
import java.util.Scanner;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;

// [Concept] implements: this class promises to write the body of EVERY method in the interface.
// DaoImpl = business-logic (service) layer: validations / stream logic here, SQL stays in the repository.
public class AdminDaoImpl implements AdminDao {
    // [Concept] HAS-A: repository object used to get data from the DB (Mockito replaces it with a fake in tests)
    AdminRepository adminRepository = new AdminRepository();
    Scanner sc = new Scanner(System.in);
    // [Concept] @Override: tells the compiler 'this method comes from the interface'; a typo in the name becomes a compile error.
    @Override
    public List<CourseDto> getCourseInfo() {
        return adminRepository.getCourseInfo();
    }

    @Override
    public List<LearnerDto> getLearnerInfo() {
        return  adminRepository.getLearnerInfo();
    }

    @Override
    public List<CourseDto> getCourseSortedbyFee() {
        return adminRepository.getCourseInfo()           // 1. all courses from the DB
                .stream()                                 // 2. List → stream
                .sorted(Comparator.comparing(CourseDto::fee))   // 3. sort by fee, low → high
                .toList();                                // 4. stream → List
    }

    @Override
    public List<CourseDto> getCourseInfoByDepartment() {
        List<CourseDto> list = adminRepository.getCourseInfo(); // this comes from DB
        // I want to show only department names from this list using stream's map op

        List<String> listDept =
                list.stream()    // convert List to stream
                        // [Concept] Stream map(): converts each element into something else (CourseDto -> department name String)
                        .map(c-> c.departmentName())  // reduce list to only department names
                        // [Concept] distinct(): removes repeated values
                        .distinct()  // ignore duplicates
                        .toList(); // re-convert back to List

        int count = 1;
        for(String dept : listDept){
            IO.println("Press " + count++ + " for " + dept);
        }
        int input = sc.nextInt();
        if(input < 1 || input > listDept.size()){
            IO.println("Invalid dept..");
            // [Concept] List.of(): an empty, unmodifiable list (safer than returning null)
            return List.of();
        }
        List<CourseDto> filteredList =
                list.stream()  // Only those elements that satisfy the condition stay in the list.
                        // [Concept] Stream filter(): keeps only elements where the condition (lambda) is true
                        .filter(dto -> dto.departmentName().equals(listDept.get(input-1)))
                        .toList();

        return filteredList;
    }

    @Override
    public List<CourseDto> getCourseInfoWithSorting() {
        List<CourseDto> list = adminRepository.getCourseInfo(); // this comes from DB
        // list.forEach(System.out :: println);
        IO.println("1 for Sorting by fee ASC");
        IO.println("2 for Sorting by fee DESC");
        IO.println("3 for Sorting by natural order of Id");
        IO.println("4. for Sorting by course name");
        int input = sc.nextInt();

        switch(input){
            case 1->{
                IO.println("-----------All Courses sorted by fee ASC order---------");
                return list.stream()
                        // [Concept] sorted(Comparator): sorts using our Comparator class CourseSortUtility (fee ASC)
                        .sorted(new CourseSortUtility())
                        // .sorted((CourseDto c1, CourseDto c2) -> (int)(c1.fee() - c2.fee())) // here the compare logic of fee in ASC order must go
                        .toList();
            }
            case 2->{
                return
                        list.stream()
                                // [Concept] Lambda as Comparator: c2 - c1 gives DESC order (bigger fee first)
                                .sorted((CourseDto c1, CourseDto c2) -> { // here the compare logic of fee in DESC order must go
                                    return (int)(c2.fee() - c1.fee());  //  400 300
                                })
                                .toList();
            }
            case 3->{
                return  list.stream()
                        // .sorted((CourseDto c1, CourseDto c2) ->  c1.courseId() - c2.courseId() )
                        // [Concept] Comparator.comparing + method reference: sort by courseId in natural (ASC) order
                        .sorted(Comparator.comparing(CourseDto::courseId))
                        .toList();
            }
            case 4->{
                return  list.stream()
                        // [Concept] compareToIgnoreCase: alphabetical String comparison ignoring capital/small letters
                        .sorted((CourseDto c1, CourseDto c2) -> c1.courseName().compareToIgnoreCase(c2.courseName()))
                        .toList();
            }
            default ->{
                IO.println("invalid input..");
                return List.of();
            }
        }

    }

    /*
     * Feature : View instructor info
     * Menu    : Admin option 4
     * Flow    : AdminController -> AdminDao -> AdminDaoImpl -> AdminRepository.getInstructorInfo -> SELECT LEFT JOIN
     */
    @Override
    public List<InstructorDto> getInstructorInfo() {
        return adminRepository.getInstructorInfo(); // just pass the DB list to the controller
    }

    /*
     * Feature : Onboard instructor
     * Menu    : Admin option 1
     * Flow    : AdminController -> AdminDao -> AdminDaoImpl -> AdminRepository.onboardInstructor -> 3 INSERTs in a transaction
     */
    @Override
    public boolean onboardInstructor(Instructor instructor) {
        return adminRepository.onboardInstructor(instructor);
    }

    /*
     * Feature : Delete a learner
     * Menu    : Admin option 7
     * Flow    : AdminController -> AdminDao -> AdminDaoImpl -> AdminRepository.deleteLearner -> 4 DELETEs in a transaction
     */
    @Override
    public boolean deleteLearner(int learnerId) {
        return adminRepository.deleteLearner(learnerId);
    }
}
