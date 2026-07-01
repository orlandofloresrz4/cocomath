package com.example.cocomath.ui.examen;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cocomath.R;

public class ExamResultActivity extends AppCompatActivity {

    private TextView tvTitulo, tvAciertos, tvPrecision, tvTiempo, tvDecision, tvNivel, tvErrorFrecuente;
    private Button btnPracticar, btnResumen;
    private int studentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        int correctCount = getIntent().getIntExtra("correctCount", 0);
        int totalQuestions = getIntent().getIntExtra("totalQuestions", 10);
        int score = getIntent().getIntExtra("score", 0);
        int nivel = getIntent().getIntExtra("nivel", 1);
        double tiempoPromedio = getIntent().getDoubleExtra("tiempoPromedio", 0);
        String errorMasFrecuente = getIntent().getStringExtra("errorMasFrecuente");
        studentId = getIntent().getIntExtra("studentId", 1);

        tvTitulo = findViewById(R.id.tvTitulo);
        tvAciertos = findViewById(R.id.tvAciertos);
        tvPrecision = findViewById(R.id.tvPrecision);
        tvTiempo = findViewById(R.id.tvTiempo);
        tvDecision = findViewById(R.id.tvDecision);
        tvNivel = findViewById(R.id.tvNivel);
        tvErrorFrecuente = findViewById(R.id.tvErrorFrecuente);
        btnPracticar = findViewById(R.id.btnPracticar);
        btnResumen = findViewById(R.id.btnResumen);

        int incorrectCount = totalQuestions - correctCount;
        double precision = totalQuestions > 0 ? (correctCount * 100.0 / totalQuestions) : 0;
        String decision;
        if (precision >= 70) {
            decision = "AVANZAR DE NIVEL";
            tvDecision.setTextColor(getColor(R.color.success));
        } else {
            decision = "REFORZAR TEMAS";
            tvDecision.setTextColor(getColor(R.color.error));
        }

        tvTitulo.setText("RESULTADO DEL EXAMEN");
        tvAciertos.setText(correctCount + "/" + totalQuestions);
        tvPrecision.setText(String.format("%.1f%%", precision));
        tvTiempo.setText(String.format("%.1fs", tiempoPromedio));
        tvDecision.setText(decision);
        tvNivel.setText(String.valueOf(nivel));
        tvErrorFrecuente.setText(errorMasFrecuente != null ? errorMasFrecuente : "ninguno");

        btnPracticar.setOnClickListener(v -> {
            Intent intent = new Intent(this, AdaptivePracticeActivity.class);
            intent.putExtra("studentId", studentId);
            intent.putExtra("nivel", nivel);
            intent.putExtra("errorMasFrecuente", errorMasFrecuente);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        });

        btnResumen.setOnClickListener(v -> {
            Intent intent = new Intent(this, SummaryActivity.class);
            intent.putExtra("studentId", studentId);
            intent.putExtra("correctCount", correctCount);
            intent.putExtra("totalQuestions", totalQuestions);
            intent.putExtra("precision", precision);
            intent.putExtra("tiempoPromedio", tiempoPromedio);
            intent.putExtra("nivel", nivel);
            intent.putExtra("errorMasFrecuente", errorMasFrecuente);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        });
    }
}
