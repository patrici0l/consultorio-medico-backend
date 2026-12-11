-- =============================================================================
-- ESQUEMA FÍSICO RELACIONAL EN 3FN (8 TABLAS) — CONSULTORIO MÉDICO (GRUPO 2)
-- Trazabilidad: Tarea T02.01 (SRS) y Tarea T02.02 (SDD - Figura 2, DA-01..DA-06)
-- Motor objetivo: PostgreSQL 15+
-- =============================================================================

CREATE TABLE IF NOT EXISTS usuario (
    id_usuario          BIGSERIAL PRIMARY KEY,
    nombre_usuario      VARCHAR(60)  NOT NULL UNIQUE,
    nombre_completo     VARCHAR(120) NOT NULL,
    correo              VARCHAR(120) NOT NULL UNIQUE,
    password_hash       VARCHAR(255) NOT NULL,
    rol                 VARCHAR(20)  NOT NULL,
    activo              BOOLEAN      NOT NULL DEFAULT TRUE,
    fecha_creacion      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_usuario_rol CHECK (rol IN ('ADMINISTRADOR', 'RECEPCIONISTA', 'MEDICO'))
);

CREATE TABLE IF NOT EXISTS paciente (
    id_paciente         BIGSERIAL PRIMARY KEY,
    cedula              VARCHAR(15)  NOT NULL UNIQUE,
    nombres_completos   VARCHAR(140) NOT NULL,
    fecha_nacimiento    DATE         NOT NULL,
    telefono            VARCHAR(25)  NOT NULL,
    correo              VARCHAR(120) NOT NULL,
    activo              BOOLEAN      NOT NULL DEFAULT TRUE,
    fecha_registro      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS medico (
    id_medico           BIGSERIAL PRIMARY KEY,
    id_usuario          BIGINT       UNIQUE REFERENCES usuario(id_usuario),
    codigo_registro     VARCHAR(40)  NOT NULL UNIQUE,
    nombres_completos   VARCHAR(140) NOT NULL,
    especialidad        VARCHAR(90)  NOT NULL,
    activo              BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS horario_medico (
    id_horario          BIGSERIAL PRIMARY KEY,
    id_medico           BIGINT       NOT NULL REFERENCES medico(id_medico),
    dia_semana          VARCHAR(15)  NOT NULL,
    hora_inicio         TIME         NOT NULL,
    hora_fin            TIME         NOT NULL,
    duracion_bloque_min INTEGER      NOT NULL,
    activo              BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT chk_horario_rango CHECK (hora_fin > hora_inicio),
    CONSTRAINT chk_horario_duracion CHECK (duracion_bloque_min > 0),
    CONSTRAINT chk_horario_dia CHECK (dia_semana IN (
        'MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY'
    ))
);

CREATE TABLE IF NOT EXISTS cita (
    id_cita                 BIGSERIAL PRIMARY KEY,
    id_paciente             BIGINT       NOT NULL REFERENCES paciente(id_paciente),
    id_medico               BIGINT       NOT NULL REFERENCES medico(id_medico),
    id_usuario_registro     BIGINT       NOT NULL REFERENCES usuario(id_usuario),
    fecha                   DATE         NOT NULL,
    hora_inicio             TIME         NOT NULL,
    hora_fin                TIME         NOT NULL,
    estado                  VARCHAR(20)  NOT NULL,
    motivo_consulta         VARCHAR(250),
    motivo_ultimo_cambio    VARCHAR(250),
    observacion_atencion    VARCHAR(400),
    fecha_creacion          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_cita_horas CHECK (hora_fin > hora_inicio),
    CONSTRAINT chk_cita_estado CHECK (estado IN (
        'PENDIENTE', 'CONFIRMADA', 'ATENDIDA', 'CANCELADA', 'NO_ASISTIO'
    ))
);

-- DA-01 / RF-05: Índice único parcial contra doble agendamiento conservando historial de canceladas
CREATE UNIQUE INDEX IF NOT EXISTS uq_cita_medico_bloque
    ON cita (id_medico, fecha, hora_inicio)
    WHERE estado <> 'CANCELADA';

-- DA-05 / RNF-01: Índices compuestos para optimizar búsquedas de agenda y reportes (<= 2 s)
CREATE INDEX IF NOT EXISTS idx_cita_medico_fecha_estado
    ON cita (id_medico, fecha, estado);

CREATE INDEX IF NOT EXISTS idx_paciente_cedula
    ON paciente (cedula);

CREATE TABLE IF NOT EXISTS recordatorio_interno (
    id_recordatorio     BIGSERIAL PRIMARY KEY,
    id_cita             BIGINT       NOT NULL UNIQUE REFERENCES cita(id_cita),
    id_usuario_revisa   BIGINT       REFERENCES usuario(id_usuario),
    fecha_cita_objetivo DATE         NOT NULL,
    mensaje             VARCHAR(255) NOT NULL,
    revisado            BOOLEAN      NOT NULL DEFAULT FALSE,
    activo              BOOLEAN      NOT NULL DEFAULT TRUE,
    fecha_revision      TIMESTAMP
);

CREATE TABLE IF NOT EXISTS bitacora_cita (
    id_bitacora         BIGSERIAL PRIMARY KEY,
    id_cita             BIGINT       REFERENCES cita(id_cita),
    id_usuario          BIGINT       NOT NULL REFERENCES usuario(id_usuario),
    accion              VARCHAR(45)  NOT NULL,
    estado_anterior     VARCHAR(20),
    estado_nuevo        VARCHAR(20),
    detalle_motivo      VARCHAR(350) NOT NULL,
    fecha_evento        TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS parametro_sistema (
    clave_parametro     VARCHAR(60)  PRIMARY KEY,
    valor_parametro     VARCHAR(150) NOT NULL,
    descripcion         VARCHAR(255) NOT NULL,
    id_usuario_actualiza BIGINT      REFERENCES usuario(id_usuario),
    fecha_actualizacion TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);
