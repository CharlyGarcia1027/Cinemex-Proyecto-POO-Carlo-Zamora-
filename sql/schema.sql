-- Esquema de la base de datos del clon de Cinemex
-- Se puede ejecutar completo en MySQL 8 (Docker o nube).

CREATE DATABASE IF NOT EXISTS cinemex
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE cinemex;

-- Si ya existian las tablas se borran en orden inverso a sus llaves foraneas
DROP TABLE IF EXISTS boleto;
DROP TABLE IF EXISTS pago;
DROP TABLE IF EXISTS compra;
DROP TABLE IF EXISTS funcion;
DROP TABLE IF EXISTS asiento;
DROP TABLE IF EXISTS sala;
DROP TABLE IF EXISTS cine;
DROP TABLE IF EXISTS pelicula;
DROP TABLE IF EXISTS genero;
DROP TABLE IF EXISTS usuario;

-- Usuario, Cliente y Administrador comparten tabla; la columna rol los distingue.
CREATE TABLE usuario (
    id_usuario  INT AUTO_INCREMENT PRIMARY KEY,
    nombre      VARCHAR(100) NOT NULL,
    correo      VARCHAR(120) NOT NULL UNIQUE,
    contrasena  VARCHAR(255) NOT NULL,   -- hash PBKDF2, nunca la contrasena en texto
    rol         ENUM('CLIENTE', 'ADMINISTRADOR') NOT NULL DEFAULT 'CLIENTE'
);

-- Catalogo de generos que viene de TMDB (/genre/movie/list)
CREATE TABLE genero (
    id_genero   INT PRIMARY KEY,         -- mismo id que usa TMDB
    nombre      VARCHAR(60) NOT NULL
);

CREATE TABLE pelicula (
    id_pelicula   INT AUTO_INCREMENT PRIMARY KEY,
    tmdb_id       INT NOT NULL UNIQUE,   -- evita importar dos veces la misma pelicula
    nombre        VARCHAR(200) NOT NULL,
    sinopsis      TEXT,
    duracion      INT NOT NULL DEFAULT 0,
    clasificacion VARCHAR(10) NOT NULL DEFAULT 'N/D',
    genero        VARCHAR(200),
    poster_path   VARCHAR(200),
    disponible    BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT chk_pelicula_duracion CHECK (duracion >= 0)
);

CREATE TABLE cine (
    id_cine    INT AUTO_INCREMENT PRIMARY KEY,
    nombre     VARCHAR(100) NOT NULL,
    direccion  VARCHAR(200) NOT NULL,
    ciudad     VARCHAR(80)  NOT NULL
);

-- Composicion Cine-Sala: si se borra el cine se borran sus salas
CREATE TABLE sala (
    id_sala    INT AUTO_INCREMENT PRIMARY KEY,
    id_cine    INT NOT NULL,
    nombre     VARCHAR(50) NOT NULL,
    capacidad  INT NOT NULL,
    tipo_sala  VARCHAR(30) NOT NULL DEFAULT 'Tradicional',
    CONSTRAINT fk_sala_cine FOREIGN KEY (id_cine) REFERENCES cine (id_cine) ON DELETE CASCADE,
    CONSTRAINT uq_sala_nombre UNIQUE (id_cine, nombre),
    CONSTRAINT chk_sala_capacidad CHECK (capacidad > 0)
);

-- Composicion Sala-Asiento
CREATE TABLE asiento (
    id_asiento INT AUTO_INCREMENT PRIMARY KEY,
    id_sala    INT NOT NULL,
    fila       VARCHAR(2) NOT NULL,
    numero     INT NOT NULL,
    tipo       VARCHAR(20) NOT NULL DEFAULT 'Estandar',
    CONSTRAINT fk_asiento_sala FOREIGN KEY (id_sala) REFERENCES sala (id_sala) ON DELETE CASCADE,
    CONSTRAINT uq_asiento_lugar UNIQUE (id_sala, fila, numero)
);

-- RN01: una funcion tiene una sola pelicula y una sola sala
CREATE TABLE funcion (
    id_funcion  INT AUTO_INCREMENT PRIMARY KEY,
    id_pelicula INT NOT NULL,
    id_sala     INT NOT NULL,
    fecha_hora  DATETIME NOT NULL,
    precio      DECIMAL(8,2) NOT NULL,
    disponible  BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_funcion_pelicula FOREIGN KEY (id_pelicula) REFERENCES pelicula (id_pelicula),
    CONSTRAINT fk_funcion_sala FOREIGN KEY (id_sala) REFERENCES sala (id_sala),
    CONSTRAINT chk_funcion_precio CHECK (precio > 0),
    INDEX idx_funcion_fecha (fecha_hora)
);

-- RN03: toda compra pertenece a un cliente registrado
CREATE TABLE compra (
    id_compra  INT AUTO_INCREMENT PRIMARY KEY,
    id_cliente INT NOT NULL,
    fecha      DATETIME NOT NULL,
    total      DECIMAL(10,2) NOT NULL,
    estado     VARCHAR(20) NOT NULL,
    CONSTRAINT fk_compra_cliente FOREIGN KEY (id_cliente) REFERENCES usuario (id_usuario)
);

-- Composicion Compra-Pago (1 a 1)
CREATE TABLE pago (
    id_pago    INT AUTO_INCREMENT PRIMARY KEY,
    id_compra  INT NOT NULL UNIQUE,
    monto      DECIMAL(10,2) NOT NULL,
    estado     VARCHAR(20) NOT NULL,
    fecha      DATETIME NOT NULL,
    CONSTRAINT fk_pago_compra FOREIGN KEY (id_compra) REFERENCES compra (id_compra) ON DELETE CASCADE
);

-- RN02 y RN08: la llave unica (id_funcion, id_asiento) impide vender dos veces el mismo
-- asiento en una funcion, incluso si dos clientes compran al mismo tiempo (RNF04).
CREATE TABLE boleto (
    id_boleto  INT AUTO_INCREMENT PRIMARY KEY,
    id_compra  INT NOT NULL,
    id_funcion INT NOT NULL,
    id_asiento INT NOT NULL,
    precio     DECIMAL(8,2) NOT NULL,
    estado     VARCHAR(20) NOT NULL,
    codigo     VARCHAR(20) NOT NULL UNIQUE,
    CONSTRAINT fk_boleto_compra FOREIGN KEY (id_compra) REFERENCES compra (id_compra) ON DELETE CASCADE,
    CONSTRAINT fk_boleto_funcion FOREIGN KEY (id_funcion) REFERENCES funcion (id_funcion),
    CONSTRAINT fk_boleto_asiento FOREIGN KEY (id_asiento) REFERENCES asiento (id_asiento),
    CONSTRAINT uq_boleto_funcion_asiento UNIQUE (id_funcion, id_asiento)
);
