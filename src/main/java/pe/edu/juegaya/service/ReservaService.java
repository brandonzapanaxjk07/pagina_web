package pe.edu.juegaya.service;

import org.springframework.stereotype.Service;

import pe.edu.juegaya.dao.BoletaDAO;
import pe.edu.juegaya.dao.CanchaDAO;
import pe.edu.juegaya.dao.ReservaDAO;
import pe.edu.juegaya.model.Cancha;
import pe.edu.juegaya.model.Reserva;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ReservaService {

    private final ReservaDAO reservaDAO;
    private final CanchaDAO canchaDAO;
    private final BoletaDAO boletaDAO;

    public ReservaService(ReservaDAO reservaDAO, CanchaDAO canchaDAO,
                          BoletaDAO boletaDAO) {
        this.reservaDAO = reservaDAO;
        this.canchaDAO = canchaDAO;
        this.boletaDAO = boletaDAO;
    }

    public Map<String, Object> disponibilidad(int idCancha, LocalDate fecha) {

        if (fecha == null) {
            throw new IllegalArgumentException("Selecciona una fecha.");
        }

        Cancha cancha = canchaDAO.buscarPorId(idCancha);

        if (cancha == null) {
            throw new IllegalArgumentException("La cancha no existe.");
        }

        return reservaDAO.disponibilidad(cancha, fecha);
    }

    public int solicitar(int idJugador, Reserva datos) {

        if (datos == null) {
            throw new IllegalArgumentException("Faltan los datos de la reserva.");
        }

        Cancha cancha = canchaDAO.buscarPorId(datos.getIdCancha());

        if (cancha == null) {
            throw new IllegalArgumentException("La cancha no existe.");
        }

        String visibilidad = normalizarVisibilidad(datos.getVisibilidad());
        String formaPago = normalizarFormaPago(datos.getFormaPago());
        int cupo = normalizarCupo(visibilidad, datos.getCupo());

        validarYCompletar(cancha, datos, idJugador, visibilidad, formaPago,
                cupo, new ArrayList<>());

        datos.setIdGrupo(UUID.randomUUID().toString());

        return reservaDAO.crear(datos);
    }

    /**
     * Registra una solicitud con varios bloques de horas. Los bloques pueden
     * ser consecutivos o estar separados en el mismo día.
     */
    public Map<String, Object> solicitarLote(int idJugador,
                                             Map<String, Object> datos) {

        if (datos == null) {
            throw new IllegalArgumentException("Faltan los datos de la reserva.");
        }

        int idCancha = entero(datos.get("idCancha"),
                "Selecciona una cancha.");
        LocalDate fecha = fecha(datos.get("fecha"));

        Cancha cancha = canchaDAO.buscarPorId(idCancha);

        if (cancha == null) {
            throw new IllegalArgumentException("La cancha no existe.");
        }

        String visibilidad = normalizarVisibilidad(
                texto(datos.get("visibilidad")));
        String formaPago = normalizarFormaPago(texto(datos.get("formaPago")));
        int cupo = normalizarCupo(visibilidad,
                entero(datos.get("cupo"), 1));

        Object horariosObj = datos.get("horarios");

        if (!(horariosObj instanceof List<?> horarios) || horarios.isEmpty()) {
            throw new IllegalArgumentException(
                    "Selecciona al menos un horario para reservar.");
        }

        String idGrupo = UUID.randomUUID().toString();
        List<Reserva> reservas = new ArrayList<>();
        List<LocalTime[]> seleccionadas = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        BigDecimal horasTotales = BigDecimal.ZERO;

        for (Object item : horarios) {

            if (!(item instanceof Map<?, ?> horario)) {
                throw new IllegalArgumentException(
                        "Uno de los horarios seleccionados no es válido.");
            }

            LocalTime inicio = hora(horario.get("horaInicio"));
            LocalTime fin = hora(horario.get("horaFin"));

            Reserva reserva = new Reserva();
            reserva.setIdCancha(idCancha);
            reserva.setFecha(fecha);
            reserva.setHoraInicio(inicio);
            reserva.setHoraFin(fin);

            validarYCompletar(cancha, reserva, idJugador, visibilidad,
                    formaPago, cupo, seleccionadas);

            reserva.setIdGrupo(idGrupo);
            reservas.add(reserva);
            seleccionadas.add(new LocalTime[]{inicio, fin});

            total = total.add(reserva.getMontoTotal());
            horasTotales = horasTotales.add(BigDecimal.valueOf(
                    Duration.between(inicio, fin).toMinutes())
                    .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP));
        }

        reservaDAO.crearLote(reservas);

        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("idGrupo", idGrupo);
        respuesta.put("reservas", reservas.size());
        respuesta.put("horas", horasTotales);
        respuesta.put("total", total);
        respuesta.put("mensaje",
                "Solicitud enviada al encargado de la cancha");

        return respuesta;
    }

    private void validarYCompletar(Cancha cancha, Reserva datos, int idJugador,
                                   String visibilidad, String formaPago, int cupo,
                                   List<LocalTime[]> seleccionadas) {

        LocalDate fecha = datos.getFecha();
        LocalTime inicio = datos.getHoraInicio();
        LocalTime fin = datos.getHoraFin();

        if (fecha == null) {
            throw new IllegalArgumentException("Selecciona una fecha.");
        }

        if (fecha.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "La fecha no puede ser anterior a hoy.");
        }

        if (inicio == null || fin == null || !inicio.isBefore(fin)) {
            throw new IllegalArgumentException("Selecciona un horario válido.");
        }

        if (fecha.equals(LocalDate.now())
                && inicio.isBefore(LocalTime.now())) {
            throw new IllegalArgumentException(
                    "Ese horario de hoy ya pasó. Elige una hora posterior.");
        }

        LocalTime apertura = cancha.getHorarioInicio() == null
                ? LocalTime.of(7, 0)
                : cancha.getHorarioInicio().toLocalTime();

        LocalTime cierre = cancha.getHorarioFin() == null
                ? LocalTime.of(22, 0)
                : cancha.getHorarioFin().toLocalTime();

        if (inicio.isBefore(apertura) || fin.isAfter(cierre)) {
            throw new IllegalArgumentException(
                    "El horario debe estar entre " + apertura + " y " + cierre + ".");
        }

        long minutos = Duration.between(inicio, fin).toMinutes();

        if (minutos % 60 != 0) {
            throw new IllegalArgumentException(
                    "Las reservas se realizan por horas completas.");
        }

        for (LocalTime[] elegida : seleccionadas) {
            if (inicio.isBefore(elegida[1]) && fin.isAfter(elegida[0])) {
                throw new IllegalArgumentException(
                        "Los horarios seleccionados no pueden superponerse.");
            }
        }

        if (reservaDAO.haySolapamiento(
                cancha.getIdCancha(), fecha, inicio, fin)) {

            throw new IllegalStateException(
                    "Uno de los horarios seleccionados ya está ocupado. "
                    + "Actualiza la disponibilidad y elige otro bloque.");
        }

        BigDecimal horas = BigDecimal.valueOf(minutos)
                .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);

        BigDecimal monto = cancha.getPrecioHora()
                .multiply(horas)
                .setScale(2, RoundingMode.HALF_UP);

        datos.setIdJugador(idJugador);
        datos.setMontoTotal(monto);
        datos.setEstado("Pendiente de pago");
        datos.setVisibilidad(visibilidad);
        datos.setFormaPago(formaPago);
        datos.setCupo(cupo);
    }

    private int normalizarCupo(String visibilidad, int cupo) {

        if (!"PUBLICA".equals(visibilidad)) {
            return 1;
        }

        if (cupo < 2 || cupo > 30) {
            throw new IllegalArgumentException(
                    "El cupo de una reserva pública debe estar entre 2 y 30 jugadores.");
        }

        return cupo;
    }

    private String normalizarVisibilidad(String valor) {

        String visibilidad = valor == null
                ? "PRIVADA"
                : valor.trim().toUpperCase();

        if (!"PUBLICA".equals(visibilidad) && !"PRIVADA".equals(visibilidad)) {
            throw new IllegalArgumentException(
                    "La reserva debe ser pública o privada.");
        }

        return visibilidad;
    }

    private String normalizarFormaPago(String valor) {

        String forma = valor == null
                ? "ORGANIZADOR"
                : valor.trim().toUpperCase();

        if (!"ORGANIZADOR".equals(forma)
                && !"DIVIDIDA".equals(forma)
                && !"APUESTA".equals(forma)) {

            throw new IllegalArgumentException(
                    "Selecciona una forma de pago válida.");
        }

        return forma;
    }

    /** Un jugador se suma a una reserva pública. */
    public void unirse(int idReserva, int idJugador) {

        Map<String, Object> reserva = reservaDAO.buscar(idReserva);

        if (reserva == null) {
            throw new IllegalArgumentException("La reserva no existe.");
        }

        int organizador = ((Number) reserva.get("idJugador")).intValue();

        if (organizador == idJugador) {
            throw new IllegalStateException(
                    "Ya eres el organizador de esta reserva.");
        }

        if (!"PUBLICA".equalsIgnoreCase(
                String.valueOf(reserva.get("visibilidad")))) {

            throw new IllegalStateException(
                    "Esta reserva es privada y no admite más jugadores.");
        }

        String estado = String.valueOf(reserva.get("estado"));

        if ("Cancelada".equalsIgnoreCase(estado)
                || "Vencida".equalsIgnoreCase(estado)) {

            throw new IllegalStateException(
                    "Esta reserva ya no está disponible.");
        }

        LocalDate fecha = (LocalDate) reserva.get("fecha");

        if (fecha.isBefore(LocalDate.now())) {
            throw new IllegalStateException(
                    "Esta reserva ya pasó.");
        }

        if (reservaDAO.esParticipante(idReserva, idJugador)) {
            throw new IllegalStateException(
                    "Ya estás unido a esta reserva.");
        }

        int cupo = ((Number) reserva.get("cupo")).intValue();

        if (reservaDAO.contarInteresados(idReserva) >= cupo) {
            throw new IllegalStateException(
                    "La reserva ya está completa.");
        }

        reservaDAO.unir(idReserva, idJugador);
    }

    /** Un jugador invitado sale de una reserva pública. */
    public void salirPublica(int idReserva, int idJugador) {

        Map<String, Object> reserva = reservaDAO.buscar(idReserva);

        if (reserva == null) {
            throw new IllegalArgumentException("La reserva no existe.");
        }

        if (!reservaDAO.salir(idReserva, idJugador)) {
            throw new IllegalStateException(
                    "No estás unido a esta reserva o eres el organizador.");
        }
    }

    /** Solo el organizador (o el encargado) ve los datos de los interesados. */
    public List<Map<String, Object>> interesados(
            int idReserva, int idJugador, boolean admin) {

        Map<String, Object> reserva = reservaDAO.buscar(idReserva);

        if (reserva == null) {
            throw new IllegalArgumentException("La reserva no existe.");
        }

        int organizador = ((Number) reserva.get("idJugador")).intValue();

        if (!admin && organizador != idJugador) {
            throw new IllegalStateException(
                    "Solo el organizador puede ver a los interesados.");
        }

        return reservaDAO.listarJugadores(idReserva);
    }

    public void cancelar(int idReserva, int idJugador) {

        Map<String, Object> reserva = reservaDAO.buscar(idReserva);

        if (reserva == null) {
            throw new IllegalArgumentException("La reserva no existe.");
        }

        int duenio = ((Number) reserva.get("idJugador")).intValue();

        if (duenio != idJugador) {
            throw new IllegalStateException(
                    "No puedes cancelar una reserva de otro usuario.");
        }

        String idGrupo = grupoDe(reserva);
        List<Map<String, Object>> bloques = reservaDAO.listarGrupo(idGrupo);

        for (Map<String, Object> bloque : bloques) {
            String estado = String.valueOf(bloque.get("estado"));

            if ("Pagada".equalsIgnoreCase(estado)) {
                throw new IllegalStateException(
                        "No puedes cancelar una reserva que ya fue pagada.");
            }
        }

        reservaDAO.actualizarEstadoGrupo(idGrupo, "Cancelada", null);
    }

    /** Aceptar (Aceptada) o rechazar (Cancelada) una solicitud completa. */
    public void responder(int idReserva, String estado, int idEncargado) {

        Map<String, Object> reserva = reservaDAO.buscar(idReserva);

        if (reserva == null) {
            throw new IllegalArgumentException("La reserva no existe.");
        }

        responderGrupo(grupoDe(reserva), estado, null, idEncargado);
    }

    public void responderGrupo(String idGrupo, String estado,
                               String metodoPago, int idEncargado) {

        List<Map<String, Object>> bloques = reservaDAO.listarGrupo(idGrupo);

        if (bloques.isEmpty()) {
            throw new IllegalArgumentException("La solicitud no existe.");
        }

        if (!reservaDAO.grupoPerteneceA(idGrupo, idEncargado)) {
            throw new IllegalStateException(
                    "Solo el encargado de esta cancha puede responder la solicitud.");
        }

        String normalizado = estado == null
                ? ""
                : estado.trim();

        if ("Pagada".equalsIgnoreCase(normalizado)
                || "Aceptada".equalsIgnoreCase(normalizado)) {

            String metodo = metodoPago == null || metodoPago.isBlank()
                    ? metodoPagoPorDefecto(bloques)
                    : metodoPago.trim();

            reservaDAO.actualizarEstadoGrupo(idGrupo, "Aceptada", metodo);
            return;
        }

        if ("Cancelada".equalsIgnoreCase(normalizado)) {
            reservaDAO.actualizarEstadoGrupo(idGrupo, "Cancelada", null);
            return;
        }

        throw new IllegalArgumentException(
                "El estado debe ser Aceptada o Cancelada.");
    }

    /**
     * El jugador pide postergar o anular una reserva ya pagada. La solicitud
     * solo se acepta si falta al menos 2 horas para el bloque más próximo.
     */
    public Map<String, Object> solicitarPostergacion(String idGrupo,
                                                     int idJugador,
                                                     String tipo,
                                                     String motivo) {

        List<Map<String, Object>> bloques = reservaDAO.listarGrupo(idGrupo);

        if (bloques.isEmpty()) {
            throw new IllegalArgumentException("La solicitud no existe.");
        }

        int duenio = ((Number) bloques.get(0).get("idJugador")).intValue();

        if (duenio != idJugador) {
            throw new IllegalStateException(
                    "Solo el jugador que solicitó la reserva puede pedir cambios.");
        }

        String normalizado = tipo == null ? "" : tipo.trim().toUpperCase();

        if (!"POSTERGACION".equals(normalizado)
                && !"ANULACION".equals(normalizado)) {
            throw new IllegalArgumentException(
                    "Elige postergación o anulación.");
        }

        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("Indica el motivo de tu solicitud.");
        }

        boolean pagada = bloques.stream().anyMatch(b ->
                "Pagada".equalsIgnoreCase(String.valueOf(b.get("estado"))));

        if (!pagada) {
            throw new IllegalStateException(
                    "Las solicitudes de postergación o anulación son para reservas pagadas.");
        }

        LocalDateTime inicio = inicioMasProximo(bloques);

        if (inicio == null) {
            throw new IllegalStateException(
                    "La reserva no tiene un horario válido.");
        }

        if (!LocalDateTime.now().plusHours(2).isBefore(inicio)) {
            throw new IllegalStateException(
                    "Solo puedes solicitar cambios con al menos 2 horas de anticipación.");
        }

        List<Map<String, Object>> existentes =
                reservaDAO.listarSolicitudesPorJugador(idJugador);

        for (Map<String, Object> existente : existentes) {
            if (idGrupo.equals(String.valueOf(existente.get("idGrupo")))
                    && "Pendiente".equalsIgnoreCase(
                            String.valueOf(existente.get("estado")))) {
                throw new IllegalStateException(
                        "Ya tienes una solicitud pendiente para esta reserva.");
            }
        }

        int idCancha = ((Number) bloques.get(0).get("idCancha")).intValue();

        int idSolicitud = reservaDAO.crearSolicitud(
                idGrupo, idJugador, idCancha, normalizado,
                motivo.trim());

        Map<String, Object> respuesta = new LinkedHashMap<>();

        respuesta.put("idSolicitud", idSolicitud);
        respuesta.put("mensaje",
                "Solicitud enviada al encargado. Te avisará cuando la revise.");

        return respuesta;
    }

    public List<Map<String, Object>> solicitudesDelEncargado(int idEncargado) {
        return reservaDAO.listarSolicitudesPorEncargado(idEncargado);
    }

    public List<Map<String, Object>> solicitudesDelJugador(int idJugador) {
        return reservaDAO.listarSolicitudesPorJugador(idJugador);
    }

    /** El encargado acepta o rechaza una postergación/anulación. */
    public void responderSolicitud(int idSolicitud, String estado,
                                   String respuesta, int idEncargado) {

        Map<String, Object> solicitud = reservaDAO.buscarSolicitud(idSolicitud);

        if (solicitud == null) {
            throw new IllegalArgumentException("La solicitud no existe.");
        }

        int duenio = ((Number) solicitud.get("idEncargado")).intValue();

        if (duenio != idEncargado) {
            throw new IllegalStateException(
                    "Solo el encargado de la cancha puede responder esta solicitud.");
        }

        String normalizado = estado == null ? "" : estado.trim();

        if (!"Aceptada".equalsIgnoreCase(normalizado)
                && !"Rechazada".equalsIgnoreCase(normalizado)) {
            throw new IllegalArgumentException(
                    "El estado debe ser Aceptada o Rechazada.");
        }

        boolean anulacion = "ANULACION".equalsIgnoreCase(
                String.valueOf(solicitud.get("tipo")));

        if ("Aceptada".equalsIgnoreCase(normalizado) && anulacion) {
            reservaDAO.actualizarEstadoGrupo(
                    String.valueOf(solicitud.get("idGrupo")),
                    "Cancelada", null);
        }

        reservaDAO.responderSolicitud(idSolicitud,
                "Aceptada".equalsIgnoreCase(normalizado)
                        ? "Aceptada" : "Rechazada",
                respuesta == null || respuesta.isBlank()
                        ? null : respuesta.trim());
    }

    public List<Map<String, Object>> frecuenciaCanchas() {
        return reservaDAO.frecuencia();
    }

    private LocalDateTime inicioMasProximo(List<Map<String, Object>> bloques) {

        LocalDateTime proximo = null;

        for (Map<String, Object> bloque : bloques) {

            try {
                LocalDate fecha = LocalDate.parse(
                        String.valueOf(bloque.get("fecha")));
                LocalTime hora = LocalTime.parse(
                        String.valueOf(bloque.get("horaInicio")));
                LocalDateTime inicio = LocalDateTime.of(fecha, hora);

                if (proximo == null || inicio.isBefore(proximo)) {
                    proximo = inicio;
                }

            } catch (RuntimeException e) {
                // Un bloque con formato inválido no impide revisar los demás.
            }
        }

        return proximo;
    }

    /**
     * El jugador confirma el pago simulado. Genera la boleta una sola vez
     * por solicitud y marca todos los bloques como pagados.
     */
    public Map<String, Object> pagarGrupo(String idGrupo, int idJugador,
                                          String metodoPago) {

        List<Map<String, Object>> bloques = reservaDAO.listarGrupo(idGrupo);

        if (bloques.isEmpty()) {
            throw new IllegalArgumentException("La solicitud no existe.");
        }

        int duenio = ((Number) bloques.get(0).get("idJugador")).intValue();

        if (duenio != idJugador) {
            throw new IllegalStateException(
                    "Solo el jugador que solicitó la reserva puede pagarla.");
        }

        Map<String, Object> existente = boletaDAO.buscarPorGrupo(idGrupo);

        if (existente != null) {
            return existente;
        }

        for (Map<String, Object> bloque : bloques) {
            String estado = String.valueOf(bloque.get("estado"));

            if ("Cancelada".equalsIgnoreCase(estado)
                    || "Vencida".equalsIgnoreCase(estado)) {
                throw new IllegalStateException(
                        "La solicitud fue cancelada y ya no se puede pagar.");
            }

            if (!"Aceptada".equalsIgnoreCase(estado)) {
                throw new IllegalStateException(
                        "El encargado todavía no aceptó esta solicitud.");
            }
        }

        String metodo = metodoPago == null || metodoPago.isBlank()
                ? metodoPagoPorDefecto(bloques)
                : metodoPago.trim();

        reservaDAO.actualizarEstadoGrupo(idGrupo, "Pagada", metodo);

        try {
            return boletaDAO.crearParaGrupo(idGrupo, duenio, metodo);
        } catch (RuntimeException e) {
            reservaDAO.actualizarEstadoGrupo(idGrupo, "Aceptada", metodo);
            throw e;
        }
    }

    private String metodoPagoPorDefecto(List<Map<String, Object>> bloques) {

        for (Map<String, Object> bloque : bloques) {
            Object metodo = bloque.get("metodoPago");

            if (metodo != null && !String.valueOf(metodo).isBlank()) {
                return String.valueOf(metodo);
            }
        }

        for (Map<String, Object> bloque : bloques) {
            Object telefono = bloque.get("telefonoCancha");

            if (telefono != null && !String.valueOf(telefono).isBlank()) {
                return "Yape / Plin al " + telefono;
            }
        }

        return "Yape / Plin / transferencia bancaria";
    }

    private String grupoDe(Map<String, Object> reserva) {

        Object grupo = reserva.get("idGrupo");

        if (grupo != null && !String.valueOf(grupo).isBlank()) {
            return String.valueOf(grupo);
        }

        return "R" + reserva.get("idReserva");
    }

    private String texto(Object valor) {
        return valor == null ? null : String.valueOf(valor);
    }

    private int entero(Object valor, int porDefecto) {

        if (valor instanceof Number numero) {
            return numero.intValue();
        }

        try {
            return Integer.parseInt(String.valueOf(valor));
        } catch (RuntimeException e) {
            return porDefecto;
        }
    }

    private int entero(Object valor, String mensaje) {

        int numero = entero(valor, 0);

        if (numero <= 0) {
            throw new IllegalArgumentException(mensaje);
        }

        return numero;
    }

    private LocalDate fecha(Object valor) {

        try {
            return LocalDate.parse(String.valueOf(valor).trim());
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Selecciona una fecha válida.");
        }
    }

    private LocalTime hora(Object valor) {

        try {
            return LocalTime.parse(String.valueOf(valor).trim());
        } catch (RuntimeException e) {
            throw new IllegalArgumentException(
                    "Selecciona un horario válido.");
        }
    }
}
