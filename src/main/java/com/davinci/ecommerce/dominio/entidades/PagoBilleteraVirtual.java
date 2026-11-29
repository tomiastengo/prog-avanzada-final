package com.davinci.ecommerce.dominio.entidades;

import com.davinci.ecommerce.dominio.interfaces.ProcesadorPago;

/** Estrategia concreta de pago: PagoBilleteraVirtual. */
public class PagoBilleteraVirtual implements ProcesadorPago {
    private String proveedor;
    private String emailCuenta;

    public PagoBilleteraVirtual() {}

    public PagoBilleteraVirtual(String proveedor, String emailCuenta) {
        this.proveedor = proveedor;
        this.emailCuenta = emailCuenta;
    }

    public String getProveedor() { return proveedor; }
    public void setProveedor(String proveedor) { this.proveedor = proveedor; }
    public String getEmailCuenta() { return emailCuenta; }
    public void setEmailCuenta(String emailCuenta) { this.emailCuenta = emailCuenta; }

    @Override
    public boolean procesarPago(double monto) {
        return monto > 0 && proveedor != null && !proveedor.isBlank()
                && emailCuenta != null && emailCuenta.contains("@") && emailCuenta.contains(".");
    }
}
