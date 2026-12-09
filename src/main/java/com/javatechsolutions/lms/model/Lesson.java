package com.javatechsolutions.lms.model;

public class Lesson {
    private int id;
    private String title;
    private String description;
    private String content;

    public Lesson( String title, String description, String content) {
        this.title = title;
        this.description = description;
        this.content = content;
    }
    public Lesson( int id, String title, String description, String content) {
        this(title, description, content);
        setId(id);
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

    public String getTitle() {return title;}

    public void setTitle(String title) {this.title = title;}

    public String getDescription() {return description;}

    public void setDescription(String description) {this.description = description;}

    public String getContent() {return content;}

    public void setContent(String content) {this.content = content;}
}
