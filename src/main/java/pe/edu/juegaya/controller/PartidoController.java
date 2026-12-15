package pe.edu.juegaya.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.juegaya.config.SesionUtil;
import pe.edu.juegaya.dao.PartidoDAO;
import pe.edu.juegaya.model.Partido;
import pe.edu.juegaya.service.PartidoService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/partidos")
@CrossOrigin(origins = "*")
public class PartidoController {

    private final PartidoDAO partidoDAO;
    private final PartidoService partidoService;

    public PartidoController(PartidoDAO partidoDAO,
                             PartidoService partidoService) {
        this.partidoDAO = partidoDAO;
        this.partidoService = partidoService;
    }

    @GetMapping
    public List<Map<String, Object>> listarPartidos(HttpSession sesion) {
        return partidoService.listarDetallados(idJugadorSesion(sesion));
    }

    @GetMapping("/{id}")
    public Partido buscarPartido(@PathVariable int id) {
        return partidoDAO.buscarPorId(id);
    }

    @PostMapping
    public String registrarPartido(@RequestBody Partido partido) {
        partidoDAO.registrar(partido);
        return "Partido registrado correctamente.";
    }

    @PostMapping("/{id}/inscripcion")
    public ResponseEntity<Map<String, Object>> inscribirse(
            @PathVariable int id,
            HttpSession sesion) {

        Integer idJugador = idJugadorSesion(sesion);

        if (idJugador == null) {
            return ResponseEntity.status(401).body(
                    Map.of("mensaje", "Inicia sesión para unirte a un partido")
            );
        }

        try {
            partidoService.inscribir(id, idJugador);

            return ResponseEntity.ok(
                    Map.of("mensaje", "Te uniste al partido correctamente")
            );

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", e.getMessage())
            );
        }
    }

    @DeleteMapping("/{id}/inscripcion")
    public ResponseEntity<Map<String, Object>> retirarse(
            @PathVariable int id,
            HttpSession sesion) {

        Integer idJugador = idJugadorSesion(sesion);

        if (idJugador == null) {
            return ResponseEntity.status(401).body(
                    Map.of("mensaje", "Inicia sesión para gestionar tus partidos")
            );
        }

        try {
            partidoService.retirar(id, idJugador);

            return ResponseEntity.ok(
                    Map.of("mensaje", "Saliste del partido")
            );

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", e.getMessage())
            );
        }
    }

    /** El administrador cambia el estado de un partido. */
    @PatchMapping("/{id}/estado")
    public ResponseEntity<Map<String, Object>> cambiarEstado(
            @PathVariable int id,
            @RequestBody Map<String, String> datos,
            HttpSession sesion) {

        if (!SesionUtil.esAdmin(sesion)) {
            return ResponseEntity.status(403).body(
                    Map.of("mensaje",
                            "Solo el administrador puede cambiar partidos"));
        }

        String estado = datos.get("estado");

        if (!List.of("Abierto", "Completo", "Jugado", "Cancelado")
                .contains(estado)) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", "Estado de partido no válido"));
        }

        if (partidoDAO.buscarPorId(id) == null) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", "El partido no existe"));
        }

        partidoDAO.actualizarEstado(id, estado);

        return ResponseEntity.ok(
                Map.of("mensaje", "Estado del partido actualizado"));
    }

    private Integer idJugadorSesion(HttpSession sesion) {

        Object datos = sesion.getAttribute("usuario");

        if (datos instanceof Map<?, ?> usuario) {
            Object id = usuario.get("id_jugador");

            if (id instanceof Number numero) {
                return numero.intValue();
            }
        }

        return null;
    }
}
