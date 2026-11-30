-- ========================================================
-- SCRIPT DE BASE DE DATOS (MySQL)
-- Proyecto: CRUD Fútbol
-- Base de datos: ejemplo
-- ========================================================

CREATE DATABASE IF NOT EXISTS ejemplo DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ejemplo;


DROP TABLE IF EXISTS partido;
DROP TABLE IF EXISTS equipo;
DROP TABLE IF EXISTS liga;

CREATE TABLE liga (
  id INT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(255) NULL DEFAULT NULL,
  pais VARCHAR(255) NULL DEFAULT NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


CREATE TABLE equipo (
  id INT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(255) NULL DEFAULT NULL,
  liga_id INT NULL DEFAULT NULL,
  PRIMARY KEY (id),
  KEY fk_equipo_liga (liga_id),
  CONSTRAINT fk_equipo_liga FOREIGN KEY (liga_id) REFERENCES liga (id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Tabla Partido
CREATE TABLE partido (
  id INT NOT NULL AUTO_INCREMENT,
  fecha DATE NULL DEFAULT NULL,
  goles_local INT NULL DEFAULT NULL,
  goles_visitante INT NULL DEFAULT NULL,
  equipo_local_id INT NULL DEFAULT NULL,
  equipo_visitante_id INT NULL DEFAULT NULL,
  liga_id INT NULL DEFAULT NULL,
  PRIMARY KEY (id),
  KEY fk_partido_local (equipo_local_id),
  KEY fk_partido_visitante (equipo_visitante_id),
  KEY fk_partido_liga (liga_id),
  CONSTRAINT fk_partido_local FOREIGN KEY (equipo_local_id) REFERENCES equipo (id) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_partido_visitante FOREIGN KEY (equipo_visitante_id) REFERENCES equipo (id) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_partido_liga FOREIGN KEY (liga_id) REFERENCES liga (id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- DATOS INICIALES

INSERT INTO liga (id, nombre, pais) VALUES
(1, 'Liga 1 Perú', 'Perú'),
(2, 'Argentina', 'Argentina'),
(3, 'Brasileirão', 'Brasil'),
(4, 'Premier League', 'Inglaterra'),
(5, 'LaLiga', 'España'),
(6, 'Serie A', 'Italia');

-- Liga 1 Perú (id = 1)
INSERT INTO equipo (nombre, liga_id) VALUES
('Universitario de Deportes', 1),
('Alianza Lima', 1),
('Sporting Cristal', 1),
('FBC Melgar', 1),
('Cienciano', 1),
('Cusco FC', 1),
('Sport Huancayo', 1),
('ADT de Tarma', 1);

-- Argentina (id = 2)
INSERT INTO equipo (nombre, liga_id) VALUES
('River Plate', 2),
('Boca Juniors', 2),
('Racing Club', 2),
('Independiente', 2),
('San Lorenzo', 2),
('Vélez Sarsfield', 2),
('Estudiantes de La Plata', 2),
('Newell\'s Old Boys', 2);

-- Brasileirão (id = 3)
INSERT INTO equipo (nombre, liga_id) VALUES
('Flamengo', 3),
('Palmeiras', 3),
('São Paulo FC', 3),
('Corinthians', 3),
('Fluminense', 3),
('Atlético Mineiro', 3),
('Grêmio', 3),
('Internacional', 3);

-- Premier League (id = 4)
INSERT INTO equipo (nombre, liga_id) VALUES
('Manchester City', 4),
('Arsenal FC', 4),
('Liverpool FC', 4),
('Manchester United', 4),
('Chelsea FC', 4),
('Tottenham Hotspur', 4),
('Aston Villa', 4),
('Newcastle United', 4);

-- LaLiga (id = 5)
INSERT INTO equipo (nombre, liga_id) VALUES
('Real Madrid', 5),
('FC Barcelona', 5),
('Atlético de Madrid', 5),
('Athletic Club', 5),
('Real Sociedad', 5),
('Real Betis', 5),
('Villarreal CF', 5),
('Sevilla FC', 5);

-- Serie A (id = 6)
INSERT INTO equipo (nombre, liga_id) VALUES
('Inter de Milán', 6),
('AC Milan', 6),
('Juventus', 6),
('Napoli', 6),
('AS Roma', 6),
('SS Lazio', 6),
('Atalanta', 6),
('Fiorentina', 6);