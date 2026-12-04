-- Base de datos de SmartOcupation
-- Se ejecuta en phpMyAdmin (pestaña SQL) antes de arrancar la aplicación.
-- Los datos me los he inventado para probar la aplicación.

DROP DATABASE IF EXISTS smartocupation;
CREATE DATABASE smartocupation CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE smartocupation;

-- locales de la empresa (cada empleado consulta los alquileres de su local)
CREATE TABLE locales (
    id_local   INT PRIMARY KEY,
    nombre     VARCHAR(60)  NOT NULL,
    ciudad     VARCHAR(40)  NOT NULL,
    direccion  VARCHAR(80)
);

-- viviendas en alquiler
CREATE TABLE viviendas (
    id_vivienda        INT AUTO_INCREMENT PRIMARY KEY,
    codigo_referencia  VARCHAR(15)   NOT NULL UNIQUE,
    direccion          VARCHAR(100)  NOT NULL,
    localidad          VARCHAR(40)   NOT NULL,
    metros             INT           NOT NULL,
    habitaciones       INT           NOT NULL,
    banos              INT           NOT NULL,
    precio_mensual     DECIMAL(8,2)  NOT NULL,
    id_local           INT           NOT NULL,
    FOREIGN KEY (id_local) REFERENCES locales(id_local)
);

-- clientes con sus datos personales y de facturación
CREATE TABLE clientes (
    id_cliente             INT AUTO_INCREMENT PRIMARY KEY,
    nombre                 VARCHAR(40)  NOT NULL,
    apellidos              VARCHAR(60)  NOT NULL,
    dni                    VARCHAR(9)   NOT NULL UNIQUE,
    telefono               VARCHAR(15),
    email                  VARCHAR(80),
    direccion_facturacion  VARCHAR(120),
    codigo_postal          VARCHAR(5),
    metodo_pago            VARCHAR(30),
    iban                   VARCHAR(34)   -- se guarda enmascarado
);

-- histórico de alquileres
CREATE TABLE alquileres (
    num_expediente          VARCHAR(15)  PRIMARY KEY,
    fecha_entrada           DATE         NOT NULL,
    meses_estimados         INT          NOT NULL,
    id_cliente              INT          NOT NULL,
    id_vivienda             INT          NOT NULL,
    id_local                INT          NOT NULL,
    mensualidades_cobradas  INT          NOT NULL DEFAULT 0,
    mensualidades_pendientes INT         NOT NULL DEFAULT 0,
    estado_cobro            ENUM('Al corriente','Pendiente','Impagado','Finalizado') NOT NULL,
    FOREIGN KEY (id_cliente)  REFERENCES clientes(id_cliente),
    FOREIGN KEY (id_vivienda) REFERENCES viviendas(id_vivienda),
    FOREIGN KEY (id_local)    REFERENCES locales(id_local)
);

-- añado un índice para que la búsqueda por fechas sea rápida
CREATE INDEX idx_alquileres_fecha ON alquileres(fecha_entrada);

INSERT INTO locales VALUES
(1,'SmartOcupation Sevilla Centro','Sevilla','C/ Sierpes 48'),
(2,'SmartOcupation Málaga Soho','Málaga','C/ Tomás Heredia 12'),
(3,'SmartOcupation Granada Realejo','Granada','Campo del Príncipe 7');

