package com.example.preciosluz;


public class PrecioLuz {

    private String fecha;
    private String hora;
    private double precio;

    public PrecioLuz(String fecha, String hora, double precio) {
        this.fecha = fecha;
        this.hora = hora;
        this.precio = precio;
    }

    public String getFecha() {
        return fecha;
    }

    public String getHora() {
        return hora;
    }

    public double getPrecio() {
        return precio;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public void setHora(String hora) {
        this.hora = hora;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }
}
