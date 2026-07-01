package com.example.cocomath.data.model;

import com.google.gson.annotations.SerializedName;

public class RecomendarRequest {
    @SerializedName("student_id")
    private int studentId;

    @SerializedName("tipo_factorizacion")
    private String tipoFactorizacion;

    private int dificultad;

    @SerializedName("tiempo_respuesta")
    private double tiempoRespuesta;

    private int intentos;

    @SerializedName("max_ejercicios")
    private int maxEjercicios;

    public RecomendarRequest(int studentId, String tipoFactorizacion, int dificultad, double tiempoRespuesta, int intentos, int maxEjercicios) {
        this.studentId = studentId;
        this.tipoFactorizacion = tipoFactorizacion;
        this.dificultad = dificultad;
        this.tiempoRespuesta = tiempoRespuesta;
        this.intentos = intentos;
        this.maxEjercicios = maxEjercicios;
    }

    public int getStudentId() { return studentId; }
    public String getTipoFactorizacion() { return tipoFactorizacion; }
    public int getDificultad() { return dificultad; }
    public double getTiempoRespuesta() { return tiempoRespuesta; }
    public int getIntentos() { return intentos; }
    public int getMaxEjercicios() { return maxEjercicios; }
}
