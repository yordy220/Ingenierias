package com.uniajc.logistics.chain;

import java.util.Objects;

/**
 * Resultado inmutable de ejecutar la cadena de validacion sobre un pedido.
 */
public final class ResultadoValidacion {

    private final boolean aprobado;
    private final String validadorFallido;
    private final String motivoRechazo;

    private ResultadoValidacion(boolean aprobado, String validadorFallido, String motivoRechazo) {
        this.aprobado = aprobado;
        this.validadorFallido = validadorFallido;
        this.motivoRechazo = motivoRechazo;
    }

    public static ResultadoValidacion aprobado() {
        return new ResultadoValidacion(true, null, null);
    }

    public static ResultadoValidacion rechazado(String validadorFallido, String motivoRechazo) {
        Objects.requireNonNull(validadorFallido, "El nombre del validador es obligatorio");
        Objects.requireNonNull(motivoRechazo, "El motivo de rechazo es obligatorio");
        return new ResultadoValidacion(false, validadorFallido, motivoRechazo);
    }

    public boolean esAprobado() {
        return aprobado;
    }

    public String getValidadorFallido() {
        return validadorFallido;
    }

    public String getMotivoRechazo() {
        return motivoRechazo;
    }

    @Override
    public String toString() {
        if (aprobado) {
            return "VALIDACION APROBADA";
        }
        return String.format("VALIDACION RECHAZADA [%s]: %s", validadorFallido, motivoRechazo);
    }
}
