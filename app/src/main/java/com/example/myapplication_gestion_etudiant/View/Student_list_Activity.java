package com.example.myapplication_gestion_etudiant.View;

import android.os.Bundle;

import android.content.Intent;
import android.view.View;
import android.widget.Button;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication_gestion_etudiant.Entity.Student;
import com.example.myapplication_gestion_etudiant.R;
import com.example.myapplication_gestion_etudiant.Adapter.StudentAdapter;

import java.util.ArrayList;
import java.util.List;

public class Student_list_Activity  extends AppCompatActivity {

    private RecyclerView recyclerView;
    private StudentAdapter adapter;
    private List<Student> studentList;
    private List<Student> filteredList;
    private SearchView searchStudentList;
    private TextView tvEmptyList;
    private Button backBtn, addStudentBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_list);

        // Initialisation des vues
        initViews();

        // Initialiser la liste des étudiants
        initStudentList();

        // Configurer le RecyclerView
        setupRecyclerView();

        // Configurer les listeners
        setupListeners();

        // Configurer la recherche
        setupSearchView();

        // Mettre à jour l'affichage
        updateEmptyState();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerStudents);
        searchStudentList = findViewById(R.id.searchStudent);
        tvEmptyList = findViewById(R.id.tvEmptyList);
        backBtn = findViewById(R.id.back_btn);
        addStudentBtn = findViewById(R.id.add_student_btn);
    }

    private void initStudentList() {
        studentList = new ArrayList<>();

        // Récupérer la liste depuis le dashboard (simulation)
        // En réalité, vous devriez passer la liste via Intent ou la récupérer depuis une source de données partagée
        studentList.add(new Student("Fatima Alami", "2ème Année", "Informatique", "fatima.alami@university.ma"));
        studentList.add(new Student("Ahmed Benali", "1ère Année", "Mathématiques", "ahmed.benali@university.ma"));
        studentList.add(new Student("Sara Mohamed", "3ème Année", "Physique", "sara.mohamed@university.ma"));
        studentList.add(new Student("Youssef Khadiri", "2ème Année", "Informatique", "youssef.khadiri@university.ma"));
        studentList.add(new Student("Leila Nassiri", "1ère Année", "Chimie", "leila.nassiri@university.ma"));
        studentList.add(new Student("Karim El Amrani", "3ème Année", "Biologie", "karim.elamrani@university.ma"));
        studentList.add(new Student("Nadia Bensaid", "2ème Année", "Informatique", "nadia.bensaid@university.ma"));
        studentList.add(new Student("Omar Cherkaoui", "1ère Année", "Physique", "omar.cherkaoui@university.ma"));

        filteredList = new ArrayList<>(studentList);
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);

        adapter = new StudentAdapter(filteredList);
        recyclerView.setAdapter(adapter);

        adapter.setOnItemClickListener(new StudentAdapter.OnItemClickListener() {
            @Override
            public void onEditClick(int position) {
                Student student = filteredList.get(position);
                Toast.makeText(Student_list_Activity.this,
                        "Modifier: " + student.getName(), Toast.LENGTH_SHORT).show();

                // Ouvrir l'activité de modification
                Intent intent = new Intent(Student_list_Activity.this, Add_student_Activity.class);
                intent.putExtra("student_name", student.getName());
                intent.putExtra("student_year", student.getYear());
                intent.putExtra("student_field", student.getField());
                intent.putExtra("student_email", student.getEmail());
                intent.putExtra("student_position", position);
                startActivityForResult(intent, 1);
            }

            @Override
            public void onDeleteClick(int position) {
                Student studentToDelete = filteredList.get(position);

                // Supprimer de la liste filtrée
                filteredList.remove(position);
                // Supprimer de la liste originale
                studentList.remove(studentToDelete);
                adapter.notifyItemRemoved(position);

                updateEmptyState();

                Toast.makeText(Student_list_Activity.this,
                        studentToDelete.getName() + " a été supprimé(e)", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onItemClick(int position) {
                Student student = filteredList.get(position);
                // Afficher un message de détail
                Toast.makeText(Student_list_Activity.this,
                        "Détails de " + student.getName(), Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onMessageClick(int position) {

            }
        });
    }

    private void setupListeners() {
        // Bouton Retour
        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // Retour à l'activité précédente
            }
        });

        // Bouton Ajouter
        addStudentBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Student_list_Activity.this, Add_student_Activity.class);
                startActivityForResult(intent, 2);
            }
        });
    }

    private void setupSearchView() {
        searchStudentList.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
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
        filteredList.clear();

        if (searchText.isEmpty()) {
            filteredList.addAll(studentList);
        } else {
            String query = searchText.toLowerCase().trim();
            for (Student student : studentList) {
                if (student.getName().toLowerCase().contains(query) ||
                        student.getEmail().toLowerCase().contains(query) ||
                        student.getField().toLowerCase().contains(query) ||
                        student.getYear().toLowerCase().contains(query)) {
                    filteredList.add(student);
                }
            }
        }

        adapter.notifyDataSetChanged();
        updateEmptyState();
    }

    private void updateEmptyState() {
        if (filteredList.isEmpty()) {
            tvEmptyList.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmptyList.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            if (requestCode == 1) { // Édition
                // Traitement similaire au dashboard
                String name = data.getStringExtra("edited_student_name");
                String year = data.getStringExtra("edited_student_year");
                String field = data.getStringExtra("edited_student_field");
                String email = data.getStringExtra("edited_student_email");
                int position = data.getIntExtra("student_position", -1);

                if (position != -1 && name != null) {
                    Student updatedStudent = new Student(name, year, field, email);

                    // Mettre à jour dans la liste originale
                    if (position < studentList.size()) {
                        studentList.set(position, updatedStudent);
                    }

                    // Mettre à jour dans la liste filtrée
                    for (int i = 0; i < filteredList.size(); i++) {
                        Student s = filteredList.get(i);
                        if (s.getName().equals(data.getStringExtra("original_name"))) {
                            filteredList.set(i, updatedStudent);
                            adapter.notifyItemChanged(i);
                            break;
                        }
                    }

                    Toast.makeText(this, "Étudiant modifié avec succès", Toast.LENGTH_SHORT).show();
                }
            }
            else if (requestCode == 2) { // Ajout
                String name = data.getStringExtra("new_student_name");
                String year = data.getStringExtra("new_student_year");
                String field = data.getStringExtra("new_student_field");
                String email = data.getStringExtra("new_student_email");

                if (name != null && !name.isEmpty()) {
                    Student newStudent = new Student(name, year, field, email);
                    studentList.add(newStudent);

                    // Vérifier si l'étudiant correspond à la recherche actuelle
                    String currentQuery = searchStudentList.getQuery().toString();
                    if (currentQuery.isEmpty() ||
                            name.toLowerCase().contains(currentQuery.toLowerCase()) ||
                            email.toLowerCase().contains(currentQuery.toLowerCase())) {
                        filteredList.add(newStudent);
                        adapter.notifyItemInserted(filteredList.size() - 1);
                    }

                    updateEmptyState();
                    Toast.makeText(this, "Étudiant ajouté avec succès", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }
}