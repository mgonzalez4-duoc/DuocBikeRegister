-- =====================================================================
-- DuocBikeRegister · Script de creación de la base de datos
-- ---------------------------------------------------------------------
-- Proyecto : DuocBikeRegister (Desarrollo Orientado a Objetos, Duoc UC)
-- Motor    : MySQL 8 o superior. También funciona en el "MySQL" de XAMPP
--            (MariaDB 10.4 o superior).
-- Servidor : localhost, PUERTO 3307, usuario root sin contraseña.
-- Base     : duoc_bike_register (utf8mb4: acentos y ñ).
--
-- Cómo ejecutarlo:
--   Workbench : abrir el archivo y ejecutar completo (rayo, Ctrl+Shift+Enter).
--   phpMyAdmin: pestaña "SQL" (o "Importar"), pegar el script y "Continuar".
--   Consola   : mysql -u root -P 3307 < Crea_BD_proyecto.sql
--
-- CUIDADO: borra la base completa si ya existe, con todos sus datos.
-- Después se puede cargar datos-demo.sql (datos de prueba ficticios).
-- =====================================================================

DROP DATABASE IF EXISTS duoc_bike_register;

CREATE DATABASE duoc_bike_register
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE duoc_bike_register;


-- ---------------------------------------------------------------------
-- Tabla usuarios: los estudiantes registrados.
-- Clase Java: model/Usuario.   DAO: Repository/UsuarioDAO.
-- ---------------------------------------------------------------------
CREATE TABLE usuarios (
    rut       VARCHAR(8)    NOT NULL,   -- cuerpo del RUT, sin puntos ni DV: 12345678
    dv        CHAR(1)       NOT NULL,   -- digito verificador: 0-9 o K (Java lo guarda en mayuscula)
    nombre    VARCHAR(60)   NOT NULL,
    apellido  VARCHAR(60)   NOT NULL,
    carrera   VARCHAR(100)  NOT NULL,
    telefono  VARCHAR(15)   NULL,       -- opcional
    correo    VARCHAR(100)  NULL,       -- opcional

    -- RN-02: el RUT no se repite (es la clave primaria)
    CONSTRAINT pk_usuarios PRIMARY KEY (rut),

    -- El RUT tiene 7 u 8 numeros y el DV es un numero o la letra K.
    -- (El calculo del modulo 11 lo hace RutUtil en Java: RN-01.)
    CONSTRAINT ck_usuarios_rut CHECK (rut REGEXP '^[0-9]{7,8}$'),
    CONSTRAINT ck_usuarios_dv  CHECK (dv REGEXP '^[0-9K]$')
) ENGINE = InnoDB;


-- ---------------------------------------------------------------------
-- Tabla vehiculos: bicicletas y scooters, en una sola tabla.
-- Clases Java: model/Vehiculo (abstracta), Bicicleta y Scooter.
-- DAO: Repository/VehiculoDAO.
-- La columna "tipo" dice cual es. "aro" solo se usa en bicicletas y
-- "es_electrico" solo en scooters; la que no corresponde queda en NULL.
-- ---------------------------------------------------------------------
CREATE TABLE vehiculos (
    id            INT           NOT NULL AUTO_INCREMENT,
    rut_usuario   VARCHAR(8)    NOT NULL,   -- dueño del vehiculo
    tipo          VARCHAR(20)   NOT NULL,   -- 'Bicicleta' o 'Scooter'
    marca         VARCHAR(50)   NOT NULL,
    modelo        VARCHAR(50)   NOT NULL,
    color         VARCHAR(30)   NOT NULL,
    numero_serie  VARCHAR(100)  NOT NULL,
    aro           DECIMAL(3,1)  NULL,       -- solo bicicletas: 12 a 29 (ej. 27.5)
    es_electrico  BOOLEAN       NULL,       -- solo scooters: TRUE o FALSE

    CONSTRAINT pk_vehiculos PRIMARY KEY (id),

    -- RN-04: el numero de serie no se repite
    CONSTRAINT uk_vehiculos_serie UNIQUE (numero_serie),

    -- Si se elimina el estudiante, se eliminan sus vehiculos
    CONSTRAINT fk_vehiculos_usuario
        FOREIGN KEY (rut_usuario) REFERENCES usuarios (rut)
        ON DELETE CASCADE,

    CONSTRAINT ck_vehiculos_tipo CHECK (tipo IN ('Bicicleta', 'Scooter')),
    CONSTRAINT ck_vehiculos_aro  CHECK (aro IS NULL OR aro BETWEEN 12 AND 29),

    -- Cada tipo usa solo su columna propia
    CONSTRAINT ck_vehiculos_datos_tipo CHECK (
        (tipo = 'Bicicleta' AND aro IS NOT NULL AND es_electrico IS NULL)
        OR
        (tipo = 'Scooter' AND aro IS NULL AND es_electrico IS NOT NULL)
    )
) ENGINE = InnoDB;


-- ---------------------------------------------------------------------
-- Tabla registros_acceso: una fila por cada visita (ingreso y salida).
-- Clase Java: model/RegistroAcceso.   DAO: Repository/RegistroAccesoDAO.
-- fecha_salida NULL significa que el vehiculo sigue dentro.
-- ---------------------------------------------------------------------
CREATE TABLE registros_acceso (
    id             INT       NOT NULL AUTO_INCREMENT,
    vehiculo_id    INT       NOT NULL,
    fecha_ingreso  DATETIME  NOT NULL,
    fecha_salida   DATETIME  NULL,      -- NULL = sigue dentro (RN-07 la completa)

    CONSTRAINT pk_registros_acceso PRIMARY KEY (id),

    -- Si se elimina el vehiculo, se eliminan sus visitas
    CONSTRAINT fk_registros_vehiculo
        FOREIGN KEY (vehiculo_id) REFERENCES vehiculos (id)
        ON DELETE CASCADE,

    -- No se puede salir antes de entrar
    CONSTRAINT ck_registros_fechas
        CHECK (fecha_salida IS NULL OR fecha_salida >= fecha_ingreso)
) ENGINE = InnoDB;

-- Acelera las consultas de "vehiculos dentro" (fecha_salida IS NULL)
-- y las del Inicio (ingresos y salidas de hoy).
CREATE INDEX idx_registros_salida  ON registros_acceso (fecha_salida);
CREATE INDEX idx_registros_ingreso ON registros_acceso (fecha_ingreso);


-- ---------------------------------------------------------------------
-- Reglas de negocio que se controlan en Java (capa de servicios), no aqui:
--   RN-01 RUT valido (modulo 11) ............ RutUtil
--   RN-03 maximo 2 vehiculos por estudiante . RegistroService
--   RN-05 a RN-09 ingresos y salidas ........ AccesoService
--   RN-10 no eliminar si esta dentro ........ RegistroService
-- ---------------------------------------------------------------------
