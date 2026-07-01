package com.example.cocomath.data.model;

import com.google.gson.annotations.SerializedName;
import java.util.Map;

public class EvaluarResponse {
    @SerializedName("student_id")
    private int studentId;

    @SerializedName("nivel_sugerido")
    private int nivelSugerido;

    @SerializedName("areas_mejora")
    private Map<String, Double> areasMejora;

    @SerializedName("puntaje_total")
    private int puntajeTotal;

    public int getStudentId() { return studentId; }
    public int getNivelSugerido() { return nivelSugerido; }
    public Map<String, Double> getAreasMejora() { return areasMejora; }
    public int getPuntajeTotal() { return puntajeTotal; }
}
