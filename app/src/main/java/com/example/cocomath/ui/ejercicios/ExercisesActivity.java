package com.example.cocomath.ui.ejercicios;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Vibrator;
import android.view.View;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.BounceInterpolator;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.example.cocomath.R;
import com.example.cocomath.data.api.ApiClient;
import com.example.cocomath.data.api.CocoMathApi;
import com.example.cocomath.data.model.EjercicioResponse;
import com.example.cocomath.data.model.RegistrarRespuestaRequest;
import com.example.cocomath.data.model.RegistrarRespuestaResponse;
import com.example.cocomath.data.model.User;
import com.example.cocomath.data.repository.AuthRepository;
import com.example.cocomath.utils.DistractorGenerator;
import com.example.cocomath.utils.FirebaseHelper;
import com.example.cocomath.utils.OwlAnimator;
import com.example.cocomath.utils.SoundManager;
import com.google.firebase.auth.FirebaseUser;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ExercisesActivity extends AppCompatActivity {

    private TextView tvModuloTitle, tvNivel, tvPuntos, tvExercise, tvFeedback, tvCorrectas;
    private Button btnOptA, btnOptB, btnOptC, btnOptD, btnNext;
    private ImageView ivCharacter, ivCoconut, ivSparkle, ivOwlGlow, ivOwlRedGlow;
    private View flashOverlay;
    private CardView feedbackContainer;

    private FirebaseHelper firebaseHelper;
    private SoundManager soundManager;
    private User currentUser;
    private Vibrator vibrator;

    private int score = 0;
    private int nivel = 1;
    private String tipoFactorizacion = null;
    private int correctCount = 0;
    private int racha = 0;
    private boolean waitingForNext = false;

    private List<EjercicioResponse> ejerciciosApi;
    private int currentQuestionIndex = 0;
    private long questionStartTime;
    private CocoMathApi api;
    private AuthRepository authRepository;
    private String respuestaCorrectaActual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exercises);

        firebaseHelper = new FirebaseHelper();
        soundManager = SoundManager.getInstance(this);
        api = ApiClient.getInstance();
        authRepository = new AuthRepository();
        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);

        initViews();
        loadUserData();
        setupClickListeners();
        setupOwlAnimations();

        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("nivel")) {
            nivel = intent.getIntExtra("nivel", 1);
        }
        if (intent != null && intent.hasExtra("tipo")) {
            tipoFactorizacion = intent.getStringExtra("tipo");
        }
        fetchEjercicios();
    }

    private void initViews() {
        tvModuloTitle = findViewById(R.id.tvModuloTitle);
        tvNivel = findViewById(R.id.tvNivel);
        tvPuntos = findViewById(R.id.tvPuntos);
        tvExercise = findViewById(R.id.tvExercise);
        tvFeedback = findViewById(R.id.tvFeedback);
        tvCorrectas = findViewById(R.id.tvCorrectas);
        btnOptA = findViewById(R.id.btnOptA);
        btnOptB = findViewById(R.id.btnOptB);
        btnOptC = findViewById(R.id.btnOptC);
        btnOptD = findViewById(R.id.btnOptD);
        btnNext = findViewById(R.id.btnNext);
        ivCharacter = findViewById(R.id.ivCharacter);
        ivCoconut = findViewById(R.id.ivCoconut);
        ivSparkle = findViewById(R.id.ivSparkle);
        ivOwlGlow = findViewById(R.id.ivOwlGlow);
        ivOwlRedGlow = findViewById(R.id.ivOwlRedGlow);
        flashOverlay = findViewById(R.id.flashOverlay);
        feedbackContainer = findViewById(R.id.feedbackContainer);

        tvModuloTitle.setText("Factorización");
        tvNivel.setText("Nivel " + nivel);
        tvPuntos.setText("⭐ " + score);
    }

    private void fetchEjercicios() {
        api.obtenerEjercicios(nivel, tipoFactorizacion).enqueue(new Callback<List<EjercicioResponse>>() {
            @Override
            public void onResponse(Call<List<EjercicioResponse>> call, Response<List<EjercicioResponse>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    ejerciciosApi = response.body();
                    enableOptions(true);
                    loadQuestion();
                } else {
                    Toast.makeText(ExercisesActivity.this, "No hay ejercicios para nivel " + nivel, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<EjercicioResponse>> call, Throwable t) {
                Toast.makeText(ExercisesActivity.this, "Error de conexión: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void loadUserData() {
        FirebaseUser currentFirebaseUser = firebaseHelper.getCurrentUser();
        if (currentFirebaseUser == null) return;
        firebaseHelper.loadUserFromFirestore(currentFirebaseUser.getUid())
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        currentUser = task.getResult();
                        updatePuntosDisplay();
                    }
                });
    }

    private void setupOwlAnimations() {
        ivCharacter.setElevation(20f);
        ivCharacter.setCameraDistance(8000f);
        ivCharacter.setClickable(true);
        ivCharacter.setOnClickListener(v -> {
            ivCharacter.animate()
                    .scaleX(1.3f).scaleY(1.3f)
                    .setDuration(150)
                    .withEndAction(() -> ivCharacter.animate()
                            .scaleX(1f).scaleY(1f)
                            .setDuration(150).start())
                    .start();
        });
        ivCharacter.post(() -> {
            OwlAnimator.startFloatAnimation(ivCharacter);
            OwlAnimator.startBreatheAnimation(ivCharacter);
            OwlAnimator.startSwayAnimation(ivCharacter);
        });
    }

    private void loadQuestion() {
        waitingForNext = false;
        btnNext.setVisibility(View.GONE);
        feedbackContainer.setVisibility(View.GONE);
        ivCoconut.setVisibility(View.GONE);
        ivSparkle.setVisibility(View.GONE);
        ivOwlRedGlow.setVisibility(View.GONE);
        ivOwlGlow.setVisibility(View.VISIBLE);
        flashOverlay.setVisibility(View.GONE);
        ivCharacter.setRotation(0f);
        ivCharacter.setScaleX(1f);
        ivCharacter.setScaleY(1f);
        ivCharacter.setVisibility(View.VISIBLE);
        ivCharacter.setImageResource(R.drawable.fondobuho);

        if (ejerciciosApi != null && currentQuestionIndex < ejerciciosApi.size()) {
            EjercicioResponse q = ejerciciosApi.get(currentQuestionIndex);
            tvExercise.setText(q.getPregunta());
            tvNivel.setText("Nivel " + q.getNivel());
            String tipo = q.getTipoFactorizacion();
            tvModuloTitle.setText(tipo != null ? tipo.substring(0, 1).toUpperCase() + tipo.substring(1) : "Álgebra");

            respuestaCorrectaActual = q.getRespuestaCorrecta();
            List<String> opciones = DistractorGenerator.generarOpciones(respuestaCorrectaActual);

            btnOptA.setVisibility(View.VISIBLE);
            btnOptB.setVisibility(View.VISIBLE);
            btnOptC.setVisibility(View.VISIBLE);
            btnOptD.setVisibility(View.VISIBLE);

            btnOptA.setText(opciones.get(0));
            btnOptB.setText(opciones.get(1));
            btnOptC.setText(opciones.get(2));
            btnOptD.setText(opciones.get(3));
        }
        tvCorrectas.setText(correctCount + " correctas | Racha: " + racha);
        questionStartTime = System.currentTimeMillis();
    }

    private void setupClickListeners() {
        btnOptA.setOnClickListener(v -> checkAnswer(btnOptA.getText().toString()));
        btnOptB.setOnClickListener(v -> checkAnswer(btnOptB.getText().toString()));
        btnOptC.setOnClickListener(v -> checkAnswer(btnOptC.getText().toString()));
        btnOptD.setOnClickListener(v -> checkAnswer(btnOptD.getText().toString()));
        btnNext.setOnClickListener(v -> avanzarPregunta());
    }

    private void checkAnswer(String respuestaSeleccionada) {
        if (waitingForNext) return;
        if (ejerciciosApi == null || ejerciciosApi.isEmpty()) return;

        enableOptions(false);

        int tiempoRespuesta = (int) ((System.currentTimeMillis() - questionStartTime) / 1000);
        boolean correcto = respuestaSeleccionada.equals(respuestaCorrectaActual);

        if (correcto) {
            handleCorrectAnswer(tiempoRespuesta);
        } else {
            handleWrongAnswer(tiempoRespuesta, null, respuestaCorrectaActual);
        }
    }

    private void handleCorrectAnswer(int tiempoRespuesta) {
        correctCount++;
        racha++;
        waitingForNext = true;

        if (soundManager != null) soundManager.play("correct");

        int ganancia = 10 + Math.min(racha * 5, 25);
        score += ganancia;

        tvFeedback.setText("¡Correcto! +" + ganancia + " ⭐");
        tvFeedback.setTextColor(ContextCompat.getColor(this, R.color.white));
        feedbackContainer.setCardBackgroundColor(ContextCompat.getColor(this, R.color.uppue_purple_main));
        feedbackContainer.setVisibility(View.VISIBLE);

        tvCorrectas.setText(correctCount + " correctas | Racha: " + racha);
        tvPuntos.setText("⭐ " + score);

        animateOwlCorrect();
        animateSparkle();

        if (currentUser != null) {
            currentUser.agregarMonedas(ganancia);
            FirebaseUser currentFirebaseUser = firebaseHelper.getCurrentUser();
            if (currentFirebaseUser != null) {
                firebaseHelper.updateUserField(currentFirebaseUser.getUid(), "monedas", currentUser.getMonedas());
            }
        }

        registrarRespuestaApi(true, tiempoRespuesta, null);

        btnNext.setVisibility(View.VISIBLE);
    }

    private void handleWrongAnswer(int tiempoRespuesta, String tipoError, String correcta) {
        racha = 0;
        waitingForNext = true;

        if (soundManager != null) soundManager.play("wrong");
        if (vibrator != null) vibrator.vibrate(300);

        tvFeedback.setText("✗ Incorrecto. Respuesta: " + correcta);
        tvFeedback.setTextColor(ContextCompat.getColor(this, R.color.neonRed));
        feedbackContainer.setCardBackgroundColor(ContextCompat.getColor(this, R.color.errorBg));
        feedbackContainer.setVisibility(View.VISIBLE);

        tvCorrectas.setText(correctCount + " correctas | Racha: " + racha);

        animateOwlHit();
        animateOwlRedGlow();
        animateCoconutDrop();
        animateScreenFlash();

        btnNext.setVisibility(View.VISIBLE);

        registrarRespuestaApi(false, tiempoRespuesta, tipoError);
    }

    private void animateOwlHit() {
        Animation shake = AnimationUtils.loadAnimation(this, R.anim.shake);
        ivCharacter.startAnimation(shake);
        ivCharacter.animate().scaleX(1.3f).scaleY(1.3f).setDuration(100)
                .withEndAction(() -> ivCharacter.animate().scaleX(0.8f).scaleY(0.8f).setDuration(100)
                        .withEndAction(() -> ivCharacter.animate().scaleX(1f).scaleY(1f).setDuration(100).start()).start()).start();
        ivCharacter.animate().rotationBy(-20f).setDuration(80)
                .withEndAction(() -> ivCharacter.animate().rotationBy(40f).setDuration(80)
                        .withEndAction(() -> ivCharacter.animate().rotationBy(-20f).setDuration(80).start()).start()).start();
    }

    private void animateOwlRedGlow() {
        ivOwlGlow.setVisibility(View.GONE);
        ivOwlRedGlow.setVisibility(View.VISIBLE);
        ivOwlRedGlow.setAlpha(0f);
        ivOwlRedGlow.animate().alpha(1f).setDuration(200)
                .withEndAction(() -> ivOwlRedGlow.animate().alpha(0.5f).setDuration(300).start()).start();
    }

    private void animateOwlCorrect() {
        ivOwlGlow.setVisibility(View.VISIBLE);
        ivOwlRedGlow.setVisibility(View.GONE);
        ivCharacter.animate().scaleX(1.2f).scaleY(1.2f).setDuration(150)
                .withEndAction(() -> ivCharacter.animate().scaleX(1f).scaleY(1f).setDuration(150)
                        .withEndAction(() -> ivCharacter.animate().scaleX(1.1f).scaleY(1.1f).setDuration(100)
                                .withEndAction(() -> ivCharacter.animate().scaleX(1f).scaleY(1f).setDuration(100).start()).start()).start()).start();
        ivCharacter.animate().rotationBy(10f).setDuration(100)
                .withEndAction(() -> ivCharacter.animate().rotationBy(-10f).setDuration(100).start()).start();
        ivOwlGlow.animate().scaleX(1.3f).scaleY(1.3f).setDuration(200)
                .withEndAction(() -> ivOwlGlow.animate().scaleX(1f).scaleY(1f).setDuration(200).start()).start();
    }

    private void animateScreenFlash() {
        flashOverlay.setVisibility(View.VISIBLE);
        flashOverlay.setAlpha(0f);
        flashOverlay.animate().alpha(1f).setDuration(100)
                .withEndAction(() -> flashOverlay.animate().alpha(0f).setDuration(400)
                        .withEndAction(() -> flashOverlay.setVisibility(View.GONE)).start()).start();
    }

    private void animateCoconutDrop() {
        ivCoconut.setVisibility(View.VISIBLE);
        ivCoconut.setTranslationY(-250f);
        ivCoconut.setAlpha(1f);
        ivCoconut.setScaleX(1f);
        ivCoconut.setScaleY(1f);
        ivCoconut.animate().translationY(100f).setDuration(400).setInterpolator(new AccelerateInterpolator())
                .withEndAction(() -> ivCoconut.animate().translationY(80f).setDuration(100).setInterpolator(new BounceInterpolator())
                        .withEndAction(() -> ivCoconut.animate().alpha(0f).scaleX(0.5f).scaleY(0.5f).setDuration(300)
                                .withEndAction(() -> { ivCoconut.setVisibility(View.GONE); ivCoconut.setTranslationY(-250f); }).start()).start()).start();
    }

    private void animateSparkle() {
        ivSparkle.setVisibility(View.VISIBLE);
        ivSparkle.setAlpha(0f);
        ivSparkle.setScaleX(0.3f);
        ivSparkle.setScaleY(0.3f);
        ivSparkle.animate().alpha(0.9f).scaleX(1.8f).scaleY(1.8f).setDuration(350).setInterpolator(new BounceInterpolator())
                .withEndAction(() -> ivSparkle.animate().alpha(0f).scaleX(0.3f).scaleY(0.3f).setDuration(250)
                        .withEndAction(() -> ivSparkle.setVisibility(View.GONE)).start()).start();
    }

    private void avanzarPregunta() {
        currentQuestionIndex++;
        if (ejerciciosApi != null && currentQuestionIndex >= ejerciciosApi.size()) {
            currentQuestionIndex = 0;
            nivel++;
            tvNivel.setText("Nivel " + nivel);
            Toast.makeText(this, "\uD83C\uDF89 ¡Subiste al Nivel " + nivel + "!", Toast.LENGTH_LONG).show();
            fetchEjercicios();
            return;
        }
        enableOptions(true);
        loadQuestion();
    }

    private void registrarRespuestaApi(boolean correcto, int tiempo, String tipoError) {
        int studentId = authRepository.getStudentId();
        int ejercicioId = (ejerciciosApi != null && currentQuestionIndex < ejerciciosApi.size())
                ? ejerciciosApi.get(currentQuestionIndex).getId() : currentQuestionIndex + 1;
        RegistrarRespuestaRequest req = new RegistrarRespuestaRequest(
                studentId, ejercicioId, correcto, tiempo, tipoError);
        api.registrarRespuesta(req).enqueue(new Callback<RegistrarRespuestaResponse>() {
            @Override
            public void onResponse(Call<RegistrarRespuestaResponse> call, Response<RegistrarRespuestaResponse> response) {
                if (!response.isSuccessful()) {
                    android.util.Log.w("Exercises", "Error al registrar respuesta: " + response.code());
                }
            }
            @Override
            public void onFailure(Call<RegistrarRespuestaResponse> call, Throwable t) {
                android.util.Log.e("Exercises", "Error de red al registrar respuesta", t);
            }
        });
    }

    private void updatePuntosDisplay() {
        if (currentUser != null) {
            tvPuntos.setText("⭐ " + currentUser.getMonedas());
        }
    }

    private void enableOptions(boolean enabled) {
        btnOptA.setEnabled(enabled);
        btnOptB.setEnabled(enabled);
        btnOptC.setEnabled(enabled);
        btnOptD.setEnabled(enabled);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (soundManager != null) soundManager.release();
    }
}
