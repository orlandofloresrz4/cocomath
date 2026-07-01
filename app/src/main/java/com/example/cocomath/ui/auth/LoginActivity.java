package com.example.cocomath.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cocomath.ui.home.MainActivity;
import com.example.cocomath.R;
import com.example.cocomath.utils.FirebaseHelper;
import com.google.android.material.button.MaterialButton;

public class LoginActivity extends AppCompatActivity {

    private Owl3DManager owlManager;
    private EditText etEmail, etPassword;
    private Button btnLogin;
    private CheckBox cbRemember;
    private TextView tvForgot, tvRegister;
    private FirebaseHelper firebaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        firebaseHelper = new FirebaseHelper();

        // Inicializar vistas
        ViewGroup owlContainer = findViewById(R.id.owlContainer);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        cbRemember = findViewById(R.id.cbRemember);
        tvForgot = findViewById(R.id.tvForgot);
        tvRegister = findViewById(R.id.tvRegister);

        // Inicializar búho 3D
        owlManager = new Owl3DManager(this, owlContainer, etEmail, etPassword);

        // Botón login
        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString();
            String password = etPassword.getText().toString();

            if (email.isEmpty() || password.isEmpty()) {
                owlManager.shakeHead();
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            setLoading(true);
            firebaseHelper.loginUser(email, password)
                    .addOnCompleteListener(task -> {
                        setLoading(false);
                        if (task.isSuccessful()) {
                            owlManager.celebrate();
                            Toast.makeText(this, "¡Bienvenido!", Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                            startActivity(intent);
                            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                            finish();
                        } else {
                            owlManager.shakeHead();
                            String error = task.getException() != null ?
                                    task.getException().getMessage() : "Credenciales incorrectas";
                            Toast.makeText(this, error, Toast.LENGTH_LONG).show();
                        }
                    });
        });

        // Ir a registro
        tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        // Olvidé contraseña
        tvForgot.setOnClickListener(v -> {
            String email = etEmail.getText().toString();
            if (email.isEmpty()) {
                Toast.makeText(this, "Ingresa tu correo primero", Toast.LENGTH_SHORT).show();
                return;
            }
            firebaseHelper.sendPasswordReset(email)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(this, "Correo de recuperación enviado", Toast.LENGTH_SHORT).show();
                        } else {
                            String error = task.getException() != null ?
                                    task.getException().getMessage() : "Error al enviar correo";
                            Toast.makeText(this, error, Toast.LENGTH_LONG).show();
                        }
                    });
        });
    }

    private void setLoading(boolean loading) {
        btnLogin.setEnabled(!loading);
        btnLogin.setText(loading ? "Iniciando sesión..." : "Iniciar sesión");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (owlManager != null) {
            owlManager.destroy();
        }
    }
}