package com.example.atlas.model;

public class EnvioEstandar extends Envio {
    private int diasEstimados;
    private boolean retiroSucursal;

    public EnvioEstandar() {
    }

    public EnvioEstandar(int id, String codigo, String destino, double pesoKg, String estado,
                         Cliente cliente, int diasEstimados, boolean retiroSucursal) {
        super(id, codigo, destino, pesoKg, estado, cliente);
        this.diasEstimados = diasEstimados;
        this.retiroSucursal = retiroSucursal;
    }

    @Override
    public double calcularCosto() {
        double costo = 3000 + (getPesoKg() * 800);
        if (retiroSucursal) {
            costo -= 500;
        }
        return costo;
    }

    @Override
    public String obtenerResumenRastreo() {
        return "[" + getCodigo() + "] Estándar (" + diasEstimados + " días) - " + getEstado();
    }

    public int getDiasEstimados() {
        return diasEstimados;
    }

    public void setDiasEstimados(int diasEstimados) {
        this.diasEstimados = diasEstimados;
    }

    public boolean isRetiroSucursal() {
        return retiroSucursal;
    }

    public void setRetiroSucursal(boolean retiroSucursal) {
        this.retiroSucursal = retiroSucursal;
    }
}