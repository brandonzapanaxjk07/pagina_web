package pe.edu.juegaya.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import pe.edu.juegaya.config.SesionUtil;
import pe.edu.juegaya.dao.BoletaDAO;
import pe.edu.juegaya.dao.ReservaDAO;
import pe.edu.juegaya.model.Reserva;
import pe.edu.juegaya.service.ReservaService;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reservas")
@CrossOrigin(origins = "*")
public class ReservaController {

    private final ReservaService reservaService;
    private final ReservaDAO reservaDAO;
    private final BoletaDAO boletaDAO;
    private final pe.edu.juegaya.dao.CanchaDAO canchaDAO;

    public ReservaController(ReservaService reservaService,
                             ReservaDAO reservaDAO,
                             BoletaDAO boletaDAO,
                             pe.edu.juegaya.dao.CanchaDAO canchaDAO) {
        this.reservaService = reservaService;
        this.reservaDAO = reservaDAO;
        this.boletaDAO = boletaDAO;
        this.canchaDAO = canchaDAO;
    }

    /** True si el encargado de la sesión es dueño de la cancha de la reserva. */
    private boolean encargadoDeReserva(HttpSession sesion, int idReserva) {

        Integer idEncargado = SesionUtil.idJugador(sesion);

        if (idEncargado == null || !SesionUtil.esEncargado(sesion)) {
            return false;
        }

        Map<String, Object> reserva = reservaDAO.buscar(idReserva);

        return reserva != null && canchaDAO.esPropietario(
                ((Number) reserva.get("idCancha")).intValue(), idEncargado);
    }

