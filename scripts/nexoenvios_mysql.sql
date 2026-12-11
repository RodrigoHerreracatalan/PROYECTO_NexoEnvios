DROP DATABASE IF EXISTS nexoenvios;
CREATE DATABASE nexoenvios CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE nexoenvios;


CREATE TABLE tipo_envio (
                            id_tipo      INT          NOT NULL,
                            descripcion  VARCHAR(30)  NOT NULL,
                            CONSTRAINT pk_tipo_envio PRIMARY KEY (id_tipo),
                            CONSTRAINT uq_tipo_envio_descripcion UNIQUE (descripcion)
);


CREATE TABLE destino_envio (
                               id_destino   INT          NOT NULL,
                               descripcion  VARCHAR(30)  NOT NULL,
                               CONSTRAINT pk_destino_envio PRIMARY KEY (id_destino),
                               CONSTRAINT uq_destino_envio_descripcion UNIQUE (descripcion)
);


CREATE TABLE estado_envio (
                              id_estado    INT          NOT NULL,
                              descripcion  VARCHAR(30)  NOT NULL,
                              orden        INT          NOT NULL,
                              CONSTRAINT pk_estado_envio PRIMARY KEY (id_estado),
                              CONSTRAINT uq_estado_envio_descripcion UNIQUE (descripcion),
                              CONSTRAINT uq_estado_envio_orden UNIQUE (orden)
);


CREATE TABLE cliente (
                         id_cliente       INT           NOT NULL AUTO_INCREMENT,
                         rut              VARCHAR(15)   NOT NULL,
                         nombre_completo  VARCHAR(120)  NOT NULL,
                         correo           VARCHAR(120)  NOT NULL,
                         telefono         VARCHAR(9)    NOT NULL,
                         CONSTRAINT pk_cliente PRIMARY KEY (id_cliente),
                         CONSTRAINT uq_cliente_rut UNIQUE (rut),
                         CONSTRAINT ck_cliente_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
    );


CREATE TABLE envio (
                       codigo_seguimiento  VARCHAR(10)    NOT NULL,
                       id_cliente          INT            NOT NULL,
                       id_tipo             INT            NOT NULL,
                       id_destino          INT            NOT NULL,
                       id_estado           INT            NOT NULL DEFAULT 1,
                       peso_kg             DECIMAL(6,2)   NOT NULL,
                       fecha_envio         DATE           NOT NULL,
                       tipo_embalaje       VARCHAR(20)    NULL,
                       requiere_firma      BOOLEAN        NULL,
                       franja_horaria      VARCHAR(20)    NULL,
                       prioridad           INT            NULL,
                       garantia            BOOLEAN        NULL,
                       CONSTRAINT pk_envio PRIMARY KEY (codigo_seguimiento),
                       CONSTRAINT fk_envio_cliente FOREIGN KEY (id_cliente) REFERENCES cliente (id_cliente),
                       CONSTRAINT fk_envio_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_envio (id_tipo),
                       CONSTRAINT fk_envio_destino FOREIGN KEY (id_destino) REFERENCES destino_envio (id_destino),
                       CONSTRAINT fk_envio_estado FOREIGN KEY (id_estado) REFERENCES estado_envio (id_estado),
                       CONSTRAINT ck_envio_codigo CHECK (codigo_seguimiento REGEXP '^ENV-[0-9]{6}$'),
    CONSTRAINT ck_envio_peso CHECK (peso_kg > 0 AND peso_kg <= 50),
    CONSTRAINT ck_envio_embalaje CHECK (
        tipo_embalaje IS NULL OR tipo_embalaje IN ('Sobre', 'Caja pequeña', 'Caja mediana')
    ),
    CONSTRAINT ck_envio_franja CHECK (
        franja_horaria IS NULL OR franja_horaria IN ('Mañana', 'Tarde')
    ),
    CONSTRAINT ck_envio_prioridad CHECK (
        prioridad IS NULL OR prioridad BETWEEN 1 AND 3
    )
);


INSERT INTO tipo_envio (id_tipo, descripcion) VALUES (1, 'Estándar');
INSERT INTO tipo_envio (id_tipo, descripcion) VALUES (2, 'Express');

INSERT INTO destino_envio (id_destino, descripcion) VALUES (1, 'Santiago');
INSERT INTO destino_envio (id_destino, descripcion) VALUES (2, 'Región');

INSERT INTO estado_envio (id_estado, descripcion, orden) VALUES (1, 'En Bodega', 1);
INSERT INTO estado_envio (id_estado, descripcion, orden) VALUES (2, 'En Ruta', 2);
INSERT INTO estado_envio (id_estado, descripcion, orden) VALUES (3, 'Entregado', 3);