INSERT INTO viviendas (id_vivienda, codigo_referencia, direccion, localidad, metros, habitaciones, banos, precio_mensual, id_local) VALUES
(1,'SO-SEV-001','C/ Feria 30, 5ºA','Sevilla',62,1,1,710.00,1),
(2,'SO-SEV-002','Av. de la Constitución 77, 5ºD','Sevilla',102,3,2,1290.00,1),
(3,'SO-SEV-003','C/ San Vicente 38, 1ºA','Sevilla',91,3,2,870.00,1),
(4,'SO-SEV-004','C/ Betis 42, 6ºD','Sevilla',66,1,1,630.00,1),
(5,'SO-SEV-005','Av. de Málaga 67, 3ºD','Sevilla',76,2,1,800.00,1),
(6,'SO-SEV-006','C/ Torneo 38, 1ºC','Sevilla',92,4,2,1140.00,1),
(7,'SO-SEV-007','C/ Feria 5, 6ºC','Sevilla',85,3,2,1110.00,1),
(8,'SO-SEV-008','Av. de la Constitución 53, 4ºA','Sevilla',111,4,2,1220.00,1),
(9,'SO-MLG-001','C/ Victoria 52, 4ºD','Málaga',107,3,2,1390.00,2),
(10,'SO-MLG-002','Paseo de Reding 67, 5ºD','Málaga',92,3,2,1180.00,2),
(11,'SO-MLG-003','C/ Carretería 68, 2ºA','Málaga',77,3,2,910.00,2),
(12,'SO-MLG-004','Av. de Andalucía 20, 4ºD','Málaga',94,4,2,1160.00,2),
(13,'SO-MLG-005','C/ Alcazabilla 62, 1ºD','Málaga',90,3,2,1160.00,2),
(14,'SO-MLG-006','C/ Larios 72, 4ºC','Málaga',122,4,2,1280.00,2),
(15,'SO-MLG-007','C/ Victoria 27, 4ºD','Málaga',120,4,2,1480.00,2),
(16,'SO-MLG-008','Paseo de Reding 78, 1ºB','Málaga',90,2,1,950.00,2),
(17,'SO-GRX-001','C/ Elvira 35, 3ºB','Granada',109,3,2,1440.00,3),
(18,'SO-GRX-002','Cuesta de Gomérez 73, 4ºD','Granada',119,4,2,1350.00,3),
(19,'SO-GRX-003','C/ Recogidas 14, 3ºD','Granada',90,4,2,1150.00,3),
(20,'SO-GRX-004','Av. de Cervantes 63, 2ºD','Granada',108,3,2,1140.00,3),
(21,'SO-GRX-005','C/ Navas 14, 4ºC','Granada',72,1,1,760.00,3),
(22,'SO-GRX-006','C/ San Juan de Dios 3, 2ºD','Granada',87,2,1,1120.00,3),
(23,'SO-GRX-007','C/ Elvira 80, 5ºA','Granada',52,1,1,590.00,3),
(24,'SO-GRX-008','Cuesta de Gomérez 47, 1ºC','Granada',71,2,1,710.00,3);

INSERT INTO clientes (id_cliente, nombre, apellidos, dni, telefono, email, direccion_facturacion, codigo_postal, metodo_pago, iban) VALUES
(1,'Lucía','Ortega García','52069571D','684 688 887','lucia.ortega@correo.example','Av. de Cervantes 89, Granada','18027','Domiciliación bancaria','ES70 **** **** **** **** 3149'),
(2,'Hugo','Cano Herrera','21332433W','695 263 238','hugo.cano@correo.example','Av. de Andalucía 65, Málaga','29062','Tarjeta','ES29 **** **** **** **** 9520'),
(3,'Martina','Castro Gil','11896747C','659 175 152','martina.castro@correo.example','C/ Larios 83, Sevilla','41055','Transferencia','ES13 **** **** **** **** 9362'),
(4,'Daniel','Medina Vargas','50758128A','651 224 609','daniel.medina@correo.example','C/ Recogidas 74, Málaga','29089','Domiciliación bancaria','ES29 **** **** **** **** 9513'),
(5,'Paula','Castro Serrano','55153375L','686 338 794','paula.castro@correo.example','C/ San Vicente 71, Málaga','29061','Transferencia','ES35 **** **** **** **** 3840'),
(6,'Alejandro','Romero Prieto','70642368F','634 595 828','alejandro.romero@correo.example','C/ Feria 17, Granada','18092','Domiciliación bancaria','ES76 **** **** **** **** 3256'),
(7,'Carmen','Delgado Prieto','62341080V','664 645 524','carmen.delgado@correo.example','C/ San Vicente 50, Málaga','29049','Domiciliación bancaria','ES54 **** **** **** **** 3862'),
(8,'Javier','Morales Blanco','76787065R','646 578 281','javier.morales@correo.example','C/ Alcazabilla 67, Málaga','29071','Tarjeta','ES25 **** **** **** **** 9638'),
(9,'Elena','Cano Morales','22692439H','639 105 195','elena.cano@correo.example','C/ Recogidas 83, Sevilla','41052','Tarjeta','ES79 **** **** **** **** 3989'),
(10,'Sergio','García Ramos','31039853L','681 803 686','sergio.garcia@correo.example','C/ San Juan de Dios 28, Málaga','29024','Domiciliación bancaria','ES81 **** **** **** **** 4513'),
(11,'Marta','Herrera Morales','27799708E','643 198 546','marta.herrera@correo.example','C/ Torneo 14, Sevilla','41097','Transferencia','ES55 **** **** **** **** 4039'),
(12,'Andrés','Molina Cano','52084090S','685 957 165','andres.molina@correo.example','Av. de Andalucía 41, Málaga','29030','Domiciliación bancaria','ES42 **** **** **** **** 2030'),
(13,'Irene','García Serrano','44499597W','611 158 198','irene.garcia@correo.example','Paseo de Reding 3, Málaga','29049','Transferencia','ES22 **** **** **** **** 6739'),
(14,'Raúl','Vargas Blanco','15101730E','650 722 320','raul.vargas@correo.example','C/ Recogidas 55, Málaga','29096','Transferencia','ES97 **** **** **** **** 7130'),
(15,'Nerea','Cano Morales','62217045K','655 159 853','nerea.cano@correo.example','Cuesta de Gomérez 4, Málaga','29046','Domiciliación bancaria','ES47 **** **** **** **** 3004'),
(16,'Adrián','Herrera Serrano','52799687J','612 655 450','adrian.herrera@correo.example','C/ Victoria 72, Granada','18017','Transferencia','ES30 **** **** **** **** 3010'),
(17,'Sara','Molina Romero','26868746P','655 711 763','sara.molina@correo.example','Av. de Andalucía 4, Granada','18064','Domiciliación bancaria','ES55 **** **** **** **** 7804'),
(18,'Iván','Gil Prieto','42119104D','694 324 893','ivan.gil@correo.example','Av. de Málaga 24, Málaga','29079','Transferencia','ES94 **** **** **** **** 9869'),
(19,'Noelia','Prieto Gil','44222072H','639 123 116','noelia.prieto@correo.example','C/ Carretería 70, Sevilla','41071','Tarjeta','ES43 **** **** **** **** 6156'),
(20,'Óscar','Ortega Navarro','34065539D','614 765 986','oscar.ortega@correo.example','C/ Navas 34, Granada','18053','Domiciliación bancaria','ES17 **** **** **** **** 1186'),
(21,'Rocío','Ruiz Medina','17824479P','696 620 982','rocio.ruiz@correo.example','Av. de Málaga 52, Sevilla','41056','Domiciliación bancaria','ES81 **** **** **** **** 5518'),
(22,'Mario','Vargas Castro','60294942M','668 752 568','mario.vargas@correo.example','C/ San Juan de Dios 61, Málaga','29096','Domiciliación bancaria','ES34 **** **** **** **** 3593');

