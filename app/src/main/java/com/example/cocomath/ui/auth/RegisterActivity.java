package com.example.cocomath.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cocomath.R;
import com.example.cocomath.utils.FirebaseHelper;
import com.google.android.material.button.MaterialButton;

public class RegisterActivity extends AppCompatActivity {

    private EditText etNombre, etEmail, etPassword;
    private MaterialButton btnRegister;
    private TextView txtLogin;
    private ProgressBar progressBar;
    private Owl3DManager owlManager;

    private FirebaseHelper firebaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        firebaseHelper = new FirebaseHelper();

        etNombre = findViewById(R.id.etNombre);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnRegister = findViewById(R.id.btnRegister);
        txtLogin = findViewById(R.id.txtLogin);
        progressBar = findViewById(R.id.progressBar);

        ViewGroup owlContainer = findViewById(R.id.owlContainer);
        owlManager = new Owl3DManager(this, owlContainer, etEmail, etPassword);

        btnRegister.setOnClickListener(v -> registerUser());

        txtLogin.setOnClickListener(v -> {
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }

    private void registerUser() {
        String nombre = etNombre.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (!validateFields(nombre, email, password)) return;

        showLoading(true);
        firebaseHelper.registerUser(email, password, nombre)
                .addOnCompleteListener(task -> {
                    showLoading(false);
                    if (task.isSuccessful()) {
                        Intent intent = new Intent(this, com.example.cocomath.ui.home.MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                    } else {
                        String error = task.getException() != null ?
                                task.getException().getMessage() : "Error de registro";
                        Toast.makeText(this, "Error: " + error, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private boolean validateFields(String nombre, String email, String password) {
        if (TextUtils.isEmpty(nombre)) {
            etNombre.setError("Nombre requerido");
            etNombre.requestFocus();
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (nombre.length() < 3) {
            etNombre.setError("M\u00EDnimo 3 caracteres");
            etNombre.requestFocus();
            Toast.makeText(this, "El nombre debe tener al menos 3 caracteres", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Correo requerido");
            etEmail.requestFocus();
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Correo inv\u00E1lido");
            etEmail.requestFocus();
            Toast.makeText(this, "Ingresa un correo v\u00E1lido", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Contrase\u00F1a requerida");
            etPassword.requestFocus();
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (password.length() < 6) {
            etPassword.setError("M\u00EDnimo 6 caracteres");
            etPassword.requestFocus();
            Toast.makeText(this, "La contrase\u00F1a debe tener al menos 6 caracteres", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnRegister.setEnabled(!show);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (owlManager != null) {
            owlManager.destroy();
        }
    }
}
