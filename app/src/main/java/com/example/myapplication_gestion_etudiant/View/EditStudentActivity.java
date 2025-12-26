package com.example.myapplication_gestion_etudiant.View;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication_gestion_etudiant.R;
import com.example.myapplication_gestion_etudiant.Entity.Student;

public class EditStudentActivity extends AppCompatActivity {

    private EditText inputNom, inputPrenom, inputDateNaissance, inputMatricule;
    private EditText inputAdresse, inputTelephone, inputClasse, inputEmail;
    private RadioGroup radioGroupGenre;
    private RadioButton radioHomme, radioFemme;
    private Button btnUpdateStudent, btnCancel, btnBack;

    private Student studentToEdit;
    private int editPosition = -1;
    private String originalFullName;
    private byte[] profileImageBytes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_student);

        initViews();

        getStudentData();

        setupListeners();
    }

    private void initViews() {

        inputNom = findViewById(R.id.inputNom);
        inputPrenom = findViewById(R.id.inputPrenom);
        inputDateNaissance = findViewById(R.id.inputDateNaissance);
        inputMatricule = findViewById(R.id.inputMatricule);
        inputAdresse = findViewById(R.id.inputAdresse);
        inputTelephone = findViewById(R.id.inputTelephone);
        inputClasse = findViewById(R.id.inputClasse);
        inputEmail = findViewById(R.id.inputEmail);


        radioGroupGenre = findViewById(R.id.radioGroupGenre);
        radioHomme = findViewById(R.id.radioHomme);
        radioFemme = findViewById(R.id.radioFemme);


        btnUpdateStudent = findViewById(R.id.btnUpdateStudent);
        btnCancel = findViewById(R.id.btnCancel);
        btnBack = findViewById(R.id.btnBack);
    }

    private void getStudentData() {
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("student_to_edit")) {
            studentToEdit = (Student) intent.getSerializableExtra("student_to_edit");
            editPosition = intent.getIntExtra("edit_position", -1);

            if (studentToEdit != null) {
                originalFullName = studentToEdit.getName();

                String[] nameParts = splitFullName(studentToEdit.getName());
                if (nameParts.length > 0) {
                    inputNom.setText(nameParts[0]); // Nom
                }
                if (nameParts.length > 1) {
                    inputPrenom.setText(nameParts[1]); // Prénom
                }
                if (studentToEdit.hasProfileImage()) {
                    profileImageBytes = studentToEdit.getProfileImage();
                }

                inputDateNaissance.setText(studentToEdit.getDateNaissance());
                inputMatricule.setText(studentToEdit.getMatricule());
                inputAdresse.setText(studentToEdit.getAdresse());
                inputTelephone.setText(studentToEdit.getTelephone());


                String genre = studentToEdit.getGenre();
                if (genre != null) {
                    if (genre.equalsIgnoreCase("Homme")) {
                        radioHomme.setChecked(true);
                    } else if (genre.equalsIgnoreCase("Femme")) {
                        radioFemme.setChecked(true);
                    }
                }

                String yearField = studentToEdit.getYear();
                String field = studentToEdit.getField();

                String classeText = "";
                if (yearField != null && !yearField.isEmpty() && field != null && !field.isEmpty()) {
                    classeText = yearField + " - " + field;
                } else if (yearField != null && !yearField.isEmpty()) {
                    classeText = yearField;
                } else if (field != null && !field.isEmpty()) {
                    classeText = field;
                }

                inputClasse.setText(classeText);
                inputEmail.setText(studentToEdit.getEmail());
            }
        }
    }

    private String[] splitFullName(String fullName) {
        if (fullName == null || fullName.isEmpty()) {
            return new String[]{"", ""};
        }

        String[] parts = fullName.split("\\s+", 2);
        if (parts.length == 1) {
            return new String[]{parts[0], ""};
        }
        return parts;
    }

    private void setupListeners() {

        btnUpdateStudent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateStudent();
            }
        });


        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void updateStudent() {

        String nom = inputNom.getText().toString().trim();
        String prenom = inputPrenom.getText().toString().trim();
        String dateNaissance = inputDateNaissance.getText().toString().trim();
        String matricule = inputMatricule.getText().toString().trim();
        String adresse = inputAdresse.getText().toString().trim();
        String telephone = inputTelephone.getText().toString().trim();
        String classe = inputClasse.getText().toString().trim();
        String email = inputEmail.getText().toString().trim();


        String genre = "";
        int selectedId = radioGroupGenre.getCheckedRadioButtonId();
        if (selectedId == R.id.radioHomme) {
            genre = "Homme";
        } else if (selectedId == R.id.radioFemme) {
            genre = "Femme";
        }


        if (nom.isEmpty()) {
            inputNom.setError("Le nom est obligatoire");
            inputNom.requestFocus();
            return;
        }

        if (prenom.isEmpty()) {
            inputPrenom.setError("Le prénom est obligatoire");
            inputPrenom.requestFocus();
            return;
        }

        if (matricule.isEmpty()) {
            inputMatricule.setError("Le matricule est obligatoire");
            inputMatricule.requestFocus();
            return;
        }

        if (classe.isEmpty()) {
            inputClasse.setError("La classe est obligatoire");
            inputClasse.requestFocus();
            return;
        }

        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            inputEmail.setError("Email invalide");
            inputEmail.requestFocus();
            return;
        }

        if (telephone.isEmpty()) {
            inputTelephone.setError("Le téléphone est obligatoire");
            inputTelephone.requestFocus();
            return;
        }

        String phoneDigits = telephone.replaceAll("[^0-9]", "");
        if (phoneDigits.length() < 8) {
            inputTelephone.setError("Numéro de téléphone invalide (8 chiffres minimum)");
            inputTelephone.requestFocus();
            return;
        }

        String year = "";
        String field = "";
        if (classe.contains("-")) {
            String[] parts = classe.split("-", 2);
            if (parts.length > 0) year = parts[0].trim();
            if (parts.length > 1) field = parts[1].trim();
        } else {
            year = classe;
            field = "Non spécifié";
        }

        // Créer le nom complet
        String fullName = nom + " " + prenom;

        // Créer l'étudiant modifié avec tous les champs
        Student updatedStudent = new Student(
                fullName,           // nom complet
                year,               // année
                field,              // filière
                email,              // email
                dateNaissance,      // date de naissance
                matricule,          // matricule
                adresse,            // adresse
                genre,              // genre
                telephone           // téléphone
        );

        updatedStudent.setId(studentToEdit.getId());
        if (studentToEdit.hasProfileImage()) {
            updatedStudent.setProfileImage(studentToEdit.getProfileImage());
        }

        Intent resultIntent = new Intent();
        resultIntent.putExtra("updated_student", updatedStudent);
        resultIntent.putExtra("edit_position", editPosition);
        resultIntent.putExtra("original_name", originalFullName);


        setResult(RESULT_OK, resultIntent);
        Toast.makeText(this, "Étudiant modifié avec succès", Toast.LENGTH_SHORT).show();
        finish();
    }
}