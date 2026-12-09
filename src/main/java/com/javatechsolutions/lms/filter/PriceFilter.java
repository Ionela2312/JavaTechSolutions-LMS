package com.javatechsolutions.lms.filter;

import com.javatechsolutions.lms.model.Course;

public class PriceFilter implements CourseFilter{
    private final double minPrice;
    private final double maxPrice;

    public PriceFilter(double minPrice, double maxPrice) {
        // Ensure that both price limits are finite, non-negative
        // and that the minimum price does not exceed the maximum price.
        if( minPrice<0 || maxPrice<0 || !Double.isFinite(minPrice) || !Double.isFinite(maxPrice) || minPrice>maxPrice){
            throw new IllegalArgumentException("Invalid price range!");
        }
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
    }

    @Override
    public boolean matches(Course course) {
        // Check whether the course price is within the specified range.

        return (course.getPrice()>=minPrice&&course.getPrice()<=maxPrice);
    }
}
