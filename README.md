# Consultorio Médico Backend — API REST (Grupo 2 · UPS)

![Java](https://img.shields.io/badge/Java-21%2B-007396?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.3-6DB33F?logo=springboot)
![OpenAPI Swagger](https://img.shields.io/badge/Swagger-OpenAPI%203.0-85EA2D?logo=swagger)
![Database](https://img.shields.io/badge/Database-H2%20%7C%20PostgreSQL-336791?logo=postgresql)
![Testing](https://img.shields.io/badge/Testing-JUnit%205%20%2B%20Mockito%20%2B%20JaCoCo-25A162)

Backend empresarial del **Sistema de gestión de citas para un consultorio médico**, desarrollado en **Spring Boot** aplicando **Arquitectura por Capas**, principios **SOLID, KISS y DRY** (Sección `02.03`) y trazabilidad completa con la **SRS (Tarea `T02.01`)** y la **SDD (Tarea `T02.02`)** de la asignatura *Ingeniería de Software* en la **Universidad Politécnica Salesiana (UPS)**.

---

## 1. Integrantes del Grupo 2 y Distribución Trazable de Trabajo

| Integrante | Usuario / Rol | Issues Asignados | Módulos y Requerimientos Bajo su Responsabilidad |
| :--- | :--- | :---: | :--- |
| **Lucero Loja Angel Patricio** | `@patrici0l` (Líder Técnico) | `ISS-01`, `ISS-07`, `ISS-12` | Gobierno del repositorio, envoltorios `ResponseRest` / `ErrorRest`, disponibilidad y agendamiento anti-cruce (`RF-04`, `RF-05`, `DA-01`), QA Swagger y pruebas JUnit/JaCoCo. |
| **Salinas Otavalo Erick Andrés** | Desarrollador Backend | `ISS-02`, `ISS-03`, `ISS-08` | Seguridad RBAC, cuentas `Usuario` con hash `BCrypt`, sesión de 15 min (`RF-01`, `RNF-02`), `ParametroSistema` (`Sección 3.4`) y bitácora inmutable `BITACORA_CITA` (`RF-12`, `DA-02`). |
| **Mejía Quishpi Joel Fernando** | Desarrollador Backend | `ISS-04`, `ISS-05`, `ISS-06` | Gestión de `Paciente` con cédula única (`RF-02`), `Medico` y `HorarioMedico` sin solapamientos (`RF-03`) y consulta auditada de citas por cédula (`RF-08`, `RNF-03`). |
| **Fernández Lata Juan Carlos** | Desarrollador Backend | `ISS-09`, `ISS-10`, `ISS-11` | Máquina de 5 estados de `Cita` sin borrado físico (`RF-06`), cierre médico `Atendida` / `No asistió` (`RF-07`), filtros de agenda (`RF-09`), recordatorios (`RF-10`) y reportes (`RF-11`). |

---

## 2. Documentación de Ingeniería en el Repositorio

Toda la documentación formal exigida por la rúbrica se encuentra versionada en la carpeta [`docs/`](docs/):

1. [`docs/01_SRS_Resumen_T02_01.md`](docs/01_SRS_Resumen_T02_01.md) — Especificación de Requerimientos Funcionales (`RF-01` a `RF-12`), No Funcionales (`RNF-01` a `RNF-06`), stakeholders y reglas de negocio.
2. [`docs/02_SDD_Arquitectura_T02_02.md`](docs/02_SDD_Arquitectura_T02_02.md) — Arquitectura en 3 capas, las 4 vistas UML/ERD (Clases, Entidad-Relación, Secuencia y Estados), decisiones `DA-01`..`DA-06` y resolución de continuidad hacia `T02.03`.
3. [`docs/DSOF-DOCU-0002-CITAS_SRS_UPS.docx`](docs/DSOF-DOCU-0002-CITAS_SRS_UPS.docx) — Especificación formal diligenciada sobre la plantilla institucional UPS (`MA02.02 / DSOF-DOCU-0002`).
4. [`docs/03_Backlog_Issues_y_Tareas_Grupo2.md`](docs/03_Backlog_Issues_y_Tareas_Grupo2.md) — Plan de trabajo por fases/días, ramas Git y criterios de aceptación de los 12 Issues (`ISS-01` a `ISS-12`).
5. [`docs/sql/schema_postgresql.sql`](docs/sql/schema_postgresql.sql) — Script DDL físico en 3FN (8 tablas e índice único condicional `uq_cita_medico_bloque`).

---

## 3. Arquitectura por Capas del Backend (Figura 1 — Tarea `T02.03`)

![Arquitectura de Tres Capas](docs/diagrams/arquitectura_tres_capas.png)

Estructura de paquetes bajo `src/main/java/ec/edu/ups/ingsoftware/consultorio`:

```text
ec.edu.ups.ingsoftware.consultorio
├── config/             # Configuración OpenAPI 3 / Swagger UI y carga semilla
├── controller/         # @RestController con contratos ResponseEntity<ResponseRest<T>>
├── dto/                # Objetos de transferencia de entrada/salida validados (@Valid)
├── exception/          # Excepciones de dominio y @RestControllerAdvice centralizado
├── model/              # @Entity / @Table (8 tablas 3FN) y enums (RolUsuario, EstadoCita)
│   └── repository/     # Interfaces Spring Data JPA / CrudRepository
├── response/           # Estándar Figura 1: ResponseRest<T> y ErrorRest (codigo, mensaje, campo)
└── service/            # Interfaces de negocio (*Service)
    └── impl/           # Implementaciones transaccionales (@Service *ServiceImpl)
```

---

## 4. Requisitos e Instrucciones de Ejecución

### Prerrequisitos
- **JDK 21 o superior** (compatible y verificado con JDK 21 / JDK 26).
- No requiere instalar Maven globalmente: incluye **Maven Wrapper (`mvnw` / `mvnw.cmd`)**.

### Levantar el servidor local (Perfil `dev` — H2 en modo PostgreSQL)
```powershell
# Windows (PowerShell / CMD)
.\mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

### Ejecutar pruebas unitarias y reporte de cobertura JaCoCo
```powershell
.\mvnw.cmd clean test
```
El reporte HTML de cobertura **JaCoCo** se genera automáticamente en `target/site/jacoco/index.html`.

---

## 5. Acceso a Documentación Interactiva Swagger / OpenAPI

Con la aplicación en ejecución (`http://localhost:8080`):

- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **Especificación JSON OpenAPI 3:** `http://localhost:8080/v3/api-docs`
- **Consola H2 (solo perfil `dev`):** `http://localhost:8080/h2-console` (`JDBC URL: jdbc:h2:mem:consultoriodb`)

---

## 6. Catálogo de Endpoints REST (`RF-01` a `RF-12`)

| Módulo | Rutas Principales | Requerimientos |
| :--- | :--- | :---: |
| **Diagnóstico** | `GET /api/v1/estado` | `RNF-04`, `RNF-05` |
| **Autenticación y Usuarios** | `POST /api/v1/auth/login`, `POST /api/v1/auth/logout`, `GET /api/v1/auth/sesion`, `CRUD /api/v1/usuarios` | `RF-01`, `RNF-02` |
| **Parámetros Operativos** | `GET /api/v1/parametros`, `PUT /api/v1/parametros/{clave}` | `Sección 3.4` |
| **Pacientes** | `GET /api/v1/pacientes`, `GET /api/v1/pacientes/cedula/{cedula}`, `POST/PUT /api/v1/pacientes` | `RF-02` |
| **Médicos y Horarios** | `GET/POST /api/v1/medicos`, `GET/POST /api/v1/medicos/{idMedico}/horarios`, `PUT /api/v1/medicos/horarios/{idHorario}` | `RF-03`, `DA-01` |
| **Agenda, Citas y Cierre** | `GET /api/v1/citas`, `GET /api/v1/citas/disponibilidad`, `POST /api/v1/citas`, `PATCH /api/v1/citas/{id}/{confirmar\|reprogramar\|cancelar\|atencion}`, `GET /api/v1/citas/paciente/{cedula}` | `RF-04`..`RF-09`, `RNF-03` |
| **Recordatorios y Reportes** | `GET /api/v1/recordatorios/dia-siguiente`, `PATCH /api/v1/recordatorios/{id}/revisar`, `GET /api/v1/reportes/citas` | `RF-10`, `RF-11`, `DA-04` |
| **Bitácora Inmutable** | `GET /api/v1/bitacora`, `GET /api/v1/bitacora/citas/{idCita}` | `RF-12`, `DA-02` |
