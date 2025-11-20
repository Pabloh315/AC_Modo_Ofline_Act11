package com.ap_consumo_api;

public class SalaAsignada {
    private int id;
    private int peliculaId;
    private int salaId;
    private String horario; // ISO string "2025-11-19T20:00:00"

    public SalaAsignada() {}

    public SalaAsignada(int id, int peliculaId, int salaId, String horario) {
        this.id = id;
        this.peliculaId = peliculaId;
        this.salaId = salaId;
        this.horario = horario;
    }

    public int getId() { return id; }
    public int getPeliculaId() { return peliculaId; }
    public int getSalaId() { return salaId; }
    public String getHorario() { return horario; }

    public void setId(int id) { this.id = id; }
    public void setPeliculaId(int peliculaId) { this.peliculaId = peliculaId; }
    public void setSalaId(int salaId) { this.salaId = salaId; }
    public void setHorario(String horario) { this.horario = horario; }

    @Override
    public String toString() {
        return "Peli #" + peliculaId + " - Sala #" + salaId + " - " + horario;
    }
}
