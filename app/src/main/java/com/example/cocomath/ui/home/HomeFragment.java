package com.example.cocomath.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.cocomath.R;
import com.example.cocomath.data.api.ApiClient;
import com.example.cocomath.data.api.CocoMathApi;
import com.example.cocomath.data.model.EjercicioResponse;
import com.example.cocomath.data.model.PerfilResponse;
import com.example.cocomath.data.model.RecomendarRequest;
import com.example.cocomath.data.repository.AuthRepository;
import com.example.cocomath.ui.auth.Owl3DManager;
import com.example.cocomath.ui.ejercicios.ExercisesActivity;
import com.example.cocomath.utils.FirebaseHelper;
import com.example.cocomath.utils.SoundManager;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment {

    private TextView tvUsername, tvNivel, tvRecomendacion;
    private MaterialCardView cardPracticar, cardRetos;
    private LinearLayout recomendacionesContainer;
    private FirebaseHelper firebaseHelper;
    private SoundManager soundManager;
    private Owl3DManager owlManager;
    private CocoMathApi api;
    private AuthRepository authRepository;
    private int nivelUsuario = 1;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        firebaseHelper = new FirebaseHelper();
        soundManager = SoundManager.getInstance(requireContext());
        api = ApiClient.getInstance();
        authRepository = new AuthRepository();

        tvUsername = view.findViewById(R.id.tvUsername);
        tvNivel = view.findViewById(R.id.tvNivel);
        tvRecomendacion = view.findViewById(R.id.tvRecomendacion);
        cardPracticar = view.findViewById(R.id.cardPracticar);
        cardRetos = view.findViewById(R.id.cardRetos);
        recomendacionesContainer = view.findViewById(R.id.recomendacionesContainer);

        ViewGroup owlContainer = view.findViewById(R.id.owlContainer);
        owlManager = new Owl3DManager(requireContext(), owlContainer, null, null);
        owlManager.enableDragAndThrow((ViewGroup) view);

        cargarPerfil();
        setupClickListeners();

        return view;
    }

    private void cargarPerfil() {
        tvUsername.setText(firebaseHelper.getCurrentUser() != null
                ? firebaseHelper.getCurrentUser().getDisplayName() : "Usuario");

        int studentId = authRepository.getStudentId();
        if (studentId == 0) return;

        api.obtenerPerfil(studentId).enqueue(new Callback<PerfilResponse>() {
            @Override
            public void onResponse(Call<PerfilResponse> call, Response<PerfilResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    PerfilResponse perfil = response.body();
                    tvUsername.setText(perfil.getNombre() != null ? perfil.getNombre() : "Usuario");
                    tvNivel.setText("Nivel " + perfil.getNivel());
                    nivelUsuario = perfil.getNivel();
                    cargarRecomendaciones();
                }
            }

            @Override
            public void onFailure(Call<PerfilResponse> call, Throwable t) {
                tvNivel.setText("Nivel 1");
            }
        });
    }

    private void cargarRecomendaciones() {
        int studentId = authRepository.getStudentId();
        if (studentId == 0) return;

        RecomendarRequest req = new RecomendarRequest(studentId, null, nivelUsuario, 0, 0, 3);
        api.recomendar(req).enqueue(new Callback<List<EjercicioResponse>>() {
            @Override
            public void onResponse(Call<List<EjercicioResponse>> call, Response<List<EjercicioResponse>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    mostrarRecomendaciones(response.body());
                }
            }

            @Override
            public void onFailure(Call<List<EjercicioResponse>> call, Throwable t) {}
        });
    }

    private void mostrarRecomendaciones(List<EjercicioResponse> ejercicios) {
        recomendacionesContainer.removeAllViews();
        tvRecomendacion.setVisibility(View.VISIBLE);

        int maxCards = Math.min(ejercicios.size(), 3);
        for (int i = 0; i < maxCards; i++) {
            EjercicioResponse e = ejercicios.get(i);

            MaterialCardView card = new MaterialCardView(requireContext());
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            params.setMargins(0, 0, 0, 10);
            card.setLayoutParams(params);
            card.setCardBackgroundColor(getResources().getColor(R.color.purple_surface, null));
            card.setRadius(16f);
            card.setCardElevation(2f);
            card.setStrokeColor(getResources().getColor(R.color.purple_pale, null));
            card.setStrokeWidth(1);
            card.setClickable(true);
            card.setFocusable(true);

            LinearLayout content = new LinearLayout(requireContext());
            content.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT));
            content.setOrientation(LinearLayout.VERTICAL);
            content.setPadding(20, 16, 20, 16);

            TextView pregunta = new TextView(requireContext());
            pregunta.setText(e.getPregunta());
            pregunta.setTextSize(14);
            pregunta.setTextColor(getResources().getColor(R.color.text_primary, null));
            pregunta.setTypeface(null, android.graphics.Typeface.BOLD);

            TextView tipo = new TextView(requireContext());
            tipo.setText("Nivel " + e.getNivel() + " — " + formatearTipo(e.getTipoFactorizacion()));
            tipo.setTextSize(12);
            tipo.setTextColor(getResources().getColor(R.color.purple_mid, null));
            LinearLayout.LayoutParams tipoParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            tipoParams.setMargins(0, 4, 0, 0);
            tipo.setLayoutParams(tipoParams);

            content.addView(pregunta);
            content.addView(tipo);
            card.addView(content);

            int nivel = e.getNivel();
            String tipoFactorizacion = e.getTipoFactorizacion();
            card.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), ExercisesActivity.class);
                intent.putExtra("nivel", nivel);
                intent.putExtra("tipo", tipoFactorizacion);
                startActivity(intent);
            });

            recomendacionesContainer.addView(card);
        }

        recomendacionesContainer.setVisibility(View.VISIBLE);
    }

    private String formatearTipo(String tipo) {
        switch (tipo) {
            case "diferencia_cuadrados": return "Diferencia de Cuadrados";
            case "factor_comun": return "Factor Común";
            case "trinomio_cuadrado_perfecto": return "Trinomio Cuadrado Perfecto";
            case "trinomio_general": return "Trinomio General";
            default: return tipo;
        }
    }

    private void setupClickListeners() {
        cardPracticar.setOnClickListener(v -> {
            if (soundManager != null) soundManager.play("click");
            if (getActivity() != null) {
                ((MainActivity) getActivity()).getBottomNavigation().setSelectedItemId(R.id.nav_practice);
            }
        });

        cardRetos.setOnClickListener(v -> {
            if (soundManager != null) soundManager.play("click");
            Intent intent = new Intent(getActivity(), ExercisesActivity.class);
            intent.putExtra("nivel", nivelUsuario);
            intent.putExtra("modulo", "retos");
            startActivity(intent);
        });
    }
}