    @GetMapping("/disponibilidad/{idCancha}")
    public ResponseEntity<?> disponibilidad(
            @PathVariable int idCancha,
            @RequestParam String fecha) {

        try {
            LocalDate dia = LocalDate.parse(fecha.trim());

            return ResponseEntity.ok(
                    reservaService.disponibilidad(idCancha, dia));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> misReservas(HttpSession sesion) {

        Integer idJugador = SesionUtil.idJugador(sesion);

        if (idJugador == null) {
            return ResponseEntity.status(401).body(
                    Map.of("mensaje", "Inicia sesión para ver tus reservas"));
        }

        return ResponseEntity.ok(reservaDAO.listarPorJugador(idJugador));
    }

    @GetMapping("/todas")
    public ResponseEntity<?> todas(HttpSession sesion) {

        if (!SesionUtil.esEncargado(sesion)) {
            return ResponseEntity.status(403).body(
                    Map.of("mensaje",
                            "Solo el encargado puede ver las solicitudes de sus canchas"));
        }

        Integer idEncargado = SesionUtil.idJugador(sesion);

        return ResponseEntity.ok(
                reservaDAO.listarPorEncargado(idEncargado));
    }

    /** Ranking de canchas por frecuencia: solo administración global. */
    @GetMapping("/frecuencia")
    public ResponseEntity<?> frecuencia(HttpSession sesion) {

        if (!SesionUtil.esAdministrador(sesion)) {
            return ResponseEntity.status(403).body(
                    Map.of("mensaje",
                            "Solo el administrador puede ver la frecuencia de canchas"));
        }

        return ResponseEntity.ok(reservaDAO.frecuencia());
    }

    @GetMapping("/publicas")
    public ResponseEntity<?> publicas(HttpSession sesion) {

        Integer idJugador = SesionUtil.idJugador(sesion);

        if (idJugador == null) {
            return ResponseEntity.status(401).body(
                    Map.of("mensaje", "Inicia sesión para ver las reservas públicas"));
        }

        return ResponseEntity.ok(reservaDAO.listarPublicas(idJugador));
    }

    @GetMapping("/{id}/jugadores")
    public ResponseEntity<?> jugadores(@PathVariable int id,
                                       HttpSession sesion) {

        Integer idJugador = SesionUtil.idJugador(sesion);

        if (idJugador == null) {
            return ResponseEntity.status(401).body(
                    Map.of("mensaje", "Inicia sesión para ver a los interesados"));
        }

        try {
            return ResponseEntity.ok(reservaService.interesados(
                    id, idJugador, encargadoDeReserva(sesion, id)));

        } catch (RuntimeException e) {
            return ResponseEntity.status(403).body(
                    Map.of("mensaje", e.getMessage()));
        }
    }

    @PostMapping("/{id}/unirse")
    public ResponseEntity<?> unirse(@PathVariable int id,
                                    HttpSession sesion) {

        if (SesionUtil.esAdministrador(sesion)) {
            return ResponseEntity.status(403).body(
                    Map.of("mensaje",
                            "El administrador no puede solicitar ni unirse a reservas"));
        }

        Integer idJugador = SesionUtil.idJugador(sesion);

        if (idJugador == null) {
            return ResponseEntity.status(401).body(
                    Map.of("mensaje", "Inicia sesión para unirte a una reserva"));
        }

        try {
            reservaService.unirse(id, idJugador);

            return ResponseEntity.ok(
                    Map.of("mensaje", "Te uniste a la reserva pública"));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}/unirse")
    public ResponseEntity<?> salirPublica(@PathVariable int id,
                                          HttpSession sesion) {

        Integer idJugador = SesionUtil.idJugador(sesion);

        if (idJugador == null) {
            return ResponseEntity.status(401).body(
                    Map.of("mensaje", "Inicia sesión para gestionar tus reservas"));
        }

        try {
            reservaService.salirPublica(id, idJugador);

            return ResponseEntity.ok(
                    Map.of("mensaje", "Saliste de la reserva pública"));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> solicitar(@RequestBody Reserva reserva,
                                       HttpSession sesion) {

        if (SesionUtil.esAdministrador(sesion)) {
            return ResponseEntity.status(403).body(
                    Map.of("mensaje",
                            "El administrador no puede solicitar reservas"));
        }

        Integer idJugador = SesionUtil.idJugador(sesion);

        if (idJugador == null) {
            return ResponseEntity.status(401).body(
                    Map.of("mensaje", "Inicia sesión para reservar una cancha"));
        }

        try {
            int idReserva = reservaService.solicitar(idJugador, reserva);

            return ResponseEntity.ok(Map.of(
                    "idReserva", idReserva,
                    "mensaje", "Solicitud enviada al encargado de la cancha"
            ));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", e.getMessage()));
        }
    }

    /** Solicitud con uno o varios bloques de horas (pueden no ser seguidos). */
    @PostMapping("/lote")
    public ResponseEntity<?> solicitarLote(@RequestBody Map<String, Object> datos,
                                           HttpSession sesion) {

        if (SesionUtil.esAdministrador(sesion)) {
            return ResponseEntity.status(403).body(
                    Map.of("mensaje",
                            "El administrador no puede solicitar reservas"));
        }

        Integer idJugador = SesionUtil.idJugador(sesion);

        if (idJugador == null) {
            return ResponseEntity.status(401).body(
                    Map.of("mensaje", "Inicia sesión para reservar una cancha"));
        }

        try {
            return ResponseEntity.ok(
                    reservaService.solicitarLote(idJugador, datos));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", e.getMessage()));
        }
    }

    /** Bloques que forman una solicitud, con el método de pago indicado. */
    @GetMapping("/grupo/{idGrupo}")
    public ResponseEntity<?> grupo(@PathVariable String idGrupo,
                                   HttpSession sesion) {

        Integer idJugador = SesionUtil.idJugador(sesion);

        if (idJugador == null) {
            return ResponseEntity.status(401).body(
                    Map.of("mensaje", "Inicia sesión para ver la solicitud"));
        }

        List<Map<String, Object>> bloques = reservaDAO.listarGrupo(idGrupo);

        if (bloques.isEmpty()) {
            return ResponseEntity.status(404).body(
                    Map.of("mensaje", "La solicitud no existe"));
        }

        int duenio = ((Number) bloques.get(0).get("idJugador")).intValue();

        Integer idEncargado = SesionUtil.idJugador(sesion);
        boolean encargadoDuenio = idEncargado != null
                && SesionUtil.esEncargado(sesion)
                && reservaDAO.grupoPerteneceA(idGrupo, idEncargado);

        if (duenio != idJugador && !encargadoDuenio) {
            return ResponseEntity.status(403).body(
                    Map.of("mensaje", "No puedes ver esta solicitud"));
        }

        return ResponseEntity.ok(bloques);
    }

    /** El encargado acepta o rechaza la solicitud completa. */
    @PatchMapping("/grupo/{idGrupo}/estado")
    public ResponseEntity<?> responderGrupo(
            @PathVariable String idGrupo,
            @RequestBody Map<String, String> datos,
            HttpSession sesion) {

        if (!SesionUtil.esEncargado(sesion)) {
            return ResponseEntity.status(403).body(
                    Map.of("mensaje",
                            "Solo el encargado de la cancha puede responder solicitudes"));
        }

        try {
            reservaService.responderGrupo(
                    idGrupo, datos.get("estado"), datos.get("metodoPago"),
                    SesionUtil.idJugador(sesion));

            return ResponseEntity.ok(
                    Map.of("mensaje", "Solicitud actualizada"));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", e.getMessage()));
        }
    }

    /** El jugador confirma el pago simulado y obtiene su boleta. */
    @PostMapping("/grupo/{idGrupo}/pagar")
    public ResponseEntity<?> pagar(@PathVariable String idGrupo,
                                   @RequestBody(required = false)
                                   Map<String, String> datos,
                                   HttpSession sesion) {

        if (SesionUtil.esAdministrador(sesion)) {
            return ResponseEntity.status(403).body(
                    Map.of("mensaje",
                            "El administrador no puede pagar reservas"));
        }

        Integer idJugador = SesionUtil.idJugador(sesion);

        if (idJugador == null) {
            return ResponseEntity.status(401).body(
                    Map.of("mensaje", "Inicia sesión para pagar la reserva"));
        }

        try {
            String metodo = datos == null ? null : datos.get("metodoPago");

            return ResponseEntity.ok(
                    reservaService.pagarGrupo(idGrupo, idJugador, metodo));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", e.getMessage()));
        }
    }

    @GetMapping("/boletas")
    public ResponseEntity<?> misBoletas(HttpSession sesion) {

        Integer idJugador = SesionUtil.idJugador(sesion);

        if (idJugador == null) {
            return ResponseEntity.status(401).body(
                    Map.of("mensaje", "Inicia sesión para ver tus boletas"));
        }

        return ResponseEntity.ok(boletaDAO.listarPorJugador(idJugador));
    }

    @GetMapping("/boletas/todas")
    public ResponseEntity<?> todasLasBoletas(HttpSession sesion) {

        if (!SesionUtil.esEncargado(sesion)) {
            return ResponseEntity.status(403).body(
                    Map.of("mensaje",
                            "Solo el encargado puede ver las boletas de sus canchas"));
        }

        return ResponseEntity.ok(
                boletaDAO.listarPorEncargado(SesionUtil.idJugador(sesion)));
    }

    @GetMapping("/boletas/{idGrupo}")
    public ResponseEntity<?> boleta(@PathVariable String idGrupo,
                                    HttpSession sesion) {

        Integer idJugador = SesionUtil.idJugador(sesion);

        if (idJugador == null) {
            return ResponseEntity.status(401).body(
                    Map.of("mensaje", "Inicia sesión para ver la boleta"));
        }

        Map<String, Object> boleta = boletaDAO.buscarPorGrupo(idGrupo);

        if (boleta == null) {
            return ResponseEntity.status(404).body(
                    Map.of("mensaje", "La boleta todavía no fue emitida"));
        }

        int duenio = ((Number) boleta.get("idJugador")).intValue();

        Integer idEncargado = SesionUtil.idJugador(sesion);
        boolean encargadoDuenio = idEncargado != null
                && SesionUtil.esEncargado(sesion)
                && reservaDAO.grupoPerteneceA(idGrupo, idEncargado);

        if (duenio != idJugador && !encargadoDuenio) {
            return ResponseEntity.status(403).body(
                    Map.of("mensaje", "No puedes ver esta boleta"));
        }

        return ResponseEntity.ok(boleta);
    }

    /** El jugador pide postergar o anular una reserva pagada. */
    @PostMapping("/grupo/{idGrupo}/solicitud")
    public ResponseEntity<?> solicitarCambio(
            @PathVariable String idGrupo,
            @RequestBody Map<String, String> datos,
            HttpSession sesion) {

        Integer idJugador = SesionUtil.idJugador(sesion);

        if (idJugador == null) {
            return ResponseEntity.status(401).body(
                    Map.of("mensaje", "Inicia sesión para solicitar cambios"));
        }

        try {
            return ResponseEntity.ok(reservaService.solicitarPostergacion(
                    idGrupo, idJugador,
                    datos.get("tipo"), datos.get("motivo")));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", e.getMessage()));
        }
    }

    /** Solicitudes de postergación/anulación recibidas por el encargado. */
    @GetMapping("/solicitudes")
    public ResponseEntity<?> solicitudesEncargado(HttpSession sesion) {

        if (!SesionUtil.esEncargado(sesion)) {
            return ResponseEntity.status(403).body(
                    Map.of("mensaje",
                            "Solo el encargado puede ver las solicitudes de cambio"));
        }

        return ResponseEntity.ok(reservaService.solicitudesDelEncargado(
                SesionUtil.idJugador(sesion)));
    }

    /** Solicitudes de cambio hechas por el jugador autenticado. */
    @GetMapping("/solicitudes/mias")
    public ResponseEntity<?> solicitudesJugador(HttpSession sesion) {

        Integer idJugador = SesionUtil.idJugador(sesion);

        if (idJugador == null) {
            return ResponseEntity.status(401).body(
                    Map.of("mensaje", "Inicia sesión para ver tus solicitudes"));
        }

        return ResponseEntity.ok(
                reservaService.solicitudesDelJugador(idJugador));
    }

    /** El encargado acepta o rechaza una solicitud de cambio. */
    @PatchMapping("/solicitudes/{id}/estado")
    public ResponseEntity<?> responderSolicitud(
            @PathVariable int id,
            @RequestBody Map<String, String> datos,
            HttpSession sesion) {

        if (!SesionUtil.esEncargado(sesion)) {
            return ResponseEntity.status(403).body(
                    Map.of("mensaje",
                            "Solo el encargado puede responder solicitudes"));
        }

        try {
            reservaService.responderSolicitud(
                    id, datos.get("estado"), datos.get("respuesta"),
                    SesionUtil.idJugador(sesion));

            return ResponseEntity.ok(
                    Map.of("mensaje", "Solicitud actualizada"));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> cancelar(@PathVariable int id,
                                      HttpSession sesion) {

        Integer idJugador = SesionUtil.idJugador(sesion);

        if (idJugador == null) {
            return ResponseEntity.status(401).body(
                    Map.of("mensaje", "Inicia sesión para gestionar tus reservas"));
        }

        try {
            reservaService.cancelar(id, idJugador);

            return ResponseEntity.ok(
                    Map.of("mensaje", "Reserva cancelada"));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", e.getMessage()));
        }
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> responder(@PathVariable int id,
                                       @RequestBody Map<String, String> datos,
                                       HttpSession sesion) {

        if (!SesionUtil.esEncargado(sesion)) {
            return ResponseEntity.status(403).body(
                    Map.of("mensaje",
                            "Solo el encargado de la cancha puede responder solicitudes"));
        }

        try {
            reservaService.responder(id, datos.get("estado"),
                    SesionUtil.idJugador(sesion));

            return ResponseEntity.ok(
                    Map.of("mensaje", "Solicitud actualizada"));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", e.getMessage()));
        }
    }
}
