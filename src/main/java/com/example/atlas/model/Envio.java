package com.example.atlas.model;

public abstract class Envio implements Rastreable {
    private int id;
    private String codigo;
    private String destino;
    private double pesoKg;
    private String estado;
    private Cliente cliente;

    public Envio() {
    }

    public Envio(int id, String codigo, String destino, double pesoKg, String estado, Cliente cliente) {
        this.id = id;
        this.codigo = codigo;
        this.destino = destino;
        this.pesoKg = pesoKg;
        this.estado = estado;
        this.cliente = cliente;
    }

    public abstract double calcularCosto();

    public int getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getDestino() {
        return destino;
    }

    public void setDestino(String destino) {
        this.destino = destino;
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(double pesoKg) {
        this.pesoKg = pesoKg;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }
}