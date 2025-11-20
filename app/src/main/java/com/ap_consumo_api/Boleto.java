package com.ap_consumo_api;

public class Boleto {
    private int id;
    private String nombreCliente;
    private String carnet;
    private int cantidadSillas;
    private int salaAsignadaId;

    public Boleto() {}

    public Boleto(int id, String nombreCliente, String carnet, int cantidadSillas, int salaAsignadaId) {
        this.id = id;
        this.nombreCliente = nombreCliente;
        this.carnet = carnet;
        this.cantidadSillas = cantidadSillas;
        this.salaAsignadaId = salaAsignadaId;
    }

    public int getId() { return id; }
    public String getNombreCliente() { return nombreCliente; }
    public String getCarnet() { return carnet; }
    public int getCantidadSillas() { return cantidadSillas; }
    public int getSalaAsignadaId() { return salaAsignadaId; }

    public void setId(int id) { this.id = id; }
    public void setNombreCliente(String nombreCliente) { this.nombreCliente = nombreCliente; }
    public void setCarnet(String carnet) { this.carnet = carnet; }
    public void setCantidadSillas(int cantidadSillas) { this.cantidadSillas = cantidadSillas; }
    public void setSalaAsignadaId(int salaAsignadaId) { this.salaAsignadaId = salaAsignadaId; }
}
