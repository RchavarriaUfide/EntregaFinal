-- Base de datos de Fidness (MySQL). Ejecutar completo en MySQL Workbench o en la consola: mysql -u root -p < base_de_datos.sql
-- OJO: borra la base de datos fidness y la vuelve a crear con los datos de prueba
DROP DATABASE IF EXISTS fidness;
CREATE DATABASE fidness CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE fidness;

CREATE TABLE usuario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre_usuario VARCHAR(50) NOT NULL UNIQUE,
    contrasena VARCHAR(50) NOT NULL
);

-- El tipo (Pierna, Espalda o Brazo) define la subclase que se crea en el programa
CREATE TABLE ejercicio (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    instrucciones TEXT NOT NULL,
    url_video VARCHAR(255)
);

CREATE TABLE rutina (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    id_usuario INT NOT NULL,
    FOREIGN KEY (id_usuario) REFERENCES usuario(id)
);

-- Tabla intermedia, asi un mismo ejercicio puede estar en varias rutinas
CREATE TABLE rutina_ejercicio (
    id_rutina INT NOT NULL,
    id_ejercicio INT NOT NULL,
    PRIMARY KEY (id_rutina, id_ejercicio),
    FOREIGN KEY (id_rutina) REFERENCES rutina(id),
    FOREIGN KEY (id_ejercicio) REFERENCES ejercicio(id)
);

-- Datos de ejemplo (los mismos que antes estaban precargados en el codigo)
INSERT INTO usuario (nombre_usuario, contrasena) VALUES ('Romario', '1234');
INSERT INTO usuario (nombre_usuario, contrasena) VALUES ('Ana', 'abcd');
INSERT INTO usuario (nombre_usuario, contrasena) VALUES ('Carlos', '1111');

INSERT INTO ejercicio (nombre, tipo, instrucciones, url_video) VALUES
('Sentadilla', 'Pierna', '1. Pies al ancho de los hombros.\n2. Baja las caderas como si te sentaras.\n3. Mantén la espalda recta.\n4. Sube empujando con los talones.', 'https://fidness.com/videos/sentadilla'),
('Zancada', 'Pierna', '1. Da un paso largo al frente.\n2. Baja hasta que ambas rodillas formen 90 grados.\n3. Empuja con el pie delantero para volver.', 'https://fidness.com/videos/zancada'),
('Prensa de pierna', 'Pierna', '1. Siéntate en la máquina con la espalda apoyada.\n2. Empuja la plataforma sin bloquear las rodillas.\n3. Regresa de forma controlada.', 'https://fidness.com/videos/prensa'),
('Remo con mancuerna', 'Espalda', '1. Apoya una rodilla y una mano en el banco.\n2. Jala la mancuerna hacia la cadera.\n3. Baja lentamente.', 'https://fidness.com/videos/remo'),
('Dominadas', 'Espalda', '1. Agarra la barra con las palmas al frente.\n2. Sube hasta que el mentón pase la barra.\n3. Baja con control.', 'https://fidness.com/videos/dominadas'),
('Jalón al pecho', 'Espalda', '1. Siéntate y sujeta la barra ancha.\n2. Jala la barra hacia el pecho.\n3. Regresa despacio.', 'https://fidness.com/videos/jalon'),
('Curl de bíceps', 'Brazo', '1. De pie, con una mancuerna en cada mano.\n2. Flexiona los codos subiendo las mancuernas.\n3. Baja sin balancear el cuerpo.', 'https://fidness.com/videos/curl'),
('Fondos de tríceps', 'Brazo', '1. Apoya las manos en un banco detrás de ti.\n2. Baja flexionando los codos.\n3. Sube extendiendo los brazos.', 'https://fidness.com/videos/fondos');
