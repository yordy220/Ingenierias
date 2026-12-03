package com.uniajc.logistics.strategy;

import com.uniajc.logistics.model.Cliente;
import com.uniajc.logistics.model.Direccion;
import com.uniajc.logistics.model.ItemPedido;
import com.uniajc.logistics.model.Pedido;
import com.uniajc.logistics.model.Producto;
import com.uniajc.logistics.model.ZonaGeografica;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StrategyAndOcpTest {

    private Pedido crearPedido(ZonaGeografica zona, double precio, double pesoKg) {
        Cliente cliente = new Cliente("C-STR", "Mateo", "mateo@correo.com", true);
        Producto producto = new Producto("SKU-STR", "Impresora", precio, pesoKg, 10);
        Direccion direccion = new Direccion("Av Principal", "Miami", "USA", zona);
        return new Pedido("PED-STR-1", cliente, List.of(new ItemPedido(producto, 1)), direccion, new EnvioEstandar());
    }

    @Test
    @DisplayName("Strategy: Calcula correctamente tarifas Estandar, Express e Internacional")
    void debeCalcularCorrectamenteTodasLasEstrategias() {
        Pedido pedido = crearPedido(ZonaGeografica.NORTEAMERICA, 1_000_000.0, 4.0);

        // Estandar: 10_000 + (4.0 * 2_500) = 20_000
        assertEquals(20_000.0, pedido.getCostoEnvio(), 0.01);

        // Express: (10_000 * 1.8) + 12_000 = 30_000
        pedido.cambiarEstrategiaEnvio(new EnvioExpress());
        assertEquals(30_000.0, pedido.getCostoEnvio(), 0.01);

        // Internacional NORTEAMERICA: 95_000 + (1_000_000 * 0.15) = 245_000
        pedido.cambiarEstrategiaEnvio(new EnvioInternacional());
        assertEquals(245_000.0, pedido.getCostoEnvio(), 0.01);
    }

    @Test
    @DisplayName("Strategy: Cambia estrategia dinamicamente en ejecucion y recalcula total del pedido")
    void debeRecalcularTotalAlCambiarEstrategiaDinamicamente() {
        Pedido pedido = crearPedido(ZonaGeografica.NACIONAL, 500_000.0, 2.0);
        // Estandar: 10_000 + 5_000 = 15_000 -> total 515_000
        assertEquals(515_000.0, pedido.getTotal(), 0.01);

        // Express: 18_000 + 12_000 = 30_000 -> total 530_000
        pedido.cambiarEstrategiaEnvio(new EnvioExpress());
        assertEquals(530_000.0, pedido.getTotal(), 0.01);
        assertEquals("Envio Express", pedido.getEstrategiaEnvio().getNombre());
    }

    @Test
    @DisplayName("OCP: Permite agregar una nueva estrategia sin modificar ninguna clase existente")
    void debeCumplirOcpAlAgregarNuevaEstrategiaSinModificarCodigoExistente() {
        // Nueva estrategia definida externamente sin tocar Pedido ni el paquete strategy
        EstrategiaEnvio retiroEnPunto = new EstrategiaEnvio() {
            @Override
            public String getNombre() {
                return "Retiro en Punto";
            }

            @Override
            public double calcularCosto(Pedido pedido) {
                return 0.0;
            }

            @Override
            public int estimarDiasEntrega(Pedido pedido) {
                return 0;
            }
        };

        Pedido pedido = crearPedido(ZonaGeografica.NACIONAL, 400_000.0, 3.0);
        assertTrue(pedido.getCostoEnvio() > 0);

        pedido.cambiarEstrategiaEnvio(retiroEnPunto);

        assertEquals("Retiro en Punto", pedido.getEstrategiaEnvio().getNombre());
        assertEquals(0.0, pedido.getCostoEnvio(), 0.01);
        assertEquals(400_000.0, pedido.getTotal(), 0.01);
        assertEquals(0, pedido.getDiasEstimadosEntrega());
    }
}
