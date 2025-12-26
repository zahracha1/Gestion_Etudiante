package com.example.myapplication_gestion_etudiant.View;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication_gestion_etudiant.Controller.StudentController;
import com.example.myapplication_gestion_etudiant.R;
import com.example.myapplication_gestion_etudiant.Entity.Student;
import com.example.myapplication_gestion_etudiant.Adapter.StudentAdapter;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

public class Admin_dash_Activity extends AppCompatActivity {
    private StudentController studentController;

    private Button btnAddStudent, logoutBtn;
    private SearchView searchStudent;
    private RecyclerView studentsRecyclerView;
    private TextView tvEmptyList;
    private StudentAdapter studentAdapter;
    private List<Student> studentList;
    private List<Student> filteredList;

    private static final int ADD_STUDENT_REQUEST = 1;
    private static final int EDIT_STUDENT_REQUEST = 2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dash);

        try {
            studentController = new StudentController(this);

            initViews();

            setupBottomNavigation();

            loadStudentsFromDatabase();

            setupRecyclerView();

            setupListeners();

            setupSearchView();

            updateEmptyState();

            Log.d("AdminDash", "Activité créée avec succès");

        } catch (Exception e) {
            Log.e("AdminDash", "Erreur dans onCreate: " + e.getMessage(), e);
            Toast.makeText(this, "Erreur d'initialisation: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    private void initViews() {
        btnAddStudent = findViewById(R.id.add_student_btn);
        logoutBtn = findViewById(R.id.logout_btn);
        searchStudent = findViewById(R.id.searchStudent);
        studentsRecyclerView = findViewById(R.id.students_recycler_view);
        tvEmptyList = findViewById(R.id.tvEmptyList);
    }



    private void loadStudentsFromDatabase() {
        try {
            Log.d("AdminDash", "Chargement des étudiants depuis la BD...");
            studentList = studentController.getAllStudents();

            if (studentList == null) {
                studentList = new ArrayList<>();
                Log.d("AdminDash", "studentList était null, création nouvelle liste");
            }

            Log.d("AdminDash", "Nombre d'étudiants chargés: " + studentList.size());

            for (Student student : studentList) {
                Log.d("AdminDash", "Étudiant: " + student.getName() +
                        " (ID: " + student.getId() +
                        ", Email: " + student.getEmail() + ")");
            }

            if (studentList.isEmpty()) {
                Log.d("AdminDash", "Base de données vide, ajout d'étudiants exemple");
                addSampleStudents();
                studentList = studentController.getAllStudents();
                Log.d("AdminDash", "Après ajout exemple: " + studentList.size() + " étudiants");
            }

            filteredList = new ArrayList<>(studentList);
            Log.d("AdminDash", "filteredList initialisée avec " + filteredList.size() + " éléments");

        } catch (Exception e) {
            Log.e("AdminDash", "Erreur lors du chargement: " + e.getMessage(), e);
            studentList = new ArrayList<>();
            filteredList = new ArrayList<>();
            Toast.makeText(this, "Erreur de chargement des données",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);

        bottomNavigationView.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();

                if (itemId == R.id.nav_home) {
                    return true;
                } else if (itemId == R.id.nav_add) {
                    // Ouvrir l'activité d'ajout
                    Intent intent = new Intent(Admin_dash_Activity.this, Add_student_Activity.class);
                    startActivity(intent);
                    return true;
                } else if (itemId == R.id.nav_stats) {
                    // Ouvrir les statistiques
                    Intent intent = new Intent(Admin_dash_Activity.this, StatisticsActivity.class);
                    startActivity(intent);
                    return true;
                } else if (itemId == R.id.nav_logout) {
                    logout();
                    return true;
                }
                return false;
            }
        });

        bottomNavigationView.setSelectedItemId(R.id.nav_home);
    }

    private void logout() {
        Toast.makeText(this, "Déconnexion réussie", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(Admin_dash_Activity.this, Login_Activity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
    private void addSampleStudents() {
        try {
            List<Student> sampleStudents = new ArrayList<>();
            sampleStudents.add(new Student("Fatima Alami", "2ème Année",
                    "Informatique", "fatima.alami@university.ma"));
            sampleStudents.add(new Student("Ahmed Benali", "1ère Année",
                    "Mathématiques", "ahmed.benali@university.ma"));
            sampleStudents.add(new Student("Sara Mohamed", "3ème Année",
                    "Physique", "sara.mohamed@university.ma"));

            int count = 0;
            for (Student student : sampleStudents) {
                long id = studentController.addStudent(student);
                if (id != -1) {
                    count++;
                    Log.d("AdminDash", "Étudiant exemple ajouté: " + student.getName() +
                            " (ID: " + id + ")");
                }
            }

            Log.d("AdminDash", count + " étudiants exemple ajoutés avec succès");

        } catch (Exception e) {
            Log.e("AdminDash", "Erreur ajout étudiants exemple: " + e.getMessage(), e);
        }
    }

    private void setupRecyclerView() {
        studentsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        studentsRecyclerView.setHasFixedSize(true);

        studentAdapter = new StudentAdapter(filteredList);
        studentsRecyclerView.setAdapter(studentAdapter);

        studentAdapter.setOnItemClickListener(new StudentAdapter.OnItemClickListener() {

            @Override
            public void onMessageClick(int position) {
                Student student = filteredList.get(position);
                showMessageOptions(student);
            }
            @Override
            public void onEditClick(int position) {

                Student student = filteredList.get(position);
                Log.d("AdminDash", "Modification de: " + student.getName() +
                        " (position filtered: " + position + ")");

                int originalPosition = -1;
                for (int i = 0; i < studentList.size(); i++) {
                    if (studentList.get(i).getId() == student.getId()) {
                        originalPosition = i;
                        break;
                    }
                }

                openEditStudent(student, originalPosition);
            }

            @Override
            public void onDeleteClick(int position) {
                Student studentToDelete = filteredList.get(position);
                Log.d("AdminDash", "Demande suppression: " + studentToDelete.getName());
                showDeleteConfirmation(studentToDelete, position);
            }

            @Override
            public void onItemClick(int position) {
                Student student = filteredList.get(position);
                Log.d("AdminDash", "Clic sur: " + student.getName());
                showStudentDetails(student);
            }
        });

        Log.d("AdminDash", "RecyclerView configuré avec " + filteredList.size() + " éléments");
    }

    private void showMessageOptions(Student student) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Envoyer un message à " + student.getName());

        String[] options = {
                "📱 SMS",
                "💚 WhatsApp",
                "📧 Email",
                "✉️ Autre application"
        };

        builder.setItems(options, (dialog, which) -> {
            String phoneNumber = student.getTelephone();
            String email = student.getEmail();

            if (phoneNumber == null || phoneNumber.isEmpty()) {
                Toast.makeText(this, "Numéro de téléphone non disponible",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            phoneNumber = phoneNumber.replaceAll("[^0-9+]", "");

            switch (which) {
                case 0: // SMS
                    sendSMS(phoneNumber, student.getName());
                    break;
                case 1: // WhatsApp
                    sendWhatsApp(phoneNumber, student.getName());
                    break;
                case 2: // Email
                    sendEmail(email, student.getName());
                    break;
                case 3: // Autre
                    sendGenericMessage(phoneNumber, student.getName());
                    break;
            }
        });

        builder.setNegativeButton("Annuler", null);
        builder.show();
    }

    private void sendSMS(String phoneNumber, String studentName) {
        try {
            Intent smsIntent = new Intent(Intent.ACTION_VIEW);
            smsIntent.setData(Uri.parse("sms:" + phoneNumber));
            smsIntent.putExtra("sms_body",
                    "Bonjour " + studentName + ",\n" +
                            "Ceci est un message concernant votre dossier étudiant.\n" +
                            "Cordialement,\nAdministration");

            if (smsIntent.resolveActivity(getPackageManager()) != null) {
                startActivity(smsIntent);
            } else {
                Toast.makeText(this, "Aucune application SMS trouvée",
                        Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Erreur: " + e.getMessage(),
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void sendWhatsApp(String phoneNumber, String studentName) {
        try {
            // Format international du numéro (supprimer le 0 initial)
            if (phoneNumber.startsWith("0")) {
                phoneNumber = phoneNumber.substring(1);
            }

            String internationalNumber = "+212" + phoneNumber;

            String message = "Bonjour " + studentName + ",\n" +
                    "Ceci est un message concernant votre dossier étudiant.\n" +
                    "Cordialement,\nAdministration";

            String encodedMessage = Uri.encode(message);

            Intent whatsappIntent = new Intent(Intent.ACTION_VIEW);
            String url = "https://wa.me/" + internationalNumber + "?text=" + encodedMessage;
            whatsappIntent.setData(Uri.parse(url));


            if (whatsappIntent.resolveActivity(getPackageManager()) != null) {
                startActivity(whatsappIntent);
            } else {

                Toast.makeText(this, "WhatsApp non installé", Toast.LENGTH_SHORT).show();

                Intent marketIntent = new Intent(Intent.ACTION_VIEW);
                marketIntent.setData(Uri.parse("market://details?id=com.whatsapp"));
                startActivity(marketIntent);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Erreur: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void sendEmail(String email, String studentName) {
        if (email == null || email.isEmpty()) {
            Toast.makeText(this, "Email non disponible", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
            emailIntent.setData(Uri.parse("mailto:" + email));
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Message pour " + studentName);
            emailIntent.putExtra(Intent.EXTRA_TEXT,
                    "Bonjour " + studentName + ",\n\n" +
                            "Ceci est un message concernant votre dossier étudiant.\n\n" +
                            "Cordialement,\nAdministration");

            if (emailIntent.resolveActivity(getPackageManager()) != null) {
                startActivity(Intent.createChooser(emailIntent, "Envoyer avec..."));
            } else {
                Toast.makeText(this, "Aucune application email trouvée",
                        Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Erreur: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    // MÉTHODE GÉNÉRIQUE POUR TOUTES LES APPLICATIONS DE MESSAGERIE
    private void sendGenericMessage(String phoneNumber, String studentName) {
        try {
            String message = "Bonjour " + studentName + ",\n" +
                    "Ceci est un message concernant votre dossier étudiant.\n" +
                    "Cordialement,\nAdministration";

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, message);

            shareIntent.putExtra("address", phoneNumber);

            String title = "Envoyer un message à " + studentName;

            Intent chooser = Intent.createChooser(shareIntent, title);

            List<Intent> targetedIntents = new ArrayList<>();

            Intent smsIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("sms:" + phoneNumber));
            smsIntent.putExtra("sms_body", message);
            smsIntent.setPackage("com.google.android.apps.messaging"); // Messages Google
            targetedIntents.add(smsIntent);

            Intent whatsappIntent = new Intent(Intent.ACTION_SEND);
            whatsappIntent.setType("text/plain");
            whatsappIntent.setPackage("com.whatsapp");
            whatsappIntent.putExtra(Intent.EXTRA_TEXT, message);
            whatsappIntent.putExtra("jid", phoneNumber + "@s.whatsapp.net");
            targetedIntents.add(whatsappIntent);

            Intent telegramIntent = new Intent(Intent.ACTION_VIEW);
            telegramIntent.setData(Uri.parse("https://t.me/" + phoneNumber));
            telegramIntent.setPackage("org.telegram.messenger");
            targetedIntents.add(telegramIntent);

            Intent[] targetedIntentsArray = new Intent[targetedIntents.size()];
            targetedIntents.toArray(targetedIntentsArray);

            chooser.putExtra(Intent.EXTRA_INITIAL_INTENTS, targetedIntentsArray);

            startActivity(chooser);

        } catch (Exception e) {
            Toast.makeText(this, "Erreur: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void openEditStudent(Student student, int position) {
        try {
            Intent intent = new Intent(Admin_dash_Activity.this, Add_student_Activity.class);
            intent.putExtra("student_to_edit", student);
            intent.putExtra("edit_position", position);

            if (student.hasProfileImage()) {
                intent.putExtra("profile_image", student.getProfileImage());
                Log.d("AdminDash", "Image passée à l'édition: " +
                        student.getProfileImage().length + " bytes");

            }

            startActivityForResult(intent, EDIT_STUDENT_REQUEST);
            Log.d("AdminDash", "Ouverture édition pour: " + student.getName());

        } catch (Exception e) {
            Log.e("AdminDash", "Erreur ouverture édition: " + e.getMessage(), e);
            Toast.makeText(this, "Erreur lors de l'ouverture de l'édition",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void showDeleteConfirmation(final Student studentToDelete, final int filteredPosition) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Confirmation de suppression");
        builder.setMessage("Voulez-vous vraiment supprimer " + studentToDelete.getName() + " ?");

        builder.setPositiveButton("Supprimer", (dialog, which) -> {
            try {
                int rowsDeleted = studentController.deleteStudent(studentToDelete.getId());
                Log.d("AdminDash", "Lignes supprimées en BD: " + rowsDeleted);

                for (int i = 0; i < studentList.size(); i++) {
                    if (studentList.get(i).getId() == studentToDelete.getId()) {
                        studentList.remove(i);
                        Log.d("AdminDash", "Supprimé de studentList à l'index: " + i);
                        break;
                    }
                }

                filteredList.remove(filteredPosition);
                studentAdapter.notifyItemRemoved(filteredPosition);

                updateEmptyState();

                Toast.makeText(Admin_dash_Activity.this,
                        studentToDelete.getName() + " a été supprimé(e)", Toast.LENGTH_SHORT).show();

                Log.d("AdminDash", "Suppression réussie. studentList: " +
                        studentList.size() + ", filteredList: " + filteredList.size());

            } catch (Exception e) {
                Log.e("AdminDash", "Erreur lors de la suppression: " + e.getMessage(), e);
                Toast.makeText(this, "Erreur lors de la suppression", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Annuler", (dialog, which) -> {
            dialog.dismiss();
            Log.d("AdminDash", "Suppression annulée");
        });

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void showStudentDetails(Student student) {
        try {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("📋 Détails de l'étudiant");

            StringBuilder details = new StringBuilder();

            details.append("👤 Nom complet: ").append(student.getName()).append("\n\n");
            details.append("🎓 Année d'étude: ").append(student.getYear()).append("\n\n");

            String matricule = student.getMatricule();
            details.append("🔢 Matricule: ").append(matricule != null && !matricule.isEmpty() ?
                    matricule : "Non spécifié").append("\n\n");

            String dateNaissance = student.getDateNaissance();
            details.append("📅 Date de naissance: ").append(dateNaissance != null &&
                    !dateNaissance.isEmpty() ? dateNaissance : "Non spécifiée").append("\n\n");

            String genre = student.getGenre();
            details.append("👫 Genre: ").append(genre != null && !genre.isEmpty() ?
                    genre : "Non spécifié").append("\n\n");

            String telephone = student.getTelephone();
            details.append("📱 Téléphone: ").append(telephone != null && !telephone.isEmpty() ?
                    telephone : "Non spécifié").append("\n\n");

            String email = student.getEmail();
            details.append("📧 Email: ").append(email != null && !email.isEmpty() ?
                    email : "Non spécifié").append("\n\n");

            String adresse = student.getAdresse();
            details.append("🏠 Adresse: ").append(adresse != null && !adresse.isEmpty() ?
                    adresse : "Non spécifiée").append("\n\n");

            details.append("🆔 ID: ").append(student.getId());

            builder.setMessage(details.toString());

            builder.setPositiveButton("Modifier", (dialog, which) -> {
                dialog.dismiss();
                // Trouver la position dans studentList
                int originalPosition = -1;
                for (int i = 0; i < studentList.size(); i++) {
                    if (studentList.get(i).getId() == student.getId()) {
                        originalPosition = i;
                        break;
                    }
                }
                openEditStudent(student, originalPosition);
            });

            builder.setNeutralButton("Fermer", (dialog, which) -> {
                dialog.dismiss();
            });

            builder.setNegativeButton("Supprimer", (dialog, which) -> {
                dialog.dismiss();
                // Trouver la position dans filteredList
                int filteredPosition = -1;
                for (int i = 0; i < filteredList.size(); i++) {
                    if (filteredList.get(i).getId() == student.getId()) {
                        filteredPosition = i;
                        break;
                    }
                }
                if (filteredPosition != -1) {
                    showDeleteConfirmation(student, filteredPosition);
                }
            });


            builder.setNeutralButton("👤 Se connecter", (dialog, which) -> {
                dialog.dismiss();
                openStudentDashboard(student);
            });


            builder.setPositiveButton("💬 Envoyer message", (dialog, which) -> {
                dialog.dismiss();
                showMessageOptions(student);
            });

            AlertDialog dialog = builder.create();
            dialog.show();

            Log.d("AdminDash", "Détails affichés pour: " + student.getName());

        } catch (Exception e) {
            Log.e("AdminDash", "Erreur affichage détails: " + e.getMessage(), e);
            Toast.makeText(this, "Erreur affichage des détails", Toast.LENGTH_SHORT).show();
        }
    }

    private void openStudentDashboard(Student student) {
        try {
            Intent intent = new Intent(Admin_dash_Activity.this, Student_dashboard_Activity.class);
            intent.putExtra("student", student);
            startActivity(intent);
            Toast.makeText(this, "Ouverture du dashboard étudiant: " + student.getName(),
                    Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e("AdminDash", "Erreur ouverture dashboard étudiant: " + e.getMessage(), e);
            Toast.makeText(this, "Erreur d'ouverture", Toast.LENGTH_SHORT).show();
        }
    }
    private void setupListeners() {
        btnAddStudent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    Intent intent = new Intent(Admin_dash_Activity.this, Add_student_Activity.class);
                    startActivityForResult(intent, ADD_STUDENT_REQUEST);
                    Log.d("AdminDash", "Ouverture Add_student_Activity");
                } catch (Exception e) {
                    Log.e("AdminDash", "Erreur ouverture ajout étudiant: " + e.getMessage(), e);
                }
            }
        });

        logoutBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(Admin_dash_Activity.this,
                        "Déconnexion réussie", Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(Admin_dash_Activity.this, Login_Activity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();

                Log.d("AdminDash", "Déconnexion effectuée");
            }
        });
    }

    private void setupSearchView() {
        searchStudent.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterStudents(newText);
                return true;
            }
        });
    }

    private void filterStudents(String searchText) {
        Log.d("AdminDash", "Filtrage avec: '" + searchText + "'");

        if (searchText.isEmpty()) {
            filteredList.clear();
            filteredList.addAll(studentList);
            Log.d("AdminDash", "Pas de recherche, affichage de tous les " +
                    studentList.size() + " étudiants");
        } else {
            filteredList.clear();
            String query = searchText.toLowerCase().trim();

            int count = 0;
            for (Student student : studentList) {
                boolean matches = false;

                if (student.getName() != null && student.getName().toLowerCase().contains(query)) {
                    matches = true;
                } else if (student.getEmail() != null && student.getEmail().toLowerCase().contains(query)) {
                    matches = true;
                } else if (student.getMatricule() != null && student.getMatricule().toLowerCase().contains(query)) {
                    matches = true;
                } else if (student.getField() != null && student.getField().toLowerCase().contains(query)) {
                    matches = true;
                } else if (student.getYear() != null && student.getYear().toLowerCase().contains(query)) {
                    matches = true;
                } else if (student.getTelephone() != null && student.getTelephone().toLowerCase().contains(query)) {
                    matches = true;
                }

                if (matches) {
                    filteredList.add(student);
                    count++;
                }
            }

            Log.d("AdminDash", count + " étudiants correspondent à la recherche");
        }

        if (studentAdapter != null) {
            studentAdapter.notifyDataSetChanged();
        }
        updateEmptyState();
    }

    private void updateEmptyState() {
        if (filteredList.isEmpty()) {
            tvEmptyList.setVisibility(View.VISIBLE);
            studentsRecyclerView.setVisibility(View.GONE);
            tvEmptyList.setText(searchStudent.getQuery().toString().isEmpty() ?
                    "Aucun étudiant enregistré" :
                    "Aucun étudiant trouvé pour \"" + searchStudent.getQuery().toString() + "\"");
        } else {
            tvEmptyList.setVisibility(View.GONE);
            studentsRecyclerView.setVisibility(View.VISIBLE);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        Log.d("AdminDash", "onActivityResult: request=" + requestCode +
                ", result=" + resultCode);

        if (resultCode == RESULT_OK) {
            refreshStudentList();
            if (requestCode == ADD_STUDENT_REQUEST) {
                Toast.makeText(this, "Étudiant ajouté avec succès", Toast.LENGTH_SHORT).show();
            } else if (requestCode == EDIT_STUDENT_REQUEST) {
                Toast.makeText(this, "Étudiant modifié avec succès", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void handleAddStudentResult(Intent data) {
        try {
            if (data != null && data.hasExtra("new_student")) {
                Student newStudent = (Student) data.getSerializableExtra("new_student");

                if (newStudent != null) {
                    Log.d("AdminDash", "Nouvel étudiant reçu: " + newStudent.getName());

                    // RÉCUPÉRER L'IMAGE DEPUIS L'INTENT
                    if (data.hasExtra("profile_image")) {
                        byte[] imageBytes = data.getByteArrayExtra("profile_image");
                        if (imageBytes != null && imageBytes.length > 0) {
                            newStudent.setProfileImage(imageBytes);
                            Log.d("AdminDash", "Image reçue pour nouvel étudiant: " +
                                    imageBytes.length + " bytes");
                        }
                    }

                    // Ajouter à la liste temporaire
                    studentList.add(newStudent);

                    // Mettre à jour filteredList selon la recherche courante
                    String currentQuery = searchStudent.getQuery().toString();
                    if (currentQuery.isEmpty()) {
                        filteredList.add(newStudent);
                    } else {
                        // Vérifier si l'étudiant correspond à la recherche
                        if (matchesSearch(newStudent, currentQuery)) {
                            filteredList.add(newStudent);
                        }
                    }

                    // Mettre à jour l'adapter
                    if (studentAdapter != null) {
                        studentAdapter.notifyDataSetChanged();
                    }

                    updateEmptyState();

                    Toast.makeText(this,
                            "Étudiant " + newStudent.getName() + " ajouté avec succès",
                            Toast.LENGTH_SHORT).show();

                } else {
                    Log.e("AdminDash", "newStudent est null dans l'Intent");
                    refreshStudentList(); // Recharger depuis la BD en cas d'erreur
                }
            } else {
                Log.e("AdminDash", "Pas de donnée new_student dans l'Intent");
                refreshStudentList(); // Recharger depuis la BD
            }
        } catch (Exception e) {
            Log.e("AdminDash", "Erreur handleAddStudentResult: " + e.getMessage(), e);
            refreshStudentList(); // En cas d'erreur, recharger depuis la BD
        }
    }

    private void handleEditStudentResult(Intent data) {
        try {
            if (data != null && data.hasExtra("updated_student")) {
                Student updatedStudent = (Student) data.getSerializableExtra("updated_student");
                int editPosition = data.getIntExtra("edit_position", -1);

                if (updatedStudent != null && editPosition != -1) {
                    Log.d("AdminDash", "Étudiant modifié reçu: " + updatedStudent.getName() +
                            ", position: " + editPosition);

                    // RÉCUPÉRER L'IMAGE DEPUIS L'INTENT
                    if (data.hasExtra("profile_image")) {
                        byte[] imageBytes = data.getByteArrayExtra("profile_image");
                        if (imageBytes != null && imageBytes.length > 0) {
                            updatedStudent.setProfileImage(imageBytes);
                            Log.d("AdminDash", "Image reçue pour étudiant modifié: " +
                                    imageBytes.length + " bytes");
                        }
                    }

                    // Mettre à jour dans studentList
                    if (editPosition < studentList.size()) {
                        Student originalStudent = studentList.get(editPosition);

                        // Transférer l'ID si nécessaire
                        if (updatedStudent.getId() == 0) {
                            updatedStudent.setId(originalStudent.getId());
                        }

                        studentList.set(editPosition, updatedStudent);
                        Log.d("AdminDash", "Étudiant mis à jour dans studentList à la position: " + editPosition);
                    }

                    // Mettre à jour dans filteredList
                    boolean updatedInFilteredList = false;
                    for (int i = 0; i < filteredList.size(); i++) {
                        if (filteredList.get(i).getId() == updatedStudent.getId()) {
                            filteredList.set(i, updatedStudent);
                            Log.d("AdminDash", "Étudiant mis à jour dans filteredList à la position: " + i);

                            // Notifier l'adapter
                            if (studentAdapter != null) {
                                studentAdapter.notifyItemChanged(i);
                            }
                            updatedInFilteredList = true;
                            break;
                        }
                    }

                    // Si l'étudiant n'était pas dans filteredList (à cause du filtre)
                    if (!updatedInFilteredList) {
                        String currentQuery = searchStudent.getQuery().toString();
                        if (currentQuery.isEmpty() || matchesSearch(updatedStudent, currentQuery)) {
                            filteredList.add(updatedStudent);
                            if (studentAdapter != null) {
                                studentAdapter.notifyItemInserted(filteredList.size() - 1);
                            }
                        }
                    }

                    updateEmptyState();

                    Toast.makeText(this,
                            "Étudiant " + updatedStudent.getName() + " modifié avec succès",
                            Toast.LENGTH_SHORT).show();

                } else {
                    Log.e("AdminDash", "Données invalides dans l'Intent");
                    refreshStudentList(); // Recharger depuis la BD
                }
            }
        } catch (Exception e) {
            Log.e("AdminDash", "Erreur handleEditStudentResult: " + e.getMessage(), e);
            refreshStudentList(); // En cas d'erreur, recharger depuis la BD
        }
    }

    private void refreshStudentList() {
        try {
            Log.d("AdminDash", "Rafraîchissement liste étudiants...");

            // Recharger depuis la BD
            List<Student> newList = studentController.getAllStudents();

            if (newList != null) {
                studentList = newList;
                Log.d("AdminDash", studentList.size() + " étudiants chargés");

                // Mettre à jour filteredList selon la recherche courante
                String currentQuery = searchStudent.getQuery().toString();
                if (currentQuery.isEmpty()) {
                    filteredList.clear();
                    filteredList.addAll(studentList);
                } else {
                    filterStudents(currentQuery);
                }

                // Mettre à jour l'adapter
                if (studentAdapter != null) {
                    studentAdapter.notifyDataSetChanged();
                }

                updateEmptyState();
            }

        } catch (Exception e) {
            Log.e("AdminDash", "Erreur refreshStudentList: " + e.getMessage(), e);
        }
    }

    /**
     * Vérifie si un étudiant correspond à la recherche
     */
    private boolean matchesSearch(Student student, String query) {
        if (query == null || query.trim().isEmpty()) {
            return true;
        }

        String searchText = query.toLowerCase().trim();

        return (student.getName() != null && student.getName().toLowerCase().contains(searchText)) ||
                (student.getEmail() != null && student.getEmail().toLowerCase().contains(searchText)) ||
                (student.getMatricule() != null && student.getMatricule().toLowerCase().contains(searchText)) ||
                (student.getField() != null && student.getField().toLowerCase().contains(searchText)) ||
                (student.getYear() != null && student.getYear().toLowerCase().contains(searchText)) ||
                (student.getTelephone() != null && student.getTelephone().toLowerCase().contains(searchText));
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d("AdminDash", "onResume - Rafraîchissement de la liste");

        // Rafraîchir la liste à chaque retour sur l'activité
        if (studentController != null) {
            refreshStudentList();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d("AdminDash", "onDestroy");

        if (studentController != null) {
            try {
                studentController.close();
                Log.d("AdminDash", "StudentController fermé");
            } catch (Exception e) {
                Log.e("AdminDash", "Erreur fermeture controller: " + e.getMessage());
            }
        }
    }
}