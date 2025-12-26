package com.example.myapplication_gestion_etudiant.View;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.myapplication_gestion_etudiant.Controller.StudentController;
import com.example.myapplication_gestion_etudiant.R;
import com.example.myapplication_gestion_etudiant.Entity.Student;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class Add_student_Activity extends AppCompatActivity {

    private StudentController studentController;

    private EditText inputNom, inputPrenom, inputDateNaissance;
    private EditText inputEmail, inputTelephone, inputAdresse;
    private EditText inputMatricule, inputClasse, inputGrade;
    private RadioGroup radioGroupGenre;
    private RadioButton radioHomme, radioFemme;
    private Button btnSave, btnBack, btnNext, btnPrevious, btnChoosePhoto;
    private TextView step1, step2, step3, step4, tvTitle;
    private LinearLayout step1Container, step2Container, step3Container, step4Container;
    private ImageView imageProfile;

    private int currentStep = 1;
    private boolean isEditMode = false;
    private Student studentToEdit = null;
    private int editPosition = -1;

    private static final int PICK_IMAGE_REQUEST = 1;
    private static final int REQUEST_PERMISSION_READ_EXTERNAL_STORAGE = 2;
    private Bitmap profileImageBitmap = null;
    private byte[] profileImageBytes = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_student);

        studentController = new StudentController(this);
        initViews();
        checkEditMode();
        setupListeners();
        updateStepDisplay();

        if (isEditMode && studentToEdit != null && studentToEdit.hasProfileImage()) {
            Bitmap bitmap = BitmapFactory.decodeByteArray(studentToEdit.getProfileImage(), 0, studentToEdit.getProfileImage().length);
            imageProfile.setImageBitmap(bitmap);
            profileImageBytes = studentToEdit.getProfileImage();
        }
    }

    private void initViews() {
        inputNom = findViewById(R.id.inputNom);
        inputPrenom = findViewById(R.id.inputPrenom);
        inputDateNaissance = findViewById(R.id.inputDateNaissance);
        inputEmail = findViewById(R.id.inputEmail);
        inputTelephone = findViewById(R.id.inputTelephone);
        inputAdresse = findViewById(R.id.inputAdresse);
        inputMatricule = findViewById(R.id.inputMatricule);
        inputClasse = findViewById(R.id.inputClasse);

        try {
            inputGrade = findViewById(R.id.inputGrade);
        } catch (Exception e) {
            inputGrade = new EditText(this);
            inputGrade.setId(View.generateViewId());
            inputGrade.setHint("Note (sur 20)");
            inputGrade.setInputType(android.text.InputType.TYPE_CLASS_NUMBER |
                    android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            params.setMargins(0, 16, 0, 16);
            inputGrade.setLayoutParams(params);
            inputGrade.setPadding(16, 16, 16, 16);
            inputGrade.setBackgroundResource(R.drawable.edit_text_background);

            if (step3Container != null) {

                TextView label = new TextView(this);
                label.setText("Note (sur 20)");
                label.setTextSize(16);
                label.setTextColor(getResources().getColor(R.color.text_dark));
                step3Container.addView(label);
                step3Container.addView(inputGrade);
            }
        }

        radioGroupGenre = findViewById(R.id.radioGroupGenre);
        radioHomme = findViewById(R.id.radioHomme);
        radioFemme = findViewById(R.id.radioFemme);

        btnSave = findViewById(R.id.btnSave);
        btnBack = findViewById(R.id.btnBack);
        btnNext = findViewById(R.id.btnNext);
        btnPrevious = findViewById(R.id.btnPrevious);
        btnChoosePhoto = findViewById(R.id.btnChoosePhoto);

        step1 = findViewById(R.id.step1);
        step2 = findViewById(R.id.step2);
        step3 = findViewById(R.id.step3);
        step4 = findViewById(R.id.step4);
        tvTitle = findViewById(R.id.tvTitle);

        step1Container = findViewById(R.id.step1Container);
        step2Container = findViewById(R.id.step2Container);
        step3Container = findViewById(R.id.step3Container);
        step4Container = findViewById(R.id.step4Container);

        imageProfile = findViewById(R.id.imageProfile);
    }

    private void checkEditMode() {
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("student_to_edit")) {
            isEditMode = true;
            studentToEdit = (Student) intent.getSerializableExtra("student_to_edit");
            editPosition = intent.getIntExtra("edit_position", -1);

            if (studentToEdit != null) {
                tvTitle.setText("Modifier un étudiant");
                fillStudentData();

                if (intent.hasExtra("profile_image")) {
                    profileImageBytes = intent.getByteArrayExtra("profile_image");
                    if (profileImageBytes != null) {
                        Bitmap bitmap = BitmapFactory.decodeByteArray(profileImageBytes, 0, profileImageBytes.length);
                        imageProfile.setImageBitmap(bitmap);
                        studentToEdit.setProfileImage(profileImageBytes);
                    }
                }
            }
        }
    }

    private void fillStudentData() {
        if (studentToEdit != null) {
            String[] nameParts = studentToEdit.getName().split(" ", 2);
            if (nameParts.length > 0) inputNom.setText(nameParts[0]);
            if (nameParts.length > 1) inputPrenom.setText(nameParts[1]);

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
            if (yearField.contains("-")) {
                inputClasse.setText(yearField.trim());
            } else {
                inputClasse.setText(studentToEdit.getYear() + " - " + studentToEdit.getField());
            }

            inputEmail.setText(studentToEdit.getEmail());

            double grade = studentToEdit.getGrade();
            inputGrade.setText(grade > 0 ? String.valueOf(grade) : "");

            btnSave.setText("Modifier");
        }
    }

    private void setupListeners() {
        btnNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (validateCurrentStep()) {
                    currentStep++;
                    updateStepDisplay();
                }
            }
        });

        btnPrevious.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                currentStep--;
                updateStepDisplay();
            }
        });

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveOrUpdateStudent();
            }
        });

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnChoosePhoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                choosePhoto();
            }
        });
    }

    private void choosePhoto() {
        String permission;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permission = Manifest.permission.READ_MEDIA_IMAGES;
        } else {
            permission = Manifest.permission.READ_EXTERNAL_STORAGE;
        }
        if (ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED) {
            openImagePicker();
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{permission},
                    REQUEST_PERMISSION_READ_EXTERNAL_STORAGE);
        }
    }

    private void openImagePicker() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Sélectionnez une image"), PICK_IMAGE_REQUEST);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PERMISSION_READ_EXTERNAL_STORAGE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openImagePicker();
            } else {
                Toast.makeText(this, "Permission refusée pour accéder aux photos", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri imageUri = data.getData();
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);

                // Vérifier la taille de l'image (max 2MB)
                ByteArrayOutputStream stream = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, stream);
                byte[] byteArray = stream.toByteArray();

                if (byteArray.length > 2 * 1024 * 1024) { // 2MB
                    Toast.makeText(this, "L'image est trop grande. Taille max: 2MB", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Stocker l'image
                profileImageBitmap = bitmap;
                profileImageBytes = byteArray;

                // Afficher l'image dans l'ImageView
                imageProfile.setImageBitmap(bitmap);

                Toast.makeText(this, "Photo sélectionnée avec succès", Toast.LENGTH_SHORT).show();

            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Erreur lors du chargement de l'image", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void updateStepDisplay() {
        updateStepIndicator();

        step1Container.setVisibility(currentStep == 1 ? View.VISIBLE : View.GONE);
        step2Container.setVisibility(currentStep == 2 ? View.VISIBLE : View.GONE);
        step3Container.setVisibility(currentStep == 3 ? View.VISIBLE : View.GONE);
        step4Container.setVisibility(currentStep == 4 ? View.VISIBLE : View.GONE);

        updateNavigationButtons();

        updateStepTitle();
    }

    private void updateStepIndicator() {

        step1.setBackgroundResource(R.drawable.circle_step_inactive);
        step1.setTextColor(getResources().getColor(R.color.purple));
        step2.setBackgroundResource(R.drawable.circle_step_inactive);
        step2.setTextColor(getResources().getColor(R.color.purple));
        step3.setBackgroundResource(R.drawable.circle_step_inactive);
        step3.setTextColor(getResources().getColor(R.color.purple));
        step4.setBackgroundResource(R.drawable.circle_step_inactive);
        step4.setTextColor(getResources().getColor(R.color.purple));


        switch (currentStep) {
            case 1:
                step1.setBackgroundResource(R.drawable.circle_step_active);
                step1.setTextColor(getResources().getColor(android.R.color.white));
                break;
            case 2:
                step2.setBackgroundResource(R.drawable.circle_step_active);
                step2.setTextColor(getResources().getColor(android.R.color.white));
                break;
            case 3:
                step3.setBackgroundResource(R.drawable.circle_step_active);
                step3.setTextColor(getResources().getColor(android.R.color.white));
                break;
            case 4:
                step4.setBackgroundResource(R.drawable.circle_step_active);
                step4.setTextColor(getResources().getColor(android.R.color.white));
                break;
        }
    }

    private void updateNavigationButtons() {
        if (currentStep == 1) {
            btnPrevious.setVisibility(View.GONE);
            btnNext.setVisibility(View.VISIBLE);
            btnSave.setVisibility(View.GONE);
        } else if (currentStep == 2 || currentStep == 3) {
            btnPrevious.setVisibility(View.VISIBLE);
            btnNext.setVisibility(View.VISIBLE);
            btnSave.setVisibility(View.GONE);
        } else if (currentStep == 4) {
            btnPrevious.setVisibility(View.VISIBLE);
            btnNext.setVisibility(View.GONE);
            btnSave.setVisibility(View.VISIBLE);
        }
    }

    private void updateStepTitle() {
        switch (currentStep) {
            case 1:
                tvTitle.setText("Informations Personnelles");
                break;
            case 2:
                tvTitle.setText("Informations de Contact");
                break;
            case 3:
                tvTitle.setText("Informations Académiques");
                break;
            case 4:
                tvTitle.setText("Photo de Profil");
                break;
        }
    }

    private boolean validateCurrentStep() {
        switch (currentStep) {
            case 1:
                return validateStep1();
            case 2:
                return validateStep2();
            case 3:
                return validateStep3();
            case 4:
                return validateStep4();
        }
        return false;
    }

    private boolean validateStep1() {
        boolean valid = true;

        if (inputNom.getText().toString().trim().isEmpty()) {
            inputNom.setError("Le nom est obligatoire");
            inputNom.requestFocus();
            valid = false;
        }

        if (inputPrenom.getText().toString().trim().isEmpty()) {
            inputPrenom.setError("Le prénom est obligatoire");
            inputPrenom.requestFocus();
            valid = false;
        }

        return valid;
    }

    private boolean validateStep2() {
        boolean valid = true;

        String email = inputEmail.getText().toString().trim();
        if (email.isEmpty()) {
            inputEmail.setError("L'email est obligatoire");
            inputEmail.requestFocus();
            valid = false;
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            inputEmail.setError("Email invalide");
            inputEmail.requestFocus();
            valid = false;
        }

        String telephone = inputTelephone.getText().toString().trim();
        if (telephone.isEmpty()) {
            inputTelephone.setError("Le téléphone est obligatoire");
            inputTelephone.requestFocus();
            valid = false;
        } else {
            String phoneDigits = telephone.replaceAll("[^0-9]", "");
            if (phoneDigits.length() < 8) {
                inputTelephone.setError("Numéro invalide (8 chiffres minimum)");
                inputTelephone.requestFocus();
                valid = false;
            }
        }

        return valid;
    }

    private boolean validateStep3() {
        boolean valid = true;

        if (inputMatricule.getText().toString().trim().isEmpty()) {
            inputMatricule.setError("Le matricule est obligatoire");
            inputMatricule.requestFocus();
            valid = false;
        }

        if (inputClasse.getText().toString().trim().isEmpty()) {
            inputClasse.setError("La classe est obligatoire");
            inputClasse.requestFocus();
            valid = false;
        }

        return valid;
    }

    private boolean validateStep4() {
        // La photo est optionnelle, donc toujours valide
        return true;
    }

    private void saveOrUpdateStudent() {
        if (!validateAllSteps()) {
            return;
        }

        String nom = inputNom.getText().toString().trim();
        String prenom = inputPrenom.getText().toString().trim();
        String dateNaissance = inputDateNaissance.getText().toString().trim();
        String matricule = inputMatricule.getText().toString().trim();
        String adresse = inputAdresse.getText().toString().trim();
        String telephone = inputTelephone.getText().toString().trim();
        String classe = inputClasse.getText().toString().trim();
        String email = inputEmail.getText().toString().trim();

        double grade = 0.0;
        try {
            String gradeText = inputGrade.getText().toString().trim();
            if (!gradeText.isEmpty()) {
                grade = Double.parseDouble(gradeText);

                if (grade < 0 || grade > 20) {
                    Toast.makeText(this, "La note doit être entre 0 et 20", Toast.LENGTH_SHORT).show();
                    return;
                }
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Format de note invalide", Toast.LENGTH_SHORT).show();
            return;
        }

        Log.d("AddStudent", "Nom: " + nom);
        Log.d("AddStudent", "Prenom: " + prenom);
        Log.d("AddStudent", "Email: " + email);
        Log.d("AddStudent", "Matricule: " + matricule);
        Log.d("AddStudent", "Grade: " + grade);

        if (nom.isEmpty() || prenom.isEmpty() || email.isEmpty() || matricule.isEmpty()) {
            Toast.makeText(this, "Tous les champs obligatoires doivent être remplis",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String genre = "";
        int selectedId = radioGroupGenre.getCheckedRadioButtonId();
        if (selectedId == R.id.radioHomme) {
            genre = "Homme";
        } else if (selectedId == R.id.radioFemme) {
            genre = "Femme";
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

        String fullName = nom + " " + prenom;
        Log.d("AddStudent", "Nom complet créé: " + fullName);


        Student student;

        if (isEditMode && studentToEdit != null) {
            // Mode édition
            student = studentToEdit;
            student.setName(fullName);
            student.setYear(year);
            student.setField(field);
            student.setEmail(email);
            student.setDateNaissance(dateNaissance);
            student.setMatricule(matricule);
            student.setAdresse(adresse);
            student.setGenre(genre);
            student.setTelephone(telephone);
            student.setGrade(grade); // IMPORTANT: Ajouter la note

            Log.d("AddStudent", "Étudiant en édition: " + student.toString());

            if (profileImageBytes != null) {
                byte[] compressedImage = compressImage(profileImageBytes);
                student.setProfileImage(compressedImage);
                Log.d("AddStudent", "Nouvelle image ajoutée");
            }
        } else {

            Log.d("AddStudent", "Création nouvel étudiant avec constructeur...");

            // Vérifier que les valeurs ne sont pas null
            if (fullName == null) fullName = "";
            if (year == null) year = "";
            if (field == null) field = "";
            if (email == null) email = "";
            if (dateNaissance == null) dateNaissance = "";
            if (matricule == null) matricule = "";
            if (adresse == null) adresse = "";
            if (genre == null) genre = "";
            if (telephone == null) telephone = "";

            student = new Student(
                    fullName,           // nom complet
                    year,               // année
                    field,              // filière
                    email,              // email
                    dateNaissance,      // date de naissance
                    matricule,          // matricule
                    adresse,            // adresse
                    genre,              // genre
                    telephone,          // téléphone
                    grade               // note
            );

            Log.d("AddStudent", "Étudiant créé: " + student.toString());

            // Ajouter la photo si elle existe
            if (profileImageBytes != null) {
                // COMPRESSER l'image
                byte[] compressedImage = compressImage(profileImageBytes);
                student.setProfileImage(compressedImage);
                Log.d("AddStudent", "Image compressée ajoutée");
            }
        }

        Log.d("AddStudent", "=== AVANT INSERTION ===");
        Log.d("AddStudent", "Nom: " + student.getName());
        Log.d("AddStudent", "Année: " + student.getYear());
        Log.d("AddStudent", "Filière: " + student.getField());
        Log.d("AddStudent", "Email: " + student.getEmail());
        Log.d("AddStudent", "Grade: " + student.getGrade());
        Log.d("AddStudent", "ID: " + student.getId());
        Log.d("AddStudent", "=========================");

        if (isEditMode) {
            int rowsUpdated = studentController.updateStudent(student);
            Log.d("AddStudent", "Lignes mises à jour: " + rowsUpdated);

            if (rowsUpdated > 0) {
                Intent resultIntent = new Intent();
                resultIntent.putExtra("updated_student", student);
                resultIntent.putExtra("edit_position", editPosition);

                // IMPORTANT: Passer aussi l'image compressée
                if (student.hasProfileImage()) {
                    resultIntent.putExtra("profile_image", student.getProfileImage());
                    Log.d("AddStudent", "Image passée dans l'Intent: " +
                            student.getProfileImage().length + " bytes");
                }

                setResult(RESULT_OK, resultIntent);
                Toast.makeText(this, "Étudiant modifié avec succès", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Erreur lors de la modification", Toast.LENGTH_SHORT).show();
            }
        } else {
            // Ajouter un nouvel étudiant
            long newId = studentController.addStudent(student);

            Log.d("AddStudent", "Résultat addStudent: ID = " + newId);

            if (newId != -1) {
                student.setId((int) newId);
                Log.d("AddStudent", "Étudiant ajouté avec ID: " + newId);

                Intent resultIntent = new Intent();
                resultIntent.putExtra("new_student", student);

                if (student.hasProfileImage()) {
                    resultIntent.putExtra("profile_image", student.getProfileImage());
                    Log.d("AddStudent", "Image passée dans l'Intent: " +
                            student.getProfileImage().length + " bytes");
                }

                setResult(RESULT_OK, resultIntent);
                Toast.makeText(this, "Étudiant ajouté avec succès", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Log.e("AddStudent", "Erreur lors de l'ajout dans la BD");
                Toast.makeText(this, "Erreur lors de l'ajout de l'étudiant",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

    private boolean validateAllSteps() {
        for (int i = 1; i <= 4; i++) {
            currentStep = i;
            if (!validateCurrentStep()) {
                updateStepDisplay();
                return false;
            }
        }
        return true;
    }

    /**
     * Compresse l'image pour éviter TransactionTooLargeException
     */
    private byte[] compressImage(byte[] originalImage) {
        try {
            // Convertir bytes en Bitmap
            Bitmap originalBitmap = BitmapFactory.decodeByteArray(originalImage, 0, originalImage.length);

            // Redimensionner si trop grand (max 500x500)
            int maxDimension = 500;
            int width = originalBitmap.getWidth();
            int height = originalBitmap.getHeight();

            float scale = Math.min((float) maxDimension / width, (float) maxDimension / height);
            if (scale < 1) {
                int newWidth = (int) (width * scale);
                int newHeight = (int) (height * scale);

                Bitmap scaledBitmap = Bitmap.createScaledBitmap(originalBitmap, newWidth, newHeight, true);
                originalBitmap.recycle();
                originalBitmap = scaledBitmap;
            }

            // Compresser en JPEG avec qualité 70%
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            originalBitmap.compress(Bitmap.CompressFormat.JPEG, 70, outputStream);

            byte[] compressedBytes = outputStream.toByteArray();

            Log.d("AddStudent", "Image compressée: " + originalImage.length +
                    " -> " + compressedBytes.length + " bytes");

            // Vérifier si toujours trop grand
            if (compressedBytes.length > 1000000) { // 1MB max
                Log.w("AddStudent", "Image toujours trop grande après compression: " +
                        compressedBytes.length + " bytes");
                // Forcer une compression plus forte
                outputStream = new ByteArrayOutputStream();
                originalBitmap.compress(Bitmap.CompressFormat.JPEG, 50, outputStream);
                compressedBytes = outputStream.toByteArray();
                Log.d("AddStudent", "Image recompressée: " + compressedBytes.length + " bytes");
            }

            originalBitmap.recycle();
            return compressedBytes;

        } catch (Exception e) {
            Log.e("AddStudent", "Erreur compression image: " + e.getMessage(), e);
            return originalImage; // Retourner l'original en cas d'erreur
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (studentController != null) {
            studentController.close();
        }
    }
}