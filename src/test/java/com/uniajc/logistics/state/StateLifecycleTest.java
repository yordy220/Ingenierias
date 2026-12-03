package com.uniajc.logistics.state;

import com.uniajc.logistics.exception.CancelacionNoPermitidaException;
import com.uniajc.logistics.exception.OperacionNoPermitidaException;
import com.uniajc.logistics.exception.TransicionInvalidaException;
import com.uniajc.logistics.model.Cliente;
import com.uniajc.logistics.model.Direccion;
import com.uniajc.logistics.model.ItemPedido;
import com.uniajc.logistics.model.Pedido;
import com.uniajc.logistics.model.Producto;
import com.uniajc.logistics.model.ZonaGeografica;
import com.uniajc.logistics.strategy.EnvioEstandar;
import com.uniajc.logistics.strategy.EnvioExpress;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StateLifecycleTest {

    private Pedido crearPedidoBase() {
        Cliente cliente = new Cliente("CLI-1", "Juan", "juan@uniajc.edu.co", true);
        Producto producto = new Producto("SKU-1", "Audifonos", 200_000.0, 0.5, 10);
        Direccion direccion = new Direccion("Calle 5 #10-20", "Cali", "Colombia", ZonaGeografica.NACIONAL);
        return new Pedido("PED-STATE-1", cliente, List.of(new ItemPedido(producto, 1)), direccion, new EnvioEstandar());
    }

    @Test
    @DisplayName("State: No permite pasar a EnPreparacion si el pedido no esta Pagado")
    void noDebePermitirPrepararPedidoPendiente() {
        Pedido pedido = crearPedidoBase();
        assertEquals("Pendiente", pedido.getNombreEstadoActual());

        assertThrows(TransicionInvalidaException.class, pedido::preparar);
        assertEquals("Pendiente", pedido.getNombreEstadoActual());
    }

    @Test
    @DisplayName("State: Permite cancelar en estados Pendiente, Pagado y EnPreparacion")
    void debePermitirCancelarAntesDeEnviar() {
        Pedido p1 = crearPedidoBase();
        p1.cancelar();
        assertEquals("Cancelado", p1.getNombreEstadoActual());

        Pedido p2 = crearPedidoBase();
        p2.pagar();
        p2.cancelar();
        assertEquals("Cancelado", p2.getNombreEstadoActual());

        Pedido p3 = crearPedidoBase();
        p3.pagar();
        p3.preparar();
        p3.cancelar();
        assertEquals("Cancelado", p3.getNombreEstadoActual());
    }

    @Test
    @DisplayName("State: Lanza excepcion controlada al intentar cancelar un pedido ya Enviado")
    void debeLanzarExcepcionAlCancelarPedidoEnviado() {
        Pedido pedido = crearPedidoBase();
        pedido.pagar();
        pedido.preparar();
        pedido.enviar();

        assertEquals("Enviado", pedido.getNombreEstadoActual());
        assertThrows(CancelacionNoPermitidaException.class, pedido::cancelar);
        assertEquals("Enviado", pedido.getNombreEstadoActual());
    }

    @Test
    @DisplayName("State: El estado Entregado es terminal y rechaza cualquier modificacion o transicion")
    void estadoEntregadoDebeSerTerminal() {
        Pedido pedido = crearPedidoBase();
        pedido.pagar();
        pedido.preparar();
        pedido.enviar();
        pedido.entregar();

        assertEquals("Entregado", pedido.getNombreEstadoActual());
        assertThrows(OperacionNoPermitidaException.class, pedido::pagar);
        assertThrows(OperacionNoPermitidaException.class, pedido::preparar);
        assertThrows(CancelacionNoPermitidaException.class, pedido::cancelar);
        assertThrows(OperacionNoPermitidaException.class, () -> pedido.aplicarDescuento(10.0));
        assertThrows(OperacionNoPermitidaException.class, () -> pedido.cambiarEstrategiaEnvio(new EnvioExpress()));
    }

    @Test
    @DisplayName("State: No permite cambiar modalidad de envio despues de realizar el pago")
    void noDebePermitirCambiarEnvioDespuesDePagar() {
        Pedido pedido = crearPedidoBase();
        pedido.pagar();

        assertThrows(OperacionNoPermitidaException.class, () -> pedido.cambiarEstrategiaEnvio(new EnvioExpress()));
    }
}