INSERT INTO alquileres VALUES
('EXP-2025-0001','2025-01-06',24,17,6,1,23,0,'Al corriente'),
('EXP-2025-0002','2025-01-19',6,11,14,2,6,0,'Finalizado'),
('EXP-2025-0003','2025-02-08',12,21,2,1,11,1,'Pendiente'),
('EXP-2025-0004','2025-02-15',6,10,8,1,6,0,'Finalizado'),
('EXP-2025-0005','2025-03-28',12,5,16,2,10,2,'Impagado'),
('EXP-2025-0006','2025-04-14',24,20,1,1,17,3,'Impagado'),
('EXP-2025-0007','2025-05-22',36,7,24,3,18,1,'Pendiente'),
('EXP-2025-0008','2025-06-07',6,8,10,2,6,0,'Finalizado'),
('EXP-2025-0009','2025-06-26',6,2,3,1,6,0,'Finalizado'),
('EXP-2025-0010','2025-08-11',24,22,4,1,16,0,'Al corriente'),
('EXP-2025-0011','2025-09-29',12,6,17,3,12,0,'Finalizado'),
('EXP-2025-0012','2025-11-03',12,9,18,3,12,0,'Finalizado'),
('EXP-2025-0013','2025-11-11',12,3,14,2,10,2,'Impagado'),
('EXP-2025-0014','2025-12-29',12,15,9,2,12,0,'Al corriente'),
('EXP-2026-0015','2026-01-17',6,13,11,2,4,2,'Impagado'),
('EXP-2026-0016','2026-01-25',12,8,19,3,8,3,'Impagado'),
('EXP-2026-0017','2026-02-07',12,2,12,2,10,0,'Al corriente'),
('EXP-2026-0018','2026-02-23',6,12,15,2,6,0,'Finalizado'),
('EXP-2026-0019','2026-02-25',24,10,7,1,10,0,'Al corriente'),
('EXP-2026-0020','2026-05-12',12,16,21,3,7,0,'Al corriente'),
('EXP-2026-0021','2026-06-13',24,19,20,3,6,0,'Al corriente'),
('EXP-2026-0022','2026-06-20',6,4,22,3,3,3,'Impagado'),
('EXP-2026-0023','2026-07-01',36,14,13,2,3,3,'Impagado'),
('EXP-2026-0024','2026-07-06',6,18,3,1,4,1,'Pendiente'),
('EXP-2026-0025','2026-07-14',24,5,23,3,5,0,'Al corriente'),
('EXP-2026-0026','2026-08-10',12,13,2,1,4,0,'Al corriente'),
('EXP-2026-0027','2026-08-20',36,11,11,2,4,0,'Al corriente'),
('EXP-2026-0028','2026-10-06',24,6,10,2,2,0,'Al corriente'),
('EXP-2026-0029','2026-10-17',6,1,17,3,2,0,'Al corriente'),
('EXP-2026-0030','2026-10-22',12,21,16,2,2,0,'Al corriente');
