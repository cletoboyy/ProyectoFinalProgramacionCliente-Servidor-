USE fidecompro;

-- Verificar si el usuario ya existe
SELECT COUNT(*) as total_usuarios FROM usuarios WHERE correo = 'andres';

-- Insertar usuario por defecto si no existe
INSERT INTO usuarios (nombre, correo, contrasena) 
SELECT 'Andres', 'andres', '123'
WHERE NOT EXISTS (SELECT 1 FROM usuarios WHERE correo = 'andres');

-- Verificar que se insertó correctamente
SELECT * FROM usuarios WHERE correo = 'andres';
