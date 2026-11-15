-- ============================================================
-- Suntur ERP - Esquema de base de datos (MySQL 8 / compatible con H2 modo MySQL)
-- I.E. San José Marello N° 1220
-- Cada sentencia termina con ";" al final de línea. Es idempotente (IF NOT EXISTS).
-- ============================================================

CREATE TABLE IF NOT EXISTS usuario (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    nombres     VARCHAR(80)  NOT NULL,
    apellidos   VARCHAR(80)  NOT NULL,
    correo      VARCHAR(120) NOT NULL UNIQUE,
    password    VARCHAR(100) NOT NULL,
    rol         VARCHAR(20)  NOT NULL DEFAULT 'DOCENTE',
    activo      BOOLEAN      NOT NULL DEFAULT TRUE,
    creado_en   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_usuario_rol_longitud CHECK (CHAR_LENGTH(rol) > 0)
);

CREATE TABLE IF NOT EXISTS estudiante (
    id                  INT AUTO_INCREMENT PRIMARY KEY,
    dni                 CHAR(8)      NOT NULL UNIQUE,
    nombres             VARCHAR(80)  NOT NULL,
    apellidos           VARCHAR(80)  NOT NULL,
    fecha_nacimiento    DATE         NOT NULL,
    direccion           VARCHAR(150),
    apoderado           VARCHAR(120),
    telefono_apoderado  VARCHAR(15),
    estado              VARCHAR(10)  NOT NULL DEFAULT 'ACTIVO',
    CONSTRAINT ck_estudiante_estado CHECK (estado IN ('ACTIVO', 'INACTIVO'))
);

CREATE TABLE IF NOT EXISTS seccion (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    nivel   VARCHAR(10) NOT NULL,
    grado   INT         NOT NULL,
    nombre  VARCHAR(5)  NOT NULL,
    CONSTRAINT uq_seccion UNIQUE (nivel, grado, nombre),
    CONSTRAINT ck_seccion_nivel CHECK (nivel IN ('Primaria', 'Secundaria')),
    CONSTRAINT ck_seccion_grado CHECK (grado BETWEEN 1 AND 6)
);

