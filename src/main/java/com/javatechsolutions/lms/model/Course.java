package com.javatechsolutions.lms.model;

import com.javatechsolutions.lms.exception.LMSException;

import java.util.ArrayList;
import java.util.List;

public class Course {
    private int id;
    private String title;
    private String description;
    private Instructor instructor;
    private Category category;
    private Difficulty difficulty;
    private double price;
    private final List<Lesson> lessons=new ArrayList<>();

    public Course( String title, String description, Instructor instructor, Category category, Difficulty difficulty, double price) {

        if (title == null || title.isBlank()) { //title can not be null
            throw new IllegalArgumentException("Course title cannot be null or blank!");
        }
        this.title=title;
        this.description = description;
        this.instructor = instructor;
        if (category == null ) { //title can not be null
            throw new IllegalArgumentException("Course category cannot be null!");
        }
        this.category=category;
        if (difficulty == null ) { //title can not be null
            throw new IllegalArgumentException("Course difficulty cannot be null!");
        }
        this.difficulty=difficulty;
        if(!Double.isFinite(price) || price<0){
            throw new IllegalArgumentException("Course price cannot be negative!");
        }
        this.price=price;
    }

    // Constructor for an existing course loaded from the database
    public Course(int id, String title, String description,
                  Instructor instructor, Category category,
                  Difficulty difficulty, double price) {

        this(title, description, instructor, category, difficulty, price);
        setId(id);
    }

    public int getId() {return id;}

    public void setId(int id){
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

    public String getTitle() {return title;}

    public void setTitle(String title) {
        if (title == null || title.isBlank()) { //title can not be null
            throw new IllegalArgumentException("Course title cannot be null or blank!");
        }
        this.title = title;
    }

    public String getDescription() {return description;}

    public void setDescription(String description) {this.description = description;}

    public Instructor getInstructor() {return instructor;}

    public void setInstructor(Instructor instructor) {this.instructor = instructor;}

    public List<Lesson> getLessons() {return lessons;}

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        if(!Double.isFinite(price) || price<0){
            throw new IllegalArgumentException("Course price cannot be negative!");
        }
        this.price = price;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        if (difficulty == null ) { //title can not be null
            throw new IllegalArgumentException("Course difficulty cannot be null!");
        }
        this.difficulty = difficulty;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        if (category == null ) { //title can not be null
            throw new IllegalArgumentException("Course category cannot be null!");
        }
        this.category = category;
    }

    // Removes a lesson from the course after validating its existence.
    public void deleteLesson(Lesson lesson) throws LMSException{
        if(lesson==null){
            throw new IllegalArgumentException("Lesson cannot be null!");
        }
        if(!lessons.remove(lesson)){
            throw new LMSException("The lesson does not belong to this course.");
        }
    }
}
