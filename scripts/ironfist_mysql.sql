-- ============================================================
-- IronFit - Script de base de datos (MySQL 8)
-- Normalizado a 3FN: los datos propios de cada subtipo de plan
-- viven en su propia tabla (sin columnas NULL por herencia).
-- ============================================================
DROP DATABASE IF EXISTS gimnasio_ironfit;
CREATE DATABASE gimnasio_ironfit CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE gimnasio_ironfit;

CREATE TABLE tipo_plan (
                           id_tipo     INT         NOT NULL,
                           descripcion VARCHAR(40) NOT NULL,
                           CONSTRAINT pk_tipo_plan PRIMARY KEY (id_tipo),
                           CONSTRAINT uq_tipo_plan_desc UNIQUE (descripcion)
);

CREATE TABLE estado_plan (
                             id_estado   INT         NOT NULL,
                             descripcion VARCHAR(30) NOT NULL,
                             CONSTRAINT pk_estado_plan PRIMARY KEY (id_estado),
                             CONSTRAINT uq_estado_plan_desc UNIQUE (descripcion)
);

CREATE TABLE socio (
                       rut             VARCHAR(12)  NOT NULL,
                       nombre_completo VARCHAR(100) NOT NULL,
                       telefono        VARCHAR(9)   NOT NULL,
                       CONSTRAINT pk_socio PRIMARY KEY (rut)
);

-- Datos comunes a todos los planes
CREATE TABLE plan_entrenamiento (
                                    codigo             VARCHAR(7)  NOT NULL,
                                    rut_socio          VARCHAR(12) NOT NULL,
                                    id_tipo            INT         NOT NULL,
                                    id_estado          INT         NOT NULL,
                                    duracion_meses     INT         NOT NULL,
                                    objetivo_principal VARCHAR(30) NOT NULL,
                                    CONSTRAINT pk_plan_entrenamiento PRIMARY KEY (codigo),
                                    CONSTRAINT fk_plan_socio  FOREIGN KEY (rut_socio) REFERENCES socio (rut),
                                    CONSTRAINT fk_plan_tipo   FOREIGN KEY (id_tipo)   REFERENCES tipo_plan (id_tipo),
                                    CONSTRAINT fk_plan_estado FOREIGN KEY (id_estado) REFERENCES estado_plan (id_estado),
                                    CONSTRAINT ck_plan_duracion CHECK (duracion_meses BETWEEN 1 AND 12)
);

-- Subtipo 1: Sala de Maquinas
CREATE TABLE plan_sala_maquinas (
                                    codigo               VARCHAR(7) NOT NULL,
                                    zonas_habilitadas    INT        NOT NULL,
                                    evaluaciones_fisicas INT        NOT NULL,
                                    CONSTRAINT pk_plan_sala PRIMARY KEY (codigo),
                                    CONSTRAINT fk_sala_plan FOREIGN KEY (codigo) REFERENCES plan_entrenamiento (codigo) ON DELETE CASCADE,
                                    CONSTRAINT ck_sala_zonas CHECK (zonas_habilitadas BETWEEN 1 AND 4),
                                    CONSTRAINT ck_sala_evals CHECK (evaluaciones_fisicas BETWEEN 0 AND 4)
);

-- Subtipo 2: Clases Grupales
CREATE TABLE plan_clases_grupales (
                                      codigo           VARCHAR(7)  NOT NULL,
                                      clases_semanales INT         NOT NULL,
                                      disciplina       VARCHAR(30) NOT NULL,
                                      CONSTRAINT pk_plan_clases PRIMARY KEY (codigo),
                                      CONSTRAINT fk_clases_plan FOREIGN KEY (codigo) REFERENCES plan_entrenamiento (codigo) ON DELETE CASCADE,
                                      CONSTRAINT ck_clases_sem CHECK (clases_semanales BETWEEN 2 AND 7)
);

-- Subtipo 3: Entrenamiento Personalizado
CREATE TABLE plan_personalizado (
                                    codigo             VARCHAR(7)  NOT NULL,
                                    sesiones_mensuales INT         NOT NULL,
                                    especialidad       VARCHAR(40) NOT NULL,
                                    CONSTRAINT pk_plan_pers PRIMARY KEY (codigo),
                                    CONSTRAINT fk_pers_plan FOREIGN KEY (codigo) REFERENCES plan_entrenamiento (codigo) ON DELETE CASCADE,
                                    CONSTRAINT ck_pers_ses CHECK (sesiones_mensuales BETWEEN 4 AND 20)
);

-- Catalogos
INSERT INTO tipo_plan (id_tipo, descripcion) VALUES
                                                 (1, 'Plan Sala de Máquinas'),
                                                 (2, 'Plan Clases Grupales'),
                                                 (3, 'Plan Entrenamiento Personalizado');

INSERT INTO estado_plan (id_estado, descripcion) VALUES
                                                     (1, 'Pendiente de pago'),
                                                     (2, 'Activo'),
                                                     (3, 'Suspendido'),
                                                     (4, 'Finalizado');

-- Datos de ejemplo (RUT validos con digito verificador correcto)
INSERT INTO socio (rut, nombre_completo, telefono) VALUES
                                                       ('11.111.111-1', 'Camila Soto Reyes',   '987654321'),
                                                       ('12.345.678-5', 'Matías Pérez Rojas',  '912345678');

INSERT INTO plan_entrenamiento (codigo, rut_socio, id_tipo, id_estado, duracion_meses, objetivo_principal) VALUES
                                                                                                               ('FIT1024', '11.111.111-1', 1, 2, 6, 'Hipertrofia'),
                                                                                                               ('FIT2001', '12.345.678-5', 2, 1, 3, 'Baja de peso');

INSERT INTO plan_sala_maquinas (codigo, zonas_habilitadas, evaluaciones_fisicas) VALUES ('FIT1024', 3, 2);
INSERT INTO plan_clases_grupales (codigo, clases_semanales, disciplina)         VALUES ('FIT2001', 5, 'Spinning');
