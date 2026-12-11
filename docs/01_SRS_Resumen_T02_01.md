# Especificación de Requerimientos de Software (SRS) — Tarea T02.01

**Sistema:** Sistema de gestión de citas para un consultorio médico  
**Asignatura:** Ingeniería de Software — Carrera de Computación (Universidad Politécnica Salesiana)  
**Grupo Base:** Grupo 2  
**Integrantes:**
- Lucero Loja Angel Patricio
- Salinas Otavalo Erick Andrés
- Mejía Quishpi Joel Fernando
- Fernández Lata Juan Carlos

**Estándares de referencia:** ISO/IEC/IEEE 29148:2018 (referencia principal) e IEEE Std 830-1998 (referencia histórica).

---

## 1. Propósito y Alcance

### 1.1 Propósito
Definir de forma clara, completa, consistente, verificable y trazable qué servicios debe proporcionar el backend y la aplicación web del **Sistema de gestión de citas para un consultorio médico**, así como las restricciones de calidad, seguridad, privacidad y auditoría bajo las cuales debe operar.

### 1.2 Alcance del Sistema
- **Dentro del alcance (v1.0):**
  - Administración de cuentas internas, autenticación e inicio de sesión con control de acceso basado en roles (`ADMINISTRADOR`, `RECEPCIONISTA`, `MEDICO`).
  - Registro y búsqueda de pacientes garantizando unicidad de número de cédula.
  - Registro de médicos y configuración/modificación de bloques horarios autorizados sin solapamientos.
  - Consulta de disponibilidad por médico y fecha, y agendamiento de citas en bloques libres impidiendo cruces horarios.
  - Ciclo de vida completo de la cita (`PENDIENTE`, `CONFIRMADA`, `ATENDIDA`, `CANCELADA`, `NO_ASISTIO`) sin eliminación física de registros históricos.
  - Confirmación, reprogramación y cancelación con registro obligatorio de usuario, fecha y motivo.
  - Cierre clínico por el médico asignado (`Atendida` o `No asistió`) con observación breve.
  - Consulta restringida de citas por cédula del paciente, filtros combinados de agenda, recordatorios internos para el día siguiente, reportes agregados por período y bitácora inmutable (*append-only*).
- **Fuera del alcance (v1.0):** Historia clínica completa, prescripción electrónica, facturación tributaria (SRI), telemedicina e integración con aseguradoras externas.

---

## 2. Stakeholders vs. Roles Autenticados

| Stakeholder | Tipo / Rol en el Sistema | Necesidad Principal |
| :--- | :--- | :--- |
| **Administrador** | Usuario interno (`ADMINISTRADOR`) | Administrar cuentas, roles, médicos, bloques horarios y parámetros del sistema. |
| **Recepcionista** | Usuario interno (`RECEPCIONISTA`) | Registrar pacientes, consultar disponibilidad, agendar, confirmar, reprogramar, cancelar y revisar avisos. |
| **Médico** | Usuario interno (`MEDICO`) | Consultar su agenda diaria sin cruces y registrar el resultado de atención (`Atendida` / `No asistió`). |
| **Paciente** | Stakeholder externo (Entidad `Paciente`) | Contar con reserva confiable sin duplicidad de cédula ni exposición indebida de sus datos personales. |
| **Director del consultorio** | Stakeholder directivo (Consulta autorizada) | Supervisar ocupación, cancelaciones e inasistencias mediante reportes exactos y trazables. |

---

## 3. Requerimientos Funcionales (`RF-01` a `RF-12`)

