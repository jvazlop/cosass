-- Datos de prueba para HOTEL MALIGNO
-- Insertar habitaciones
INSERT INTO habitaciones (numero, tipo, precio_noche, disponible) VALUES (101, 'individual', 50.0, true);
INSERT INTO habitaciones (numero, tipo, precio_noche, disponible) VALUES (102, 'individual', 50.0, true);
INSERT INTO habitaciones (numero, tipo, precio_noche, disponible) VALUES (201, 'doble', 80.0, true);
INSERT INTO habitaciones (numero, tipo, precio_noche, disponible) VALUES (202, 'doble', 80.0, true);
INSERT INTO habitaciones (numero, tipo, precio_noche, disponible) VALUES (301, 'suite', 150.0, true);

-- Insertar clientes de ejemplo
INSERT INTO clientes (id, nombre, email, telefono) VALUES ('12345678Z', 'Juan Perez', 'juan@email.com', '612345678');
INSERT INTO clientes (id, nombre, email, telefono) VALUES ('87654321X', 'Maria Lopez', 'maria@email.com', '698765432');
