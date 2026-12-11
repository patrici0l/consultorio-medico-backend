# Descripción de Diseño de Software (SDD) — Tarea T02.02

**Estándares de referencia:** IEEE Std 1016-2009 (Puntos de vista y vistas de diseño), ISO/IEC/IEEE 42010:2022 y UML 2.5.  
**Continuidad hacia T02.03:** Este documento conecta directamente la especificación de diseño del Grupo 2 con la estructura de paquetes implementada en **Spring Boot**.

---

## 1. Arquitectura en Tres Capas y Correspondencia con la Figura 1 (`T02.03`)

El sistema adopta el estilo **Layered Architecture (Monolito Modular REST)**. En la Tarea `T02.03` implementamos el **Backend** cubriendo íntegramente las capas de **Aplicación/Lógica de Negocio** y **Persistencia**, exponiendo contratos REST documentados en **Swagger / OpenAPI 3** para la Capa de Presentación:

![Arquitectura de Tres Capas](diagrams/arquitectura_tres_capas.png)

### Mapeo hacia los paquetes de Spring Boot (`ec.edu.ups.ingsoftware.consultorio`)

| Componente SDD / Figura 1 (`T02.03`) | Paquete Java | Responsabilidad en la Construcción |
| :--- | :--- | :--- |
| **Controladores REST (`@RestController`)** | `controller` | Reciben peticiones HTTP, validan DTOs (`@Valid`), verifican sesión/rol y retornan `ResponseEntity<ResponseRest<T>>` documentados en Swagger. |
| **Envoltorios y DTOs (`ResponseRest`, `ErrorRest`)** | `response` y `dto` | Estandarizan la estructura de salida `{ "data": [...], "errors": [...] }` de la Figura 1 y evitan exponer entidades internas o datos sensibles (`RNF-03`). |
| **Servicios de Negocio (`*Service` + `@Service *ServiceImpl`)** | `service` y `service.impl` | Aplican el Principio de Inversión de Dependencias (SOLID), reglas de negocio `RF-01`..`RF-12`, máquina de estados y fronteras transaccionales `@Transactional`. |
| **Repositorios (`JpaRepository` / `CrudRepository`)** | `model.repository` | Ejecutan consultas parametrizadas, bloqueos pesimistas anti-cruce (`PESSIMISTIC_WRITE`) y agregaciones de reportes sin SQL concatenado. |
| **Entidades y Enumeraciones (`@Entity`, `@Table`)** | `model` | Representan las **8 tablas normalizadas en 3FN** y las enumeraciones `RolUsuario` y `EstadoCita`. |
| **Manejo Centralizado de Errores (`@RestControllerAdvice`)** | `exception` | Traduce excepciones de dominio (`400`, `401`, `403`, `404`, `409`) al formato `ErrorRest(codigo, mensaje, campo)`. |

---

## 2.Las Cuatro Vistas Detalladas de Diseño

### 2.1 Vista Lógica — Diagrama de Clases UML
![Diagrama de Clases UML](diagrams/diagrama_clases.png)

### 2.2 Vista de Datos — Diagrama Entidad-Relación (8 Tablas en 3FN)
![Diagrama Entidad-Relación](diagrams/diagrama_entidad_relacion.png)

### 2.3 Vista de Interacción — Diagrama de Secuencia Transaccional (`BEGIN / COMMIT / ROLLBACK`)
![Diagrama de Secuencia UML](diagrams/diagrama_secuencia.png)

### 2.4 Vista de Ciclo de Vida — Diagrama de Estados de `Cita`
![Diagrama de Estados UML](diagrams/diagrama_estados.png)

---

## 3. Decisiones Arquitectónicas Implementadas (`DA-01` a `DA-06`)

- **DA-01 (Anti-cruce en doble barrera y horarios `NO_OVERLAP`):** `AgendaService` impide bloques horarios superpuestos por médico/día (`RF-03`) y `CitaService` bloquea transaccionalmente la agenda del médico antes de insertar/reprogramar, respaldado en PostgreSQL por el índice único parcial `UQ_CITA_MEDICO_BLOQUE WHERE estado <> 'CANCELADA'` (`RF-05`).
- **DA-02 (Atomicidad Cita–Bitácora y cero borrado físico):** Toda mutación de `Cita` invoca a `AuditoriaService` dentro de la misma transacción `@Transactional`; si falla el registro en `BITACORA_CITA`, se ejecuta `ROLLBACK` automático (`RF-12`).
- **DA-03 (Seguridad por capas):** Hash `BCrypt` para contraseñas, control RBAC por rol, caducidad de sesión tras `15 minutos` de inactividad (`RNF-02`) y auditoría de consultas por cédula (`RF-08`, `RNF-03`).
- **DA-04 (Recordatorios internos parametrizables):** Sincronización automática de `RECORDATORIO_INTERNO` al confirmar, reprogramar o cancelar citas (`RF-10`).
- **DA-05 (Rendimiento):** Índices compuestos sobre `CITA(id_medico, fecha, estado)` y `PACIENTE(cedula)` para garantizar tiempos de respuesta `<= 2 s` (`RNF-01`).
- **DA-06 (Portabilidad y Respaldo):** Perfil `dev` con H2 en modo compatibilidad PostgreSQL para pruebas/evaluación inmediata y perfil `prod` con PostgreSQL (`docs/sql/schema_postgresql.sql`) preparado para respaldos diarios (`RNF-06`).

---

## 4. Resolución Formal de las 4 Observaciones de Continuidad (Sección 6 de la SDD)

Antes de codificar la Tarea `T02.03`, el Grupo 2 consolidó las cuatro definiciones previstas en el cierre de la Tarea `T02.02`:

| # | Punto de Continuidad (`T02.02` Sección 6) | Decisión Adoptada para el Backend (`T02.03`) |
| :---: | :--- | :--- |
| **1** | **Alcance de estados en `RF-10` (Recordatorios del día siguiente)** | Se parametriza la clave `ESTADOS_RECORDATORIO_DIA_SIGUIENTE = CONFIRMADA,PENDIENTE` en `PARAMETRO_SISTEMA`, permitiendo listar tanto citas confirmadas como pendientes de confirmar del día siguiente y marcarlas como revisadas. |
| **2** | **Transición hacia `ATENDIDA` / `NO_ASISTIO` (`RF-07`)** | El flujo estándar parte de `CONFIRMADA`, incorporando el parámetro `PERMITIR_CIERRE_DESDE_PENDIENTE = true` para atender pacientes que acuden puntualmente sin llamada previa de confirmación, manteniendo trazabilidad completa en bitácora. |
| **3** | **Valores semilla en `PARAMETRO_SISTEMA` (`Sección 3.4`)** | Se inicializan automáticamente: `DURACION_BLOQUE_MIN = 30`, `ANTICIPACION_MIN_CANCELACION_HRS = 2`, `TIMEOUT_SESION_MIN = 15`, `ESTADOS_RECORDATORIO_DIA_SIGUIENTE = CONFIRMADA,PENDIENTE` y `PERMITIR_CIERRE_DESDE_PENDIENTE = true`. |
| **4** | **Motor SQL de ejecución y evaluación** | Configuración dual: **H2 (`MODE=PostgreSQL`)** activo por defecto para ejecución inmediata con `./mvnw spring-boot:run` y **PostgreSQL** listo en perfil `prod` junto con el DDL completo en `docs/sql/schema_postgresql.sql`. |
