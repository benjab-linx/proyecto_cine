
DROP DATABASE IF EXISTS cineventas;
CREATE DATABASE cineventas CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cineventas;


CREATE TABLE tipo_pelicula (
    id      INT PRIMARY KEY,
    nombre  VARCHAR(10) NOT NULL UNIQUE
);

INSERT INTO tipo_pelicula (id, nombre) VALUES
    (1, 'HD'),
    (2, '3D');


CREATE TABLE distribuidora (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    rut       VARCHAR(12)  NOT NULL UNIQUE,
    nombre    VARCHAR(100) NOT NULL,
    telefono  CHAR(9)      NOT NULL,
    CONSTRAINT chk_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
    );


CREATE TABLE pelicula (
    id   INT AUTO_INCREMENT PRIMARY KEY,
    codigo    VARCHAR(8)   NULL UNIQUE,
    id_tipo    INT          NOT NULL,
    titulo   VARCHAR(100) NOT NULL,
    genero   VARCHAR(50)  NOT NULL,
    duracion   INT   NOT NULL,
    precio_base    INT   NOT NULL,
    estado  ENUM('Por estrenar', 'En cartelera', 'Fuera de cartelera')
        NOT NULL DEFAULT 'Por estrenar',
    id_distribuidora  INT          NULL,
    CONSTRAINT fk_pelicula_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_pelicula(id),
    CONSTRAINT fk_pelicula_distribuidora FOREIGN KEY (id_distribuidora)
    REFERENCES distribuidora(id),
    CONSTRAINT chk_codigo   CHECK (codigo IS NULL OR codigo REGEXP '^[A-Z]{3}-[0-9]{4}$'),
    CONSTRAINT chk_duracion CHECK (duracion BETWEEN 60 AND 240),
    CONSTRAINT chk_precio   CHECK (precio_base BETWEEN 1000 AND 20000),
    CONSTRAINT chk_genero   CHECK (genero IN ('Acción','Drama','Comedia','Terror','Aventura','Animación'))
);


CREATE TABLE pelicula_hd (
    id_pelicula  INT PRIMARY KEY,
    resolucion   ENUM('720p', '1080p', '4K') NOT NULL,
    audio        ENUM('Estéreo', '5.1', '7.1') NULL,
    CONSTRAINT fk_hd_pelicula FOREIGN KEY (id_pelicula)
    REFERENCES pelicula(id) ON DELETE CASCADE
);


CREATE TABLE pelicula_3d (
    id_pelicula     INT PRIMARY KEY,
    incluye_lentes  BOOLEAN NOT NULL,
    tecnologia      ENUM('RealD', 'IMAX 3D', 'Dolby 3D') NULL,
    CONSTRAINT fk_3d_pelicula FOREIGN KEY (id_pelicula)
    REFERENCES pelicula(id) ON DELETE CASCADE
);


INSERT INTO distribuidora (rut, nombre, telefono) VALUES
    ('76123456-7', 'Distribuidora Andes Films', '912345678'),
    ('77987654-3', 'Pacífico Cine Ltda.',       '987654321');

INSERT INTO pelicula (codigo, id_tipo, titulo, genero, duracion, precio_base, estado, id_distribuidora) VALUES
('PEL-0001', 1, 'El Faro del Sur',     'Drama',     121, 4990, 'En cartelera', 1),
('PEL-0002', 2, 'Viaje a Nébula',      'Aventura',  162, 6990, 'Por estrenar', 2),
('PEL-0003', 1, 'Risas en Valparaíso', 'Comedia',    98, 3990, 'En cartelera', 1);

INSERT INTO pelicula_hd (id_pelicula, resolucion, audio) VALUES
    (1, '1080p', '5.1'),
    (3, '4K',    'Estéreo');

INSERT INTO pelicula_3d (id_pelicula, incluye_lentes, tecnologia) VALUES
    (2, TRUE, 'IMAX 3D');


SELECT p.id, p.codigo, t.nombre AS tipo, p.titulo, p.estado, d.nombre AS distribuidora,
       hd.resolucion, d3.incluye_lentes
FROM pelicula p
         JOIN tipo_pelicula t      ON p.id_tipo = t.id
         LEFT JOIN distribuidora d ON p.id_distribuidora = d.id
         LEFT JOIN pelicula_hd hd  ON p.id = hd.id_pelicula
         LEFT JOIN pelicula_3d d3  ON p.id = d3.id_pelicula
ORDER BY p.id;