# UNIAJC Logistics Core — Patrones de Diseño de Comportamiento

Proyecto práctico de **Ingeniería de Software II** (Sexto Semestre – Ingeniería de Sistemas).  
Rediseño del motor de procesamiento de pedidos de **UNIAJC Logistics** en **Java 21**, aplicando principios **SOLID** y la colaboración articulada de **5 patrones de diseño de comportamiento (GoF)** con **cero bloques `switch` ni cadenas `if/else`** para controlar estados o modalidades de envío.

## Equipo de Ingeniería

| Integrante | Responsabilidad Principal | Paquetes / Entregables |
| :--- | :--- | :--- |
| **Jhoan** | Patrón **State** (ciclo de vida del pedido), orquestación End-to-End y Diagrama de Secuencia | `state`, `core`, `StateLifecycleTest`, `MotorPedidosEndToEndTest`, `diagrama_secuencia.puml` |
| **Yordy** | Patrón **Chain of Responsibility**, Patrón **Observer** y consolidación del Diagrama de Clases | `chain`, `observer`, `ChainOfResponsibilityTest`, `ObserverNotificationTest`, `diagrama_clases.puml` |
| **Pallan** | Patrón **Strategy** (OCP), Patrón **Command** (`undo()`) y pruebas de extensibilidad OCP | `strategy`, `command`, `StrategyAndOcpTest`, `CommandUndoTest`, `diagramas_uml.md` |

---

## Arquitectura e Integración de Patrones

1. **Chain of Responsibility (`com.uniajc.logistics.chain`):**
   - Pipeline configurable (`ValidadorStock` → `ValidadorFraude` → `ValidadorCobertura`).
   - Detiene inmediatamente la validación al primer fallo y registra el motivo exacto en `ResultadoValidacion`.
2. **State (`com.uniajc.logistics.state`):**
   - Ciclo de vida completo: `Pendiente`, `Pagado`, `EnPreparacion`, `Enviado`, `Entregado` y `Cancelado`.
   - Cada estado encapsula sus propias transiciones y permisos operativos (cambio de envío solo antes de pagar; cancelación prohibida desde `Enviado` con `CancelacionNoPermitidaException`; `Entregado` terminal).
3. **Strategy (`com.uniajc.logistics.strategy`):**
   - `EnvioEstandar`, `EnvioExpress` y `EnvioInternacional` (tarifa por zona resuelta con `EnumMap`, sin `switch`/`if-else`).
   - Recalcula automáticamente el total del pedido en tiempo de ejecución y cumple estrictamente **OCP**.
4. **Observer (`com.uniajc.logistics.observer`):**
   - `GestorEventosPedido` emite `EventoCambioEstado` en cada transición exitosa.
   - 3 suscriptores desacoplados: `ClienteNotificador`, `BodegaListener` (suscrito únicamente a `EstadoPagado.class` mediante mapa despachador sin condicionales) y `AuditoriaLogger`.
5. **Command (`com.uniajc.logistics.command` — Requerimiento Extra):**
   - `AplicarDescuentoCommand` y `CambiarDireccionCommand` con soporte `undo()` e historial auditable en `GestorComandos`.
   - Bloqueo automático de ejecución y `undo()` tras pasar a `Enviado`, delegado polimórficamente a `EstadoPedido`.

---

## Ejecución Rápida (sin necesidad de instalar Maven)

El proyecto incluye **Maven Wrapper (`mvnw.cmd` / `mvnw`)**, por lo que solo requiere **Java 21**.

### Ejecutar las 19 pruebas unitarias (JUnit 5)
```powershell
.\mvnw.cmd test
```

### Compilar y ejecutar la demostración de consola End-to-End
```powershell
.\mvnw.cmd compile
java -cp target/classes com.uniajc.logistics.core.Main
```

---

## Entregables y Cumplimiento de Rúbrica

- **Diagrama de Clases UML:** [docs/diagrama_clases.puml](docs/diagrama_clases.puml) y versión Mermaid en [docs/diagramas_uml.md](docs/diagramas_uml.md).
- **Diagrama de Secuencia UML:** [docs/diagrama_secuencia.puml](docs/diagrama_secuencia.puml) y versión Mermaid en [docs/diagramas_uml.md](docs/diagramas_uml.md).
- **Historial Git incremental:** Un commit por cada fase/patrón integrado (`git log --oneline`).
- **Suite de Pruebas Unitarias (19 tests JUnit 5):**
  - `ChainOfResponsibilityTest` (4 pruebas: stock, fraude, cobertura y reordenamiento).
  - `StateLifecycleTest` (5 pruebas: transiciones prohibidas, cancelaciones permitidas/bloqueadas, estado terminal y bloqueo de envío post-pago).
  - `StrategyAndOcpTest` (3 pruebas: tarifas, cambio dinámico y prueba explícita de **OCP** con nueva estrategia `Retiro en Punto`).
  - `ObserverNotificationTest` (2 pruebas: notificaciones/auditoría y activación exclusiva de `BodegaListener` en `Pagado`).
  - `CommandUndoTest` (3 pruebas: descuento + `undo()`, dirección + `undo()` y bloqueo tras `Enviado`).
  - `MotorPedidosEndToEndTest` (2 pruebas: flujo completo end-to-end y registro de rechazos).
