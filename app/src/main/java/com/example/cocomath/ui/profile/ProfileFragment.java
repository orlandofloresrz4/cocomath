package com.example.cocomath.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.cocomath.R;
import com.example.cocomath.data.api.ApiClient;
import com.example.cocomath.data.api.CocoMathApi;
import com.example.cocomath.data.model.PerfilResponse;
import com.example.cocomath.data.repository.AuthRepository;
import com.example.cocomath.ui.auth.LoginActivity;
import com.example.cocomath.utils.FirebaseHelper;
import com.google.android.material.button.MaterialButton;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileFragment extends Fragment {

    private TextView tvUsername, tvEmail, tvMonedas, tvNivel, tvPuntaje, tvPrecision, tvTiempo;
    private MaterialButton btnLogout;
    private FirebaseHelper firebaseHelper;
    private AuthRepository authRepository;
    private CocoMathApi api;
    private android.widget.ProgressBar loadingProfile;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        firebaseHelper = new FirebaseHelper();
        authRepository = new AuthRepository();
        api = ApiClient.getInstance();

        tvUsername = view.findViewById(R.id.tvUsername);
        tvEmail = view.findViewById(R.id.tvEmail);
        tvMonedas = view.findViewById(R.id.tvMonedas);
        tvNivel = view.findViewById(R.id.tvNivel);
        tvPuntaje = view.findViewById(R.id.tvPuntaje);
        tvPrecision = view.findViewById(R.id.tvPrecision);
        tvTiempo = view.findViewById(R.id.tvTiempo);
        btnLogout = view.findViewById(R.id.btnLogout);
        loadingProfile = view.findViewById(R.id.loadingProfile);

        btnLogout.setOnClickListener(v -> {
            firebaseHelper.signOut();
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            if (getActivity() != null) {
                getActivity().finish();
            }
        });

        cargarPerfil();

        return view;
    }

    private void cargarPerfil() {
        int studentId = authRepository.getStudentId();
        if (studentId == 0) {
            mostrarValoresDefault();
            return;
        }

        loadingProfile.setVisibility(View.VISIBLE);

        api.obtenerPerfil(studentId).enqueue(new Callback<PerfilResponse>() {
            @Override
            public void onResponse(Call<PerfilResponse> call, Response<PerfilResponse> response) {
                loadingProfile.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    PerfilResponse perfil = response.body();
                    tvUsername.setText(perfil.getNombre() != null ? perfil.getNombre() : "Usuario");
                    tvEmail.setText(perfil.getEmail() != null ? perfil.getEmail() : "");
                    tvNivel.setText("Nivel " + perfil.getNivel());
                    tvMonedas.setText(String.valueOf(perfil.getMonedas()));
                    tvPuntaje.setText(String.valueOf(perfil.getPuntajeTotal()));
                    if (perfil.getProgreso() != null) {
                        Object precision = perfil.getProgreso().get("precision");
                        Object tiempo = perfil.getProgreso().get("tiempo_total");
                        tvPrecision.setText(precision != null ? precision + "%" : "0%");
                        tvTiempo.setText(tiempo != null ? tiempo + "h" : "0h");
                    }
                } else if (response.code() == 404) {
                    mostrarValoresDefault();
                } else {
                    mostrarValoresDefault();
                    if (getContext() != null) {
                        Toast.makeText(getContext(), "Error al cargar perfil", Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<PerfilResponse> call, Throwable t) {
                loadingProfile.setVisibility(View.GONE);
                mostrarValoresDefault();
                if (getContext() != null) {
                    Toast.makeText(getContext(), "Error de conexión al cargar perfil", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void mostrarValoresDefault() {
        tvUsername.setText("Usuario");
        tvEmail.setText(firebaseHelper.getCurrentUser() != null ? firebaseHelper.getCurrentUser().getEmail() : "");
        tvMonedas.setText("0");
        tvNivel.setText("Nivel 1");
        tvPuntaje.setText("0");
        tvPrecision.setText("0%");
        tvTiempo.setText("0h");
    }
}
