package com.ap_consumo_api;

public class Peliculas {

    private int id;
    private String titulo;
    private int duracionMinutos;
    private int generoId;
    private int directorId;

    public Peliculas() {
    }

    public Peliculas(int id, String titulo, int duracionMinutos, int generoId, int directorId) {
        this.id = id;
        this.titulo = titulo;
        this.duracionMinutos = duracionMinutos;
        this.generoId = generoId;
        this.directorId = directorId;
    }

    // Getters y Setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }


    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public int getDuracionMinutos() {
        return duracionMinutos;
    }

    public void setDuracionMinutos(int duracionMinutos) {
        this.duracionMinutos = duracionMinutos;
    }

    public int getGeneroId() {
        return generoId;
    }

    public void setGeneroId(int generoId) {
        this.generoId = generoId;
    }

    public int getDirectorId() {
        return directorId;
    }

    public void setDirectorId(int directorId) {
        this.directorId = directorId;
    }

    @Override
    public String toString() {
        return titulo + " (" + duracionMinutos + " min)";
    }
}
