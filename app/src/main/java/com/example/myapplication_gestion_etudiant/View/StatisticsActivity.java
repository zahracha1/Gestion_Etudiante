package com.example.myapplication_gestion_etudiant.View;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication_gestion_etudiant.Controller.StudentController;
import com.example.myapplication_gestion_etudiant.Entity.Student;
import com.example.myapplication_gestion_etudiant.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;
import java.util.Locale;
import android.view.MenuItem;
import android.content.Intent;

public class StatisticsActivity extends AppCompatActivity {

    private StudentController studentController;
    private BottomNavigationView bottomNavigationView;

    // TextViews
    private TextView tvTotalStudents, tvAverageGrade, tvGradeInfo;
    private TextView tvStudentsWithGrades;
    private TextView tvHighestGrade, tvBestStudent;
    private TextView tvLowestGrade, tvWorstStudent;
    private TextView tvRange0_9, tvRange10_12, tvRange13_15, tvRange16_20;

    // ProgressBars
    private ProgressBar progressAverage;
    private ProgressBar progressRange0_9, progressRange10_12, progressRange13_15, progressRange16_20;

    // Buttons
    private Button btnRefresh, btnManageGrades, btnExport;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        studentController = new StudentController(this);

        initViews();

        setupBottomNavigation();

        setupButtonListeners();

