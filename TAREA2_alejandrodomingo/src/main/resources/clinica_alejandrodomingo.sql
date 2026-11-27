-- =====================================================================
-- BASE DE DATOS: clinica_alejandrodomingo  (Tarea 2 - Acceso a Datos)
-- Se puede importar entera: borra la BD si ya existia y la crea de cero.
-- =====================================================================
-- El fichero esta en UTF-8: asi se importan bien las tildes con cualquier cliente
SET NAMES utf8mb4;

DROP DATABASE IF EXISTS clinica_alejandrodomingo;
CREATE DATABASE clinica_alejandrodomingo CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE clinica_alejandrodomingo;

-- =====================================================================
-- 1. EMPLEADOS
-- Herencia Empleado -> Secretario / Enfermero / Cirujano:
-- una tabla para el padre (datos comunes) y una por cada hijo (datos propios),
-- unidas por el mismo id ("tabla por subclase").
-- =====================================================================
CREATE TABLE empleado (
	id          INT AUTO_INCREMENT PRIMARY KEY,
	nombre      VARCHAR(100) NOT NULL,
	telefono    CHAR(9)      NOT NULL,
	email       VARCHAR(100) NOT NULL,
	nif_nie     CHAR(9)      NOT NULL UNIQUE,
	direccion   VARCHAR(150) NOT NULL,
	tipo        ENUM('SECRETARIADO','ENFERMERIA','CIRUGIA') NOT NULL
);

CREATE TABLE secretario (
	id_empleado        INT PRIMARY KEY,
	anios_experiencia  INT NOT NULL DEFAULT 0 CHECK (anios_experiencia >= 0),
	FOREIGN KEY (id_empleado) REFERENCES empleado(id) ON DELETE CASCADE
);

CREATE TABLE enfermero (
	id_empleado  INT PRIMARY KEY,
	categoria    ENUM('A','B','C') NOT NULL,
	FOREIGN KEY (id_empleado) REFERENCES empleado(id) ON DELETE CASCADE
);

CREATE TABLE cirujano (
	id_empleado  INT PRIMARY KEY,
	FOREIGN KEY (id_empleado) REFERENCES empleado(id) ON DELETE CASCADE
);

-- Credenciales de acceso: una por empleado. El usuario es unico en el sistema.
-- El perfil NO se guarda aqui: se saca de empleado.tipo (asi no hay datos repetidos).
-- El admin NO esta en la BD: sus credenciales van en application.properties.
CREATE TABLE credencial (
	usuario      VARCHAR(50) PRIMARY KEY,
	password     VARCHAR(50) NOT NULL,
	id_empleado  INT NOT NULL UNIQUE,
	FOREIGN KEY (id_empleado) REFERENCES empleado(id) ON DELETE CASCADE
);

-- Especialidades: lista fija del enunciado (ids fijos, sin AUTO_INCREMENT)
CREATE TABLE especialidad (
	id      INT PRIMARY KEY,
	nombre  VARCHAR(50) NOT NULL UNIQUE
);

-- Relacion N:M cirujano <-> especialidad
CREATE TABLE cirujano_especialidad (
	id_cirujano      INT,
	id_especialidad  INT,
	PRIMARY KEY (id_cirujano, id_especialidad),
	FOREIGN KEY (id_cirujano)     REFERENCES cirujano(id_empleado) ON DELETE CASCADE,
	FOREIGN KEY (id_especialidad) REFERENCES especialidad(id)
);

-- =====================================================================
-- 2. PACIENTES E HISTORIAL
-- =====================================================================
CREATE TABLE paciente (
	id                INT AUTO_INCREMENT PRIMARY KEY,
	nombre            VARCHAR(100) NOT NULL,
	fecha_nacimiento  DATE         NOT NULL,
	telefono          CHAR(9)      NOT NULL,
	email             VARCHAR(100) NOT NULL,
	direccion         VARCHAR(150) NOT NULL,
	nif_nie           CHAR(9)      NOT NULL UNIQUE
);

-- Relacion 1:1 paciente <-> historial (UNIQUE en id_paciente)
CREATE TABLE historial (
	n_historial  INT AUTO_INCREMENT PRIMARY KEY,
	descripcion  VARCHAR(255),
	id_paciente  INT NOT NULL UNIQUE,
	FOREIGN KEY (id_paciente) REFERENCES paciente(id) ON DELETE CASCADE
);

-- Alergias de cada historial (N:M). Las alergias viven en FICHEROS (CU3),
-- asi que id_alergia guarda el id de la alergia pero NO puede ser clave foranea.
CREATE TABLE historial_alergia (
	n_historial  INT,
	id_alergia   INT,
	PRIMARY KEY (n_historial, id_alergia),
	FOREIGN KEY (n_historial) REFERENCES historial(n_historial) ON DELETE CASCADE
);

-- =====================================================================
-- 3. TRATAMIENTOS Y CITAS (del diagrama de clases; se usaran en tareas futuras)
-- Herencia Cita -> Revision / Intervencion: misma estrategia que empleados.
-- =====================================================================
CREATE TABLE tratamiento (
	id              INT AUTO_INCREMENT PRIMARY KEY,
	nombre          VARCHAR(100) NOT NULL,
	fecha_inicio    DATE         NOT NULL,
	consentimiento  BOOLEAN      NOT NULL DEFAULT FALSE,
	informe         TEXT,
	id_paciente     INT NOT NULL,
	FOREIGN KEY (id_paciente) REFERENCES paciente(id) ON DELETE CASCADE
);

