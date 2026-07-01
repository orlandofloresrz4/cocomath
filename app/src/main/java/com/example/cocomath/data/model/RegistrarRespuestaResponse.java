package com.example.cocomath.data.model;

import com.google.gson.annotations.SerializedName;
import java.util.Map;

public class RegistrarRespuestaResponse {
    private String mensaje;

    @SerializedName("resumen")
    private Map<String, Object> resumen;

    public String getMensaje() { return mensaje; }
    public Map<String, Object> getResumen() { return resumen; }
}
