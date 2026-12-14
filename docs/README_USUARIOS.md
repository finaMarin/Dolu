# Gestión de Usuarios y Perfil - DOLU Family

Endpoints protegidos para la consulta y gestión de perfiles de usuario dentro de la familia (`PARE` y `FILL`).

## 1. Requisitos de Autenticación

Todos los endpoints de este módulo requieren enviar un token JWT válido en la cabecera HTTP `Authorization`:

```text
Authorization: Bearer <token>
```

## 2. Consultar Perfil Propio (`US04`)

Obtiene los datos públicos del usuario autenticado actualmente (sin exponer su contraseña), junto con sus puntos de gamificación (`xp`, `nivel`), su rol y la familia a la que pertenece.

- **Endpoint:** `GET http://localhost:8080/api/usuarios/me`

- **Acceso:** Autenticado (`PARE` o `FILL`)

- **Headers:**
  ```text
  Authorization: Bearer <token>
  ```

- **Respuesta (`200 OK`):**

  ```json
  {
    "idUsuario": 1,
    "nombre": "Miguel",
    "email": "miguel@dolu.com",
    "rol": "PARE",
    "xp": 0,
    "nivel": 1,
    "idFamilia": 1,
    "nombreFamilia": "Familia Torres"
  }
  ```

- **Errores posibles:**
  - `403 Forbidden`: Falta el token JWT en la cabecera `Authorization`, está caducado o es inválido.
  - `404 Not Found`: El usuario asociado al token no existe en la base de datos (`{"error": "Usuario no encontrado"}`).

## 3. Resumen de Endpoints de Usuarios

| Ruta | Método | Acceso | Descripción |
| :--- | :--- | :--- | :--- |
| `/api/usuarios/me` | `GET` | Autenticado (`PARE` / `FILL`) | Devuelve los datos del perfil y progreso del usuario logueado (`US04`). |