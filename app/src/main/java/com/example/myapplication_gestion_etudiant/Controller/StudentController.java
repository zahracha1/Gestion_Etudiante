package com.example.myapplication_gestion_etudiant.Controller;

import android.content.Context;

import com.example.myapplication_gestion_etudiant.DAO.StudentDAO;
import com.example.myapplication_gestion_etudiant.Entity.Student;

import java.util.List;

public class StudentController {
    private StudentDAO studentDAO;

    public StudentController(Context context) {
        studentDAO = new StudentDAO(context);
        studentDAO.open();
    }

    public long addStudent(Student student) {
        return studentDAO.addStudent(student);
    }

    public int updateStudent(Student student) {
        return studentDAO.updateStudent(student);
    }
    public int deleteStudent(int studentId) {
        return studentDAO.deleteStudent(studentId);
    }

    public int deleteStudentByMatricule(String matricule) {
        return studentDAO.deleteStudentByMatricule(matricule);
    }

    public List<Student> getAllStudents() {
        return studentDAO.getAllStudents();
    }

    public List<Student> searchStudents(String query) {
        return studentDAO.searchStudents(query);
    }

    public Student getStudentById(int id) {
        return studentDAO.getStudentById(id);
    }

    public Student getStudentByMatricule(String matricule) {
        return studentDAO.getStudentByMatricule(matricule);
    }

    public boolean matriculeExists(String matricule) {
        return studentDAO.matriculeExists(matricule);
    }
    public boolean emailExists(String email) {
        return studentDAO.emailExists(email);
    }

    public int getStudentCount() {
        return studentDAO.getStudentCount();
    }

    public List<Student> getStudentsByYear(String year) {
        return studentDAO.getStudentsByYear(year);
    }

    public double calculateAverageGrade() {
        List<Student> students = studentDAO.getAllStudents();

        if (students.isEmpty()) {
            return 0.0;
        }

        double total = 0;
        int count = 0;

        for (Student student : students) {
            if (student.getGrade() > 0) {
                total += student.getGrade();
                count++;
            }
        }

        return count > 0 ? total / count : 0.0;
    }

    public int getStudentsWithGradesCount() {
        return studentDAO.getStudentsWithGradesCount();
    }

    public List<Student> getStudentsByField(String field) {
        return studentDAO.getStudentsByField(field);
    }
    public boolean isTableEmpty() {
        return studentDAO.isTableEmpty();
    }

    public void close() {
        studentDAO.close();
    }
}