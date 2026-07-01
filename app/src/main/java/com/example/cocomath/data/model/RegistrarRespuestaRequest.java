package com.example.cocomath.data.model;

import com.google.gson.annotations.SerializedName;

public class RegistrarRespuestaRequest {
    @SerializedName("student_id")
    private int studentId;

    @SerializedName("ejercicio_id")
    private int ejercicioId;

    private boolean correcto;
    private int tiempo;

    @SerializedName("tipo_error")
    private String tipoError;

    public RegistrarRespuestaRequest(int studentId, int ejercicioId, boolean correcto, int tiempo, String tipoError) {
        this.studentId = studentId;
        this.ejercicioId = ejercicioId;
        this.correcto = correcto;
        this.tiempo = tiempo;
        this.tipoError = tipoError;
    }

    public int getStudentId() { return studentId; }
    public int getEjercicioId() { return ejercicioId; }
    public boolean isCorrecto() { return correcto; }
    public int getTiempo() { return tiempo; }
    public String getTipoError() { return tipoError; }
}
