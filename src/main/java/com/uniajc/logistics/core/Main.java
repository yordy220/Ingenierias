package com.uniajc.logistics.core;

import com.uniajc.logistics.chain.ResultadoValidacion;
import com.uniajc.logistics.chain.ValidadorCobertura;
import com.uniajc.logistics.chain.ValidadorFraude;
import com.uniajc.logistics.chain.ValidadorPedido;
import com.uniajc.logistics.chain.ValidadorStock;
import com.uniajc.logistics.command.AplicarDescuentoCommand;
import com.uniajc.logistics.command.CambiarDireccionCommand;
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

import java.util.List;
import java.util.Set;

/**
 * Demostracion de extremo a extremo del motor UNIAJC Logistics Core.
 */
public class Main {

    public static void main(String[] args) {
        // 1. Configurar Chain of Responsibility
        ValidadorPedido cadena = new ValidadorStock();
        cadena.establecerSiguiente(new ValidadorFraude(2_000_000.0))
              .establecerSiguiente(new ValidadorCobertura(Set.of("Cali", "Bogota", "Medellin", "Miami")));

        // 2. Configurar Observer (3 suscriptores independientes)
        GestorEventosPedido gestorEventos = new GestorEventosPedido();
        ClienteNotificador clienteNotificador = new ClienteNotificador();
        BodegaListener bodegaListener = new BodegaListener();
        AuditoriaLogger auditoriaLogger = new AuditoriaLogger();

        gestorEventos.suscribir(clienteNotificador);
        gestorEventos.suscribir(auditoriaLogger);
        gestorEventos.suscribirAEstado(EstadoPagado.class, bodegaListener);

        // 3. Configurar Command Invoker y Motor
        GestorComandos gestorComandos = new GestorComandos();
        MotorPedidos motor = new MotorPedidos(cadena, gestorEventos, gestorComandos);

        // 4. Crear pedido y validar
        Cliente cliente = new Cliente("CLI-001", "Laura Gomez", "laura@uniajc.edu.co", true);
        Producto laptop = new Producto("SKU-101", "Portatil Empresarial", 1_500_000.0, 2.2, 10);
        Direccion direccionInicial = new Direccion("Av. 6N #28-10", "Cali", "Colombia", ZonaGeografica.NACIONAL);

        Pedido pedido = new Pedido(
                "PED-2026-001",
                cliente,
                List.of(new ItemPedido(laptop, 1)),
                direccionInicial,
                new EnvioEstandar(),
                gestorEventos
        );

        ResultadoValidacion resultado = motor.procesarIngresoPedido(pedido);
        System.out.println("=== UNIAJC LOGISTICS CORE ===");
        System.out.println("Validacion pedido " + pedido.getId() + ": " + resultado);
        System.out.printf("Total inicial (%s): %.2f%n", pedido.getEstrategiaEnvio().getNombre(), pedido.getTotal());

        // 5. Cambiar Strategy dinamicamente antes de pagar
        pedido.cambiarEstrategiaEnvio(new EnvioExpress());
        System.out.printf("Total actualizado (%s): %.2f%n", pedido.getEstrategiaEnvio().getNombre(), pedido.getTotal());

        // 6. Ejecutar comandos administrativos con soporte undo()
        gestorComandos.ejecutarComando(new AplicarDescuentoCommand(pedido, 10.0));
        System.out.printf("Total con 10%% descuento: %.2f%n", pedido.getTotal());

        Direccion nuevaDireccion = new Direccion("Calle 5 #39-00", "Cali", "Colombia", ZonaGeografica.NACIONAL);
        gestorComandos.ejecutarComando(new CambiarDireccionCommand(pedido, nuevaDireccion));
        System.out.println("Direccion modificada: " + pedido.getDireccionEntrega());

        gestorComandos.deshacerUltimo();
        System.out.println("Direccion tras undo(): " + pedido.getDireccionEntrega());

        // 7. Recorrer ciclo de vida completo (State + Observer)
        pedido.pagar();
        pedido.preparar();
        pedido.enviar();
        pedido.entregar();

        System.out.println("\n--- Notificaciones al Cliente ---");
        clienteNotificador.getNotificacionesEnviadas().forEach(System.out::println);

        System.out.println("\n--- Ordenes de Bodega (solo al pasar a Pagado) ---");
        bodegaListener.getOrdenesAlistamiento().forEach(System.out::println);

        System.out.println("\n--- Historial de Auditoria ---");
        auditoriaLogger.getHistorial().forEach(System.out::println);

        System.out.println("\n--- Historial de Comandos ---");
        gestorComandos.getHistorialAuditoria().forEach(System.out::println);
    }
}
