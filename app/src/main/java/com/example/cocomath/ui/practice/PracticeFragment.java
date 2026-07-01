package com.example.cocomath.ui.practice;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.cocomath.R;
import com.example.cocomath.data.api.ApiClient;
import com.example.cocomath.data.api.CocoMathApi;
import com.example.cocomath.data.model.EjercicioResponse;
import com.example.cocomath.data.model.RegistrarRespuestaRequest;
import com.example.cocomath.data.model.RegistrarRespuestaResponse;
import com.example.cocomath.data.repository.AuthRepository;
import com.example.cocomath.utils.DistractorGenerator;
import com.example.cocomath.utils.OwlAnimator;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PracticeFragment extends Fragment {

    private LinearLayout topicSection, exerciseSection;
    private MaterialButton btnBackTopics, btnSiguiente;
    private MaterialButton btnOptA, btnOptB, btnOptC, btnOptD;
    private TextView tvExpression, tvFeedbackTitle, tvFeedbackDetail, tvProgress, tvHeaderSub, tvOptionsLabel;
    private ProgressBar progressBar;
    private MaterialCardView feedbackCard;
    private android.widget.ProgressBar loadingPractice;

    private List<EjercicioResponse> exercises;
    private int currentExercise = 0;
    private CocoMathApi api;
    private AuthRepository authRepository;
    private String respuestaCorrectaActual;
    private int nivelActual = 0;
    private String tipoActual = null;
    private long questionStartTime;

    private List<TemaInfo> temas = new ArrayList<>();

    private static class TemaInfo {
        final int nivel;
        final String tipo;
        final String label;
        final String ejemplo;

        TemaInfo(int nivel, String tipo, String ejemplo) {
            this.nivel = nivel;
            this.tipo = tipo;
            this.label = formatearTipo(tipo);
            this.ejemplo = ejemplo;
        }

        static String formatearTipo(String tipo) {
            switch (tipo) {
                case "diferencia_cuadrados": return "Diferencia de Cuadrados";
                case "factor_comun": return "Factor Común";
                case "trinomio_cuadrado_perfecto": return "Trinomio Cuadrado Perfecto";
                case "trinomio_general": return "Trinomio General";
                default: return tipo;
            }
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_practice, container, false);

        api = ApiClient.getInstance();
        authRepository = new AuthRepository();

        topicSection = view.findViewById(R.id.topicSection);
        exerciseSection = view.findViewById(R.id.exerciseSection);
        btnBackTopics = view.findViewById(R.id.btnBackTopics);
        tvHeaderSub = view.findViewById(R.id.tvHeaderSub);
        tvProgress = view.findViewById(R.id.tvProgress);
        progressBar = view.findViewById(R.id.progressBar);
        tvExpression = view.findViewById(R.id.tvExpression);
        tvOptionsLabel = view.findViewById(R.id.tvOptionsLabel);
        btnOptA = view.findViewById(R.id.btnOptA);
        btnOptB = view.findViewById(R.id.btnOptB);
        btnOptC = view.findViewById(R.id.btnOptC);
        btnOptD = view.findViewById(R.id.btnOptD);
        btnSiguiente = view.findViewById(R.id.btnSiguiente);
        feedbackCard = view.findViewById(R.id.feedbackCard);
        tvFeedbackTitle = view.findViewById(R.id.tvFeedbackTitle);
        tvFeedbackDetail = view.findViewById(R.id.tvFeedbackDetail);
        loadingPractice = view.findViewById(R.id.loadingPractice);

        btnBackTopics.setOnClickListener(v -> mostrarTemas());
        btnSiguiente.setOnClickListener(v -> siguienteEjercicio());

        View.OnClickListener answerListener = v -> {
            String selected = ((MaterialButton) v).getText().toString();
            checkAnswer(selected);
        };
        btnOptA.setOnClickListener(answerListener);
        btnOptB.setOnClickListener(answerListener);
        btnOptC.setOnClickListener(answerListener);
        btnOptD.setOnClickListener(answerListener);

        cargarTemasDesdeApi();

        return view;
    }

    private void cargarTemasDesdeApi() {
        loadingPractice.setVisibility(View.VISIBLE);
        tvHeaderSub.setText("Cargando temas...");

        api.obtenerEjercicios(null, null).enqueue(new Callback<List<EjercicioResponse>>() {
            @Override
            public void onResponse(Call<List<EjercicioResponse>> call, Response<List<EjercicioResponse>> response) {
                loadingPractice.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    construirTemas(response.body());
                    mostrarTemas();
                } else {
                    tvHeaderSub.setText("No hay temas disponibles");
                }
            }

            @Override
            public void onFailure(Call<List<EjercicioResponse>> call, Throwable t) {
                loadingPractice.setVisibility(View.GONE);
                tvHeaderSub.setText("Error de conexión");
                Toast.makeText(getContext(), "Error de conexión al cargar temas", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void construirTemas(List<EjercicioResponse> ejercicios) {
        temas.clear();
        Map<String, TemaInfo> unicos = new LinkedHashMap<>();

        for (EjercicioResponse e : ejercicios) {
            String key = e.getNivel() + "_" + e.getTipoFactorizacion();
            if (!unicos.containsKey(key)) {
                unicos.put(key, new TemaInfo(e.getNivel(), e.getTipoFactorizacion(), e.getPregunta() + " = " + e.getRespuestaCorrecta()));
            }
        }

        List<Map.Entry<String, TemaInfo>> sorted = new ArrayList<>(unicos.entrySet());
        sorted.sort((a, b) -> {
            TemaInfo ta = a.getValue();
            TemaInfo tb = b.getValue();
            if (ta.nivel != tb.nivel) return Integer.compare(ta.nivel, tb.nivel);
            return ta.label.compareTo(tb.label);
        });

        for (Map.Entry<String, TemaInfo> entry : sorted) {
            temas.add(entry.getValue());
        }
    }

    private void mostrarTemas() {
        topicSection.removeAllViews();
        topicSection.setVisibility(View.VISIBLE);
        exerciseSection.setVisibility(View.GONE);
        feedbackCard.setVisibility(View.GONE);
        tvHeaderSub.setText("Elige un tema para practicar");

        if (temas.isEmpty()) {
            tvHeaderSub.setText("No hay temas disponibles");
            return;
        }

        for (TemaInfo tema : temas) {
            topicSection.addView(crearCardTema(tema));
        }
    }

    private View crearCardTema(TemaInfo tema) {
        MaterialCardView card = new MaterialCardView(requireContext());
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        cardParams.setMargins(0, 0, 0, 12);
        card.setLayoutParams(cardParams);
        card.setCardBackgroundColor(getResources().getColor(R.color.white, null));
        card.setCardElevation(4f);
        card.setRadius(20f);
        card.setStrokeColor(getResources().getColor(R.color.purple_pale, null));
        card.setStrokeWidth(1);
        card.setClickable(true);
        card.setFocusable(true);
        card.setForeground(getResources().getDrawable(R.drawable.ripple_effect, null));
        card.setTag(tema);

        LinearLayout content = new LinearLayout(requireContext());
        content.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(20, 18, 20, 18);

        LinearLayout topRow = new LinearLayout(requireContext());
        topRow.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(android.view.Gravity.CENTER_VERTICAL);

        TextView badge = new TextView(requireContext());
        badge.setText("NIVEL " + tema.nivel);
        badge.setTextSize(10);
        badge.setAllCaps(true);
        badge.setLetterSpacing(0.08f);
        badge.setTextColor(getResources().getColor(R.color.white, null));
        badge.setPadding(14, 6, 14, 6);
        android.graphics.drawable.GradientDrawable badgeBg = new android.graphics.drawable.GradientDrawable();
        int[] badgeColors = {0xFF5A2D91, 0xFF7E57C2, 0xFF4A148C};
        badgeBg.setColor(badgeColors[Math.min(tema.nivel - 1, 2)]);
        badgeBg.setCornerRadius(100f);
        badge.setBackground(badgeBg);
        badge.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView title = new TextView(requireContext());
        title.setText(tema.label);
        title.setTextSize(15);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setTextColor(getResources().getColor(R.color.text_primary, null));
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        titleParams.setMargins(12, 0, 0, 0);
        title.setLayoutParams(titleParams);

        topRow.addView(badge);
        topRow.addView(title);

        TextView ejemplo = new TextView(requireContext());
        ejemplo.setText(tema.ejemplo);
        ejemplo.setTextSize(15);
        ejemplo.setTypeface(null, android.graphics.Typeface.ITALIC);
        ejemplo.setTextColor(getResources().getColor(R.color.text_secondary, null));
        LinearLayout.LayoutParams ejemploParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        ejemploParams.setMargins(4, 10, 0, 0);
        ejemplo.setLayoutParams(ejemploParams);

        content.addView(topRow);
        content.addView(ejemplo);
        card.addView(content);

        card.setOnClickListener(v -> {
            TemaInfo t = (TemaInfo) v.getTag();
            nivelActual = t.nivel;
            tipoActual = t.tipo;
            tvHeaderSub.setText(t.label);
            cargarEjercicios();
        });

        return card;
    }

    private void cargarEjercicios() {
        loadingPractice.setVisibility(View.VISIBLE);

        api.obtenerEjercicios(nivelActual, tipoActual).enqueue(new Callback<List<EjercicioResponse>>() {
            @Override
            public void onResponse(Call<List<EjercicioResponse>> call, Response<List<EjercicioResponse>> response) {
                loadingPractice.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    exercises = response.body();
                    currentExercise = 0;
                    topicSection.setVisibility(View.GONE);
                    exerciseSection.setVisibility(View.VISIBLE);
                    mostrarEjercicio();
                } else {
                    Toast.makeText(getContext(), "No hay ejercicios para este tema", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<EjercicioResponse>> call, Throwable t) {
                loadingPractice.setVisibility(View.GONE);
                Toast.makeText(getContext(), "Error de conexión", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void mostrarEjercicio() {
        if (exercises == null || currentExercise >= exercises.size()) {
            Toast.makeText(getContext(), "¡Tema completado! Elige otro.", Toast.LENGTH_SHORT).show();
            mostrarTemas();
            return;
        }

        EjercicioResponse ex = exercises.get(currentExercise);
        tvExpression.setText(ex.getPregunta());
        respuestaCorrectaActual = ex.getRespuestaCorrecta();

        List<String> opciones = DistractorGenerator.generarOpciones(respuestaCorrectaActual);
        btnOptA.setText(opciones.get(0));
        btnOptB.setText(opciones.get(1));
        btnOptC.setText(opciones.get(2));
        btnOptD.setText(opciones.get(3));

        btnOptA.setEnabled(true);
        btnOptB.setEnabled(true);
        btnOptC.setEnabled(true);
        btnOptD.setEnabled(true);
        btnOptA.setAlpha(1f);
        btnOptB.setAlpha(1f);
        btnOptC.setAlpha(1f);
        btnOptD.setAlpha(1f);

        btnSiguiente.setVisibility(View.GONE);
        feedbackCard.setVisibility(View.GONE);
        tvOptionsLabel.setVisibility(View.VISIBLE);

        int total = exercises.size();
        int actual = currentExercise + 1;
        tvProgress.setText("Ejercicio " + actual + " de " + total);
        progressBar.setMax(total);
        progressBar.setProgress(actual);

        questionStartTime = System.currentTimeMillis();
    }

    private void checkAnswer(String respuestaSeleccionada) {
        if (exercises == null || currentExercise >= exercises.size()) return;
        if (btnSiguiente.getVisibility() == View.VISIBLE) return;

        boolean correcto = respuestaSeleccionada.equals(respuestaCorrectaActual);
        int tiempo = (int) ((System.currentTimeMillis() - questionStartTime) / 1000);
        registrarRespuesta(tiempo, correcto);

        btnOptA.setEnabled(false);
        btnOptB.setEnabled(false);
        btnOptC.setEnabled(false);
        btnOptD.setEnabled(false);

        if (correcto) {
            tvFeedbackTitle.setText("¡Correcto!");
            tvFeedbackTitle.setTextColor(getResources().getColor(R.color.success, null));
            tvFeedbackDetail.setText("+10 XP");
            feedbackCard.setStrokeColor(getResources().getColor(R.color.success, null));
        } else {
            tvFeedbackTitle.setText("Incorrecto");
            tvFeedbackTitle.setTextColor(getResources().getColor(R.color.error, null));
            tvFeedbackDetail.setText("Respuesta: " + respuestaCorrectaActual);
            feedbackCard.setStrokeColor(getResources().getColor(R.color.error, null));
        }

        feedbackCard.setVisibility(View.VISIBLE);
        feedbackCard.setAlpha(0f);
        feedbackCard.animate().alpha(1f).setDuration(300).start();
        btnSiguiente.setVisibility(View.VISIBLE);
    }

    private void siguienteEjercicio() {
        currentExercise++;
        mostrarEjercicio();
    }

    private void registrarRespuesta(int tiempo, boolean correcto) {
        int studentId = authRepository.getStudentId();
        if (studentId == 0 || exercises == null || currentExercise >= exercises.size()) return;

        int ejercicioId = exercises.get(currentExercise).getId();
        RegistrarRespuestaRequest req = new RegistrarRespuestaRequest(studentId, ejercicioId, correcto, tiempo, null);
        api.registrarRespuesta(req).enqueue(new Callback<RegistrarRespuestaResponse>() {
            @Override
            public void onResponse(Call<RegistrarRespuestaResponse> call, Response<RegistrarRespuestaResponse> response) {
                if (!response.isSuccessful()) {
                    android.util.Log.w("Practice", "Error al registrar: " + response.code());
                }
            }
            @Override
            public void onFailure(Call<RegistrarRespuestaResponse> call, Throwable t) {
                android.util.Log.e("Practice", "Error de red al registrar", t);
            }
        });
    }
}
