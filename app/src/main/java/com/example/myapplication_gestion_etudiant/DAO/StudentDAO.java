package com.example.myapplication_gestion_etudiant.DAO;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.example.myapplication_gestion_etudiant.Entity.Student;

import java.util.ArrayList;
import java.util.List;

public class StudentDAO {
    private DatabaseHelper dbHelper;
    private SQLiteDatabase database;

    public StudentDAO(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    // Ouvrir la connexion à la base de données
    public void open() {
        database = dbHelper.getWritableDatabase();
    }

    // Fermer la connexion à la base de données
    public void close() {
        if (database != null && database.isOpen()) {
            database.close();
        }
    }
    public long addStudent(Student student) {

        try {
            Log.d("StudentDAO", "Tentative d'ajout étudiant: " + student.getName());

            if (student.getName() == null || student.getName().isEmpty()) {
                Log.e("StudentDAO", "ERREUR: Le nom de l'étudiant est null ou vide!");
                return -1;
            }
            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.COLUMN_NAME, student.getName());
            values.put(DatabaseHelper.COLUMN_YEAR, student.getYear() != null ? student.getYear() : "");
            values.put(DatabaseHelper.COLUMN_FIELD, student.getField() != null ? student.getField() : "");
            values.put(DatabaseHelper.COLUMN_EMAIL, student.getEmail() != null ? student.getEmail() : "");
            values.put(DatabaseHelper.COLUMN_DATE_NAISSANCE, student.getDateNaissance() != null ? student.getDateNaissance() : "");
            values.put(DatabaseHelper.COLUMN_MATRICULE, student.getMatricule() != null ? student.getMatricule() : "");
            values.put(DatabaseHelper.COLUMN_ADRESSE, student.getAdresse() != null ? student.getAdresse() : "");
            values.put(DatabaseHelper.COLUMN_GENRE, student.getGenre() != null ? student.getGenre() : "");
            values.put(DatabaseHelper.COLUMN_TELEPHONE, student.getTelephone() != null ? student.getTelephone() : "");
            values.put(DatabaseHelper.COLUMN_GRADE, student.getGrade());

            if (student.hasProfileImage()) {
                values.put(DatabaseHelper.COLUMN_PROFILE_IMAGE, student.getProfileImage());
                Log.d("StudentDAO", "Image ajoutée: " + student.getProfileImage().length + " bytes");
            }

            long id = database.insert(DatabaseHelper.TABLE_STUDENT, null, values);

            if (id != -1) {
                student.setId((int) id);
                Log.d("StudentDAO", "Étudiant ajouté avec succès. ID: " + id);
            } else {
                Log.e("StudentDAO", "Échec insertion étudiant: " + student.getName());
            }
            return id;

        } catch (Exception e) {
            Log.e("StudentDAO", "Erreur addStudent: " + e.getMessage(), e);
            return -1;
        }
    }
    public int updateStudent(Student student) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_NAME, student.getName());
        values.put(DatabaseHelper.COLUMN_YEAR, student.getYear());
        values.put(DatabaseHelper.COLUMN_FIELD, student.getField());
        values.put(DatabaseHelper.COLUMN_EMAIL, student.getEmail());
        values.put(DatabaseHelper.COLUMN_DATE_NAISSANCE, student.getDateNaissance());
        values.put(DatabaseHelper.COLUMN_MATRICULE, student.getMatricule());
        values.put(DatabaseHelper.COLUMN_ADRESSE, student.getAdresse());
        values.put(DatabaseHelper.COLUMN_GENRE, student.getGenre());
        values.put(DatabaseHelper.COLUMN_TELEPHONE, student.getTelephone());
        values.put(DatabaseHelper.COLUMN_GRADE, student.getGrade());

        if (student.hasProfileImage()) {
            values.put(DatabaseHelper.COLUMN_PROFILE_IMAGE, student.getProfileImage());
        }

        return database.update(
                DatabaseHelper.TABLE_STUDENT,
                values,
                DatabaseHelper.COLUMN_ID + " = ?",
                new String[]{String.valueOf(student.getId())}
        );
    }

    public int deleteStudent(int studentId) {
        return database.delete(
                DatabaseHelper.TABLE_STUDENT,
                DatabaseHelper.COLUMN_ID + " = ?",
                new String[]{String.valueOf(studentId)}
        );
    }

    public int deleteStudentByMatricule(String matricule) {
        return database.delete(
                DatabaseHelper.TABLE_STUDENT,
                DatabaseHelper.COLUMN_MATRICULE + " = ?",
                new String[]{matricule}
        );
    }

    public List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();

        String[] columns = {
                DatabaseHelper.COLUMN_ID,
                DatabaseHelper.COLUMN_NAME,
                DatabaseHelper.COLUMN_YEAR,
                DatabaseHelper.COLUMN_FIELD,
                DatabaseHelper.COLUMN_EMAIL,
                DatabaseHelper.COLUMN_DATE_NAISSANCE,
                DatabaseHelper.COLUMN_MATRICULE,
                DatabaseHelper.COLUMN_ADRESSE,
                DatabaseHelper.COLUMN_GENRE,
                DatabaseHelper.COLUMN_TELEPHONE,
                DatabaseHelper.COLUMN_GRADE,
                DatabaseHelper.COLUMN_PROFILE_IMAGE
        };

        Cursor cursor = database.query(
                DatabaseHelper.TABLE_STUDENT,
                columns,
                null, null, null, null,
                DatabaseHelper.COLUMN_NAME + " ASC"
        );

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Student student = cursorToStudent(cursor);
                students.add(student);
            } while (cursor.moveToNext());

            cursor.close();
        }

        return students;
    }
    public List<Student> searchStudents(String query) {
        List<Student> students = new ArrayList<>();

        if (query == null || query.trim().isEmpty()) {
            return getAllStudents();
        }
        String searchQuery = "%" + query + "%";
        String selection = DatabaseHelper.COLUMN_NAME + " LIKE ? OR " +
                DatabaseHelper.COLUMN_EMAIL + " LIKE ? OR " +
                DatabaseHelper.COLUMN_MATRICULE + " LIKE ? OR " +
                DatabaseHelper.COLUMN_FIELD + " LIKE ? OR " +
                DatabaseHelper.COLUMN_YEAR + " LIKE ?";

        String[] selectionArgs = new String[]{
                searchQuery, searchQuery, searchQuery, searchQuery, searchQuery
        };

        Cursor cursor = database.query(
                DatabaseHelper.TABLE_STUDENT,
                null,
                selection,
                selectionArgs,
                null, null,
                DatabaseHelper.COLUMN_NAME + " ASC"
        );

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Student student = cursorToStudent(cursor);
                students.add(student);
            } while (cursor.moveToNext());

            cursor.close();
        }

        return students;
    }
    public Student getStudentById(int id) {
        Student student = null;

        Cursor cursor = database.query(
                DatabaseHelper.TABLE_STUDENT,
                null,
                DatabaseHelper.COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)},
                null, null, null
        );

        if (cursor != null && cursor.moveToFirst()) {
            student = cursorToStudent(cursor);
            cursor.close();
        }

        return student;
    }
    public Student getStudentByMatricule(String matricule) {
        Student student = null;

        Cursor cursor = database.query(
                DatabaseHelper.TABLE_STUDENT,
                null,
                DatabaseHelper.COLUMN_MATRICULE + " = ?",
                new String[]{matricule},
                null, null, null
        );

        if (cursor != null && cursor.moveToFirst()) {
            student = cursorToStudent(cursor);
            cursor.close();
        }

        return student;
    }
    public boolean matriculeExists(String matricule) {
        Cursor cursor = database.query(
                DatabaseHelper.TABLE_STUDENT,
                new String[]{DatabaseHelper.COLUMN_ID},
                DatabaseHelper.COLUMN_MATRICULE + " = ?",
                new String[]{matricule},
                null, null, null
        );

        boolean exists = cursor != null && cursor.getCount() > 0;

        if (cursor != null) {
            cursor.close();
        }

        return exists;
    }
    public boolean emailExists(String email) {
        Cursor cursor = database.query(
                DatabaseHelper.TABLE_STUDENT,
                new String[]{DatabaseHelper.COLUMN_ID},
                DatabaseHelper.COLUMN_EMAIL + " = ?",
                new String[]{email},
                null, null, null
        );

        boolean exists = cursor != null && cursor.getCount() > 0;

        if (cursor != null) {
            cursor.close();
        }

        return exists;
    }
    public int getStudentCount() {
        Cursor cursor = database.rawQuery(
                "SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_STUDENT,
                null
        );

        int count = 0;
        if (cursor != null && cursor.moveToFirst()) {
            count = cursor.getInt(0);
            cursor.close();
        }

        return count;
    }
    public List<Student> getStudentsByYear(String year) {
        List<Student> students = new ArrayList<>();

        Cursor cursor = database.query(
                DatabaseHelper.TABLE_STUDENT,
                null,
                DatabaseHelper.COLUMN_YEAR + " = ?",
                new String[]{year},
                null, null,
                DatabaseHelper.COLUMN_NAME + " ASC"
        );

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Student student = cursorToStudent(cursor);
                students.add(student);
            } while (cursor.moveToNext());

            cursor.close();
        }

        return students;
    }
    public List<Student> getStudentsByField(String field) {
        List<Student> students = new ArrayList<>();

        Cursor cursor = database.query(
                DatabaseHelper.TABLE_STUDENT,
                null,
                DatabaseHelper.COLUMN_FIELD + " = ?",
                new String[]{field},
                null, null,
                DatabaseHelper.COLUMN_NAME + " ASC"
        );

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Student student = cursorToStudent(cursor);
                students.add(student);
            } while (cursor.moveToNext());

            cursor.close();
        }

        return students;
    }

    private Student cursorToStudent(Cursor cursor) {
        Student student = new Student();

        int idIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_ID);
        if (idIndex != -1) {
            student.setId(cursor.getInt(idIndex));
        }

        student.setName(getStringFromCursor(cursor, DatabaseHelper.COLUMN_NAME, ""));
        student.setYear(getStringFromCursor(cursor, DatabaseHelper.COLUMN_YEAR, "Non spécifié"));
        student.setField(getStringFromCursor(cursor, DatabaseHelper.COLUMN_FIELD, "Non spécifié"));
        student.setEmail(getStringFromCursor(cursor, DatabaseHelper.COLUMN_EMAIL, ""));

        student.setDateNaissance(getStringFromCursor(cursor, DatabaseHelper.COLUMN_DATE_NAISSANCE, ""));
        student.setMatricule(getStringFromCursor(cursor, DatabaseHelper.COLUMN_MATRICULE, ""));
        student.setAdresse(getStringFromCursor(cursor, DatabaseHelper.COLUMN_ADRESSE, ""));
        student.setGenre(getStringFromCursor(cursor, DatabaseHelper.COLUMN_GENRE, ""));
        student.setTelephone(getStringFromCursor(cursor, DatabaseHelper.COLUMN_TELEPHONE, ""));

        int gradeIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_GRADE);
        if (gradeIndex != -1) {
            try {
                student.setGrade(cursor.getDouble(gradeIndex));
            } catch (Exception e) {
                student.setGrade(0.0);
            }
        } else {
            student.setGrade(0.0);
        }

        int imageIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_PROFILE_IMAGE);
        if (imageIndex != -1) {
            byte[] imageBytes = cursor.getBlob(imageIndex);
            if (imageBytes != null && imageBytes.length > 0) {
                student.setProfileImage(imageBytes);
            }
        }

        return student;
    }

    private String getStringFromCursor(Cursor cursor, String columnName, String defaultValue) {
        int columnIndex = cursor.getColumnIndex(columnName);
        if (columnIndex != -1) {
            String value = cursor.getString(columnIndex);
            return (value != null) ? value : defaultValue;
        }
        return defaultValue;
    }
    public void deleteAllStudents() {
        database.delete(DatabaseHelper.TABLE_STUDENT, null, null);
    }

    public int getStudentsWithGradesCount() {
        Cursor cursor = database.rawQuery(
                "SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_STUDENT +
                        " WHERE " + DatabaseHelper.COLUMN_GRADE + " > 0",
                null
        );

        int count = 0;
        if (cursor != null && cursor.moveToFirst()) {
            count = cursor.getInt(0);
            cursor.close();
        }

        return count;
    }
    public boolean isTableEmpty() {
        Cursor cursor = database.rawQuery(
                "SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_STUDENT,
                null
        );

        boolean isEmpty = true;
        if (cursor != null && cursor.moveToFirst()) {
            isEmpty = cursor.getInt(0) == 0;
            cursor.close();
        }

        return isEmpty;
    }
}