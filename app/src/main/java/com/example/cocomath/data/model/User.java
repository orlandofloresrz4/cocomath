package com.example.cocomath.data.model;

public class User {
    private String uid;
    private String username;
    private String email;
    private int monedas;
    private int nivel;
    private int puntaje;
    private boolean diagnosticoCompletado;

    public User() {
        this.monedas = 0;
        this.nivel = 1;
        this.puntaje = 0;
        this.diagnosticoCompletado = false;
    }

    public User(String uid, String username, String email) {
        this.uid = uid;
        this.username = username;
        this.email = email;
        this.monedas = 0;
        this.nivel = 1;
        this.puntaje = 0;
        this.diagnosticoCompletado = false;
    }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public int getMonedas() { return monedas; }
    public void setMonedas(int monedas) { this.monedas = monedas; }
    public int getNivel() { return nivel; }
    public void setNivel(int nivel) { this.nivel = nivel; }
    public int getPuntaje() { return puntaje; }
    public void setPuntaje(int puntaje) { this.puntaje = puntaje; }
    public boolean isDiagnosticoCompletado() { return diagnosticoCompletado; }
    public void setDiagnosticoCompletado(boolean diagnosticoCompletado) { this.diagnosticoCompletado = diagnosticoCompletado; }

    public void agregarMonedas(int cantidad) {
        this.monedas += cantidad;
    }
}
