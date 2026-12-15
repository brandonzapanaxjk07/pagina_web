

package pe.edu.juegaya.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.juegaya.config.SesionUtil;
import pe.edu.juegaya.dao.CanchaDAO;
import pe.edu.juegaya.model.Cancha;

import java.math.BigDecimal;
import java.sql.Time;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/canchas")
@CrossOrigin(origins = "*")
public class CanchaController {

    private final CanchaDAO canchaDAO;

    public CanchaController(CanchaDAO canchaDAO) {
        this.canchaDAO = canchaDAO;
    }

    @GetMapping
    public List<Cancha> listarCanchas() {
        return canchaDAO.listar();
    }

    /** Canchas que administra el encargado autenticado. */
    @GetMapping("/mias")
    public ResponseEntity<?> misCanchas(HttpSession sesion) {

        if (!SesionUtil.esEncargado(sesion)) {
            return ResponseEntity.status(403).body(
                    Map.of("mensaje", "Solo el encargado tiene canchas propias"));
        }

        Integer idEncargado = SesionUtil.idJugador(sesion);

        if (idEncargado == null) {
            return ResponseEntity.status(401).body(
                    Map.of("mensaje", "Inicia sesión para ver tus canchas"));
        }

        return ResponseEntity.ok(canchaDAO.listarPorEncargado(idEncargado));
    }

    /** El encargado de la cancha define su horario de atención. */
    @PutMapping("/{id}/horario")
    public ResponseEntity<?> actualizarHorario(
            @PathVariable int id,
            @RequestBody Map<String, String> datos,
            HttpSession sesion) {

        if (!SesionUtil.esEncargado(sesion)) {
            return ResponseEntity.status(403).body(
                    Map.of("mensaje", "Solo el encargado puede cambiar horarios"));
        }

        Integer idEncargado = SesionUtil.idJugador(sesion);

        if (idEncargado == null
                || !canchaDAO.esPropietario(id, idEncargado)) {
            return ResponseEntity.status(403).body(
                    Map.of("mensaje", "Solo puedes administrar tus propias canchas"));
        }

        try {
            String horaInicio = datos.get("horaInicio");
            String horaFin = datos.get("horaFin");

            if (horaInicio == null || horaFin == null) {
                throw new IllegalArgumentException(
                        "Indica la hora de apertura y de cierre");
            }

            LocalTime inicio = LocalTime.parse(horaInicio.trim());
            LocalTime fin = LocalTime.parse(horaFin.trim());

            if (!inicio.isBefore(fin)) {
                throw new IllegalArgumentException(
                        "La apertura debe ser anterior al cierre");
            }

            if (canchaDAO.buscarPorId(id) == null) {
                throw new IllegalArgumentException("La cancha no existe");
            }

            canchaDAO.actualizarHorario(id,
                    Time.valueOf(inicio), Time.valueOf(fin));

            return ResponseEntity.ok(
                    Map.of("mensaje", "Horario actualizado"));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", e.getMessage()));
        }
    }

