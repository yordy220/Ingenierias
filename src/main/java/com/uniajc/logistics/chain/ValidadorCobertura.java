package com.uniajc.logistics.chain;

import com.uniajc.logistics.model.Pedido;

import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Comprueba que exista ruta logistica habilitada hacia la ciudad de destino del pedido.
 */
public class ValidadorCobertura extends ValidadorBase {

    private final Set<String> ciudadesCubiertas;

    public ValidadorCobertura(Set<String> ciudadesCubiertas) {
        Objects.requireNonNull(ciudadesCubiertas, "El conjunto de ciudades cubiertas es obligatorio");
        this.ciudadesCubiertas = ciudadesCubiertas.stream()
                .map(c -> c.trim().toLowerCase(Locale.ROOT))
                .collect(Collectors.toUnmodifiableSet());
    }

    @Override
    protected ResultadoValidacion ejecutarValidacion(Pedido pedido) {
        String ciudadDestino = pedido.getDireccionEntrega().getCiudad();
        if (!ciudadesCubiertas.contains(ciudadDestino.trim().toLowerCase(Locale.ROOT))) {
            String motivo = String.format(
                    "Sin cobertura logistica hacia la ciudad de destino '%s' (%s).",
                    ciudadDestino, pedido.getDireccionEntrega().getPais()
            );
            return ResultadoValidacion.rechazado(getClass().getSimpleName(), motivo);
        }
        return ResultadoValidacion.aprobado();
    }
}
