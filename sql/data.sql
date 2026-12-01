-- Datos de prueba: usuarios, cines, salas y asientos.
-- Las peliculas NO se capturan aqui: el administrador las importa desde TMDB.

USE cinemex;

-- Contrasenas de prueba:  admin@cinemex.com / Admin123!   y   cliente@correo.com / Cliente123!
INSERT INTO usuario (nombre, correo, contrasena, rol) VALUES
('Administrador', 'admin@cinemex.com', 'pbkdf2$120000$IBkCg547KyBqzhBzHlewcw==$yk1ptCUVwA/a4rospmlEVNGYwNusmQQb2a9qcSlZDkg=', 'ADMINISTRADOR'),
('Cliente de Prueba', 'cliente@correo.com', 'pbkdf2$120000$5sT+EGMDB4v3lNq0Pt9S7g==$O97140UrSfHmwj3LsbYA9wCs4UJV4nmlueWN+3wbrsg=', 'CLIENTE');

INSERT INTO cine (nombre, direccion, ciudad) VALUES
('Cinemex Toluca Centro', 'Av. Independencia Poniente 100', 'Toluca'),
('Cinemex Metepec', 'Av. Tecnologico 500', 'Metepec'),
('Cinemex Polanco', 'Av. Ejercito Nacional 800', 'Ciudad de Mexico');

-- Cada cine tiene una sala tradicional y una VIP (5 filas x 8 asientos = 40 lugares)
INSERT INTO sala (id_cine, nombre, capacidad, tipo_sala)
SELECT id_cine, 'Sala 1', 40, 'Tradicional' FROM cine;

INSERT INTO sala (id_cine, nombre, capacidad, tipo_sala)
SELECT id_cine, 'Sala 2', 40, 'VIP' FROM cine;

-- Se generan los asientos de todas las salas: filas A-E y numeros del 1 al 8
INSERT INTO asiento (id_sala, fila, numero, tipo)
SELECT s.id_sala, f.fila, n.numero, IF(s.tipo_sala = 'VIP', 'VIP', 'Estandar')
FROM sala s
CROSS JOIN (SELECT 'A' AS fila UNION ALL SELECT 'B' UNION ALL SELECT 'C'
            UNION ALL SELECT 'D' UNION ALL SELECT 'E') f
CROSS JOIN (SELECT 1 AS numero UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
            UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8) n;
