package com.example.cocomath.data.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class EvaluarRequest {
    @SerializedName("student_id")
    private int studentId;

    @SerializedName("respuestas")
    private List<RespuestaEvaluacion> respuestas;

    public EvaluarRequest(int studentId, List<RespuestaEvaluacion> respuestas) {
        this.studentId = studentId;
        this.respuestas = respuestas;
    }

    public int getStudentId() { return studentId; }

    public static class RespuestaEvaluacion {
        @SerializedName("ejercicio_id")
        private int ejercicioId;

        private boolean correcto;
        private int tiempo;

        public RespuestaEvaluacion(int ejercicioId, boolean correcto, int tiempo) {
            this.ejercicioId = ejercicioId;
            this.correcto = correcto;
            this.tiempo = tiempo;
        }

        public int getEjercicioId() { return ejercicioId; }
        public boolean isCorrecto() { return correcto; }
        public int getTiempo() { return tiempo; }
    }
}
