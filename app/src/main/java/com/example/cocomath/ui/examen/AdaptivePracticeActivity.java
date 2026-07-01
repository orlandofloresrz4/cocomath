package com.example.cocomath.ui.examen;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cocomath.R;
import com.example.cocomath.data.api.ApiClient;
import com.example.cocomath.data.api.CocoMathApi;
import com.example.cocomath.data.model.EjercicioResponse;
import com.example.cocomath.data.model.RegistrarRespuestaRequest;
import com.example.cocomath.data.model.RegistrarRespuestaResponse;
import com.example.cocomath.data.model.RecomendarRequest;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdaptivePracticeActivity extends AppCompatActivity {

    private TextView tvTitle, tvNivel, tvPregunta, tvFeedback;
    private com.google.android.material.textfield.TextInputEditText etRespuesta;
    private Button btnVerificar, btnSalir;

    private int studentId;
    private int nivel;
    private String errorFrecuente;
    private String respuestaCorrectaActual;
    private String tipoFactorizacionActual;
    private int ejercicioIdActual;
    private int rachaCorrectas = 0;
    private boolean answered = false;

    private CocoMathApi api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_adaptive_practice);

        studentId = getIntent().getIntExtra("studentId", 1);
        nivel = getIntent().getIntExtra("nivel", 1);
        errorFrecuente = getIntent().getStringExtra("errorMasFrecuente");

        api = ApiClient.getInstance();

        tvTitle = findViewById(R.id.tvTitle);
        tvNivel = findViewById(R.id.tvNivel);
        tvPregunta = findViewById(R.id.tvPregunta);
        tvFeedback = findViewById(R.id.tvFeedback);
        etRespuesta = findViewById(R.id.etRespuesta);
        btnVerificar = findViewById(R.id.btnVerificar);
        btnSalir = findViewById(R.id.btnSalir);

        tvTitle.setText("PRÁCTICA ADAPTATIVA");
        tvNivel.setText("Nivel " + nivel);

        btnVerificar.setOnClickListener(v -> verificarRespuesta());
        btnSalir.setOnClickListener(v -> {
            Intent intent = new Intent(this, SummaryActivity.class);
            intent.putExtra("studentId", studentId);
            intent.putExtra("nivel", nivel);
            intent.putExtra("errorMasFrecuente", errorFrecuente);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        });

        cargarSiguienteEjercicio();
    }

    private void cargarSiguienteEjercicio() {
        answered = false;
        btnVerificar.setEnabled(true);
        etRespuesta.setEnabled(true);
        etRespuesta.setText("");
        tvFeedback.setVisibility(android.view.View.GONE);
        etRespuesta.requestFocus();

        RecomendarRequest req = new RecomendarRequest(
                studentId,
                tipoFactorizacionActual != null ? tipoFactorizacionActual : "lineal",
                nivel, 0, rachaCorrectas, 1);

        api.recomendar(req).enqueue(new Callback<List<EjercicioResponse>>() {
            @Override
            public void onResponse(Call<List<EjercicioResponse>> call, Response<List<EjercicioResponse>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    EjercicioResponse ej = response.body().get(0);
                    mostrarEjercicio(ej);
                } else {
                    mostrarEjercicioFallback();
                }
            }
            @Override
            public void onFailure(Call<List<EjercicioResponse>> call, Throwable t) {
                mostrarEjercicioFallback();
            }
        });
    }

    private void mostrarEjercicio(EjercicioResponse ej) {
        tvPregunta.setText(ej.getPregunta());
        respuestaCorrectaActual = ej.getRespuestaCorrecta();
        if (respuestaCorrectaActual == null || respuestaCorrectaActual.isEmpty()) {
            String[] partes = ej.getPregunta().split("=");
            respuestaCorrectaActual = partes.length > 1 ? partes[1].trim() : "";
        }
        tipoFactorizacionActual = ej.getTipoFactorizacion();
        ejercicioIdActual = ej.getId();
        tvNivel.setText("Nivel " + ej.getNivel());
        nivel = ej.getNivel();
    }

    private void mostrarEjercicioFallback() {
        List<EjercicioResponse> fallback = getFallbackEjercicios();
        if (!fallback.isEmpty()) {
            EjercicioResponse ej = fallback.get(0);
            mostrarEjercicio(ej);
        }
    }

    private List<EjercicioResponse> getFallbackEjercicios() {
        List<EjercicioResponse> list = new ArrayList<>();
        list.add(new EjercicioResponse(1, "Factoriza: x² - 9", 1, "(x+3)(x-3)", "diferencia_cuadrados"));
        list.add(new EjercicioResponse(2, "Factoriza: x² + 6x + 9", 1, "(x+3)²", "trinomio_cuadrado"));
        list.add(new EjercicioResponse(3, "Factoriza: x² + 5x + 6", 1, "(x+2)(x+3)", "trinomio_cuadratico"));
        return list;
    }

    private void verificarRespuesta() {
        String respuesta = etRespuesta.getText().toString().trim();
        if (respuesta.isEmpty()) {
            Toast.makeText(this, "Escribe una respuesta", Toast.LENGTH_SHORT).show();
            return;
        }

        if (answered) return;
        answered = true;

        boolean correcto = respuesta.equalsIgnoreCase(respuestaCorrectaActual.trim());

        String tipoError = null;
        if (!correcto) {
            tipoError = detectarTipoError(respuesta, respuestaCorrectaActual);
            tvFeedback.setText("❌ Incorrecto, el error fue de " + tipoError);
            tvFeedback.setTextColor(getColor(R.color.error));
            tvFeedback.setVisibility(android.view.View.VISIBLE);
            rachaCorrectas = 0;
        } else {
            tvFeedback.setText("✅ Correcto");
            tvFeedback.setTextColor(getColor(R.color.success));
            tvFeedback.setVisibility(android.view.View.VISIBLE);
            rachaCorrectas++;
            if (rachaCorrectas >= 3) {
                nivel++;
                rachaCorrectas = 0;
                tvNivel.setText("Nivel " + nivel);
                Toast.makeText(this, "¡Subiste al nivel " + nivel + "!", Toast.LENGTH_SHORT).show();
            }
        }

        btnVerificar.setEnabled(false);
        etRespuesta.setEnabled(false);

        registrarRespuestaApi(ejercicioIdActual, correcto, 0, tipoError);

        new Handler().postDelayed(this::cargarSiguienteEjercicio, 1500);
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

    private int countChar(String s, char ch) {
        int count = 0;
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == ch) count++;
        }
        return count;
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
}
