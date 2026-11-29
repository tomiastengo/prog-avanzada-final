package com.davinci.ecommerce.dominio.entidades;

import com.davinci.ecommerce.dominio.enums.*;
import com.davinci.ecommerce.dominio.interfaces.*;
import java.util.*;

public class ProductoDigital extends Producto {
    private String urlDescarga;
    private double tamanoMB;

    public ProductoDigital(String urlDescarga, double tamanoMB) {
        this.urlDescarga = urlDescarga;
        this.tamanoMB = tamanoMB;
    }
    public String getUrlDescarga() { return urlDescarga; }
    public void setUrlDescarga(String urlDescarga) { this.urlDescarga = urlDescarga; }
    public double getTamanoMB() { return tamanoMB; }
    public void setTamanoMB(double tamanoMB) { this.tamanoMB = tamanoMB; }

public ProductoDigital() { super(); }

    @Override
    public double calcularPrecioFinal() { return getPrecio(); }

    public void enviarDescarga() { System.out.println("Descarga enviada: " + urlDescarga); }
}
