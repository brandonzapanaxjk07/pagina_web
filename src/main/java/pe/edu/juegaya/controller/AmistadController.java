package pe.edu.juegaya.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.juegaya.config.SesionUtil;
import pe.edu.juegaya.dao.AmistadDAO;

import java.util.List;
import java.util.Map;

/** Búsqueda de personas y gestión de amistades. */
@RestController
@RequestMapping("/api/amistades")
@CrossOrigin(origins = "*")
public class AmistadController {

    private final AmistadDAO amistadDAO;

    public AmistadController(AmistadDAO amistadDAO) {
        this.amistadDAO = amistadDAO;
    }

    /** Busca personas por nombres, apellidos o correo. */
    @GetMapping("/buscar")
    public ResponseEntity<?> buscarPersonas(@RequestParam("q") String texto,
                                            HttpSession sesion) {

        Integer usuario = SesionUtil.idJugador(sesion);

        if (usuario == null) {
            return ResponseEntity.status(401).body(
                    Map.of("mensaje", "Inicia sesión para buscar personas"));
        }

        try {
            return ResponseEntity.ok(amistadDAO.buscarUsuarios(usuario, texto));

        } catch (RuntimeException e) {
            return ResponseEntity.status(500).body(
                    Map.of("mensaje", "No se pudo buscar personas"));
        }
    }

    /** Amigos aceptados del usuario autenticado. */
    @GetMapping
    public ResponseEntity<?> listarAmigos(HttpSession sesion) {

        Integer usuario = SesionUtil.idJugador(sesion);

        if (usuario == null) {
            return ResponseEntity.status(401).body(
                    Map.of("mensaje", "Inicia sesión para ver tus amigos"));
        }

        try {
            List<Map<String, Object>> amigos = amistadDAO.listarAmigos(usuario);
            return ResponseEntity.ok(amigos);

        } catch (RuntimeException e) {
            return ResponseEntity.status(500).body(
                    Map.of("mensaje", "No se pudieron cargar los amigos"));
        }
    }

    /** Solicitudes recibidas y enviadas que siguen pendientes. */
    @GetMapping("/solicitudes")
    public ResponseEntity<?> listarSolicitudes(HttpSession sesion) {

        Integer usuario = SesionUtil.idJugador(sesion);

        if (usuario == null) {
            return ResponseEntity.status(401).body(
                    Map.of("mensaje", "Inicia sesión para ver tus solicitudes"));
        }

        try {
            return ResponseEntity.ok(Map.of(
                    "recibidas", amistadDAO.listarSolicitudesRecibidas(usuario),
                    "enviadas", amistadDAO.listarSolicitudesEnviadas(usuario)));

        } catch (RuntimeException e) {
            return ResponseEntity.status(500).body(
                    Map.of("mensaje", "No se pudieron cargar las solicitudes"));
        }
    }

    /** Envía una solicitud de amistad a la persona indicada. */
    @PostMapping("/{id}")
    public ResponseEntity<?> enviarSolicitud(@PathVariable int id,
                                             HttpSession sesion) {

        Integer usuario = SesionUtil.idJugador(sesion);

        if (usuario == null) {
            return ResponseEntity.status(401).body(
                    Map.of("mensaje", "Inicia sesión para agregar amigos"));
        }

        try {
            String estado = amistadDAO.enviarSolicitud(usuario, id);

            String mensaje = switch (estado) {
                case "aceptada" -> "Solicitud aceptada: ahora son amigos.";
                case "amigos" -> "Ya son amigos.";
                case "ya_enviada" -> "La solicitud ya fue enviada.";
                default -> "Solicitud de amistad enviada.";
            };

            return ResponseEntity.ok(Map.of("estado", estado, "mensaje", mensaje));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", e.getMessage()));

        } catch (RuntimeException e) {
            return ResponseEntity.status(500).body(
                    Map.of("mensaje", "No se pudo enviar la solicitud"));
        }
    }

    @PatchMapping("/{id}/aceptar")
    public ResponseEntity<?> aceptar(@PathVariable int id, HttpSession sesion) {
        return responder(id, sesion, true);
    }

    @PatchMapping("/{id}/rechazar")
    public ResponseEntity<?> rechazar(@PathVariable int id, HttpSession sesion) {
        return responder(id, sesion, false);
    }

    private ResponseEntity<?> responder(int id, HttpSession sesion, boolean aceptar) {

        Integer usuario = SesionUtil.idJugador(sesion);

        if (usuario == null) {
            return ResponseEntity.status(401).body(
                    Map.of("mensaje", "Inicia sesión para responder solicitudes"));
        }

        try {
            boolean actualizado = amistadDAO.responderSolicitud(usuario, id, aceptar);

            if (!actualizado) {
                return ResponseEntity.status(404).body(
                        Map.of("mensaje", "La solicitud ya no está pendiente"));
            }

            return ResponseEntity.ok(Map.of(
                    "mensaje", aceptar
                            ? "Solicitud aceptada. Ya son amigos."
                            : "Solicitud rechazada."));

        } catch (RuntimeException e) {
            return ResponseEntity.status(500).body(
                    Map.of("mensaje", "No se pudo responder la solicitud"));
        }
    }

    /** Quita de amigos a la persona indicada. */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarAmigo(@PathVariable int id,
                                           HttpSession sesion) {

        Integer usuario = SesionUtil.idJugador(sesion);

        if (usuario == null) {
            return ResponseEntity.status(401).body(
                    Map.of("mensaje", "Inicia sesión para quitar amigos"));
        }

        try {
            boolean eliminado = amistadDAO.eliminarAmigo(usuario, id);

            if (!eliminado) {
                return ResponseEntity.status(404).body(
                        Map.of("mensaje", "Esa persona no está en tu lista de amigos"));
            }

            return ResponseEntity.ok(Map.of("mensaje", "Amigo eliminado."));

        } catch (RuntimeException e) {
            return ResponseEntity.status(500).body(
                Map.of("mensaje", "No se pudo quitar al amigo"));
        }
    }
}
