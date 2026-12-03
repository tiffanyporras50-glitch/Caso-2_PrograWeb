Cine Luciérnaga – Caso Práctico 2

Aplicación web para consultar la cartelera de un cine, reservar entradas y administrar películas, funciones y usuarios.

## 1. Importar la base de datos

El archivo `cine.sql` crea el esquema `cine` con sus tablas y datos de prueba.

MySQL Workbench: abra `File > Open SQL Script`, elija `cine.sql` y ejecútelo con el rayo ⚡.


## 2. Ejecutar el proyecto

desde el IDE, ejecutando la clase `CineApplication`.

Luego abra en el navegador: **http://localhost:95**

## Puerto

La aplicación usa el **puerto 95** (`server.port=95`).

## Cuentas de prueba

| Rol     | Correo                 | Contraseña |
|---------|------------------------|------------|
| ADMIN   | admin@cine.example     | Cine2026!  |
| USUARIO | usuario@cine.example   | Cine2026!  |

- **ADMIN** entra al panel de administración (películas, funciones y usuarios).
- **USUARIO** entra a la cartelera y puede reservar, ver y cancelar sus reservas.
- Cualquier persona puede crear una cuenta en *Registrarse* (queda con rol USUARIO).


