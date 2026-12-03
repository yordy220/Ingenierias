# Diagramas UML — UNIAJC Logistics Core

Estos diagramas están alineados **100% con el código fuente real** en `src/main/java/com/uniajc/logistics`. También se incluyen sus versiones fuente en PlantUML ([diagrama_clases.puml](diagrama_clases.puml) y [diagrama_secuencia.puml](diagrama_secuencia.puml)) para exportar en alta resolución (PNG/SVG/PDF).

---

## 1. Diagrama de Clases UML

```mermaid
classDiagram
    direction TB

    class MotorPedidos {
        -ValidadorPedido cadenaValidacion
        -GestorEventosPedido gestorEventos
        -GestorComandos gestorComandos
        -Map~String, Pedido~ pedidosAceptados
        -Map~String, ResultadoValidacion~ rechazosRegistrados
        +procesarIngresoPedido(Pedido) ResultadoValidacion
        +buscarPedidoAceptado(String) Optional~Pedido~
        +obtenerMotivoRechazo(String) Optional~ResultadoValidacion~
    }

    class Pedido {
        -String id
        -Cliente cliente
        -List~ItemPedido~ items
        -Direccion direccionEntrega
        -double porcentajeDescuento
        -EstrategiaEnvio estrategiaEnvio
        -double costoEnvio
        -EstadoPedido estadoActual
        -GestorEventosPedido gestorEventos
        +pagar() void
        +preparar() void
        +enviar() void
        +entregar() void
        +cancelar() void
        +cambiarEstrategiaEnvio(EstrategiaEnvio) void
        +aplicarDescuento(double) void
        +cambiarDireccion(Direccion) void
        +transicionarA(EstadoPedido) void
        +recalcularCostoEnvio() void
        +getTotal() double
    }

    class Cliente {
        -String id
        -String nombre
        -String email
        -boolean tieneHistorialPrevio
        +tieneHistorialPrevio() boolean
    }

    class ItemPedido {
        -Producto producto
        -int cantidad
        +getSubtotal() double
        +getPesoTotalKg() double
    }

    class Producto {
        -String codigo
        -String nombre
        -double precioUnitario
        -double pesoKg
        -int stockDisponible
        +tieneStockSuficiente(int) boolean
    }

    class Direccion {
        -String calle
        -String ciudad
        -String pais
        -ZonaGeografica zonaGeografica
    }

    class ZonaGeografica {
        <<enumeration>>
        NACIONAL
        SUDAMERICA
        NORTEAMERICA
        EUROPA
        ASIA
    }

    class ValidadorPedido {
        <<interface>>
        +establecerSiguiente(ValidadorPedido) ValidadorPedido
        +validar(Pedido) ResultadoValidacion
    }
    class ValidadorBase {
        <<abstract>>
        -ValidadorPedido siguiente
        +validar(Pedido) ResultadoValidacion
        #ejecutarValidacion(Pedido)* ResultadoValidacion
    }
    class ValidadorStock
    class ValidadorFraude {
        -double umbralSospechoso
    }
    class ValidadorCobertura {
        -Set~String~ ciudadesCubiertas
    }
    class ResultadoValidacion {
        -boolean aprobado
        -String validadorFallido
        -String motivoRechazo
    }

    class EstadoPedido {
        <<interface>>
        +getNombre() String
        +pagar(Pedido) void
        +preparar(Pedido) void
        +enviar(Pedido) void
        +entregar(Pedido) void
        +cancelar(Pedido) void
        +cambiarEstrategiaEnvio(Pedido, EstrategiaEnvio) void
        +aplicarDescuento(Pedido, double) void
        +cambiarDireccion(Pedido, Direccion) void
    }
    class EstadoPedidoBase {
        <<abstract>>
    }
    class EstadoPendiente
    class EstadoPagado
    class EstadoEnPreparacion
    class EstadoEnviado
    class EstadoEntregado
    class EstadoCancelado

    class EstrategiaEnvio {
        <<interface>>
        +getNombre() String
        +calcularCosto(Pedido) double
        +estimarDiasEntrega(Pedido) int
    }
    class EnvioEstandar
    class EnvioExpress
    class EnvioInternacional

    class PedidoObserver {
        <<interface>>
        +actualizar(EventoCambioEstado) void
    }
    class GestorEventosPedido {
        +suscribir(PedidoObserver) void
        +suscribirAEstado(Class, PedidoObserver) void
        +notificar(EventoCambioEstado) void
    }
    class EventoCambioEstado {
        -String pedidoId
        -String clienteEmail
        -String estadoAnterior
        -String estadoNuevo
        -LocalDateTime marcaTiempo
    }
    class ClienteNotificador
    class BodegaListener
    class AuditoriaLogger

    class ComandoPedido {
        <<interface>>
        +ejecutar() void
        +undo() void
        +getDescripcion() String
    }
    class GestorComandos {
        -Deque~ComandoPedido~ pilaUndo
        +ejecutarComando(ComandoPedido) void
        +deshacerUltimo() void
    }
    class AplicarDescuentoCommand
    class CambiarDireccionCommand

    MotorPedidos --> ValidadorPedido
    MotorPedidos --> GestorEventosPedido
    MotorPedidos --> GestorComandos
    MotorPedidos o-- Pedido

    Pedido *-- ItemPedido
    ItemPedido --> Producto
    Pedido --> Cliente
    Pedido --> Direccion
    Direccion --> ZonaGeografica

    ValidadorPedido <|.. ValidadorBase
    ValidadorBase --> ValidadorPedido : siguiente
    ValidadorBase <|-- ValidadorStock
    ValidadorBase <|-- ValidadorFraude
    ValidadorBase <|-- ValidadorCobertura
    ValidadorPedido ..> ResultadoValidacion

    EstadoPedido <|.. EstadoPedidoBase
    EstadoPedidoBase <|-- EstadoPendiente
    EstadoPedidoBase <|-- EstadoPagado
    EstadoPedidoBase <|-- EstadoEnPreparacion
    EstadoPedidoBase <|-- EstadoEnviado
    EstadoPedidoBase <|-- EstadoEntregado
    EstadoPedidoBase <|-- EstadoCancelado
    Pedido --> EstadoPedido

    EstrategiaEnvio <|.. EnvioEstandar
    EstrategiaEnvio <|.. EnvioExpress
    EstrategiaEnvio <|.. EnvioInternacional
    Pedido --> EstrategiaEnvio

    PedidoObserver <|.. ClienteNotificador
    PedidoObserver <|.. BodegaListener
    PedidoObserver <|.. AuditoriaLogger
    GestorEventosPedido o-- PedidoObserver
    GestorEventosPedido ..> EventoCambioEstado
    Pedido --> GestorEventosPedido

    ComandoPedido <|.. AplicarDescuentoCommand
    ComandoPedido <|.. CambiarDireccionCommand
    GestorComandos o-- ComandoPedido
    AplicarDescuentoCommand --> Pedido
    CambiarDireccionCommand --> Pedido
```

