package com.javatechsolutions.lms.model;

public class Instructor extends User{
    private String specialization;
    private String qualification;

    public Instructor(String firstName, String lastName, String eMail, String password, String specialization, String qualification) {
        super(firstName, lastName, eMail, password);
        this.specialization = specialization;
        this.qualification = qualification;
    }

    public Instructor(int id, String firstName, String lastName, String eMail, String passwordHash, String specialization, String qualification) {
        super(id, firstName, lastName, eMail, passwordHash);
        this.specialization = specialization;
        this.qualification = qualification;
    }
    //Setter and Getter
    public String getSpecialization() {return specialization;}
    public void setSpecialization(String specialization) {this.specialization = specialization;}
    public String getQualification() {return qualification;}
    public void setQualification(String qualification) {this.qualification = qualification;}
}
