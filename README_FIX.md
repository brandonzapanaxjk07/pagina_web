# JuegaYa - Fix for Login/Registro Buttons

## Problem
When opening `index.html` directly from IntelliJ (via `file://` protocol), the login and create account buttons don't work.

## Root Cause
This is **expected architecture**, not a code bug. The application has:

- **Frontend**: `index.html` + `app.js` (runs in browser)
- **Backend**: Spring Boot API (runs on `localhost:8081`)

The JavaScript `fetch()` calls in `app.js` communicate with the backend API. When opening HTML directly via `file://`:
1. No backend server is running
2. `file://` origin has CORS/security restrictions
3. API calls fail → login/registro don't work

## Solution

### 1. Start the Backend Server

Open PowerShell in `C:\javaclase\JuegaYa` and run:

```powershell
powershell -ExecutionPolicy Bypass -File .\rebuild.ps1
```

Or:

```powershell
& 'C:\javaclase\JuegaYa\mvnw.cmd' spring-boot:run
```

Wait for the message: "Tomcat started with port 8081 (http)"

### 2. Access via Browser

Go to: **http://localhost:8081**

**DO NOT** open `index.html` directly from the file explorer or IntelliJ's file view.

### 3. Test Login

Use demo accounts:

| Role | Email | Clave |
|------|-------|-------|
| JUGADOR | `luis.mamani@mail.com` | `123456` |
| ENCARGADO | `encargado@juegaya.com` | `123456` |
| ADMINISTRADOR | (tratado como ENCARGADO) | - |

### 4. Verify

- Login should succeed with HTTP 200
- Session persists in the same page (no redirect)
- Profile, Reservar, and other sections work

## Code Status

- ✅ `JugadorDAO.java`: No bugs. Correctly encodes passwords with BCrypt, searches by correo/celular.
- ✅ `AuthService.java`: No bugs. Correctly validates state (ACTIVO) and matches passwords.
- ✅ `AuthController.java`: No bugs. Correctly handles HTTP POST /login, /registro, /logout, /me.
- ✅ `app.js`: No bugs. `enviarLogin()` correctly calls `api('/api/auth/login', {...})`.
- ✅ Project compiles: `mvnw compile` and `mvnw package -DskipTests` both succeed.

## Quick Checklist

- [ ] Server is running (check console shows "Tomcat started with port 8081")
- [ ] Browser is at `http://localhost:8081` (NOT `file:///.../index.html`)
- [ ] Trying login with demo credentials
- [ ] No error messages in browser console (F12 → Console)

## If Port 8081 is Already in Use

The app may already be running (from earlier sessions). Just go to `http://localhost:8081` in the browser and try login.