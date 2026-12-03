package com.uniajc.logistics.model;

import java.util.Objects;

/**
 * Representa al cliente que realiza un pedido.
 */
public class Cliente {

    private final String id;
    private final String nombre;
    private final String email;
    private final boolean tieneHistorialPrevio;

    public Cliente(String id, String nombre, String email, boolean tieneHistorialPrevio) {
        this.id = Objects.requireNonNull(id, "El id del cliente es obligatorio");
        this.nombre = Objects.requireNonNull(nombre, "El nombre del cliente es obligatorio");
        this.email = Objects.requireNonNull(email, "El email del cliente es obligatorio");
        this.tieneHistorialPrevio = tieneHistorialPrevio;
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getEmail() {
        return email;
    }

    public boolean tieneHistorialPrevio() {
        return tieneHistorialPrevio;
    }
}
