package pe.edu.juegaya.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.juegaya.config.SesionUtil;
import pe.edu.juegaya.dao.JugadorDAO;
import pe.edu.juegaya.model.Jugador;
import pe.edu.juegaya.service.JugadorService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/jugadores")
@CrossOrigin(origins = "*")
public class JugadorController {

    private final JugadorDAO jugadorDAO;
    private final JugadorService jugadorService;

    public JugadorController(JugadorDAO jugadorDAO,
                             JugadorService jugadorService) {
        this.jugadorDAO = jugadorDAO;
        this.jugadorService = jugadorService;
    }

    @GetMapping
    public List<Jugador> listarJugadores() {
        return jugadorDAO.listar();
    }

    @GetMapping("/perfiles")
    public List<Map<String, Object>> listarPerfiles() {
        return jugadorDAO.listarPerfiles();
    }

    /** Lista de jugadores con rol y estado (solo administración global). */
    @GetMapping("/gestion/lista")
    public ResponseEntity<?> listarGestion(HttpSession sesion) {

        if (!SesionUtil.esAdministrador(sesion)) {
            return ResponseEntity.status(403).body(
                    Map.of("mensaje", "Solo el administrador puede ver esta lista"));
        }

        return ResponseEntity.ok(jugadorDAO.listarGestion());
    }

    /** Cambia el rol o el estado de un jugador (solo administración global). */
    @PatchMapping("/gestion/{id}")
    public ResponseEntity<?> actualizarGestion(
            @PathVariable int id,
            @RequestBody Map<String, String> datos,
            HttpSession sesion) {

        if (!SesionUtil.esAdministrador(sesion)) {
            return ResponseEntity.status(403).body(
                    Map.of("mensaje", "Solo el administrador puede gestionar jugadores"));
        }

        String rol = datos.getOrDefault("rol", "JUGADOR");
        String estado = datos.getOrDefault("estado", "Activo");

        if (!List.of("ENCARGADO", "JUGADOR").contains(rol)) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje",
                            "Rol no válido. Solo se puede asignar JUGADOR o ENCARGADO."));
        }

        if (!List.of("Activo", "Suspendido").contains(estado)) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", "Estado no válido"));
        }

        Integer propio = SesionUtil.idJugador(sesion);

        if (propio != null && propio == id) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje",
                            "No puedes cambiar tu propio rol ni suspender tu cuenta"));
        }

        try {
            Map<String, Object> objetivo = jugadorDAO.buscarPorCorreo(
                    correoDe(id));

            if (objetivo != null
                    && "ADMINISTRADOR".equalsIgnoreCase(
                            String.valueOf(objetivo.get("rol")))) {
                return ResponseEntity.badRequest().body(
                        Map.of("mensaje",
                                "La cuenta administradora no se puede modificar"));
            }

            boolean actualizado = jugadorDAO.actualizarGestion(id, rol, estado);

            if (!actualizado) {
                throw new IllegalArgumentException("El jugador no existe");
            }

            return ResponseEntity.ok(Map.of("mensaje", "Jugador actualizado"));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", e.getMessage()));
        }
    }

    /** El administrador restablece la contraseña de una cuenta. */
    @PatchMapping("/gestion/{id}/clave")
    public ResponseEntity<?> restablecerClave(
            @PathVariable int id,
            @RequestBody(required = false) Map<String, String> datos,
            HttpSession sesion) {

        if (!SesionUtil.esAdministrador(sesion)) {
            return ResponseEntity.status(403).body(
                    Map.of("mensaje",
                            "Solo el administrador puede administrar contraseñas"));
        }

        String clave = datos == null ? null : datos.get("clave");

        if (clave == null || clave.isBlank()) {
            clave = "123456";
        }

        if (clave.length() < 6) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", "La contraseña debe tener al menos 6 caracteres"));
        }

        try {
            boolean actualizado = jugadorDAO.restablecerClave(id, clave);

            if (!actualizado) {
                throw new IllegalArgumentException("El jugador no existe");
            }

            return ResponseEntity.ok(Map.of(
                    "mensaje",
                    "Contraseña restablecida. La nueva clave es: " + clave));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", e.getMessage()));
        }
    }

    /** Perfil de cualquier usuario, solo para sesiones autenticadas. */
    @GetMapping("/{id}/perfil")
    public ResponseEntity<?> buscarPerfil(@PathVariable int id,
                                          HttpSession sesion) {

        if (SesionUtil.idJugador(sesion) == null) {
            return ResponseEntity.status(401).body(
                    Map.of("mensaje", "Inicia sesión para buscar perfiles"));
        }

        Map<String, Object> perfil = jugadorDAO.buscarPerfil(id);

        if (perfil == null) {
            return ResponseEntity.status(404).body(
                    Map.of("mensaje", "No existe un usuario con ese ID"));
        }

        return ResponseEntity.ok(perfil);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarJugador(@PathVariable int id,
                                           HttpSession sesion) {

        if (SesionUtil.idJugador(sesion) == null) {
            return ResponseEntity.status(401).body(
                    Map.of("mensaje", "Inicia sesión para ver perfiles"));
        }

        Jugador jugador = jugadorDAO.buscarPorId(id);

        if (jugador == null) {
            return ResponseEntity.status(404).body(
                    Map.of("mensaje", "No existe un usuario con ese ID"));
        }

        return ResponseEntity.ok(jugador);
    }

    /**
     * Alta de cuentas desde administración. El registro público de jugadores
     * y encargados se hace en {@code POST /api/auth/registro}.
     */
    @PostMapping
    public ResponseEntity<?> registrarJugador(@RequestBody Jugador jugador,
                                              HttpSession sesion) {

        if (!SesionUtil.esAdministrador(sesion)) {
            return ResponseEntity.status(403).body(
                    Map.of("mensaje",
                            "Solo el administrador puede crear cuentas desde este endpoint"));
        }

        try {
            jugadorService.registrarJugador(jugador);

            return ResponseEntity.status(201).body(
                    Map.of("mensaje", "Jugador registrado correctamente."));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", e.getMessage()));

        } catch (RuntimeException e) {
            return ResponseEntity.status(500).body(
                    Map.of("mensaje", "No se pudo registrar al jugador"));
        }
    }

    private String correoDe(int id) {

        Jugador jugador = jugadorDAO.buscarPorId(id);

        return jugador == null ? "" : jugador.getCorreo();
    }
}
