-- =====================================================================
-- DuocBikeRegister · Datos de prueba (ficticios, con RUT validos)
-- Ejecutar DESPUES de Crea_BD_proyecto.sql, con la base recien creada.
-- Las fechas se calculan desde NOW(): el Inicio siempre muestra datos de "hoy".
-- =====================================================================
USE duoc_bike_register;
SET NAMES utf8mb4;   -- para que los acentos y la ñ se guarden bien

-- 8 estudiantes
INSERT INTO usuarios (rut, dv, nombre, apellido, carrera, telefono, correo) VALUES
('12345678', '5', 'Ana', 'Pérez', 'Ingeniería en Informática', '912345678', 'ana.perez@duocuc.cl'),
('11111111', '1', 'Bruno', 'Soto', 'Diseño Gráfico', NULL, 'bruno.soto@duocuc.cl'),
('22222222', '2', 'Carla', 'Muñoz', 'Analista Programador', '987654321', NULL),
('15432198', '5', 'Diego', 'Fuentes', 'Ingeniería en Informática', '934567812', 'diego.fuentes@duocuc.cl'),
('18765432', '7', 'Elena', 'Vargas', 'Técnico en Enfermería', NULL, NULL),
('19876543', '0', 'Felipe', 'Rojas', 'Ingeniería en Construcción', '956781234', 'felipe.rojas@duocuc.cl'),
('17654321', '3', 'Gonzalo', 'Pino', 'Diseño de Ambientes', NULL, 'gonzalo.pino@duocuc.cl'),
('20123456', '5', 'Hugo', 'Castro', 'Analista Programador', '978123456', NULL);

-- 9 vehiculos (Ana y Elena tienen 2; Hugo no tiene)
INSERT INTO vehiculos (rut_usuario, tipo, marca, modelo, color, numero_serie, aro, es_electrico) VALUES
('12345678', 'Bicicleta', 'Trek', 'Marlin 5', 'Negro', 'TRK-2024-001', 29.0, NULL),
('12345678', 'Scooter', 'Xiaomi', 'Mi 4 Pro', 'Gris', 'XMI-4P-0001', NULL, TRUE),
('11111111', 'Bicicleta', 'Oxford', 'Mercury', 'Rojo', 'OXF-MER-777', 26.0, NULL),
('22222222', 'Scooter', 'Razor', 'A5 Lux', 'Azul', 'RZR-A5-123', NULL, FALSE),
('15432198', 'Bicicleta', 'Giant', 'Talon 3', 'Verde', 'GNT-TAL-300', 27.5, NULL),
('18765432', 'Scooter', 'Xiaomi', 'Mi 3', 'Negro', 'XMI-3-0042', NULL, TRUE),
('18765432', 'Bicicleta', 'Trek', 'FX 2', 'Blanco', 'TRK-FX2-118', 28.0, NULL),
('19876543', 'Bicicleta', 'Bianchi', 'Magma', 'Celeste', 'BIA-MAG-551', 29.0, NULL),
('17654321', 'Bicicleta', 'Oxford', 'Spine', 'Negro', 'OXF-SPN-090', 26.0, NULL);

-- 9 visitas. El vehiculo se busca por su numero de serie, asi no depende de los id.
-- Quedan DENTRO: Ana (bici), Carla (scooter), Diego (bici) y Gonzalo (bici, hace 14 h: permanencia larga).
INSERT INTO registros_acceso (vehiculo_id, fecha_ingreso, fecha_salida)
SELECT id, NOW() - INTERVAL 30 HOUR, NOW() - INTERVAL 24 HOUR FROM vehiculos WHERE numero_serie = 'XMI-4P-0001';
INSERT INTO registros_acceso (vehiculo_id, fecha_ingreso, fecha_salida)
SELECT id, NOW() - INTERVAL 27 HOUR, NOW() - INTERVAL 22 HOUR FROM vehiculos WHERE numero_serie = 'BIA-MAG-551';
INSERT INTO registros_acceso (vehiculo_id, fecha_ingreso, fecha_salida)
SELECT id, NOW() - INTERVAL 14 HOUR, NULL FROM vehiculos WHERE numero_serie = 'OXF-SPN-090';
INSERT INTO registros_acceso (vehiculo_id, fecha_ingreso, fecha_salida)
SELECT id, NOW() - INTERVAL 6 HOUR, NOW() - INTERVAL 70 MINUTE FROM vehiculos WHERE numero_serie = 'OXF-MER-777';
INSERT INTO registros_acceso (vehiculo_id, fecha_ingreso, fecha_salida)
SELECT id, NOW() - INTERVAL 3 HOUR, NOW() - INTERVAL 50 MINUTE FROM vehiculos WHERE numero_serie = 'XMI-3-0042';
INSERT INTO registros_acceso (vehiculo_id, fecha_ingreso, fecha_salida)
SELECT id, NOW() - INTERVAL 150 MINUTE, NULL FROM vehiculos WHERE numero_serie = 'GNT-TAL-300';
INSERT INTO registros_acceso (vehiculo_id, fecha_ingreso, fecha_salida)
SELECT id, NOW() - INTERVAL 140 MINUTE, NOW() - INTERVAL 20 MINUTE FROM vehiculos WHERE numero_serie = 'BIA-MAG-551';
INSERT INTO registros_acceso (vehiculo_id, fecha_ingreso, fecha_salida)
SELECT id, NOW() - INTERVAL 40 MINUTE, NULL FROM vehiculos WHERE numero_serie = 'RZR-A5-123';
INSERT INTO registros_acceso (vehiculo_id, fecha_ingreso, fecha_salida)
SELECT id, NOW() - INTERVAL 5 MINUTE, NULL FROM vehiculos WHERE numero_serie = 'TRK-2024-001';

-- Comprobacion: debe mostrar 8, 9, 9 y 4
SELECT
  (SELECT COUNT(rut) FROM usuarios)                              AS estudiantes,
  (SELECT COUNT(id)  FROM vehiculos)                             AS vehiculos,
  (SELECT COUNT(id)  FROM registros_acceso)                      AS visitas,
  (SELECT COUNT(id)  FROM registros_acceso WHERE fecha_salida IS NULL) AS dentro_ahora;
