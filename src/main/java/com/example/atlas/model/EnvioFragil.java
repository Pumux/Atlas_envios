package com.example.atlas.model;

public class EnvioFragil extends Envio {
    private int nivelCuidado;
    private boolean requiereCajaMadera;

    public EnvioFragil() {
    }

    public EnvioFragil(int id, String codigo, String destino, double pesoKg, String estado,
                       Cliente cliente, int nivelCuidado, boolean requiereCajaMadera) {
        super(id, codigo, destino, pesoKg, estado, cliente);
        this.nivelCuidado = nivelCuidado;
        this.requiereCajaMadera = requiereCajaMadera;
    }

    @Override
    public double calcularCosto() {
        double costo = 5000 + (getPesoKg() * 1200) + (nivelCuidado * 600);
        if (requiereCajaMadera) {
            costo += 2000;
        }
        return costo;
    }

    @Override
    public String obtenerResumenRastreo() {
        return "[" + getCodigo() + "] Frágil (Nivel " + nivelCuidado + ") - " + getEstado();
    }

    public int getNivelCuidado() {
        return nivelCuidado;
    }

    public void setNivelCuidado(int nivelCuidado) {
        this.nivelCuidado = nivelCuidado;
    }

    public boolean isRequiereCajaMadera() {
        return requiereCajaMadera;
    }

    public void setRequiereCajaMadera(boolean requiereCajaMadera) {
        this.requiereCajaMadera = requiereCajaMadera;
    }
}