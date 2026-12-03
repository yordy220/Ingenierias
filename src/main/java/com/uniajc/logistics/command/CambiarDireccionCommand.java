package com.uniajc.logistics.command;

import com.uniajc.logistics.model.Direccion;
import com.uniajc.logistics.model.Pedido;

import java.util.Objects;

/**
 * Comando administrativo reversible para modificar la direccion de entrega de un pedido.
 * La restriccion de no modificar ni revertir despues de Enviado se delega al estado del pedido.
 */
public class CambiarDireccionCommand implements ComandoPedido {

    private final Pedido pedido;
    private final Direccion nuevaDireccion;
    private Direccion direccionAnterior;
    private boolean ejecutado;

    public CambiarDireccionCommand(Pedido pedido, Direccion nuevaDireccion) {
        this.pedido = Objects.requireNonNull(pedido, "El pedido es obligatorio");
        this.nuevaDireccion = Objects.requireNonNull(nuevaDireccion, "La nueva direccion es obligatoria");
    }

    @Override
    public void ejecutar() {
        Direccion previa = pedido.getDireccionEntrega();
        pedido.cambiarDireccion(nuevaDireccion);
        this.direccionAnterior = previa;
        this.ejecutado = true;
    }

    @Override
    public void undo() {
        if (!ejecutado) {
            throw new IllegalStateException("No se puede deshacer un comando que no ha sido ejecutado.");
        }
        pedido.cambiarDireccion(direccionAnterior);
        this.ejecutado = false;
    }

    @Override
    public String getDescripcion() {
        return String.format("Cambiar direccion del pedido %s a %s", pedido.getId(), nuevaDireccion);
    }
}
