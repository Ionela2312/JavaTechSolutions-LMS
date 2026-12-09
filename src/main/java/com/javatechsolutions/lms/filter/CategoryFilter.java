package com.javatechsolutions.lms.filter;

import com.javatechsolutions.lms.model.Category;
import com.javatechsolutions.lms.model.Course;

public class CategoryFilter implements CourseFilter{
    private final Category category;

    public CategoryFilter(Category category) {
        if (category == null) {
            throw new IllegalArgumentException("Filter category cannot be null!");
        }
        this.category = category;
    }

    @Override
    public boolean matches(Course course) {
        return this.category==course.getCategory();
    }
}
