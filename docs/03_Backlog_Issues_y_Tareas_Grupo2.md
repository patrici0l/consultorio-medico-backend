# Plan de Trabajo Colaborativo y Distribución de Issues — Grupo 2

Este documento registra la planificación en **5 fases diarias** y la asignación trazable de **12 Issues de desarrollo** entre los cuatro integrantes del **Grupo 2** para cumplir los criterios 1 y 2 de la rúbrica de la Tarea `T02.03`.

---

## 1. Matriz de Asignación de Tareas por Integrante

| Issue | Título de la Tarea | Responsable Asignado | Día / Fase | Rama Git | Trazabilidad SRS / SDD |
| :---: | :--- | :--- | :---: | :--- | :--- |
| **ISS-01** | Configuración del repositorio, documentación (SRS, SDD, plantilla UPS) y arquitectura base Spring Boot (`ResponseRest` / `ErrorRest`) | **Angel Patricio Lucero Loja** (`@patrici0l`) | Día 1 (Fase 1) | `chore/estructura-base-y-docs` | Arquitectura Fig. 1, `RNF-05`, `DA-06` |
| **ISS-02** | Modelo de `Usuario`, autenticación `BCrypt`, control RBAC por rol y expiración de sesión (15 min) | **Erick Andrés Salinas Otavalo** | Día 2 (Fase 2) | `feature/rf01-auth-usuarios-parametros` | `RF-01`, `RNF-02`, `DA-03` |
| **ISS-03** | Administración de `ParametroSistema` y validación de anticipación mínima | **Erick Andrés Salinas Otavalo** | Día 2 (Fase 2) | `feature/rf01-auth-usuarios-parametros` | `Sección 3.4`, `RF-03`, `RF-06` |
| **ISS-04** | Gestión de `Paciente` con validación de campos obligatorios y cédula única | **Joel Fernando Mejía Quishpi** | Día 3 (Fase 3) | `feature/rf02-pacientes-cedula-unica` | `RF-02`, `RNF-05` |
| **ISS-05** | Gestión de `Medico` y configuración de `HorarioMedico` con regla anti-solapamiento (`NO_OVERLAP`) | **Joel Fernando Mejía Quishpi** | Día 3 (Fase 3) | `feature/rf03-medicos-horarios` | `RF-03`, `DA-01` |
| **ISS-06** | Consulta restringida de citas por cédula del paciente con DTO por rol y auditoría de consulta | **Joel Fernando Mejía Quishpi** | Día 4 (Fase 4) | `feature/rf08-consulta-citas-cedula` | `RF-08`, `RNF-03`, `DA-03` |
| **ISS-07** | Cálculo de disponibilidad y agendamiento transaccional con bloqueo anti-cruce (`HTTP 409 Conflict`) | **Angel Patricio Lucero Loja** (`@patrici0l`) | Día 4 (Fase 4) | `feature/rf04-rf05-agendamiento-anticruce` | `RF-04`, `RF-05`, `DA-01`, `DA-02` |
| **ISS-08** | Servicio transversal `AuditoriaService` y bitácora inmutable *append-only* (`BITACORA_CITA`) | **Erick Andrés Salinas Otavalo** | Día 4 (Fase 4) | `feature/rf12-bitacora-auditoria` | `RF-12`, `RNF-03`, `DA-02` |
| **ISS-09** | Máquina de 5 estados de `Cita` (confirmar, reprogramar, cancelar sin borrado físico) y cierre clínico del médico (`Atendida` / `No asistió`) | **Juan Carlos Fernández Lata** | Día 4 (Fase 4) | `feature/rf06-rf07-estados-y-atencion` | `RF-06`, `RF-07`, `Regla 3.4` |
| **ISS-10** | Búsqueda filtrada de agenda (`fecha`, `médico`, `estado`) y gestión de `RecordatorioInterno` del día siguiente | **Juan Carlos Fernández Lata** | Día 5 (Fase 5) | `feature/rf09-rf10-rf11-agenda-reportes` | `RF-09`, `RF-10`, `DA-04` |
| **ISS-11** | Generación de reportes por período, médico y estado con totales verificados | **Juan Carlos Fernández Lata** | Día 5 (Fase 5) | `feature/rf09-rf10-rf11-agenda-reportes` | `RF-11`, `RNF-01` |
| **ISS-12** | Verificación de Código Limpio (SOLID/KISS/DRY), catálogo Swagger/OpenAPI, suite base JUnit 5 + Mockito + JaCoCo e informe final | **Angel Patricio Lucero Loja** (`@patrici0l`) | Día 5 (Fase 5) | `chore/integracion-swagger-y-qa` | `RNF-01..06`, Secciones `02.03` y `02.04` |

---

## 2. Convenciones de Trabajo en Git del Equipo

1. **Ramas cortas orientadas a funcionalidad:** Todo desarrollo se realiza en su rama `feature/*` o `chore/*` y se integra a `main` tras compilar sin errores y pasar `./mvnw test`.
2. **Mensajes de commit trazables (*Conventional Commits*):**
   - `docs(repo): documentar SRS, SDD, plantilla UPS y backlog de issues (Refs #1)`
   - `feat(auth): implementar autenticacion BCrypt, RBAC y sesion 15 min (Closes #2)`
   - `feat(pacientes): validar registro con cedula unica y ErrorRest 409 (Closes #4)`
   - `feat(citas): implementar agendamiento transaccional anti-cruce DA-01 (Closes #7)`
3. **Estándar de Código Limpio (Sección `02.03`):**
   - Inyección de dependencias por constructor hacia interfaces `*Service` (Principio DIP de SOLID).
   - Ningún controlador accede directamente a un `*Repository`.
   - Prohibido retornar `null` en listas (usar `Collections.emptyList()`) o tragar excepciones silenciosamente.