---

## 2. Diagrama de Secuencia

```mermaid
sequenceDiagram
    autonumber
    actor Operador
    participant Motor as MotorPedidos
    participant VStock as ValidadorStock
    participant VFraude as ValidadorFraude
    participant VCob as ValidadorCobertura
    participant Ped as Pedido
    participant Strat as EnvioExpress
    participant GCmd as GestorComandos
    participant Cmd as AplicarDescuentoCommand
    participant Est as EstadoPendiente
    participant Evt as GestorEventosPedido
    participant ObsCli as ClienteNotificador
    participant ObsAud as AuditoriaLogger
    participant ObsBod as BodegaListener

    Note over Operador,VCob: 1. Pipeline de Validacion (Chain of Responsibility)
    Operador->>Motor: procesarIngresoPedido(pedido)
    Motor->>VStock: validar(pedido)
    VStock->>VFraude: validar(pedido)
    VFraude->>VCob: validar(pedido)
    VCob-->>VFraude: ResultadoValidacion(aprobado)
    VFraude-->>VStock: ResultadoValidacion(aprobado)
    VStock-->>Motor: ResultadoValidacion(aprobado)
    Motor-->>Operador: ResultadoValidacion(aprobado)

    Note over Operador,Strat: 2. Cambio Dinamico de Envio (Strategy)
    Operador->>Ped: cambiarEstrategiaEnvio(EnvioExpress)
    Ped->>Est: cambiarEstrategiaEnvio(pedido, estrategia)
    Est->>Ped: asignarEstrategiaInterna(estrategia)
    Ped->>Strat: calcularCosto(pedido)
    Strat-->>Ped: costoEnvio
    Ped-->>Operador: total recalculado

    Note over Operador,Cmd: 3. Operacion Administrativa Reversible (Command)
    Operador->>GCmd: ejecutarComando(AplicarDescuentoCommand)
    GCmd->>Cmd: ejecutar()
    Cmd->>Ped: aplicarDescuento(10.0)
    Ped->>Est: aplicarDescuento(pedido, 10.0)
    Est->>Ped: asignarPorcentajeDescuentoInterno(10.0)
    GCmd-->>Operador: comando apilado para undo()

    Note over Operador,ObsBod: 4. Transicion de Estado y Eventos (State + Observer)
    Operador->>Ped: pagar()
    Ped->>Est: pagar(pedido)
    Est->>Ped: transicionarA(EstadoPagado)
    Ped->>Evt: notificar(EventoCambioEstado: Pendiente -> Pagado)
    Evt->>ObsCli: actualizar(evento)
    Evt->>ObsAud: actualizar(evento)
    Evt->>ObsBod: actualizar(evento) [suscrito a EstadoPagado]
    Evt-->>Ped: ok
    Ped-->>Operador: estadoActual = Pagado
```
