package com.utility;

import com.dto.CourseDto;

import java.util.Comparator;

/*
 * This class will provide the logic for sorting
 * */
// [Concept] Comparator<CourseDto>: an interface that defines HOW to compare two objects, used for sorting.
// We use it as: list.stream().sorted(new CourseSortUtility())
public class CourseSortUtility implements Comparator<CourseDto> {

    @Override
    // [Concept] compare() rule: return negative -> c1 comes first, positive -> c2 comes first (swap), 0 -> equal
    public int compare(CourseDto c1, CourseDto c2) {
        // compare by fee in ASC order
        double fee1 = c1.fee();
        double fee2 = c2.fee();
        if(fee1 < fee2){ // 300 400
            // do nothing
            return -1;
        }
        if(fee1 > fee2){ // 400 300
            // swap : for auto-awap return any positive
            return 1;
        }
        return 0; // do thing they are equal
    }
}