package com.javatechsolutions.lms.filter;

import com.javatechsolutions.lms.model.Course;

public interface CourseFilter {
    boolean matches (Course course);
}
