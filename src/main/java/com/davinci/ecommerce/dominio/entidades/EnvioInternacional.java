package com.davinci.ecommerce.dominio.entidades;

import com.davinci.ecommerce.dominio.interfaces.EstrategiaEnvio;

/** Estrategia concreta de envío: EnvioInternacional. */
public class EnvioInternacional implements EstrategiaEnvio {
    private String paisDestino;
    private double arancel;
    private double tarifa;

    public EnvioInternacional() {}

    public EnvioInternacional(String paisDestino, double arancel, double tarifa) {
        this.paisDestino = paisDestino;
        this.arancel = arancel;
        this.tarifa = tarifa;
    }

    public String getPaisDestino() { return paisDestino; }
    public void setPaisDestino(String paisDestino) { this.paisDestino = paisDestino; }
    public double getArancel() { return arancel; }
    public void setArancel(double arancel) { this.arancel = arancel; }
    public double getTarifa() { return tarifa; }
    public void setTarifa(double tarifa) { this.tarifa = tarifa; }

    @Override
    public double calcularCosto(double peso, double distancia) {
        return (tarifa + peso * 0.8 + distancia * 0.2) * (1 + arancel / 100.0);
    }

    @Override
    public String getNombre() {
        return "Envío internacional a " + paisDestino;
    }
}
