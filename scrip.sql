DROP DATABASE IF EXISTS cineventas;
CREATE DATABASE cineventas CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cineventas;
CREATE TABLE pelicula (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    tipo           VARCHAR(10)  NOT NULL,
    titulo         VARCHAR(100) NOT NULL,
    genero         VARCHAR(50)  NOT NULL,
    duracion       INT          NOT NULL,
    precio_base    INT          NOT NULL,
    resolucion     VARCHAR(20),
    incluye_lentes BOOLEAN
);


INSERT INTO pelicula (tipo, titulo, genero, duracion, precio_base, resolucion, incluye_lentes) VALUES
('HD', 'Machuca', 'Drama',    121, 4990, '1080p', NULL),
('3D', 'Avatar',  'Aventura', 162, 6990, NULL,    TRUE);

SELECT * FROM pelicula;