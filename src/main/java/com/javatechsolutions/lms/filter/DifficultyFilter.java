package com.javatechsolutions.lms.filter;


import com.javatechsolutions.lms.model.Course;
import com.javatechsolutions.lms.model.Difficulty;

public class DifficultyFilter implements CourseFilter{
    private final Difficulty difficulty;

    public DifficultyFilter(Difficulty difficulty) {
        if (difficulty == null) {
            throw new IllegalArgumentException("Filter difficulty cannot be null!");
        }
        this.difficulty =difficulty;
    }
    @Override
    public boolean matches(Course course) {
        return this.difficulty==course.getDifficulty();
    }
}
