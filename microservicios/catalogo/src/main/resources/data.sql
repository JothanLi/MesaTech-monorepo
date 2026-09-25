INSERT IGNORE INTO categorias (nombre, descripcion)
VALUES ('Soporte Hardware', 'Fallas en equipos fisicos');

INSERT IGNORE INTO categorias (nombre, descripcion)
VALUES ('Soporte Software', 'Problemas con aplicaciones');

INSERT IGNORE INTO categorias (nombre, descripcion)
VALUES ('Redes e Internet', 'Problemas de conectividad');


INSERT IGNORE INTO prioridades (nivel, descripcion)
VALUES ('BAJA', 'Atencion en un plazo maximo de 48 horas');

INSERT IGNORE INTO prioridades (nivel, descripcion)
VALUES ('MEDIA', 'Atencion en un plazo maximo de 24 horas');

INSERT IGNORE INTO prioridades (nivel, descripcion)
VALUES ('ALTA', 'Atencion prioritaria e inmediata');