        loadStatistics();
    }

    private void initViews() {

        bottomNavigationView = findViewById(R.id.bottom_navigation);

        btnRefresh = findViewById(R.id.btn_refresh);
        btnManageGrades = findViewById(R.id.btn_manage_grades);
        btnExport = findViewById(R.id.btn_export);

        tvTotalStudents = findViewById(R.id.total_students);
        tvAverageGrade = findViewById(R.id.average_grade);
        tvGradeInfo = findViewById(R.id.grade_info);
        tvStudentsWithGrades = findViewById(R.id.students_with_grades);

        tvHighestGrade = findViewById(R.id.highest_grade);
        tvBestStudent = findViewById(R.id.best_student);
        tvLowestGrade = findViewById(R.id.lowest_grade);
        tvWorstStudent = findViewById(R.id.worst_student);

        tvRange0_9 = findViewById(R.id.range_0_9);
        tvRange10_12 = findViewById(R.id.range_10_12);
        tvRange13_15 = findViewById(R.id.range_13_15);
        tvRange16_20 = findViewById(R.id.range_16_20);

        progressAverage = findViewById(R.id.progress_average);
        progressRange0_9 = findViewById(R.id.progress_0_9);
        progressRange10_12 = findViewById(R.id.progress_10_12);
        progressRange13_15 = findViewById(R.id.progress_13_15);
        progressRange16_20 = findViewById(R.id.progress_16_20);
    }

    private void setupButtonListeners() {
        btnRefresh.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadStatistics();
                Toast.makeText(StatisticsActivity.this,
                        "Statistiques actualisées", Toast.LENGTH_SHORT).show();
            }
        });

        btnManageGrades.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(StatisticsActivity.this, Admin_dash_Activity.class);
                startActivity(intent);
            }
        });

        btnExport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(StatisticsActivity.this,
                        "Export des statistiques (fonctionnalité à venir)",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();

                if (itemId == R.id.nav_home) {
                    Intent intent = new Intent(StatisticsActivity.this, Admin_dash_Activity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                    return true;
                } else if (itemId == R.id.nav_add) {

                    Intent intent = new Intent(StatisticsActivity.this, Add_student_Activity.class);
                    startActivity(intent);
                    return true;
                } else if (itemId == R.id.nav_stats) {

                    return true;
                } else if (itemId == R.id.nav_logout) {
                    logout();
                    return true;
                }
                return false;
            }
        });
        bottomNavigationView.setSelectedItemId(R.id.nav_stats);
    }

    private void logout() {
        Toast.makeText(this, "Déconnexion réussie", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(StatisticsActivity.this, Login_Activity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    private void loadStatistics() {
        List<Student> students = studentController.getAllStudents();

        if (students.isEmpty()) {
            showEmptyState();
            return;
        }
        int totalStudents = students.size();
        int withGrades = 0;
        double totalGrade = 0;
        double highestGrade = 0;
        double lowestGrade = 20;
        String bestStudent = "Aucun";
        String worstStudent = "Aucun";

        int count0_9 = 0, count10_12 = 0, count13_15 = 0, count16_20 = 0;

        for (Student student : students) {
            double grade = student.getGrade();

            if (grade > 0) {
                withGrades++;
                totalGrade += grade;

                if (grade > highestGrade) {
                    highestGrade = grade;
                    bestStudent = getShortName(student.getName());
                }

                if (grade < lowestGrade) {
                    lowestGrade = grade;
                    worstStudent = getShortName(student.getName());
                }

                if (grade <= 9) count0_9++;
                else if (grade <= 12) count10_12++;
                else if (grade <= 15) count13_15++;
                else count16_20++;
            }
        }

        tvTotalStudents.setText(String.valueOf(totalStudents));
        tvStudentsWithGrades.setText(String.valueOf(withGrades));

        if (withGrades > 0) {
            double average = totalGrade / withGrades;
            tvAverageGrade.setText(String.format(Locale.FRENCH, "%.2f", average));
            tvGradeInfo.setText(String.format(Locale.FRENCH,
                    "Basé sur %d/%d étudiants notés", withGrades, totalStudents));
            progressAverage.setProgress((int) average);

            tvHighestGrade.setText(String.format(Locale.FRENCH, "%.2f", highestGrade));
            tvBestStudent.setText(bestStudent);
            tvLowestGrade.setText(String.format(Locale.FRENCH, "%.2f", lowestGrade));
            tvWorstStudent.setText(worstStudent);
            updateGradeDistribution(withGrades, count0_9, count10_12, count13_15, count16_20);

        } else {

            showNoGradesState();
        }
    }

    private void updateGradeDistribution(int totalWithGrades,
                                         int count0_9, int count10_12,
                                         int count13_15, int count16_20) {


        int percent0_9 = (int) ((count0_9 * 100.0) / totalWithGrades);
        int percent10_12 = (int) ((count10_12 * 100.0) / totalWithGrades);
        int percent13_15 = (int) ((count13_15 * 100.0) / totalWithGrades);
        int percent16_20 = (int) ((count16_20 * 100.0) / totalWithGrades);


        tvRange0_9.setText(String.valueOf(count0_9));
        tvRange10_12.setText(String.valueOf(count10_12));
        tvRange13_15.setText(String.valueOf(count13_15));
        tvRange16_20.setText(String.valueOf(count16_20));

        if (progressRange0_9 != null) progressRange0_9.setProgress(percent0_9);
        if (progressRange10_12 != null) progressRange10_12.setProgress(percent10_12);
        if (progressRange13_15 != null) progressRange13_15.setProgress(percent13_15);
        if (progressRange16_20 != null) progressRange16_20.setProgress(percent16_20);

        updatePercentageText(R.id.percent_0_9, percent0_9);
        updatePercentageText(R.id.percent_10_12, percent10_12);
        updatePercentageText(R.id.percent_13_15, percent13_15);
        updatePercentageText(R.id.percent_16_20, percent16_20);
    }

    private void updatePercentageText(int textViewId, int percentage) {
        TextView textView = findViewById(textViewId);
        if (textView != null) {
            textView.setText(String.format(Locale.FRENCH, "%d%%", percentage));
        }
    }

    private String getShortName(String fullName) {
        if (fullName == null || fullName.isEmpty()) {
            return "Inconnu";
        }

        String[] parts = fullName.split("\\s+");
        if (parts.length >= 2) {
            return parts[0] + " " + parts[1].charAt(0) + ".";
        }
        return parts[0];
    }

    private void showEmptyState() {
        tvTotalStudents.setText("0");
        tvStudentsWithGrades.setText("0");
        tvAverageGrade.setText("N/A");
        tvGradeInfo.setText("Aucun étudiant enregistré");
        tvHighestGrade.setText("--");
        tvBestStudent.setText("--");
        tvLowestGrade.setText("--");
        tvWorstStudent.setText("--");

        Toast.makeText(this, "Aucun étudiant enregistré", Toast.LENGTH_SHORT).show();
    }

    private void showNoGradesState() {
        tvAverageGrade.setText("N/A");
        tvGradeInfo.setText("Aucune note enregistrée");
        tvHighestGrade.setText("--");
        tvBestStudent.setText("--");
        tvLowestGrade.setText("--");
        tvWorstStudent.setText("--");

        // Réinitialiser la distribution
        tvRange0_9.setText("0");
        tvRange10_12.setText("0");
        tvRange13_15.setText("0");
        tvRange16_20.setText("0");

        if (progressRange0_9 != null) progressRange0_9.setProgress(0);
        if (progressRange10_12 != null) progressRange10_12.setProgress(0);
        if (progressRange13_15 != null) progressRange13_15.setProgress(0);
        if (progressRange16_20 != null) progressRange16_20.setProgress(0);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStatistics();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (studentController != null) {
            studentController.close();
        }
    }
}