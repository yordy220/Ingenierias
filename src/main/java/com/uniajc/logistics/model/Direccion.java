package com.uniajc.logistics.model;

import java.util.Objects;

/**
 * Objeto de valor inmutable que representa la direccion de entrega de un pedido.
 */
public final class Direccion {

    private final String calle;
    private final String ciudad;
    private final String pais;
    private final ZonaGeografica zonaGeografica;

    public Direccion(String calle, String ciudad, String pais, ZonaGeografica zonaGeografica) {
        this.calle = Objects.requireNonNull(calle, "La calle es obligatoria");
        this.ciudad = Objects.requireNonNull(ciudad, "La ciudad es obligatoria");
        this.pais = Objects.requireNonNull(pais, "El pais es obligatorio");
        this.zonaGeografica = Objects.requireNonNull(zonaGeografica, "La zona geografica es obligatoria");
    }

    public String getCalle() {
        return calle;
    }

    public String getCiudad() {
        return ciudad;
    }

    public String getPais() {
        return pais;
    }

    public ZonaGeografica getZonaGeografica() {
        return zonaGeografica;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Direccion direccion)) return false;
        return calle.equals(direccion.calle)
                && ciudad.equals(direccion.ciudad)
                && pais.equals(direccion.pais)
                && zonaGeografica == direccion.zonaGeografica;
    }

    @Override
    public int hashCode() {
        return Objects.hash(calle, ciudad, pais, zonaGeografica);
    }

    @Override
    public String toString() {
        return calle + ", " + ciudad + ", " + pais + " (" + zonaGeografica + ")";
    }
}
