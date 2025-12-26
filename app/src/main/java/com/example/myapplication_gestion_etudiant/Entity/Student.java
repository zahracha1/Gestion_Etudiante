package com.example.myapplication_gestion_etudiant.Entity;

import java.io.Serializable;

public class Student implements Serializable {
    private int id;
    private String name;
    private String year;
    private String field;
    private String email;
    private String dateNaissance;
    private String matricule;
    private String adresse;
    private String genre;
    private String telephone;
    private double grade = 0.0;
    private byte[] profileImage;


    public Student() {
        this.name = "";
        this.year = "";
        this.field = "";
        this.email = "";
        this.dateNaissance = "";
        this.matricule = "";
        this.adresse = "";
        this.genre = "";
        this.telephone = "";

    }

    public Student(String name, String year, String field, String email,
                   String dateNaissance, String matricule, String adresse,
                   String genre, String telephone, double grade, byte[] profileImage) {
        this.name = (name != null) ? name : "";
        this.year = (year != null) ? year : "";
        this.field = (field != null) ? field : "";
        this.email = (email != null) ? email : "";
        this.dateNaissance = (dateNaissance != null) ? dateNaissance : "";
        this.matricule = (matricule != null) ? matricule : "";
        this.adresse = (adresse != null) ? adresse : "";
        this.genre = (genre != null) ? genre : "";
        this.telephone = (telephone != null) ? telephone : "";
        this.grade = grade;
        this.profileImage = profileImage;
    }
    public Student(String name, String year, String field, String email) {
        this(name, year, field, email, "", "", "", "", "", 0.0,null);
    }

    public Student(String fullName, String year, String field, String email, String dateNaissance, String matricule, String adresse, String genre, String telephone) {
    }
    public Student(String name, String year, String field, String email,
                   String dateNaissance, String matricule, String adresse,
                   String genre, String telephone, double grade) {
        this.name = (name != null) ? name : "";
        this.year = (year != null) ? year : "";
        this.field = (field != null) ? field : "";
        this.email = (email != null) ? email : "";
        this.dateNaissance = (dateNaissance != null) ? dateNaissance : "";
        this.matricule = (matricule != null) ? matricule : "";
        this.adresse = (adresse != null) ? adresse : "";
        this.genre = (genre != null) ? genre : "";
        this.telephone = (telephone != null) ? telephone : "";
        this.grade = grade;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() {
        return (name != null) ? name : "";
    }

    public void setName(String name) {
        this.name = (name != null) ? name : "";
    }

    public String getYear() {
        return (year != null) ? year : "";
    }

    public void setYear(String year) {
        this.year = (year != null) ? year : "";
    }

    public String getField() {
        return (field != null) ? field : "";
    }

    public void setField(String field) {
        this.field = (field != null) ? field : "";
    }

    public String getEmail() {
        return (email != null) ? email : "";
    }

    public void setEmail(String email) {
        this.email = (email != null) ? email : "";
    }

    public String getDateNaissance() {
        return (dateNaissance != null) ? dateNaissance : "";
    }

    public void setDateNaissance(String dateNaissance) {
        this.dateNaissance = (dateNaissance != null) ? dateNaissance : "";
    }

    public String getMatricule() {
        return (matricule != null) ? matricule : "";
    }

    public void setMatricule(String matricule) {
        this.matricule = (matricule != null) ? matricule : "";
    }

    public String getAdresse() {
        return (adresse != null) ? adresse : "";
    }

    public void setAdresse(String adresse) {
        this.adresse = (adresse != null) ? adresse : "";
    }

    public String getGenre() {
        return (genre != null) ? genre : "";
    }

    public void setGenre(String genre) {
        this.genre = (genre != null) ? genre : "";
    }

    public String getTelephone() {
        return (telephone != null) ? telephone : "";
    }

    public void setTelephone(String telephone) {
        this.telephone = (telephone != null) ? telephone : "";
    }

    // Ajouter le getter et setter
    public double getGrade() { return grade; }
    public void setGrade(double grade) { this.grade = grade; }

    public byte[] getProfileImage() { return profileImage; }
    public void setProfileImage(byte[] profileImage) { this.profileImage = profileImage; }

    public boolean hasProfileImage() {
        return profileImage != null && profileImage.length > 0;
    }

    @Override
    public String toString() {
        return "Student{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", year='" + year + '\'' +
                ", field='" + field + '\'' +
                ", email='" + email + '\'' +
                ", matricule='" + matricule + '\'' +
                ", grade=" + grade +
                '}';
    }
}