package com.example.myapplication_gestion_etudiant.DAO;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import androidx.annotation.Nullable;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final int DATABASE_VERSION = 3;
    private static final String DATABASE_NAME = "gestion_etudiant.db";

    public static final String TABLE_STUDENT = "student";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_YEAR = "year";
    public static final String COLUMN_FIELD = "field";
    public static final String COLUMN_EMAIL = "email";
    public static final String COLUMN_DATE_NAISSANCE = "date_naissance";
    public static final String COLUMN_MATRICULE = "matricule";
    public static final String COLUMN_ADRESSE = "adresse";
    public static final String COLUMN_GENRE = "genre";
    public static final String COLUMN_TELEPHONE = "telephone";

    public static final String COLUMN_GRADE = "grade";
    public static final String COLUMN_PROFILE_IMAGE = "profile_image";

    private static final String CREATE_STUDENT_TABLE =
            "CREATE TABLE " + TABLE_STUDENT + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_NAME + " TEXT NOT NULL, " +
                    COLUMN_YEAR + " TEXT, " +
                    COLUMN_FIELD + " TEXT, " +
                    COLUMN_EMAIL + " TEXT UNIQUE, " +
                    COLUMN_DATE_NAISSANCE + " TEXT, " +
                    COLUMN_MATRICULE + " TEXT UNIQUE, " +
                    COLUMN_ADRESSE + " TEXT, " +
                    COLUMN_GENRE + " TEXT, " +
                    COLUMN_TELEPHONE + " TEXT, " +
                    COLUMN_GRADE + " REAL DEFAULT 0.0, " +
                    COLUMN_PROFILE_IMAGE + " BLOB" +
                    ");";
    public DatabaseHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_STUDENT_TABLE);
        Log.d("DatabaseHelper", "Table student créée avec succès");
    }
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.d("DatabaseHelper", "onUpgrade: oldVersion=" + oldVersion + ", newVersion=" + newVersion);

        try {
            if (oldVersion < 2) {
                if (!columnExists(db, TABLE_STUDENT, COLUMN_PROFILE_IMAGE)) {
                    db.execSQL("ALTER TABLE " + TABLE_STUDENT +
                            " ADD COLUMN " + COLUMN_PROFILE_IMAGE + " BLOB");
                    Log.d("DatabaseHelper", "Colonne profile_image ajoutée");
                } else {
                    Log.d("DatabaseHelper", "Colonne profile_image existe déjà");
                }
            }

            if (oldVersion < 3) {
                Log.d("DatabaseHelper", "Migration vers version 3");
                if (!columnExists(db, TABLE_STUDENT, COLUMN_GRADE)) {
                    db.execSQL("ALTER TABLE " + TABLE_STUDENT +
                            " ADD COLUMN " + COLUMN_GRADE + " REAL DEFAULT 0.0");
                    Log.d("DatabaseHelper", "Colonne grade ajoutée");
                }
            }

            if (oldVersion < 4) {
                if (!columnExists(db, TABLE_STUDENT, COLUMN_GRADE)) {
                    db.execSQL("ALTER TABLE " + TABLE_STUDENT +
                            " ADD COLUMN " + COLUMN_GRADE + " REAL DEFAULT 0.0");
                    Log.d("DatabaseHelper", "Colonne grade ajoutée");
                }
            }

        } catch (Exception e) {
            Log.e("DatabaseHelper", "Erreur lors de l'upgrade: " + e.getMessage(), e);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_STUDENT);
            onCreate(db);
        }
    }

    @Override
    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.d("DatabaseHelper", "onDowngrade: oldVersion=" + oldVersion + ", newVersion=" + newVersion);
        onUpgrade(db, oldVersion, newVersion);
    }

    /**
     * Vérifie si une colonne existe dans une table
     */
    private boolean columnExists(SQLiteDatabase db, String tableName, String columnName) {
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("PRAGMA table_info(" + tableName + ")", null);

            if (cursor != null && cursor.moveToFirst()) {
                int nameIndex = cursor.getColumnIndex("name");
                do {
                    String currentColumnName = cursor.getString(nameIndex);
                    if (columnName.equals(currentColumnName)) {
                        Log.d("DatabaseHelper", "Colonne " + columnName + " existe dans " + tableName);
                        return true;
                    }
                } while (cursor.moveToNext());
            }

            Log.d("DatabaseHelper", "Colonne " + columnName + " n'existe pas dans " + tableName);
            return false;

        } catch (Exception e) {
            Log.e("DatabaseHelper", "Erreur vérification colonne: " + e.getMessage(), e);
            return false;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }
}