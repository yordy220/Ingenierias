package com.uniajc.logistics.core;

import com.uniajc.logistics.chain.ResultadoValidacion;
import com.uniajc.logistics.chain.ValidadorCobertura;
import com.uniajc.logistics.chain.ValidadorFraude;
import com.uniajc.logistics.chain.ValidadorPedido;
import com.uniajc.logistics.chain.ValidadorStock;
import com.uniajc.logistics.command.AplicarDescuentoCommand;
import com.uniajc.logistics.command.GestorComandos;
import com.uniajc.logistics.model.Cliente;
import com.uniajc.logistics.model.Direccion;
import com.uniajc.logistics.model.ItemPedido;
import com.uniajc.logistics.model.Pedido;
import com.uniajc.logistics.model.Producto;
import com.uniajc.logistics.model.ZonaGeografica;
import com.uniajc.logistics.observer.AuditoriaLogger;
import com.uniajc.logistics.observer.BodegaListener;
import com.uniajc.logistics.observer.ClienteNotificador;
import com.uniajc.logistics.observer.GestorEventosPedido;
import com.uniajc.logistics.state.EstadoPagado;
import com.uniajc.logistics.strategy.EnvioEstandar;
import com.uniajc.logistics.strategy.EnvioExpress;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class MotorPedidosEndToEndTest {

    @Test
    @DisplayName("End-to-End: Flujo completo integrando Chain, Strategy, Command, State y Observer")
    void debeEjecutarFlujoCompletoDeExtremoAExtremo() {
        ValidadorPedido cadena = new ValidadorStock();
        cadena.establecerSiguiente(new ValidadorFraude(3_000_000.0))
              .establecerSiguiente(new ValidadorCobertura(Set.of("Cali", "Bogota")));

        GestorEventosPedido gestorEventos = new GestorEventosPedido();
        ClienteNotificador clienteNotificador = new ClienteNotificador();
        BodegaListener bodegaListener = new BodegaListener();
        AuditoriaLogger auditoriaLogger = new AuditoriaLogger();
        gestorEventos.suscribir(clienteNotificador);
        gestorEventos.suscribir(auditoriaLogger);
        gestorEventos.suscribirAEstado(EstadoPagado.class, bodegaListener);

        GestorComandos gestorComandos = new GestorComandos();
        MotorPedidos motor = new MotorPedidos(cadena, gestorEventos, gestorComandos);

        Cliente cliente = new Cliente("C-E2E", "Valeria", "valeria@uniajc.edu.co", true);
        Producto laptop = new Producto("SKU-E2E", "Ultrabook", 2_000_000.0, 1.5, 8);
        Direccion direccion = new Direccion("Av Roosevelt #30-10", "Cali", "Colombia", ZonaGeografica.NACIONAL);

        Pedido pedido = new Pedido("PED-E2E-1", cliente, List.of(new ItemPedido(laptop, 1)),
                direccion, new EnvioEstandar(), gestorEventos);

        ResultadoValidacion validacion = motor.procesarIngresoPedido(pedido);
        assertTrue(validacion.esAprobado());
        assertTrue(motor.buscarPedidoAceptado("PED-E2E-1").isPresent());

        // Cambio dinamico de estrategia antes de pagar
        pedido.cambiarEstrategiaEnvio(new EnvioExpress());
        assertEquals(30_000.0, pedido.getCostoEnvio(), 0.01);

        // Comando administrativo antes del envio
        gestorComandos.ejecutarComando(new AplicarDescuentoCommand(pedido, 5.0));
        assertEquals(1_930_000.0, pedido.getTotal(), 0.01);

        // Ciclo de vida completo
        pedido.pagar();
        pedido.preparar();
        pedido.enviar();
        pedido.entregar();

        assertEquals("Entregado", pedido.getNombreEstadoActual());
        assertEquals(4, clienteNotificador.getNotificacionesEnviadas().size());
        assertEquals(4, auditoriaLogger.getHistorial().size());
        assertEquals(1, bodegaListener.getOrdenesAlistamiento().size());
    }

    @Test
    @DisplayName("End-to-End: Motor registra motivo exacto cuando un pedido es rechazado en validacion")
    void motorDebeRegistrarMotivoDeRechazo() {
        ValidadorPedido cadena = new ValidadorStock();
        cadena.establecerSiguiente(new ValidadorFraude(500_000.0))
              .establecerSiguiente(new ValidadorCobertura(Set.of("Cali")));

        MotorPedidos motor = new MotorPedidos(cadena, new GestorEventosPedido(), new GestorComandos());

        Cliente nuevoCliente = new Cliente("C-REJ", "Pedro", "pedro@correo.com", false);
        Producto celular = new Producto("SKU-CEL", "Smartphone Pro", 1_800_000.0, 0.3, 4);
        Direccion direccion = new Direccion("Calle 13", "Cali", "Colombia", ZonaGeografica.NACIONAL);

        Pedido pedidoSospechoso = new Pedido("PED-REJ-1", nuevoCliente, List.of(new ItemPedido(celular, 1)),
                direccion, new EnvioEstandar());

        ResultadoValidacion resultado = motor.procesarIngresoPedido(pedidoSospechoso);

        assertFalse(resultado.esAprobado());
        assertTrue(motor.buscarPedidoAceptado("PED-REJ-1").isEmpty());
        assertTrue(motor.obtenerMotivoRechazo("PED-REJ-1").isPresent());
        assertEquals("ValidadorFraude", motor.obtenerMotivoRechazo("PED-REJ-1").get().getValidadorFallido());
    }
}
