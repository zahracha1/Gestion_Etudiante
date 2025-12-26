package com.example.myapplication_gestion_etudiant.View;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication_gestion_etudiant.R;

public class Login_Activity extends AppCompatActivity {

    EditText username, password;
    Button loginButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        username = findViewById(R.id.username);
        password = findViewById(R.id.password);
        loginButton = findViewById(R.id.loginButton);

        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String user = username.getText().toString();
                String pass = password.getText().toString();

                if (user.equals("admin") && pass.equals("1234")) {
                    Toast.makeText(Login_Activity.this, "Admin connecté", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(Login_Activity.this, Admin_dash_Activity.class));
                }
                else if (user.equals("etudiant") && pass.equals("0000")) {
                    Toast.makeText(Login_Activity.this, "Étudiant connecté", Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(Login_Activity.this, Student_dashboard_Activity.class);
                    intent.putExtra("is_student_login", true);
                    startActivity(intent);
                }
                else {

                    checkStudentLogin(user, pass);
                }
            }
        });
    }

    private void checkStudentLogin(String username, String password) {

        Toast.makeText(this, "Identifiants incorrects!", Toast.LENGTH_SHORT).show();
    }
}

