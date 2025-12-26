package com.example.myapplication_gestion_etudiant.View;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication_gestion_etudiant.Controller.StudentController;
import com.example.myapplication_gestion_etudiant.Entity.Student;
import com.example.myapplication_gestion_etudiant.R;

public class Student_dashboard_Activity extends AppCompatActivity {

    private StudentController studentController;
    private Student currentStudent;

    // Views
    private ImageView profileImageView;
    private TextView studentNameTextView, studentMatriculeTextView;
    private TextView studentBirthdateTextView, studentGenderTextView;
    private TextView studentPhoneTextView, studentAddressTextView;
    private TextView studentYearTextView, studentFieldTextView, studentClassTextView;
    private TextView studentEmailTextView, studentIdTextView;
    private Button logoutButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_dashboard);

        // Initialiser le controller
        studentController = new StudentController(this);

        // Initialiser les vues
        initViews();

        // Récupérer l'étudiant depuis l'Intent
        getStudentFromIntent();

        // Remplir les informations de l'étudiant
        if (currentStudent != null) {
            populateStudentData();
        } else {
            // Si aucun étudiant n'est passé, fermer l'activité
            Toast.makeText(this, "Aucun étudiant sélectionné", Toast.LENGTH_SHORT).show();
            finish();
        }

        // Configurer les listeners
        setupListeners();
    }

    private void initViews() {
        profileImageView = findViewById(R.id.profile_image);
        studentNameTextView = findViewById(R.id.student_name);
        studentMatriculeTextView = findViewById(R.id.student_matricule);

        studentBirthdateTextView = findViewById(R.id.student_birthdate);
        studentGenderTextView = findViewById(R.id.student_gender);
        studentPhoneTextView = findViewById(R.id.student_phone);
        studentAddressTextView = findViewById(R.id.student_address);

        studentYearTextView = findViewById(R.id.student_year);
        studentFieldTextView = findViewById(R.id.student_field);
        studentClassTextView = findViewById(R.id.student_class);

        studentEmailTextView = findViewById(R.id.student_email);
        studentIdTextView = findViewById(R.id.student_id);

        logoutButton = findViewById(R.id.btn_logout);
    }

    private void getStudentFromIntent() {
        Intent intent = getIntent();
        if (intent != null) {
            // Essayer de récupérer l'étudiant directement
            if (intent.hasExtra("student")) {
                currentStudent = (Student) intent.getSerializableExtra("student");
                Log.d("StudentDashboard", "Étudiant récupéré depuis Intent: " +
                        (currentStudent != null ? currentStudent.getName() : "null"));
            }
            // Sinon, récupérer par ID ou email
            else if (intent.hasExtra("student_id")) {
                int studentId = intent.getIntExtra("student_id", -1);
                if (studentId != -1) {
                    currentStudent = studentController.getStudentById(studentId);
                    Log.d("StudentDashboard", "Étudiant chargé depuis BD par ID: " + studentId);
                }
            }
            else if (intent.hasExtra("student_email")) {
                String studentEmail = intent.getStringExtra("student_email");
                if (studentEmail != null) {
                    // Vous devrez ajouter cette méthode dans StudentController
                    // currentStudent = studentController.getStudentByEmail(studentEmail);
                    Log.d("StudentDashboard", "Email reçu: " + studentEmail);
                }
            }
            // Pour le login étudiant simple
            else if (intent.hasExtra("is_student_login") && intent.getBooleanExtra("is_student_login", false)) {
                // Simuler un étudiant pour le login "etudiant/0000"
                currentStudent = new Student(
                        "Étudiant Test",
                        "2ème Année",
                        "Informatique",
                        "etudiant@university.ma",
                        "2000-01-01",
                        "E12345",
                        "123 Rue de l'Université, Ville",
                        "Non spécifié",
                        "0612345678"
                );
                currentStudent.setId(999); // ID temporaire
                Log.d("StudentDashboard", "Étudiant de test créé pour login");
            }
        }

        if (currentStudent == null) {
            Log.e("StudentDashboard", "Aucun étudiant trouvé dans l'Intent");
        }
    }

    private void populateStudentData() {
        try {
            Log.d("StudentDashboard", "Remplissage données pour: " + currentStudent.getName());

            // Nom
            studentNameTextView.setText(currentStudent.getName());

            // Matricule
            String matricule = currentStudent.getMatricule();
            studentMatriculeTextView.setText("Matricule: " +
                    (matricule != null && !matricule.isEmpty() ? matricule : "Non spécifié"));

            // Date de naissance
            String birthdate = currentStudent.getDateNaissance();
            studentBirthdateTextView.setText(birthdate != null && !birthdate.isEmpty() ?
                    birthdate : "Non spécifié");

            // Genre
            String gender = currentStudent.getGenre();
            studentGenderTextView.setText(gender != null && !gender.isEmpty() ?
                    gender : "Non spécifié");

            // Téléphone
            String phone = currentStudent.getTelephone();
            studentPhoneTextView.setText(phone != null && !phone.isEmpty() ?
                    phone : "Non spécifié");

            // Adresse
            String address = currentStudent.getAdresse();
            studentAddressTextView.setText(address != null && !address.isEmpty() ?
                    address : "Non spécifiée");

            // Année d'étude
            String year = currentStudent.getYear();
            studentYearTextView.setText(year != null && !year.isEmpty() ?
                    year : "Non spécifiée");

            // Filière
            String field = currentStudent.getField();
            studentFieldTextView.setText(field != null && !field.isEmpty() ?
                    field : "Non spécifiée");

            // Classe (année + filière)
            String yearField = (year != null ? year : "") +
                    (field != null && !field.isEmpty() ? " - " + field : "");
            studentClassTextView.setText(!yearField.isEmpty() ? yearField : "Non spécifiée");

            // Email
            String email = currentStudent.getEmail();
            studentEmailTextView.setText(email != null && !email.isEmpty() ?
                    email : "Non spécifié");

            // ID
            studentIdTextView.setText("#" + currentStudent.getId());

            // Image de profil
            if (currentStudent.hasProfileImage()) {
                try {
                    Bitmap bitmap = BitmapFactory.decodeByteArray(
                            currentStudent.getProfileImage(),
                            0,
                            currentStudent.getProfileImage().length
                    );
                    if (bitmap != null) {
                        profileImageView.setImageBitmap(bitmap);
                        Log.d("StudentDashboard", "Image de profil chargée");
                    }
                } catch (Exception e) {
                    Log.e("StudentDashboard", "Erreur chargement image: " + e.getMessage());
                    profileImageView.setImageResource(R.drawable.default_profile);
                }
            } else {
                profileImageView.setImageResource(R.drawable.default_profile);
                Log.d("StudentDashboard", "Image par défaut utilisée");
            }

            Log.d("StudentDashboard", "Données de l'étudiant affichées avec succès");

        } catch (Exception e) {
            Log.e("StudentDashboard", "Erreur populateStudentData: " + e.getMessage(), e);
            Toast.makeText(this, "Erreur d'affichage des données", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupListeners() {
        logoutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logout();
            }
        });

        // Optionnel: Clic sur l'image pour agrandir
        profileImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (currentStudent != null && currentStudent.hasProfileImage()) {
                    showFullSizeImage();
                } else {
                    Toast.makeText(Student_dashboard_Activity.this,
                            "Aucune photo de profil", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void logout() {
        Toast.makeText(this, "Déconnexion réussie", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(Student_dashboard_Activity.this, Login_Activity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    private void showFullSizeImage() {
        // Créer une activité ou dialog pour afficher l'image en grand
        Toast.makeText(this, "Affichage de la photo en grand", Toast.LENGTH_SHORT).show();
        // Vous pouvez implémenter une ImageView zoomable ici
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (studentController != null) {
            studentController.close();
        }
    }
}