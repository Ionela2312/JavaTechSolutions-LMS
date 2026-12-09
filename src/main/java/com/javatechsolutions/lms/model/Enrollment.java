package com.javatechsolutions.lms.model;

import com.javatechsolutions.lms.exception.LMSException;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

public class Enrollment {
    private int id;
    private final Student student;
    private final Course course;
    private final LocalDate enrollmentdate;
    private Set<Lesson> completedLessons=new HashSet<>(); //Use a Set to ensure that each lesson is marked as completed only once
    private Integer rating;

    // Common constructor for initializing enrollment data
    private Enrollment(Student student, Course course, LocalDate enrollmentDate) {
        if (student == null || course == null || enrollmentDate == null) {
            throw new IllegalArgumentException(
                    "Student, course and enrollment date cannot be null!");
        }

        this.student = student;
        this.course = course;
        this.enrollmentdate = enrollmentDate;
    }

    // Constructor for a new enrollment
    public Enrollment(Student student, Course course) {
        this(student, course, LocalDate.now());
    }

    // Constructor for an existing enrollment loaded from the database
    public Enrollment(int id, Student student, Course course,
                      LocalDate enrollmentDate, Integer rating) {
        this(student, course, enrollmentDate);
        setId(id);
        setRating(rating);
    }

    public int getId() {return id;}

    public final void setId(int id) {
        // Prevents changing an already assigned ID
        if (this.id != 0) {
            throw new IllegalStateException("ID is already assigned.");
        }

        // Ensures that the generated ID is valid
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid ID.");
        }

        this.id = id;
    }

    public Student getStudent() {return student;}

    public Course getCourse() {return course;}

    public LocalDate getEnrollmentdate() {return enrollmentdate;}

    public Set<Lesson> getCompletedLessons() {return completedLessons;}

    public Integer getRating() {
        return rating;
    }
    //Fortgeschrittene Konzepte
    //4. a))
    public final void setRating(Integer rating) {
        if((rating!=null) && (rating<1||rating>5)){
            throw new IllegalArgumentException("Rating must be between 1 and 5.");
        }
        this.rating = rating;
    }
    //Fortgeschrittene Konzepte
    //5. a) Markieren von Lektionen als abgeschlossen
    public void markLessonAsCompleted(Lesson lesson) throws LMSException {

        if(lesson==null){ // Check if the lesson is null
            throw new IllegalArgumentException("Lesson can not be null!");
        }
        if(!course.getLessons().contains(lesson)) { // Check if the lesson belongs to the course
            throw new LMSException("The lesson does not belong to this course.");
        }
        if(!completedLessons.add(lesson)){  //// Add the lesson and prevent duplicate completions
            throw new LMSException("The lesson is already completed.");
        }
    }
    //Fortgeschrittene Konzepte
    //5. b) Berechnung des Gesamtfortschritts für einen Kurs
    public double getProgress(){
        // Prevent division by zero if the course has no lessons
        if(getCourse().getLessons().isEmpty()){
            return 0.0;
        }
        // Calculate the percentage of completed lessons
        return (completedLessons.size() / (double)getCourse().getLessons().size())*100;
    }
    // Removes the lesson from the student's completed lessons.
    public void removeCompletedLesson(Lesson lesson){
        completedLessons.remove(lesson);
    }
}
