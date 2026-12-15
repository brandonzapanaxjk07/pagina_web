package pe.edu.juegaya.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import pe.edu.juegaya.config.SesionUtil;
import pe.edu.juegaya.dao.ActividadDAO;

import java.util.Map;

@RestController
@RequestMapping("/api/actividad")
@CrossOrigin(origins = "*")
public class ActividadController {

    private final ActividadDAO actividadDAO;

    public ActividadController(ActividadDAO actividadDAO) {
        this.actividadDAO = actividadDAO;
    }

    @GetMapping
    public ResponseEntity<?> actividad(HttpSession sesion) {

        Integer idJugador = SesionUtil.idJugador(sesion);

        if (idJugador == null) {
            return ResponseEntity.status(401).body(
                    Map.of("mensaje", "Inicia sesión para ver tu panel."));
        }

        Map<String, Object> datos = actividadDAO.actividad(idJugador);

        if (datos == null) {
            return ResponseEntity.status(404).body(
                    Map.of("mensaje", "No se encontró la cuenta."));
        }

        return ResponseEntity.ok(datos);
    }
}