    /** El administrador actualiza los datos generales de una cancha. */
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarCancha(
            @PathVariable int id,
            @RequestBody Map<String, Object> datos,
            HttpSession sesion) {

        boolean administrador = SesionUtil.esAdministrador(sesion);
        Integer idEncargado = SesionUtil.idJugador(sesion);

        if (!administrador && (idEncargado == null
                || !canchaDAO.esPropietario(id, idEncargado))) {
            return ResponseEntity.status(403).body(
                    Map.of("mensaje", "Solo puedes administrar tus propias canchas"));
        }

        try {
            Cancha actual = canchaDAO.buscarPorId(id);

            if (actual == null) {
                throw new IllegalArgumentException("La cancha no existe");
            }

            String nombre = texto(datos.get("nombre"), actual.getNombre());
            String direccion = texto(datos.get("direccion"), actual.getDireccion());
            String referencias = texto(datos.get("referencias"), actual.getReferencias());
            String detalles = texto(datos.get("detalles"), actual.getDetalles());
            String superficie = texto(datos.get("superficie"), actual.getSuperficie());
            String telefono = texto(datos.get("telefono"), actual.getTelefono());

            boolean techada = datos.get("techada") instanceof Boolean valor
                    ? valor : actual.isTechada();

            List<String> superficies = List.of(
                    "Grass sintético", "Grass natural",
                    "Losa de cemento", "Parquet");

            if (!superficies.contains(superficie)) {
                throw new IllegalArgumentException("Superficie no válida");
            }

            BigDecimal precio = datos.get("precioHora") == null
                    ? actual.getPrecioHora()
                    : new BigDecimal(String.valueOf(datos.get("precioHora")));

            if (precio.signum() <= 0) {
                throw new IllegalArgumentException(
                        "El precio por hora debe ser mayor que cero");
            }

            String horaInicio = texto(datos.get("horaInicio"),
                    actual.getHorarioInicio() == null
                            ? null : actual.getHorarioInicio().toString());

            String horaFin = texto(datos.get("horaFin"),
                    actual.getHorarioFin() == null
                            ? null : actual.getHorarioFin().toString());

            LocalTime inicio = LocalTime.parse(horaInicio);
            LocalTime fin = LocalTime.parse(horaFin);

            if (!inicio.isBefore(fin)) {
                throw new IllegalArgumentException(
                        "La apertura debe ser anterior al cierre");
            }

            actual.setNombre(nombre);
            actual.setDireccion(direccion);
            actual.setReferencias(referencias);
            actual.setDetalles(detalles);
            actual.setSuperficie(superficie);
            actual.setTechada(techada);
            actual.setPrecioHora(precio);
            actual.setTelefono(telefono);
            actual.setHorarioInicio(Time.valueOf(inicio));
            actual.setHorarioFin(Time.valueOf(fin));

            canchaDAO.actualizarCancha(actual);

            return ResponseEntity.ok(canchaDAO.buscarPorId(id));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", e.getMessage()));
        }
    }

    /** El encargado define qué deportes admite su cancha. */
    @PutMapping("/{id}/deportes")
    public ResponseEntity<?> actualizarDeportes(
            @PathVariable int id,
            @RequestBody Map<String, Object> datos,
            HttpSession sesion) {

        boolean administrador = SesionUtil.esAdministrador(sesion);
        Integer idEncargado = SesionUtil.idJugador(sesion);

        if (!administrador && (idEncargado == null
                || !canchaDAO.esPropietario(id, idEncargado))) {
            return ResponseEntity.status(403).body(
                    Map.of("mensaje", "Solo puedes administrar tus propias canchas"));
        }

        if (canchaDAO.buscarPorId(id) == null) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", "La cancha no existe"));
        }

        Object valor = datos.get("deportes");

        if (!(valor instanceof List<?> lista) || lista.isEmpty()) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", "Selecciona al menos un deporte"));
        }

        List<String> permitidos = List.of("Fútbol", "Vóley");
        List<String> deportes = new java.util.ArrayList<>();

        for (Object item : lista) {
            String deporte = item == null ? "" : String.valueOf(item).trim();

            if (!permitidos.contains(deporte)) {
                return ResponseEntity.badRequest().body(
                        Map.of("mensaje",
                                "Deporte no válido. Elige Fútbol o Vóley."));
            }

            if (!deportes.contains(deporte)) {
                deportes.add(deporte);
            }
        }

        try {
            canchaDAO.actualizarDeportes(id, deportes);

            return ResponseEntity.ok(Map.of(
                    "mensaje", "Deportes de la cancha actualizados",
                    "deportes", deportes));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", e.getMessage()));
        }
    }

    private String texto(Object valor, String porDefecto) {

        if (valor == null) {
            return porDefecto;
        }

        String texto = String.valueOf(valor).trim();

        return texto.isEmpty() ? porDefecto : texto;
    }
}
