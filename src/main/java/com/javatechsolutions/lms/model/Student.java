package com.javatechsolutions.lms.model;

import java.time.LocalDate;

public class Student extends User{
    private int studentNumber;
    private final LocalDate registrationDate;

    public Student(String firstName, String lastName, String eMail, String passwordHash, int studentNumber){
        super(firstName, lastName, eMail, passwordHash);
        this.studentNumber=studentNumber;
        this.registrationDate=LocalDate.now(); // Automatically set the registration date to the current date
    }

    public Student(int id, String firstName, String lastName, String eMail, String password, int studentNumber, LocalDate registrationDate){
        super(id, firstName, lastName, eMail, password);
        this.studentNumber=studentNumber;
        this.registrationDate=registrationDate;// Preserves the original registration date from the database
    }

    public int getStudentNumber() {return studentNumber;}
    public void setStudentNumber(int studentNumber) {this.studentNumber = studentNumber;}
    public LocalDate getRegistrationDate() {return registrationDate;}

}
