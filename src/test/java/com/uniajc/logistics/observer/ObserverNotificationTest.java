package com.uniajc.logistics.observer;

import com.uniajc.logistics.model.Cliente;
import com.uniajc.logistics.model.Direccion;
import com.uniajc.logistics.model.ItemPedido;
import com.uniajc.logistics.model.Pedido;
import com.uniajc.logistics.model.Producto;
import com.uniajc.logistics.model.ZonaGeografica;
import com.uniajc.logistics.state.EstadoPagado;
import com.uniajc.logistics.strategy.EnvioEstandar;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ObserverNotificationTest {

    @Test
    @DisplayName("Observer: Notifica al cliente y registra auditoria en cada transicion exitosa")
    void debeNotificarClienteYAuditoriaEnCadaTransicion() {
        GestorEventosPedido gestorEventos = new GestorEventosPedido();
        ClienteNotificador clienteNotificador = new ClienteNotificador();
        AuditoriaLogger auditoriaLogger = new AuditoriaLogger();
        gestorEventos.suscribir(clienteNotificador);
        gestorEventos.suscribir(auditoriaLogger);

        Cliente cliente = new Cliente("C-OBS", "Lucia", "lucia@correo.com", true);
        Producto producto = new Producto("SKU-OBS", "Tablet", 900_000.0, 0.8, 5);
        Direccion direccion = new Direccion("Calle 9", "Cali", "Colombia", ZonaGeografica.NACIONAL);
        Pedido pedido = new Pedido("PED-OBS-1", cliente, List.of(new ItemPedido(producto, 1)),
                direccion, new EnvioEstandar(), gestorEventos);

        pedido.pagar();
        pedido.preparar();
        pedido.enviar();
        pedido.entregar();

        assertEquals(4, clienteNotificador.getNotificacionesEnviadas().size());
        assertEquals(4, auditoriaLogger.getHistorial().size());

        AuditoriaLogger.RegistroAuditoria primero = auditoriaLogger.getHistorial().get(0);
        assertEquals("Pendiente", primero.estadoAnterior());
        assertEquals("Pagado", primero.estadoNuevo());
        assertNotNull(primero.marcaTiempo());

        AuditoriaLogger.RegistroAuditoria ultimo = auditoriaLogger.getHistorial().get(3);
        assertEquals("Enviado", ultimo.estadoAnterior());
        assertEquals("Entregado", ultimo.estadoNuevo());
    }

    @Test
    @DisplayName("Observer: BodegaListener se activa unicamente cuando el pedido pasa a Pagado")
    void bodegaListenerDebeActivarseSoloEnPagado() {
        GestorEventosPedido gestorEventos = new GestorEventosPedido();
        BodegaListener bodegaListener = new BodegaListener();
        gestorEventos.suscribirAEstado(EstadoPagado.class, bodegaListener);

        Cliente cliente = new Cliente("C-BOD", "Diego", "diego@correo.com", true);
        Producto producto = new Producto("SKU-BOD", "Camara", 1_200_000.0, 1.2, 5);
        Direccion direccion = new Direccion("Cra 80", "Cali", "Colombia", ZonaGeografica.NACIONAL);
        Pedido pedido = new Pedido("PED-OBS-2", cliente, List.of(new ItemPedido(producto, 1)),
                direccion, new EnvioEstandar(), gestorEventos);

        assertEquals(0, bodegaListener.getOrdenesAlistamiento().size());

        pedido.pagar();
        assertEquals(1, bodegaListener.getOrdenesAlistamiento().size());
        assertTrue(bodegaListener.getOrdenesAlistamiento().get(0).contains("PED-OBS-2"));

        pedido.preparar();
        pedido.enviar();
        pedido.entregar();
        // Sigue siendo 1: no se disparo en EnPreparacion, Enviado ni Entregado
        assertEquals(1, bodegaListener.getOrdenesAlistamiento().size());
    }
}