CREATE TABLE IF NOT EXISTS curso (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    nombre  VARCHAR(80) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS matricula (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    estudiante_id  INT          NOT NULL,
    seccion_id     INT          NOT NULL,
    anio           INT          NOT NULL,
    fecha          DATE         NOT NULL,
    estado         VARCHAR(15)  NOT NULL DEFAULT 'ACTIVA',
    doc_dni         BOOLEAN     NOT NULL DEFAULT FALSE,
    doc_partida     BOOLEAN     NOT NULL DEFAULT FALSE,
    doc_certificado BOOLEAN     NOT NULL DEFAULT FALSE,
    observacion    VARCHAR(250),
    CONSTRAINT fk_matricula_estudiante FOREIGN KEY (estudiante_id) REFERENCES estudiante (id),
    CONSTRAINT fk_matricula_seccion    FOREIGN KEY (seccion_id)    REFERENCES seccion (id),
    CONSTRAINT ck_matricula_estado_v2 CHECK (estado IN ('ACTIVA', 'EN_REVISION', 'OBSERVADA', 'ANULADA'))
);

CREATE TABLE IF NOT EXISTS nota (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    matricula_id  INT NOT NULL,
    curso_id      INT NOT NULL,
    bimestre      INT NOT NULL,
    valor         INT NOT NULL,
    CONSTRAINT fk_nota_matricula FOREIGN KEY (matricula_id) REFERENCES matricula (id),
    CONSTRAINT fk_nota_curso     FOREIGN KEY (curso_id)     REFERENCES curso (id),
    CONSTRAINT uq_nota UNIQUE (matricula_id, curso_id, bimestre),
    CONSTRAINT ck_nota_bimestre CHECK (bimestre BETWEEN 1 AND 4),
    CONSTRAINT ck_nota_valor    CHECK (valor BETWEEN 0 AND 20)
);

CREATE TABLE IF NOT EXISTS asistencia (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    matricula_id  INT      NOT NULL,
    fecha         DATE     NOT NULL,
    estado        CHAR(1)  NOT NULL,
    CONSTRAINT fk_asistencia_matricula FOREIGN KEY (matricula_id) REFERENCES matricula (id),
    CONSTRAINT uq_asistencia UNIQUE (matricula_id, fecha),
    CONSTRAINT ck_asistencia_estado CHECK (estado IN ('P', 'T', 'F'))
);

CREATE TABLE IF NOT EXISTS actividad (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    nombre       VARCHAR(100)  NOT NULL,
    descripcion  VARCHAR(255),
    monto        DECIMAL(10,2) NOT NULL,
    fecha        DATE,
    CONSTRAINT ck_actividad_monto CHECK (monto > 0)
);

CREATE TABLE IF NOT EXISTS pago (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    matricula_id  INT           NOT NULL,
    actividad_id  INT           NOT NULL,
    monto         DECIMAL(10,2) NOT NULL,
    fecha_pago    DATE,
    estado        VARCHAR(10)   NOT NULL DEFAULT 'PENDIENTE',
    CONSTRAINT fk_pago_matricula FOREIGN KEY (matricula_id) REFERENCES matricula (id),
    CONSTRAINT fk_pago_actividad FOREIGN KEY (actividad_id) REFERENCES actividad (id),
    CONSTRAINT uq_pago UNIQUE (matricula_id, actividad_id),
    CONSTRAINT ck_pago_estado CHECK (estado IN ('PENDIENTE', 'PAGADO'))
);

-- Seguridad: roles configurables, permisos por módulo y asignación de secciones a docentes
CREATE TABLE IF NOT EXISTS rol (
    codigo           VARCHAR(30)  PRIMARY KEY,
    nombre           VARCHAR(60)  NOT NULL,
    descripcion      VARCHAR(160),
    total_secciones  BOOLEAN      NOT NULL DEFAULT FALSE,
    sistema          BOOLEAN      NOT NULL DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS rol_permiso (
    rol_codigo  VARCHAR(30) NOT NULL,
    modulo      VARCHAR(20) NOT NULL,
    nivel       VARCHAR(10) NOT NULL,
    PRIMARY KEY (rol_codigo, modulo),
    CONSTRAINT fk_rol_permiso_rol FOREIGN KEY (rol_codigo) REFERENCES rol (codigo) ON DELETE CASCADE,
    CONSTRAINT ck_rol_permiso_nivel CHECK (nivel IN ('LECTURA', 'EDICION'))
);

CREATE TABLE IF NOT EXISTS docente_seccion (
    usuario_id  INT NOT NULL,
    seccion_id  INT NOT NULL,
    PRIMARY KEY (usuario_id, seccion_id),
    CONSTRAINT fk_docente_seccion_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE CASCADE,
    CONSTRAINT fk_docente_seccion_seccion FOREIGN KEY (seccion_id) REFERENCES seccion (id) ON DELETE CASCADE
);

-- Perfil central del docente (datos adicionales a la cuenta de usuario)
CREATE TABLE IF NOT EXISTS perfil_docente (
    usuario_id     INT PRIMARY KEY,
    dni            CHAR(8) UNIQUE,
    telefono       VARCHAR(15),
    especialidad   VARCHAR(80),
    fecha_ingreso  DATE,
    direccion      VARCHAR(150),
    CONSTRAINT fk_perfil_docente_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE CASCADE
);

-- Estructura académica: años lectivos, catálogo de grados, aforo de secciones y asignación de docentes
CREATE TABLE IF NOT EXISTS anio_lectivo (
    anio          INT PRIMARY KEY,
    fecha_inicio  DATE        NOT NULL,
    fecha_fin     DATE        NOT NULL,
    actual        BOOLEAN     NOT NULL DEFAULT FALSE,
    estado        VARCHAR(10) NOT NULL DEFAULT 'ABIERTO',
    CONSTRAINT ck_anio_estado CHECK (estado IN ('ABIERTO', 'CERRADO')),
    CONSTRAINT ck_anio_fechas CHECK (fecha_fin > fecha_inicio)
);

CREATE TABLE IF NOT EXISTS grado (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    nivel   VARCHAR(10) NOT NULL,
    numero  INT         NOT NULL,
    CONSTRAINT uq_grado UNIQUE (nivel, numero),
    CONSTRAINT ck_grado_nivel CHECK (nivel IN ('Primaria', 'Secundaria')),
    CONSTRAINT ck_grado_numero CHECK (numero BETWEEN 1 AND 6)
);

CREATE TABLE IF NOT EXISTS seccion_config (
    seccion_id  INT PRIMARY KEY,
    vacantes    INT NOT NULL DEFAULT 30,
    CONSTRAINT fk_seccion_config_seccion FOREIGN KEY (seccion_id) REFERENCES seccion (id) ON DELETE CASCADE,
    CONSTRAINT ck_seccion_config_vacantes CHECK (vacantes BETWEEN 1 AND 60)
);

CREATE TABLE IF NOT EXISTS asignacion_docente (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    anio             INT NOT NULL,
    usuario_id       INT NOT NULL,
    seccion_id       INT NOT NULL,
    curso_id         INT NOT NULL,
    horas_semanales  INT NOT NULL DEFAULT 2,
    CONSTRAINT fk_asignacion_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE CASCADE,
    CONSTRAINT fk_asignacion_seccion FOREIGN KEY (seccion_id) REFERENCES seccion (id),
    CONSTRAINT fk_asignacion_curso   FOREIGN KEY (curso_id)   REFERENCES curso (id),
    CONSTRAINT uq_asignacion UNIQUE (anio, seccion_id, curso_id),
    CONSTRAINT ck_asignacion_horas CHECK (horas_semanales BETWEEN 1 AND 20)
);

CREATE TABLE IF NOT EXISTS asignacion_horario (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    asignacion_id  INT  NOT NULL,
    dia            INT  NOT NULL,
    hora_inicio    TIME NOT NULL,
    hora_fin       TIME NOT NULL,
    CONSTRAINT fk_horario_asignacion FOREIGN KEY (asignacion_id) REFERENCES asignacion_docente (id) ON DELETE CASCADE,
    CONSTRAINT ck_horario_dia CHECK (dia BETWEEN 1 AND 5),
    CONSTRAINT ck_horario_horas CHECK (hora_fin > hora_inicio)
);
