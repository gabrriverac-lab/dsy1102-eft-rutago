CREATE DATABASE rutago;
USE rutago;

    CREATE TABLE tipo_viaje (
        id_tipo             INT             NOT NULL PRIMARY KEY,
        descripcion         VARCHAR(30)     NOT NULL UNIQUE
    );



CREATE TABLE pasajero(
    rut                     VARCHAR(10)     NOT NULL PRIMARY KEY,
    nombre_completo         VARCHAR(100)    NOT NULL,
    telefono                VARCHAR(9)      NOT NULL

    );



CREATE TABLE viaje(
    id_viaje                VARCHAR(7)      NOT NULL NOT NULL PRIMARY KEY ,
    rut_pasajero            VARCHAR(10)     NOT NULL,
    id_tipo                 INT             NOT NULL,
    distancia_km            DECIMAL(6,2)    NOT NULL,
    destino                 VARCHAR(150)    NOT NULL,
    estado                  VARCHAR(20)     NOT NULL,
    cantidad_pasajeros      INT             NULL,
    metodo_pago             VARCHAR(20)     NULL,
    nivel_urgencia          VARCHAR(10)     NULL,
    tiempo_max_espera       INT             NULL,
    cantidad_maletas        INT             NULL,
    requiere_ayuda_carga    BOOLEAN         NULL,
    FOREIGN KEY (rut_pasajero)  REFERENCES pasajero (rut),
    FOREIGN KEY (id_tipo)       REFERENCES tipo_viaje(id_tipo)
);


INSERT INTO tipo_viaje (id_tipo, descripcion) VALUES (1, 'Viaje estandar');
INSERT INTO tipo_viaje (id_tipo, descripcion) VALUES (2, 'Viaje Prioritario');
INSERT INTO tipo_viaje (id_tipo, descripcion) VALUES (3, 'Viaje Van');