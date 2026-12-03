package com.uniajc.logistics.model;

import java.util.Objects;

/**
 * Representa un producto del catalogo con precio, peso y disponibilidad de inventario.
 */
public class Producto {

    private final String codigo;
    private final String nombre;
    private final double precioUnitario;
    private final double pesoKg;
    private int stockDisponible;

    public Producto(String codigo, String nombre, double precioUnitario, double pesoKg, int stockDisponible) {
        this.codigo = Objects.requireNonNull(codigo, "El codigo del producto es obligatorio");
        this.nombre = Objects.requireNonNull(nombre, "El nombre del producto es obligatorio");
        if (precioUnitario < 0 || pesoKg < 0 || stockDisponible < 0) {
            throw new IllegalArgumentException("Precio, peso y stock no pueden ser negativos.");
        }
        this.precioUnitario = precioUnitario;
        this.pesoKg = pesoKg;
        this.stockDisponible = stockDisponible;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public int getStockDisponible() {
        return stockDisponible;
    }

    public boolean tieneStockSuficiente(int cantidadSolicitada) {
        return cantidadSolicitada > 0 && stockDisponible >= cantidadSolicitada;
    }

    public void descontarStock(int cantidad) {
        if (!tieneStockSuficiente(cantidad)) {
            throw new IllegalStateException("Stock insuficiente para descontar en " + nombre);
        }
        this.stockDisponible -= cantidad;
    }
}
