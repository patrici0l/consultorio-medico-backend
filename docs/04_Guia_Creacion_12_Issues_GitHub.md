# Guía Lista para Registrar los 12 Issues en GitHub — Grupo 2

Para evidenciar al máximo el **Criterio 2 de la Rúbrica** (*"participación de todos los integrantes mediante tareas asignadas y contribuciones de código pertinentes y trazables"*), registra estos **12 Issues** en `https://github.com/patrici0l/consultorio-medico-backend/issues` y asígnalos a cada integrante luego de que acepten la invitación en **Settings → Collaborators**.

---

### Issue #1
- **Título:** `[ISS-01] Configuración de repositorio, documentación SRS/SDD/UPS y arquitectura base Spring Boot`
- **Responsable (Assignee):** Angel Patricio Lucero Loja (`@patrici0l`)
- **Fase / Día:** Día 1 (Fase 1) — Rama `chore/estructura-base-y-docs`
- **Descripción:** Versionar en `docs/` la SRS (`T02.01`), la SDD (`T02.02` con 5 diagramas), la plantilla formal UPS `DSOF-DOCU-0002-CITAS` y el DDL PostgreSQL; configurar Spring Boot 3.4, Swagger/OpenAPI, JUnit 5/JaCoCo, `ResponseRest<T>`, `ErrorRest` y `GlobalExceptionHandler`.

---

### Issue #2
- **Título:** `[ISS-02] Seguridad RBAC, gestión de Usuarios con hash BCrypt y expiración de sesión (15 min)`
- **Responsable (Assignee):** Erick Andrés Salinas Otavalo
- **Fase / Día:** Día 2 (Fase 2) — Rama `feature/rf01-auth-usuarios-parametros`
- **Descripción:** Implementar `Usuario`, `RolUsuario` (`ADMINISTRADOR`, `RECEPCIONISTA`, `MEDICO`), `UsuarioService`, `AuthService` y controladores REST cumpliendo `RF-01` y `RNF-02`.

---

### Issue #3
- **Título:** `[ISS-03] Módulo de Parámetros del Sistema y validación de anticipación mínima`
- **Responsable (Assignee):** Erick Andrés Salinas Otavalo
- **Fase / Día:** Día 2 (Fase 2) — Rama `feature/rf01-auth-usuarios-parametros`
- **Descripción:** Implementar `ParametroSistema`, `ParametroService` y `ParametroRestController` para administrar `DURACION_BLOQUE_MIN`, `ANTICIPACION_MIN_CANCELACION_HRS` y reglas de continuidad (`Sección 3.4` SRS).

---

### Issue #4
- **Título:** `[ISS-04] Registro y búsqueda de Pacientes validando unicidad de cédula`
- **Responsable (Assignee):** Joel Fernando Mejía Quishpi
- **Fase / Día:** Día 3 (Fase 3) — Rama `feature/rf02-pacientes-cedula-unica`
- **Descripción:** Implementar `Paciente`, `PacienteRepository`, `PacienteService` y `PacienteRestController` con validación de datos obligatorios (`RNF-05`) y rechazo `HTTP 409 Conflict` ante cédula duplicada (`RF-02`).

---

### Issue #5
- **Título:** `[ISS-05] Gestión de Médicos y configuración de Bloques Horarios sin solapamiento (NO_OVERLAP)`
- **Responsable (Assignee):** Joel Fernando Mejía Quishpi
- **Fase / Día:** Día 3 (Fase 3) — Rama `feature/rf03-medicos-horarios`
- **Descripción:** Implementar `Medico`, `HorarioMedico`, `AgendaService` y endpoints administrativos verificando rol `MEDICO`, `horaFin > horaInicio` y prohibición de bloques superpuestos en el mismo día (`RF-03`, `DA-01`).

---

