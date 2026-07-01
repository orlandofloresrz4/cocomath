package com.example.cocomath.ui.auth;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cocomath.R;
import com.example.cocomath.ui.examen.ExamActivity;

public class WelcomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

        EditText etStudentId = findViewById(R.id.etStudentId);
        Button btnStart = findViewById(R.id.btnStartExam);

        btnStart.setOnClickListener(v -> {
            String idStr = etStudentId.getText().toString().trim();
            if (idStr.isEmpty()) {
                Toast.makeText(this, "Ingresa un ID de estudiante", Toast.LENGTH_SHORT).show();
                return;
            }
            int studentId;
            try {
                studentId = Integer.parseInt(idStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "ID inválido, ingresa un número", Toast.LENGTH_SHORT).show();
                return;
            }
            SharedPreferences prefs = getSharedPreferences("cocomath", MODE_PRIVATE);
            prefs.edit().putInt("student_id", studentId).apply();

            Intent intent = new Intent(this, ExamActivity.class);
            startActivity(intent);
            finish();
        });
    }
}
