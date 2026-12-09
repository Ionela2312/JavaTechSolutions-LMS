package com.javatechsolutions.lms.model;

import com.javatechsolutions.lms.security.PasswordUtils;

public  abstract class User {
    private int id;
    private String firstName;
    private String lastName;
    private String eMail;
    private String passwordHash;

    //KonstruKtor ohne id
    public User(String firstName, String lastName, String eMail, String password){
        this.firstName =firstName;
        this.lastName=lastName;
        this.eMail=eMail;
        setPassword(password);
    }
    // Constructor for an existing user loaded from the database
    public User(int id, String firstName, String lastName, String eMail, String passwordHash){
        this.firstName =firstName;
        this.lastName=lastName;
        this.eMail=eMail;
        // Ensures that the stored password hash is not null or blank
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException("Invalid password hash!");
        }
        this.passwordHash=passwordHash;
        setId(id);
    }

    //Setter und Getter

    public int getId() {return id;}
    public final void  setId(int id){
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


    public String getFirstName() {return firstName;}
    public void setFirstName(String firstName) {this.firstName = firstName;}
    public String getLastName() {return lastName;}
    public void setLastName(String lastName) {this.lastName = lastName;}
    public String geteMail() {return eMail;}
    public void seteMail(String eMail) {this.eMail = eMail;}
    public final void setPassword(String password) {
        this.passwordHash=PasswordUtils.hashPassword(password);
    }
    // Returns the stored password hash for database persistence
    public String getPasswordHash() {
        return passwordHash;
    }
    public boolean checkPassword(String enteredPassword){ // Check if the entered password matches the stored password.
        return PasswordUtils.verifyPassword(enteredPassword, passwordHash); //
    }


}
