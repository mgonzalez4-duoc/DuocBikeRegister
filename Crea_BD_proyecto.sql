CREATE DATABASE IF NOT EXISTS duoc_bike_register
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE duoc_bike_register;

CREATE TABLE IF NOT EXISTS usuarios (
    rut       VARCHAR(8)   NOT NULL,          -- sin puntos ni DV
    dv        CHAR(1)      NOT NULL,          -- 0-9 o K
    nombre    VARCHAR(60)  NOT NULL,
    apellido  VARCHAR(60)  NOT NULL,
    carrera   VARCHAR(100) NOT NULL,
    telefono  VARCHAR(15),
    correo    VARCHAR(100),
    PRIMARY KEY (rut)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS vehiculos (
    id            INT          NOT NULL AUTO_INCREMENT,
    rut_usuario   VARCHAR(8)   NOT NULL,      -- dueño del vehículo
    tipo          VARCHAR(20)  NOT NULL,      -- Bicicleta o Scooter
    marca         VARCHAR(50)  NOT NULL,
    modelo        VARCHAR(50)  NOT NULL,
    color         VARCHAR(30)  NOT NULL,
    numero_serie  VARCHAR(100) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_vehiculo_serie (numero_serie),
    CONSTRAINT fk_vehiculo_usuario
        FOREIGN KEY (rut_usuario) REFERENCES usuarios (rut)
) ENGINE = InnoDB;