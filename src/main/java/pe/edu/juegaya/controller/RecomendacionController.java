package pe.edu.juegaya.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import pe.edu.juegaya.config.SesionUtil;
import pe.edu.juegaya.dao.JugadorDAO;
import pe.edu.juegaya.dao.RecomendacionDAO;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/jugadores/{idJugador}/recomendaciones")
@CrossOrigin(origins = "*")
public class RecomendacionController {

    private final RecomendacionDAO recomendacionDAO;
    private final JugadorDAO jugadorDAO;

    public RecomendacionController(RecomendacionDAO recomendacionDAO,
                                   JugadorDAO jugadorDAO) {
        this.recomendacionDAO = recomendacionDAO;
        this.jugadorDAO = jugadorDAO;
    }

    /** Las recomendaciones son públicas: cualquiera puede leerlas. */
    @GetMapping
    public ResponseEntity<?> listar(@PathVariable int idJugador) {

        if (jugadorDAO.buscarPorId(idJugador) == null) {
            return ResponseEntity.status(404).body(
                    Map.of("mensaje", "El jugador no existe"));
        }

        return ResponseEntity.ok(recomendacionDAO.listar(idJugador));
    }

    /** Solo un jugador con sesión puede recomendar a otro jugador. */
    @PostMapping
    public ResponseEntity<?> guardar(
            @PathVariable int idJugador,
            @RequestBody Map<String, Object> datos,
            HttpSession sesion) {

        Integer idAutor = SesionUtil.idJugador(sesion);

        if (idAutor == null) {
            return ResponseEntity.status(401).body(
                    Map.of("mensaje", "Inicia sesión para recomendar a un jugador"));
        }

        if (idAutor == idJugador) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", "No puedes recomendarte a ti mismo"));
        }

        if (jugadorDAO.buscarPorId(idJugador) == null) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", "El jugador no existe"));
        }

        int estrellas;

        try {
            estrellas = Integer.parseInt(
                    String.valueOf(datos.get("estrellas")));
        } catch (NumberFormatException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", "Elige una calificación de 1 a 5 estrellas"));
        }

        if (estrellas < 1 || estrellas > 5) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", "La calificación debe estar entre 1 y 5 estrellas"));
        }

        String comentario = datos.get("comentario") == null
                ? "" : String.valueOf(datos.get("comentario")).trim();

        if (comentario.length() < 3) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", "Escribe un comentario para recomendar al jugador"));
        }

        if (comentario.length() > 280) {
            comentario = comentario.substring(0, 280);
        }

        try {
            recomendacionDAO.guardar(idJugador, idAutor, estrellas, comentario);

            List<Map<String, Object>> recomendaciones =
                    recomendacionDAO.listar(idJugador);

            return ResponseEntity.ok(Map.of(
                    "mensaje", "Recomendación publicada",
                    "recomendaciones", recomendaciones));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", e.getMessage()));
        }
    }
}
