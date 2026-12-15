package pe.edu.juegaya.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import pe.edu.juegaya.dao.ActividadDAO;
import pe.edu.juegaya.dao.CanchaDAO;
import pe.edu.juegaya.dao.JugadorDAO;
import pe.edu.juegaya.model.Cancha;
import pe.edu.juegaya.model.Jugador;
import pe.edu.juegaya.service.AuthService;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Time;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;
    private final JugadorDAO jugadorDAO;
    private final CanchaDAO canchaDAO;
    private final ActividadDAO actividadDAO;

    public AuthController(AuthService authService, JugadorDAO jugadorDAO,
                          CanchaDAO canchaDAO, ActividadDAO actividadDAO) {
        this.authService = authService;
        this.jugadorDAO = jugadorDAO;
        this.canchaDAO = canchaDAO;
        this.actividadDAO = actividadDAO;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> iniciarSesion(
            @RequestBody Map<String, String> datos,
            HttpSession sesion) {

        String correo = datos.get("correo");
        String clave = datos.get("clave");

        if (correo == null || correo.isBlank()
                || clave == null || clave.isBlank()) {

            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", "Completa todos los campos")
            );
        }

        try {
            Map<String, Object> usuario =
                    authService.iniciarSesion(correo.trim(), clave);

            sesion.setAttribute("usuario", usuario);

            registrarAcceso(usuario);

            return ResponseEntity.ok(usuario);

        } catch (RuntimeException e) {
            return ResponseEntity.status(401).body(
                    Map.of("mensaje", "Correo o contraseña incorrectos")
            );
        }
    }

    @PostMapping("/registro")
    public ResponseEntity<Map<String, Object>> registrar(
            @RequestBody Map<String, String> datos,
            HttpSession sesion) {

        String nombres = limpiar(datos.get("nombres"));
        String apellidos = limpiar(datos.get("apellidos"));
        String genero = limpiar(datos.get("genero"));
        String correo = limpiar(datos.get("correo"));
        String clave = datos.get("clave");

        if (nombres.isEmpty() || apellidos.isEmpty()
                || correo.isEmpty() || clave == null || clave.isBlank()) {

            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", "Completa nombres, apellidos, correo y contraseña")
            );
        }

        if (!correo.contains("@")) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", "Ingresa un correo válido")
            );
        }

        if (clave.length() < 6) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", "La contraseña debe tener al menos 6 caracteres")
            );
        }

        if (!"Varón".equals(genero) && !"Mujer".equals(genero)) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", "Selecciona un género válido")
            );
        }

        String rolSolicitado = limpiar(datos.get("rol")).toUpperCase();
        boolean esEncargado = "ENCARGADO".equals(rolSolicitado);

        // El administrador global no puede auto-registrarse. Solo se crea
        // desde la migración/gestión interna de la plataforma.
        if ("ADMINISTRADOR".equals(rolSolicitado)
                || "ADMIN".equals(rolSolicitado)) {
            return ResponseEntity.status(403).body(
                    Map.of("mensaje",
                            "El administrador no puede registrarse desde este formulario")
            );
        }

        if (!rolSolicitado.isEmpty() && !esEncargado
                && !"JUGADOR".equals(rolSolicitado)) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", "Selecciona un rol válido")
            );
        }

        String canchaNombre = limpiar(datos.get("canchaNombre"));
        String canchaDireccion = limpiar(datos.get("canchaDireccion"));
        String canchaReferencias = limpiar(datos.get("canchaReferencias"));
        String canchaDetalles = limpiar(datos.get("canchaDetalles"));
        String canchaSuperficie = limpiar(datos.get("canchaSuperficie"));

        if (esEncargado && (canchaNombre.isEmpty() || canchaDireccion.isEmpty()
                || canchaReferencias.isEmpty() || canchaDetalles.isEmpty())) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje",
                            "Completa el nombre, la dirección, las referencias y los detalles de tu cancha")
            );
        }

        if (canchaSuperficie.isEmpty()) {
            canchaSuperficie = "Grass sintético";
        }

        if (!List.of("Grass sintético", "Grass natural",
                "Losa de cemento", "Parquet").contains(canchaSuperficie)) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", "Selecciona una superficie válida")
            );
        }

        BigDecimal canchaPrecio = new BigDecimal("30.00");

        if (datos.get("canchaPrecio") != null
                && !limpiar(datos.get("canchaPrecio")).isEmpty()) {

            try {
                canchaPrecio = new BigDecimal(
                        limpiar(datos.get("canchaPrecio")));

                if (canchaPrecio.signum() <= 0) {
                    throw new NumberFormatException();
                }

            } catch (NumberFormatException e) {
                return ResponseEntity.badRequest().body(
                        Map.of("mensaje",
                                "El precio por hora de la cancha debe ser mayor que cero")
                );
            }
        }

        if (jugadorDAO.existeCorreo(correo)) {
            return ResponseEntity.status(409).body(
                    Map.of("mensaje", "Ya existe una cuenta con ese correo")
            );
        }

        try {
            Jugador jugador = new Jugador();
            jugador.setNombres(nombres);
            jugador.setApellidos(apellidos);
            jugador.setGenero(genero);
            jugador.setFechaNac(parsearFecha(datos.get("fechaNac")));
            jugador.setTelefono(limpiar(datos.get("telefono")));
            jugador.setCorreo(correo);
            jugador.setClave(clave);
            jugador.setRol(esEncargado ? "ENCARGADO" : "JUGADOR");

            jugadorDAO.registrar(jugador);

            if (esEncargado) {
                Cancha cancha = new Cancha();

                cancha.setIdEncargado(jugador.getIdJugador());
                cancha.setNombre(canchaNombre);
                cancha.setDireccion(canchaDireccion);
                cancha.setReferencias(canchaReferencias);
                cancha.setDetalles(canchaDetalles);
                cancha.setLatitud(new BigDecimal("-15.8402000"));
                cancha.setLongitud(new BigDecimal("-70.0219000"));
                cancha.setSuperficie(canchaSuperficie);
                cancha.setTechada(false);
                cancha.setPrecioHora(canchaPrecio);
                cancha.setTelefono(limpiar(datos.get("telefono")));
                cancha.setHorarioInicio(Time.valueOf("07:00:00"));
                cancha.setHorarioFin(Time.valueOf("22:00:00"));

                canchaDAO.registrar(cancha);
            }

            Map<String, Object> usuario =
                    authService.iniciarSesion(correo, clave);

            sesion.setAttribute("usuario", usuario);

            registrarAcceso(usuario);

            return ResponseEntity.ok(usuario);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", "No se pudo crear la cuenta: " + e.getMessage())
            );
        }
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> sesionActual(HttpSession sesion) {

        Object datos = sesion.getAttribute("usuario");

        if (!(datos instanceof Map)) {
            return ResponseEntity.ok(Map.of("autenticado", false));
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> usuario = (Map<String, Object>) datos;

        Map<String, Object> respuesta = new java.util.LinkedHashMap<>(usuario);
        respuesta.put("autenticado", true);

        return ResponseEntity.ok(respuesta);
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> cerrarSesion(HttpSession sesion) {
        sesion.invalidate();
        return ResponseEntity.ok(Map.of("mensaje", "Sesión cerrada"));
    }

    private String limpiar(String valor) {
        return valor == null ? "" : valor.trim();
    }

    private void registrarAcceso(Map<String, Object> usuario) {

        Object id = usuario.get("id_jugador");

        if (id instanceof Number numero) {
            actividadDAO.registrarAcceso(numero.intValue());
        }
    }

    private Date parsearFecha(String valor) {

        if (valor == null || valor.isBlank()) {
            return null;
        }

        try {
            return Date.valueOf(valor.trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