### Issue #6
- **Título:** `[ISS-06] Consulta restringida de citas por cédula del paciente con auditoría de privacidad`
- **Responsable (Assignee):** Joel Fernando Mejía Quishpi
- **Fase / Día:** Día 4 (Fase 4) — Rama `feature/rf08-consulta-citas-cedula`
- **Descripción:** Exponer consulta de citas por cédula retornando únicamente datos autorizados para el rol del solicitante e invocando `AuditoriaService.registrarConsulta()` (`RF-08`, `RNF-03`).

---

### Issue #7
- **Título:** `[ISS-07] Consulta de disponibilidad y agendamiento transaccional con doble barrera anti-cruce`
- **Responsable (Assignee):** Angel Patricio Lucero Loja (`@patrici0l`)
- **Fase / Día:** Día 4 (Fase 4) — Rama `feature/rf04-rf05-agendamiento-anticruce`
- **Descripción:** Calcular bloques libres/ocupados por médico y fecha (`RF-04`) y registrar citas en estado `PENDIENTE` con bloqueo pesimista anti-cruce retornando `HTTP 409 Conflict` si el turno está ocupado (`RF-05`, `DA-01`).

---

### Issue #8
- **Título:** `[ISS-08] Servicio transversal de Auditoría y Bitácora Inmutable append-only (BITACORA_CITA)`
- **Responsable (Assignee):** Erick Andrés Salinas Otavalo
- **Fase / Día:** Día 4 (Fase 4) — Rama `feature/rf12-bitacora-auditoria`
- **Descripción:** Implementar `RegistroBitacora`, `AuditoriaService` y consulta de historial sin endpoints de modificación ni eliminación, ejecutado atómicamente con cada operación de cita (`RF-12`, `DA-02`).

---

### Issue #9
- **Título:** `[ISS-09] Máquina de 5 estados de Cita (confirmar, reprogramar, cancelar) y cierre clínico del Médico`
- **Responsable (Assignee):** Juan Carlos Fernández Lata
- **Fase / Día:** Día 4 (Fase 4) — Rama `feature/rf06-rf07-estados-y-atencion`
- **Descripción:** Implementar transiciones controladas sin borrado físico exigiendo motivo, usuario, fecha y anticipación mínima (`RF-06`, `Regla 3.4`), más cierre `ATENDIDA` / `NO_ASISTIO` con observación por el médico asignado (`RF-07`).

---

### Issue #10
- **Título:** `[ISS-10] Búsqueda filtrada de agenda y gestión de Recordatorios Internos del día siguiente`
- **Responsable (Assignee):** Juan Carlos Fernández Lata
- **Fase / Día:** Día 5 (Fase 5) — Rama `feature/rf09-rf10-rf11-agenda-reportes`
- **Descripción:** Implementar filtro combinado por fecha, médico y estado con conteo exacto (`RF-09`) y generación/revisión de avisos en `RecordatorioInterno` sincronizados ante cambios de estado (`RF-10`, `DA-04`).

---

### Issue #11
- **Título:** `[ISS-11] Generación de reportes consolidados por período, médico y estado`
- **Responsable (Assignee):** Juan Carlos Fernández Lata
- **Fase / Día:** Día 5 (Fase 5) — Rama `feature/rf09-rf10-rf11-agenda-reportes`
- **Descripción:** Implementar `ReporteRecordatorioRestController` y agregaciones consistentes con los totales de citas atendidas, canceladas y no asistidas (`RF-11`).

---

### Issue #12
- **Título:** `[ISS-12] Verificación de Código Limpio, catálogo Swagger/OpenAPI, pruebas JUnit 5/JaCoCo e informe final`
- **Responsable (Assignee):** Angel Patricio Lucero Loja (`@patrici0l`)
- **Fase / Día:** Día 5 (Fase 5) — Rama `chore/integracion-swagger-y-qa`
- **Descripción:** Validar principios SOLID/KISS/DRY, revisar todos los esquemas en Swagger UI, ejecutar suite unitaria con JUnit 5 + Mockito + JaCoCo y elaborar el entregable `T02_03_Grupo2_LuceroPatricio.pdf` con declaración crítica de IA.
