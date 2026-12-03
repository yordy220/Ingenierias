package com.uniajc.logistics.command;

import com.uniajc.logistics.exception.OperacionNoPermitidaException;

import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Objects;

/**
 * Invocador (Invoker) del patron Command.
 * Ejecuta comandos administrativos, mantiene una pila de deshacer (undo)
 * y registra un historial de auditoria de todas las acciones realizadas.
 */
public class GestorComandos {

    public record RegistroComando(LocalDateTime marcaTiempo, String accion, String descripcion) {
        @Override
        public String toString() {
            return String.format("[%s] %s - %s", marcaTiempo, accion, descripcion);
        }
    }

    private final Deque<ComandoPedido> pilaUndo = new ArrayDeque<>();
    private final List<RegistroComando> historialAuditoria = new ArrayList<>();

    public void ejecutarComando(ComandoPedido comando) {
        Objects.requireNonNull(comando, "El comando es obligatorio");
        comando.ejecutar();
        pilaUndo.push(comando);
        historialAuditoria.add(new RegistroComando(LocalDateTime.now(), "EJECUTAR", comando.getDescripcion()));
    }

    public void deshacerUltimo() {
        ComandoPedido ultimo = pilaUndo.peek();
        if (ultimo == null) {
            throw new OperacionNoPermitidaException("No existen comandos administrativos pendientes para deshacer.");
        }
        ultimo.undo();
        pilaUndo.pop();
        historialAuditoria.add(new RegistroComando(LocalDateTime.now(), "UNDO", ultimo.getDescripcion()));
    }

    public int cantidadComandosReversibles() {
        return pilaUndo.size();
    }

    public List<RegistroComando> getHistorialAuditoria() {
        return Collections.unmodifiableList(historialAuditoria);
    }
}
