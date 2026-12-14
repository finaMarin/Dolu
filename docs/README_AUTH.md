# Autenticación JWT - DOLU Family

Sistema de autenticación sin estado (*stateless*) mediante **JSON Web Tokens (JWT)** y encriptación **BCrypt** en Spring Boot con control de roles (`PARE` y `FILL`) conectado a MySQL.

## 1. Registro de Familia (`US01`)

Crea una nueva familia en la base de datos junto con su usuario creador con rol `PARE` (`xp = 0`, `nivel = 1`).

- **Endpoint:** `POST http://localhost:8080/api/auth/register`

- **Header:** `Content-Type: application/json`

- **Body:**

  ```json
  {
    "nombreFamilia": "Familia Torres",
    "nombreUsuario": "Miguel",
    "email": "miguel@dolu.com",
    "password": "123456"
  }
  ```

- **Respuesta (`200 OK`):**

  ```json
  {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "rol": "PARE",
    "idUsuario": 1,
    "nombreUsuario": "Miguel",
    "idFamilia": 1,
    "nombreFamilia": "Familia Torres"
  }
  ```

- **Errores posibles:**
  - `400 Bad Request`: Campos vacíos o contraseña inferior a 6 caracteres (`{"error": "..."}`).
  - `409 Conflict`: El correo ya está registrado (`{"error": "El email ya está registrado"}`).

## 2. Obtener Token (Login)

- **Endpoint:** `POST http://localhost:8080/api/auth/login`

- **Header:** `Content-Type: application/json`

- **Body:**

  ```json
  {
    "email": "miguel@dolu.com",
    "password": "123456"
  }
  ```

- **Respuesta (`200 OK`):**

  ```json
  {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "rol": "PARE",
    "idUsuario": 1,
    "nombreUsuario": "Miguel",
    "idFamilia": 1,
    "nombreFamilia": "Familia Torres"
  }
  ```

- **Errores posibles:**
  - `400 Bad Request`: Email o contraseña vacíos.
  - `401 Unauthorized`: Credenciales incorrectas (`{"error": "Credenciales incorrectas"}`).

## 3. Uso del Token en Peticiones Protegidas

Incluir el token recibido en la cabecera HTTP `Authorization` de cada petición (validez de 24 horas):

```text
Authorization: Bearer <token>
```

## 4. Endpoints Disponibles

| Ruta | Método | Acceso | Descripción |
| :--- | :--- | :--- | :--- |
| `/api/auth/register` | `POST` | Público | Registra una nueva familia y su usuario padre (`PARE`), devolviendo el token JWT. |
| `/api/auth/login` | `POST` | Público | Valida credenciales contra MySQL y genera un token JWT real. |
| `/api/**` (resto) | Todos | Autenticado (`PARE` / `FILL`) | Requiere cabecera `Authorization: Bearer <token>` válida (devuelve `403 Forbidden` si falta o es inválida). |