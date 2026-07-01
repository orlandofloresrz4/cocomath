package com.example.cocomath.data.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class EjercicioResponse {
    private int id;
    private String pregunta;
    private int nivel;

    @SerializedName("respuesta_correcta")
    private String respuestaCorrecta;

    @SerializedName("tipo_factorizacion")
    private String tipoFactorizacion;

    @SerializedName("errores_asociados")
    private List<String> erroresAsociados;

    public EjercicioResponse() {}

    public EjercicioResponse(int id, String pregunta, int nivel, String respuestaCorrecta, String tipoFactorizacion) {
        this.id = id;
        this.pregunta = pregunta;
        this.nivel = nivel;
        this.respuestaCorrecta = respuestaCorrecta;
        this.tipoFactorizacion = tipoFactorizacion;
    }

    public int getId() { return id; }
    public String getPregunta() { return pregunta; }
    public int getNivel() { return nivel; }
    public String getRespuestaCorrecta() { return respuestaCorrecta; }
    public String getTipoFactorizacion() { return tipoFactorizacion; }
    public List<String> getErroresAsociados() { return erroresAsociados; }
}