| ID | Requerimiento Funcional | Prioridad | Criterio de Aceptación Verificable |
| :---: | :--- | :---: | :--- |
| **RF-01** | El sistema debe permitir iniciar sesión con usuario y contraseña y habilitar únicamente las funciones según el rol asignado. | Alta | Con una cuenta de recepcionista se permiten operaciones de agenda y pacientes, pero se rechaza (`HTTP 403`) la administración de usuarios o parámetros. |
| **RF-02** | El sistema debe registrar un paciente con nombres, cédula, fecha de nacimiento, teléfono y correo, evitando duplicar una cédula existente. | Alta | Al intentar guardar una cédula repetida, el sistema rechaza el registro (`HTTP 409`) e informa el paciente existente. |
| **RF-03** | El administrador debe registrar médicos y definir para cada uno los días, horas y duración de sus bloques de atención. | Alta | Un bloque válido queda disponible en la agenda del médico; cualquier bloque que se solape en el mismo día es rechazado (`HTTP 409`). |
| **RF-04** | El sistema debe mostrar la disponibilidad de un médico para una fecha y permitir seleccionar un bloque libre para crear una cita. | Alta | Los bloques ocupados aparecen como no disponibles y la cita creada en bloque libre nace en estado `PENDIENTE`. |
| **RF-05** | El sistema debe impedir que un médico tenga dos citas activas con fecha y hora coincidentes. | Alta | Al intentar guardar un cruce horario, la transacción se cancela (`HTTP 409 Conflict`) sin crear una segunda cita. |
| **RF-06** | El recepcionista debe poder confirmar, reprogramar o cancelar una cita registrada, dejando fecha, usuario y motivo del cambio. | Alta | La cita refleja el nuevo estado/horario, libera el bloque anterior si aplica y conserva en bitácora quién hizo el cambio, cuándo y por qué. |
| **RF-07** | El médico debe poder marcar una cita como `Atendida` o `No asistió` y agregar una observación breve de la atención. | Media | Solo el médico asignado a la cita (o usuario autorizado) puede cerrar la atención; usuarios no autorizados reciben `HTTP 403`. |
| **RF-08** | El sistema debe consultar, mediante la cédula, las citas del paciente con su fecha, médico y estado según el permiso del usuario. | Alta | Retorna exclusivamente las citas de la cédula buscada, oculta datos no autorizados para el rol y registra la consulta en bitácora. |
| **RF-09** | El sistema debe permitir buscar la agenda combinando filtros de fecha, médico y estado de la cita. | Media | La combinación de filtros actualiza el listado y expone el conteo exacto de resultados encontrados. |
| **RF-10** | El sistema debe gestionar un recordatorio interno para las citas del día siguiente y permitir marcarlo como revisado. | Media | Lista los avisos activos del día siguiente, sincroniza cambios por reprogramación/cancelación y registra usuario y fecha al marcar revisado. |
| **RF-11** | El sistema debe generar reportes de citas por período, médico y estado, con totales de atendidas, canceladas y no asistidas. | Media | Los totales agregados del reporte coinciden exactamente con las citas registradas en la agenda para el período filtrado. |
| **RF-12** | El sistema debe conservar una bitácora inmutable de creación, modificación, cancelación, cierre y consulta sensible de citas. | Alta | Cada evento grava usuario, fecha/hora, acción, estados y motivo en `BITACORA_CITA` sin exponer operaciones de edición ni borrado. |

---

## 4. Requerimientos No Funcionales (`RNF-01` a `RNF-06`)

| ID | Categoría | Especificación Medible |
| :---: | :--- | :--- |
| **RNF-01** | Rendimiento | Hasta con 50 usuarios concurrentes, el 95 % de las consultas de agenda responde en `<= 2 segundos`. |
| **RNF-02** | Seguridad | Contraseñas almacenadas con hash `BCrypt`, expiración automática de sesión tras `15 minutos` de inactividad y autorización RBAC por rol. |
| **RNF-03** | Privacidad | Respuestas acotadas mediante DTOs según el rol autenticado y auditoría obligatoria de toda consulta de datos sensibles por cédula. |
| **RNF-04** | Disponibilidad | Operación continua durante la jornada del consultorio mediante arquitectura monolítica modular estable y mantenimientos fuera de horario. |
| **RNF-05** | Usabilidad / API | Flujo de agendamiento resoluble en `<= 3 interacciones` y respuestas estructuradas `ResponseRest` / `ErrorRest` con mensajes claros por campo faltante. |
| **RNF-06** | Respaldo y recuperación | Esquema relacional en 3FN preparado para respaldo diario automatizado y protocolo mensual verificado de restauración. |

---

## 5. Reglas de Negocio Esenciales (Sección 3.4 SRS)

1. **Integridad de la cita:** Toda cita vincula exactamente un paciente, un médico, una fecha, una hora de inicio/fin, un estado válido y el usuario interno que la registró.
2. ** Dominio cerrado de estados:** Únicamente se admiten `PENDIENTE`, `CONFIRMADA`, `ATENDIDA`, `CANCELADA` y `NO_ASISTIO`.
3. **Prohibición de borrado físico:** Ninguna cita registrada se elimina con `DELETE`; las cancelaciones liberan el bloque horario mediante cambio lógico a `CANCELADA` preservando toda su trazabilidad.
4. **Parametrización administrativa:** El rol `ADMINISTRADOR` gestiona en base de datos la duración estándar de bloques, las horas mínimas de anticipación para cancelar/reprogramar y el tiempo de caducidad de sesión.
