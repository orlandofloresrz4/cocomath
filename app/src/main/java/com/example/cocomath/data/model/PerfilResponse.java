package com.example.cocomath.data.model;

import com.google.gson.annotations.SerializedName;
import java.util.Map;

public class PerfilResponse {
    @SerializedName("student_id")
    private int studentId;

    private String nombre;
    private String email;
    private int nivel;

    @SerializedName("puntaje_total")
    private int puntajeTotal;

    private int monedas;
    private Map<String, Object> progreso;

    public int getStudentId() { return studentId; }
    public String getNombre() { return nombre; }
    public String getEmail() { return email; }
    public int getNivel() { return nivel; }
    public int getPuntajeTotal() { return puntajeTotal; }
    public int getMonedas() { return monedas; }
    public Map<String, Object> getProgreso() { return progreso; }
}