CREATE TABLE cita (
	id              INT AUTO_INCREMENT PRIMARY KEY,
	fecha_hora      DATETIME NOT NULL,
	anotaciones     TEXT     NOT NULL,
	tipo            ENUM('REVISION','INTERVENCION') NOT NULL,
	id_tratamiento  INT NOT NULL,
	FOREIGN KEY (id_tratamiento) REFERENCES tratamiento(id) ON DELETE CASCADE
);

CREATE TABLE revision (
	id_cita       INT PRIMARY KEY,
	id_enfermero  INT,
	FOREIGN KEY (id_cita)      REFERENCES cita(id) ON DELETE CASCADE,
	FOREIGN KEY (id_enfermero) REFERENCES enfermero(id_empleado)
);

CREATE TABLE intervencion (
	id_cita           INT PRIMARY KEY,
	duracion_minutos  INT NOT NULL CHECK (duracion_minutos > 0),
	id_enfermero      INT NOT NULL,
	FOREIGN KEY (id_cita)      REFERENCES cita(id) ON DELETE CASCADE,
	FOREIGN KEY (id_enfermero) REFERENCES enfermero(id_empleado)
);

-- Cirujanos de cada intervencion (1 o 2: se valida en el programa)
CREATE TABLE intervencion_cirujano (
	id_intervencion  INT,
	id_cirujano      INT,
	PRIMARY KEY (id_intervencion, id_cirujano),
	FOREIGN KEY (id_intervencion) REFERENCES intervencion(id_cita) ON DELETE CASCADE,
	FOREIGN KEY (id_cirujano)     REFERENCES cirujano(id_empleado)
);

-- =====================================================================
-- 4. DATOS INICIALES
-- =====================================================================
INSERT INTO especialidad (id, nombre) VALUES
	(1, 'Odontología'), (2, 'Fisioterapia'), (3, 'Ginecología'), (4, 'Cirugía plástica'),
	(5, 'Digestivo'), (6, 'Cirugía pediátrica'), (7, 'Radiología'), (8, 'Geriatría');

-- Los usuarios del credenciales.txt de la tarea 1 (datos personales de ejemplo)
INSERT INTO empleado (id, nombre, telefono, email, nif_nie, direccion, tipo) VALUES
	(1, 'Luis de Blas',      '600000001', 'luis@clinica.com',     '00000001R', 'C/ Uría 1, Oviedo',    'SECRETARIADO'),
	(2, 'Camila Sánchez',    '600000002', 'camila@clinica.com',   '00000002W', 'C/ Uría 2, Oviedo',    'SECRETARIADO'),
	(3, 'Patricia González', '600000003', 'patricia@clinica.com', '00000003A', 'C/ Gascona 3, Oviedo', 'ENFERMERIA'),
	(4, 'Alberto García',    '600000004', 'alberto@clinica.com',  '00000004G', 'C/ Gascona 4, Oviedo', 'ENFERMERIA'),
	(5, 'Michael Lays',      '600000005', 'michael@clinica.com',  '00000005M', 'C/ Pelayo 5, Oviedo',  'ENFERMERIA'),
	(6, 'Sonya Ladowick',    '600000006', 'sonya@clinica.com',    '00000006Y', 'C/ Pelayo 6, Oviedo',  'ENFERMERIA'),
	(7, 'Gregorio Casas',    '600000007', 'gregorio@clinica.com', '00000007F', 'C/ Toreno 7, Oviedo',  'CIRUGIA');

INSERT INTO secretario (id_empleado, anios_experiencia) VALUES (1, 10), (2, 3);
INSERT INTO enfermero (id_empleado, categoria) VALUES (3, 'A'), (4, 'B'), (5, 'C'), (6, 'A');
INSERT INTO cirujano (id_empleado) VALUES (7);
INSERT INTO cirujano_especialidad (id_cirujano, id_especialidad) VALUES (7, 1), (7, 4);

INSERT INTO credencial (usuario, password, id_empleado) VALUES
	('luisdbb', 'miP@ss', 1), ('camila', 'cam1las', 2), ('patrigc', 'patri', 3),
	('alberto', 'alberto', 4), ('michael', 'Michael_33', 5), ('sonya', 'sonya', 6),
	('gcasas', 'gcasas', 7);

-- Pacientes de ejemplo. Sus alergias (ids 1 y 2) estan en los ficheros de
-- src/main/resources/ficheros/alergias (alergia_1.dat, alergia_2.dat...)
INSERT INTO paciente (id, nombre, fecha_nacimiento, telefono, email, direccion, nif_nie) VALUES
	(1, 'Marta López Díaz',  '1990-05-14', '611111111', 'marta@correo.com', 'C/ Fruela 10, Oviedo',  '12345678Z'),
	(2, 'Jorge Martín Ruiz', '1985-11-02', '622222222', 'jorge@correo.com', 'C/ Mon 3, Gijón',       '87654321X');

INSERT INTO historial (n_historial, descripcion, id_paciente) VALUES
	(1, 'Revisiones periódicas. Sensibilidad dental.', 1),
	(2, 'Paciente sin antecedentes relevantes.', 2);

INSERT INTO historial_alergia (n_historial, id_alergia) VALUES (1, 1), (1, 2);
