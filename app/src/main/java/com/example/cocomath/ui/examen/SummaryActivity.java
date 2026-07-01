package com.example.cocomath.ui.examen;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cocomath.R;
import com.example.cocomath.data.api.ApiClient;
import com.example.cocomath.data.api.CocoMathApi;
import com.example.cocomath.data.model.PerfilResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SummaryActivity extends AppCompatActivity {

    private TextView tvStudentId, tvNivel, tvPrecision, tvEjercicios, tvAciertos, tvErrores, tvTiempo, tvErrorFrec, tvUltimaAct;
    private Button btnPractica;
    private int studentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_summary);

        studentId = getIntent().getIntExtra("studentId", 1);
        int correctCount = getIntent().getIntExtra("correctCount", 0);
        int totalQuestions = getIntent().getIntExtra("totalQuestions", 10);
        double precision = getIntent().getDoubleExtra("precision", 0);
        double tiempoPromedio = getIntent().getDoubleExtra("tiempoPromedio", 0);
        int nivel = getIntent().getIntExtra("nivel", 1);
        String errorFrec = getIntent().getStringExtra("errorMasFrecuente");

        tvStudentId = findViewById(R.id.tvStudentId);
        tvNivel = findViewById(R.id.tvNivel);
        tvPrecision = findViewById(R.id.tvPrecision);
        tvEjercicios = findViewById(R.id.tvEjercicios);
        tvAciertos = findViewById(R.id.tvAciertos);
        tvErrores = findViewById(R.id.tvErrores);
        tvTiempo = findViewById(R.id.tvTiempo);
        tvErrorFrec = findViewById(R.id.tvErrorFrec);
        tvUltimaAct = findViewById(R.id.tvUltimaAct);
        btnPractica = findViewById(R.id.btnPractica);

        tvStudentId.setText(String.valueOf(studentId));
        tvNivel.setText(String.valueOf(nivel));
        tvPrecision.setText(String.format("%.1f%%", precision));
        tvEjercicios.setText(String.valueOf(totalQuestions));
        tvAciertos.setText(String.valueOf(correctCount));
        tvErrores.setText(String.valueOf(totalQuestions - correctCount));
        tvTiempo.setText(String.format("%.2fs", tiempoPromedio));
        tvErrorFrec.setText(errorFrec != null ? errorFrec : "ninguno");
        tvUltimaAct.setText(java.text.SimpleDateFormat.getDateTimeInstance().format(new java.util.Date()));

        CocoMathApi api = ApiClient.getInstance();
        api.obtenerPerfil(studentId).enqueue(new Callback<PerfilResponse>() {
            @Override
            public void onResponse(Call<PerfilResponse> call, Response<PerfilResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    PerfilResponse perfil = response.body();
                    tvNivel.setText(String.valueOf(perfil.getNivel()));
                    tvPrecision.setText(String.format("%.1f%%", perfil.getPuntajeTotal() > 0 ? perfil.getPuntajeTotal() / 10.0 : 0));
                }
            }
            @Override
            public void onFailure(Call<PerfilResponse> call, Throwable t) {}
        });

        btnPractica.setOnClickListener(v -> {
            Intent intent = new Intent(this, AdaptivePracticeActivity.class);
            intent.putExtra("studentId", studentId);
            intent.putExtra("nivel", nivel);
            intent.putExtra("errorMasFrecuente", errorFrec);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        });
    }
}
