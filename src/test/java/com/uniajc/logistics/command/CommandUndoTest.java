package com.uniajc.logistics.command;

import com.uniajc.logistics.exception.OperacionNoPermitidaException;
import com.uniajc.logistics.model.Cliente;
import com.uniajc.logistics.model.Direccion;
import com.uniajc.logistics.model.ItemPedido;
import com.uniajc.logistics.model.Pedido;
import com.uniajc.logistics.model.Producto;
import com.uniajc.logistics.model.ZonaGeografica;
import com.uniajc.logistics.strategy.EnvioEstandar;
import com.uniajc.logistics.strategy.EnvioInternacional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CommandUndoTest {

    private Pedido crearPedido() {
        Cliente cliente = new Cliente("C-CMD", "Camila", "camila@correo.com", true);
        Producto producto = new Producto("SKU-CMD", "Consola", 1_000_000.0, 2.0, 10);
        Direccion direccion = new Direccion("Calle 1", "Cali", "Colombia", ZonaGeografica.NACIONAL);
        return new Pedido("PED-CMD-1", cliente, List.of(new ItemPedido(producto, 1)), direccion, new EnvioEstandar());
    }

    @Test
    @DisplayName("Command: AplicarDescuentoCommand aplica y revierte correctamente con undo()")
    void debeAplicarYRevertirDescuento() {
        Pedido pedido = crearPedido();
        GestorComandos gestor = new GestorComandos();
        double totalOriginal = pedido.getTotal();

        gestor.ejecutarComando(new AplicarDescuentoCommand(pedido, 15.0));
        assertEquals(15.0, pedido.getPorcentajeDescuento(), 0.01);
        assertEquals(totalOriginal - 150_000.0, pedido.getTotal(), 0.01);

        gestor.deshacerUltimo();
        assertEquals(0.0, pedido.getPorcentajeDescuento(), 0.01);
        assertEquals(totalOriginal, pedido.getTotal(), 0.01);
        assertEquals(2, gestor.getHistorialAuditoria().size());
    }

    @Test
    @DisplayName("Command: CambiarDireccionCommand modifica y revierte direccion recalculando envio")
    void debeCambiarYRevertirDireccion() {
        Pedido pedido = crearPedido();
        pedido.cambiarEstrategiaEnvio(new EnvioInternacional());
        Direccion direccionInicial = pedido.getDireccionEntrega();
        double envioInicial = pedido.getCostoEnvio();

        GestorComandos gestor = new GestorComandos();
        Direccion direccionEuropa = new Direccion("Gran Via 10", "Madrid", "Espana", ZonaGeografica.EUROPA);

        gestor.ejecutarComando(new CambiarDireccionCommand(pedido, direccionEuropa));
        assertEquals(direccionEuropa, pedido.getDireccionEntrega());
        assertTrue(pedido.getCostoEnvio() > envioInicial);

        gestor.deshacerUltimo();
        assertEquals(direccionInicial, pedido.getDireccionEntrega());
        assertEquals(envioInicial, pedido.getCostoEnvio(), 0.01);
    }

    @Test
    @DisplayName("Command: Impide ejecutar o deshacer comandos una vez el pedido ha sido Enviado")
    void debeBloquearComandosYUndoDespuesDeEnviado() {
        Pedido pedido = crearPedido();
        GestorComandos gestor = new GestorComandos();

        gestor.ejecutarComando(new AplicarDescuentoCommand(pedido, 10.0));
        pedido.pagar();
        pedido.preparar();
        pedido.enviar();

        // No permite revertir el descuento una vez despachado
        assertThrows(OperacionNoPermitidaException.class, gestor::deshacerUltimo);
        assertEquals(10.0, pedido.getPorcentajeDescuento(), 0.01);

        // No permite ejecutar nuevos comandos administrativos
        Direccion otra = new Direccion("Av 9", "Bogota", "Colombia", ZonaGeografica.NACIONAL);
        assertThrows(OperacionNoPermitidaException.class,
                () -> gestor.ejecutarComando(new CambiarDireccionCommand(pedido, otra)));
    }
}
