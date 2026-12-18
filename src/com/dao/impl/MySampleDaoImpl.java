package com.dao.impl;

import com.dao.MySampleDao;
import com.dto.CourseDto;
import com.enums.SortDirection;
import com.exception.InvalidInputException;
import com.exception.InvalidListException;
import com.model.Student;

import java.util.List;

// this is our service class that writes logic
// [Concept] implements: this class promises to write the body of EVERY method in the interface.
public class MySampleDaoImpl implements MySampleDao {

    @Override
    public int sum(int x, int y) {
        return x+y;
    }

    /*
     * Validations:
     * mark of each subject shd be between 0-100
     * there shd be min 3 subject marks and max 7 subjects
     *
     * if percent > 75 : A
     * if percent > 65 : B
     * otherwise: C
     * */
    @Override
    public String computeGrade(List<Double> list) {
        /* validation */
        if(list == null || list.isEmpty()){
            // [Concept] throw: we stop the method and send our custom exception to the caller (tests check this with assertThrows)
            throw new InvalidListException("List cannot be null or empty");
        }

        if(list.size() <3 || list.size() > 7){
            throw new InvalidInputException("There shd be min 3 subject and max 7 subjects");
        }

        // [Concept] forEach with a lambda: checks every mark; one bad mark throws InvalidInputException
        list.forEach(e-> {
            if(e>100 || e<0){
                throw new InvalidInputException("Marks of each subject shd be between 0-100");

            }
        }) ;

        /* functional logic */
        // compute no. of subjects
        int numSubjects = list.size();
        // compute total marks
        double totalMarks = list.size() * 100;
        // compute marks scored
        // [Concept] mapToDouble + sum(): turn the list into numbers and add them all
        double marksScored =  list.stream().mapToDouble(e -> e).sum();
        // compute percent
        double percent  = (marksScored * 100) / totalMarks;
        // compute grade
        // [Concept] Ternary operator (condition ? a : b): a short if-else in one line
        return  percent >= 75? "A" : percent > 65? "B" : "C";
    }

    @Override
    public List<String> getCityFromStudentList(List<Student> list) {

        if(list == null || list.isEmpty())
            throw new InvalidListException("List cannot be null or empty");

        return list.stream()
                // [Concept] method reference Student::getCity = lambda s -> s.getCity()
                .map(Student :: getCity)
                .distinct()
                .toList(); // List<String>
    }

    @Override
    public long countStudentsByCity(List<Student> list, String city) {
        if(list == null || list.isEmpty())
            throw new InvalidListException("List cannot be null or empty");

        if(city == null)
            throw new InvalidInputException("city cannot be null");

        return list.stream()
                // [Concept] equals() compares String CONTENT (== would compare memory references)
                .filter(s-> s.getCity().equals(city))
                // [Concept] count(): how many elements are left after the filter (returns long)
                .count();
    }

    @Override
    public List<Student> sortStudentByAge(List<Student> list, SortDirection direction) {
        if(list == null || list.isEmpty())
            throw new InvalidListException("List cannot be null or empty");

        if(direction == null)
            throw new InvalidInputException("direction cannot be null");

        // [Concept] enum SortDirection: only ASC or DESC are possible, so no wrong text can be passed
        if(direction.equals(SortDirection.ASC)){
            return list.stream()
                    .sorted((s1,s2)->s1.getAge() - s2.getAge())
                    .toList();
        }
        else{
            return list.stream()
                    .sorted((s1,s2)->s2.getAge() - s1.getAge())
                    .toList();
        }

    }


}
