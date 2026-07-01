package com.example.cocomath.ui.examen;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cocomath.R;
import com.example.cocomath.data.api.ApiClient;
import com.example.cocomath.data.api.CocoMathApi;
import com.example.cocomath.data.model.EjercicioResponse;
import com.example.cocomath.data.model.EvaluarRequest;
import com.example.cocomath.data.model.EvaluarResponse;
import com.example.cocomath.data.model.RegistrarRespuestaRequest;
import com.example.cocomath.data.model.RegistrarRespuestaResponse;
import com.example.cocomath.data.repository.AuthRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ExamActivity extends AppCompatActivity {

    private TextView tvTitle, tvProgress, tvTimer, tvPregunta, tvFeedback;
    private com.google.android.material.textfield.TextInputEditText etRespuesta;
    private Button btnSiguiente;

    private int currentQuestionIndex = 0;
    private int score = 0;
    private int correctCount = 0;
    private int incorrectCount = 0;
    private List<EjercicioResponse> examQuestions;
    private List<EvaluarRequest.RespuestaEvaluacion> respuestasRegistradas = new ArrayList<>();
    private List<Integer> tiemposRespuesta = new ArrayList<>();
    private List<String> erroresCometidos = new ArrayList<>();
    private String respuestaCorrectaActual;
    private long questionStartTime;
    private boolean answered = false;

    private Handler timerHandler = new Handler();
    private int secondsElapsed = 0;
    private boolean timerRunning = false;

    private CocoMathApi api;
    private int studentId;

    private final Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            if (timerRunning) {
                secondsElapsed++;
                int mins = secondsElapsed / 60;
                int secs = secondsElapsed % 60;
                tvTimer.setText(String.format("%02d:%02d", mins, secs));
                timerHandler.postDelayed(this, 1000);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exam);

        SharedPreferences prefs = getSharedPreferences("cocomath", MODE_PRIVATE);
        studentId = prefs.getInt("student_id", 1);

        api = ApiClient.getInstance();

        tvTitle = findViewById(R.id.tvTitle);
        tvProgress = findViewById(R.id.tvProgress);
        tvTimer = findViewById(R.id.tvTimer);
        tvPregunta = findViewById(R.id.tvPregunta);
        tvFeedback = findViewById(R.id.tvFeedback);
        etRespuesta = findViewById(R.id.etRespuesta);
        btnSiguiente = findViewById(R.id.btnSiguiente);

        btnSiguiente.setOnClickListener(v -> onSiguienteClick());

        tvTitle.setText("EXAMEN DIAGNÓSTICO COCOMATH");

        fetchExamQuestions();
    }

    private void fetchExamQuestions() {
        api.obtenerEjercicios(null, null).enqueue(new Callback<List<EjercicioResponse>>() {
            @Override
            public void onResponse(Call<List<EjercicioResponse>> call, Response<List<EjercicioResponse>> response) {
                List<EjercicioResponse> all = new ArrayList<>();
                if (response.isSuccessful() && response.body() != null) {
                    all.addAll(response.body());
                }
                Collections.shuffle(all);
                if (all.size() < 10) {
                    all.addAll(getFallbackExercises());
                }
                examQuestions = all.subList(0, Math.min(10, all.size()));
                cargarPregunta();
            }

            @Override
            public void onFailure(Call<List<EjercicioResponse>> call, Throwable t) {
                Toast.makeText(ExamActivity.this, "Usando ejercicios locales", Toast.LENGTH_SHORT).show();
                examQuestions = getFallbackExercises();
                cargarPregunta();
            }
        });
    }

    private List<EjercicioResponse> getFallbackExercises() {
        List<EjercicioResponse> list = new ArrayList<>();
        list.add(new EjercicioResponse(1, "Factoriza: x² - 9", 1, "(x+3)(x-3)", "diferencia_cuadrados"));
        list.add(new EjercicioResponse(2, "Factoriza: x² + 6x + 9", 1, "(x+3)²", "trinomio_cuadrado"));
        list.add(new EjercicioResponse(3, "Factoriza: x² - 4", 1, "(x+2)(x-2)", "diferencia_cuadrados"));
        list.add(new EjercicioResponse(4, "Factoriza: x² + 5x + 6", 1, "(x+2)(x+3)", "trinomio_cuadratico"));
        list.add(new EjercicioResponse(5, "Factoriza: x² - 5x + 6", 1, "(x-2)(x-3)", "trinomio_cuadratico"));
        list.add(new EjercicioResponse(6, "Factoriza: 2x² + 7x + 3", 2, "(2x+1)(x+3)", "trinomio_cuadratico"));
        list.add(new EjercicioResponse(7, "Factoriza: x² - 49", 1, "(x+7)(x-7)", "diferencia_cuadrados"));
        list.add(new EjercicioResponse(8, "Factoriza: x² + 8x + 16", 1, "(x+4)²", "trinomio_cuadrado"));
        list.add(new EjercicioResponse(9, "Factoriza: 4x² - 9", 2, "(2x+3)(2x-3)", "diferencia_cuadrados"));
        list.add(new EjercicioResponse(10, "Factoriza: x² + 2x - 15", 1, "(x+5)(x-3)", "trinomio_cuadratico"));
        return list;
    }

    private void cargarPregunta() {
        answered = false;
        tvFeedback.setVisibility(View.GONE);
        etRespuesta.setText("");
        etRespuesta.setEnabled(true);
        etRespuesta.setFocusable(true);
        etRespuesta.requestFocus();
        btnSiguiente.setEnabled(true);
        btnSiguiente.setText("Siguiente");

        if (examQuestions != null && currentQuestionIndex < examQuestions.size()) {
            EjercicioResponse q = examQuestions.get(currentQuestionIndex);
            tvPregunta.setText(q.getPregunta());
            respuestaCorrectaActual = q.getRespuestaCorrecta();
            if (respuestaCorrectaActual == null || respuestaCorrectaActual.isEmpty()) {
                String[] partes = q.getPregunta().split("=");
                respuestaCorrectaActual = partes.length > 1 ? partes[1].trim() : "";
            }
            tvProgress.setText("Pregunta " + (currentQuestionIndex + 1) + " de " + examQuestions.size());
        }

        secondsElapsed = 0;
        tvTimer.setText("00:00");
        timerRunning = true;
        timerHandler.postDelayed(timerRunnable, 1000);
        questionStartTime = System.currentTimeMillis();
    }

    private void onSiguienteClick() {
        if (!answered) {
            verificarRespuesta();
        } else {
            avanzarSiguiente();
        }
    }

    private void verificarRespuesta() {
        String respuesta = etRespuesta.getText().toString().trim();
        if (respuesta.isEmpty()) {
            Toast.makeText(this, "Escribe una respuesta", Toast.LENGTH_SHORT).show();
            return;
        }

        answered = true;
        timerRunning = false;
        timerHandler.removeCallbacks(timerRunnable);
        etRespuesta.setEnabled(false);
        btnSiguiente.setEnabled(true);

        int tiempo = secondsElapsed;
        int ejercicioId = examQuestions.get(currentQuestionIndex).getId();
        boolean correcto = respuesta.equalsIgnoreCase(respuestaCorrectaActual.trim());

        tiemposRespuesta.add(tiempo);

        if (correcto) {
            score += 100;
            correctCount++;
            tvFeedback.setText("✅ ¡Correcto!");
            tvFeedback.setTextColor(getColor(R.color.success));
            tvFeedback.setVisibility(View.VISIBLE);
            respuestasRegistradas.add(new EvaluarRequest.RespuestaEvaluacion(ejercicioId, true, tiempo));
        } else {
            incorrectCount++;
            String tipoError = detectarTipoError(respuesta, respuestaCorrectaActual);
            erroresCometidos.add(tipoError);
            tvFeedback.setText("❌ Incorrecto (" + tipoError + "). Respuesta: " + respuestaCorrectaActual);
            tvFeedback.setTextColor(getColor(R.color.error));
            tvFeedback.setVisibility(View.VISIBLE);
            respuestasRegistradas.add(new EvaluarRequest.RespuestaEvaluacion(ejercicioId, false, tiempo));
        }

        registrarRespuestaApi(ejercicioId, correcto, tiempo, correcto ? null : erroresCometidos.get(erroresCometidos.size() - 1));

        btnSiguiente.setText(currentQuestionIndex >= examQuestions.size() - 1 ? "Finalizar" : "Siguiente");
    }

    private void avanzarSiguiente() {
        currentQuestionIndex++;
        if (currentQuestionIndex >= examQuestions.size()) {
            finalizarExamen();
        } else {
            cargarPregunta();
        }
    }

    private void finalizarExamen() {
        enviarEvaluacion();
    }

    private void enviarEvaluacion() {
        EvaluarRequest req = new EvaluarRequest(studentId, respuestasRegistradas);
        api.evaluar(req).enqueue(new Callback<EvaluarResponse>() {
            @Override
            public void onResponse(Call<EvaluarResponse> call, Response<EvaluarResponse> response) {
                int nivel = 1;
                int puntajeTotal = score;
                String errorFrecuente = getErrorMasFrecuente();
                double tiempoPromedio = getTiempoPromedio();

                if (response.isSuccessful() && response.body() != null) {
                    EvaluarResponse eval = response.body();
                    nivel = eval.getNivelSugerido();
                    puntajeTotal = eval.getPuntajeTotal();
                }

                Intent intent = new Intent(ExamActivity.this, ExamResultActivity.class);
                intent.putExtra("correctCount", correctCount);
                intent.putExtra("totalQuestions", examQuestions.size());
                intent.putExtra("score", score);
                intent.putExtra("nivel", nivel);
                intent.putExtra("puntajeTotal", puntajeTotal);
                intent.putExtra("tiempoPromedio", tiempoPromedio);
                intent.putExtra("errorMasFrecuente", errorFrecuente);
                intent.putExtra("studentId", studentId);
                startActivity(intent);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
            }

            @Override
            public void onFailure(Call<EvaluarResponse> call, Throwable t) {
                String errorFrecuente = getErrorMasFrecuente();
                double tiempoPromedio = getTiempoPromedio();
                Intent intent = new Intent(ExamActivity.this, ExamResultActivity.class);
                intent.putExtra("correctCount", correctCount);
                intent.putExtra("totalQuestions", examQuestions.size());
                intent.putExtra("score", score);
                intent.putExtra("nivel", 1);
                intent.putExtra("puntajeTotal", score);
                intent.putExtra("tiempoPromedio", tiempoPromedio);
                intent.putExtra("errorMasFrecuente", errorFrecuente);
                intent.putExtra("studentId", studentId);
                startActivity(intent);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
            }
        });
    }

    private String detectarTipoError(String respuesta, String correcta) {
        String r = respuesta.toLowerCase().replaceAll("\\s+", "");
        String c = correcta.toLowerCase().replaceAll("\\s+", "");

        if (r.equals(c)) return null;

        int signR = countChar(r, '+') + countChar(r, '-');
        int signC = countChar(c, '+') + countChar(c, '-');
        if (signR != signC) return "signo";

        String numR = r.replaceAll("[^0-9]", "");
        String numC = c.replaceAll("[^0-9]", "");
        if (!numR.equals(numC)) return "numero";

        if (r.contains("(") != c.contains("(") ||
                countChar(r, '(') != countChar(c, '(') ||
                countChar(r, ')') != countChar(c, ')')) return "parentesis";

        if (r.length() < c.length() * 0.7) return "incompleto";

        return "general";
    }

    private int countChar(String s, char c) {
        int count = 0;
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == c) count++;
        }
        return count;
    }

    private String getErrorMasFrecuente() {
        if (erroresCometidos.isEmpty()) return "ninguno";
        java.util.Map<String, Integer> freq = new java.util.HashMap<>();
        for (String e : erroresCometidos) {
            freq.put(e, freq.getOrDefault(e, 0) + 1);
        }
        String maxError = "ninguno";
        int maxCount = 0;
        for (java.util.Map.Entry<String, Integer> entry : freq.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                maxError = entry.getKey();
            }
        }
        return maxError;
    }

    private double getTiempoPromedio() {
        if (tiemposRespuesta.isEmpty()) return 0;
        int total = 0;
        for (int t : tiemposRespuesta) total += t;
        return (double) total / tiemposRespuesta.size();
    }

    private void registrarRespuestaApi(int ejercicioId, boolean correcto, int tiempo, String tipoError) {
        RegistrarRespuestaRequest req = new RegistrarRespuestaRequest(
                studentId, ejercicioId, correcto, tiempo, tipoError);
        api.registrarRespuesta(req).enqueue(new Callback<RegistrarRespuestaResponse>() {
            @Override
            public void onResponse(Call<RegistrarRespuestaResponse> call, Response<RegistrarRespuestaResponse> response) {}
            @Override
            public void onFailure(Call<RegistrarRespuestaResponse> call, Throwable t) {}
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        timerRunning = false;
        timerHandler.removeCallbacks(timerRunnable);
    }
}
