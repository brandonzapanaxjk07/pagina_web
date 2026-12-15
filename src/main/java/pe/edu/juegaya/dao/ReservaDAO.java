package pe.edu.juegaya.dao;

import pe.edu.juegaya.config.ConexionBD;
import pe.edu.juegaya.model.Cancha;
import pe.edu.juegaya.model.Reserva;

import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class ReservaDAO {

    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    /** Duración estimada de un partido para bloquear el horario de la cancha. */
    private static final int HORAS_PARTIDO = 1;

    private static final String COLUMNAS =
            "r.id_reserva, r.id_grupo, r.metodo_pago, r.id_cancha, "
            + "c.nombre AS cancha, c.direccion, c.telefono AS telefono_cancha, "
            + "r.id_jugador, CONCAT(j.nombres, ' ', j.apellidos) AS jugador, "
            + "r.fecha, r.hora_inicio, r.hora_fin, r.monto_total, r.estado, "
            + "r.visibilidad, r.forma_pago, r.cupo, "
            + "(SELECT COUNT(*) FROM reserva_jugador rj "
            + " WHERE rj.id_reserva = r.id_reserva) AS interesados, "
            + "r.fecha_alta";

    private static final String JOINS =
            "FROM reserva r "
            + "JOIN cancha c ON c.id_cancha = r.id_cancha "
            + "JOIN jugador j ON j.id_jugador = r.id_jugador ";

    public List<Map<String, Object>> listarPorJugador(int idJugador) {

        String sql = "SELECT " + COLUMNAS + " " + JOINS
                + "WHERE r.id_jugador = ? "
                + "ORDER BY r.fecha DESC, r.hora_inicio DESC";

        return listar(sql, idJugador);
    }

    public List<Map<String, Object>> listarTodas() {

        String sql = "SELECT " + COLUMNAS + " " + JOINS
                + "ORDER BY r.estado = 'Pendiente de pago' DESC, "
                + "r.fecha DESC, r.hora_inicio DESC";

        return listar(sql, null);
    }

    /** Solicitudes de reserva de las canchas que pertenecen a un encargado. */
    public List<Map<String, Object>> listarPorEncargado(int idEncargado) {

        String sql = "SELECT " + COLUMNAS + " " + JOINS
                + "WHERE c.id_encargado = ? "
                + "ORDER BY r.estado = 'Pendiente de pago' DESC, "
                + "r.fecha DESC, r.hora_inicio DESC";

        List<Map<String, Object>> reservas = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idEncargado);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    reservas.add(mapearReserva(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al listar las reservas del encargado: "
                    + e.getMessage(), e);
        }

        return reservas;
    }

    /** True si todos los bloques del grupo pertenecen al encargado. */
    public boolean grupoPerteneceA(String idGrupo, int idEncargado) {

        String sql = "SELECT COUNT(*) FROM reserva r "
                + "JOIN cancha c ON c.id_cancha = r.id_cancha "
                + "WHERE r.id_grupo = ? AND c.id_encargado = ?";

        String total = "SELECT COUNT(*) FROM reserva WHERE id_grupo = ?";

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            int propias;

            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setString(1, idGrupo);
                ps.setInt(2, idEncargado);

                try (ResultSet rs = ps.executeQuery()) {
                    propias = rs.next() ? rs.getInt(1) : 0;
                }
            }

            if (propias == 0) {
                return false;
            }

            try (PreparedStatement ps = conexion.prepareStatement(total)) {
                ps.setString(1, idGrupo);

                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() && rs.getInt(1) == propias;
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al verificar la solicitud del encargado: "
                    + e.getMessage(), e);
        }
    }

    /** Ranking de canchas por frecuencia de reservas y solicitudes. */
    public List<Map<String, Object>> frecuencia() {

        String sql = "SELECT c.id_cancha, c.nombre, c.direccion, "
                + "COUNT(r.id_reserva) AS reservas, "
                + "COALESCE(SUM(r.estado = 'Pagada'), 0) AS pagadas, "
                + "COALESCE(SUM(r.estado = 'Pendiente de pago'), 0) AS pendientes, "
                + "COALESCE(SUM(r.estado = 'Aceptada'), 0) AS aceptadas, "
                + "(SELECT COUNT(*) FROM solicitud_reserva s "
                + " WHERE s.id_cancha = c.id_cancha) AS solicitudes "
                + "FROM cancha c "
                + "LEFT JOIN reserva r ON r.id_cancha = c.id_cancha "
                + "GROUP BY c.id_cancha, c.nombre, c.direccion "
                + "ORDER BY reservas DESC, solicitudes DESC, c.nombre";

        List<Map<String, Object>> ranking = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Map<String, Object> fila = new LinkedHashMap<>();

                fila.put("idCancha", rs.getInt("id_cancha"));
                fila.put("cancha", rs.getString("nombre"));
                fila.put("direccion", rs.getString("direccion"));
                fila.put("reservas", rs.getInt("reservas"));
                fila.put("pagadas", rs.getInt("pagadas"));
                fila.put("pendientes", rs.getInt("pendientes"));
                fila.put("aceptadas", rs.getInt("aceptadas"));
                fila.put("solicitudes", rs.getInt("solicitudes"));
                fila.put("frecuencia",
                        rs.getInt("reservas") + rs.getInt("solicitudes"));

                ranking.add(fila);
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al calcular la frecuencia de las canchas: "
                    + e.getMessage(), e);
        }

        return ranking;
    }

    /** Registra una solicitud de postergación o anulación. */
    public int crearSolicitud(String idGrupo, int idJugador, int idCancha,
                              String tipo, String motivo) {

        String sql = "INSERT INTO solicitud_reserva "
                + "(id_grupo, id_jugador, id_cancha, tipo, motivo, estado) "
                + "VALUES (?, ?, ?, ?, ?, 'Pendiente')";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(
                     sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, idGrupo);
            ps.setInt(2, idJugador);
            ps.setInt(3, idCancha);
            ps.setString(4, tipo);
            ps.setString(5, motivo);

            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {
                return claves.next() ? claves.getInt(1) : 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al registrar la solicitud: " + e.getMessage(), e);
        }
    }

    /** Solicitudes de postergación/anulación de las canchas del encargado. */
    public List<Map<String, Object>> listarSolicitudesPorEncargado(
            int idEncargado) {

        String sql = "SELECT s.id_solicitud, s.id_grupo, s.id_jugador, "
                + "s.id_cancha, s.tipo, s.motivo, s.estado, s.respuesta, "
                + "s.fecha_registro, s.fecha_respuesta, "
                + "CONCAT(j.nombres, ' ', j.apellidos) AS jugador, "
                + "c.nombre AS cancha, "
                + "(SELECT MIN(r2.fecha) FROM reserva r2 "
                + " WHERE r2.id_grupo = s.id_grupo) AS fecha, "
                + "(SELECT MIN(r2.hora_inicio) FROM reserva r2 "
                + " WHERE r2.id_grupo = s.id_grupo) AS hora_inicio, "
                + "(SELECT MAX(r2.hora_fin) FROM reserva r2 "
                + " WHERE r2.id_grupo = s.id_grupo) AS hora_fin "
                + "FROM solicitud_reserva s "
                + "JOIN jugador j ON j.id_jugador = s.id_jugador "
                + "JOIN cancha c ON c.id_cancha = s.id_cancha "
                + "WHERE c.id_encargado = ? "
                + "ORDER BY s.estado = 'Pendiente' DESC, s.fecha_registro DESC";

        List<Map<String, Object>> solicitudes = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idEncargado);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    solicitudes.add(mapearSolicitud(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al listar las solicitudes del encargado: "
                    + e.getMessage(), e);
        }

        return solicitudes;
    }

    /** Solicitudes hechas por un jugador. */
    public List<Map<String, Object>> listarSolicitudesPorJugador(
            int idJugador) {

        String sql = "SELECT s.id_solicitud, s.id_grupo, s.id_jugador, "
                + "s.id_cancha, s.tipo, s.motivo, s.estado, s.respuesta, "
                + "s.fecha_registro, s.fecha_respuesta, "
                + "CONCAT(j.nombres, ' ', j.apellidos) AS jugador, "
                + "c.nombre AS cancha, "
                + "(SELECT MIN(r2.fecha) FROM reserva r2 "
                + " WHERE r2.id_grupo = s.id_grupo) AS fecha, "
                + "(SELECT MIN(r2.hora_inicio) FROM reserva r2 "
                + " WHERE r2.id_grupo = s.id_grupo) AS hora_inicio, "
                + "(SELECT MAX(r2.hora_fin) FROM reserva r2 "
                + " WHERE r2.id_grupo = s.id_grupo) AS hora_fin "
                + "FROM solicitud_reserva s "
                + "JOIN jugador j ON j.id_jugador = s.id_jugador "
                + "JOIN cancha c ON c.id_cancha = s.id_cancha "
                + "WHERE s.id_jugador = ? "
                + "ORDER BY s.fecha_registro DESC";

        List<Map<String, Object>> solicitudes = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idJugador);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    solicitudes.add(mapearSolicitud(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al listar tus solicitudes: " + e.getMessage(), e);
        }

        return solicitudes;
    }

    public Map<String, Object> buscarSolicitud(int idSolicitud) {

        String sql = "SELECT s.id_solicitud, s.id_grupo, s.id_jugador, "
                + "s.id_cancha, s.tipo, s.motivo, s.estado, s.respuesta, "
                + "s.fecha_registro, s.fecha_respuesta, "
                + "CONCAT(j.nombres, ' ', j.apellidos) AS jugador, "
                + "c.nombre AS cancha, c.id_encargado, "
                + "(SELECT MIN(r2.fecha) FROM reserva r2 "
                + " WHERE r2.id_grupo = s.id_grupo) AS fecha, "
                + "(SELECT MIN(r2.hora_inicio) FROM reserva r2 "
                + " WHERE r2.id_grupo = s.id_grupo) AS hora_inicio, "
                + "(SELECT MAX(r2.hora_fin) FROM reserva r2 "
                + " WHERE r2.id_grupo = s.id_grupo) AS hora_fin "
                + "FROM solicitud_reserva s "
                + "JOIN jugador j ON j.id_jugador = s.id_jugador "
                + "JOIN cancha c ON c.id_cancha = s.id_cancha "
                + "WHERE s.id_solicitud = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idSolicitud);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    Map<String, Object> solicitud = mapearSolicitud(rs);
                    solicitud.put("idEncargado", rs.getInt("id_encargado"));
                    return solicitud;
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al buscar la solicitud: " + e.getMessage(), e);
        }

        return null;
    }

    public boolean responderSolicitud(int idSolicitud, String estado,
                                      String respuesta) {

        String sql = "UPDATE solicitud_reserva SET estado = ?, respuesta = ?, "
                + "fecha_respuesta = NOW() WHERE id_solicitud = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, estado);
            ps.setString(2, respuesta);
            ps.setInt(3, idSolicitud);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al responder la solicitud: " + e.getMessage(), e);
        }
    }

    private Map<String, Object> mapearSolicitud(ResultSet rs)
            throws SQLException {

        Map<String, Object> solicitud = new LinkedHashMap<>();

        solicitud.put("idSolicitud", rs.getInt("id_solicitud"));
        solicitud.put("idGrupo", rs.getString("id_grupo"));
        solicitud.put("idJugador", rs.getInt("id_jugador"));
        solicitud.put("idCancha", rs.getInt("id_cancha"));
        solicitud.put("jugador", rs.getString("jugador"));
        solicitud.put("cancha", rs.getString("cancha"));
        solicitud.put("tipo", rs.getString("tipo"));
        solicitud.put("motivo", rs.getString("motivo"));
        solicitud.put("estado", rs.getString("estado"));
        solicitud.put("respuesta", rs.getString("respuesta"));

        Date fecha = rs.getDate("fecha");
        solicitud.put("fecha", fecha == null ? null : fecha.toLocalDate().toString());
        solicitud.put("horaInicio", hora(rs.getTime("hora_inicio")));
        solicitud.put("horaFin", hora(rs.getTime("hora_fin")));

        Timestamp registro = rs.getTimestamp("fecha_registro");
        solicitud.put("fechaRegistro",
                registro == null ? null : registro.toLocalDateTime().toString());

        Timestamp respuesta = rs.getTimestamp("fecha_respuesta");
        solicitud.put("fechaRespuesta",
                respuesta == null ? null : respuesta.toLocalDateTime().toString());

        return solicitud;
    }

    private List<Map<String, Object>> listar(String sql, Integer idJugador) {

        List<Map<String, Object>> reservas = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            if (idJugador != null) {
                ps.setInt(1, idJugador);
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    reservas.add(mapearReserva(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al listar reservas: " + e.getMessage(), e);
        }

        return reservas;
    }

    private Map<String, Object> mapearReserva(ResultSet rs) throws SQLException {

        Map<String, Object> reserva = new LinkedHashMap<>();

        reserva.put("idReserva", rs.getInt("id_reserva"));
        reserva.put("idGrupo", rs.getString("id_grupo"));
        reserva.put("metodoPago", rs.getString("metodo_pago"));
        reserva.put("idCancha", rs.getInt("id_cancha"));
        reserva.put("cancha", rs.getString("cancha"));
        reserva.put("direccion", rs.getString("direccion"));
        reserva.put("telefonoCancha", rs.getString("telefono_cancha"));
        reserva.put("idJugador", rs.getInt("id_jugador"));
        reserva.put("jugador", rs.getString("jugador"));
        reserva.put("fecha", rs.getDate("fecha").toLocalDate().toString());
        reserva.put("horaInicio", hora(rs.getTime("hora_inicio")));
        reserva.put("horaFin", hora(rs.getTime("hora_fin")));
        reserva.put("montoTotal", rs.getBigDecimal("monto_total"));
        reserva.put("estado", rs.getString("estado"));
        reserva.put("visibilidad", rs.getString("visibilidad"));
        reserva.put("formaPago", rs.getString("forma_pago"));
        reserva.put("cupo", rs.getInt("cupo"));
        reserva.put("interesados", rs.getInt("interesados"));

        Timestamp alta = rs.getTimestamp("fecha_alta");
        reserva.put("fechaAlta",
                alta == null ? null : alta.toLocalDateTime().toString());

        return reserva;
    }

    /**
     * Reservas públicas de otros jugadores a las que el usuario puede unirse.
     */
    public List<Map<String, Object>> listarPublicas(int idJugador) {

        String sql = "SELECT " + COLUMNAS + ", "
                + "EXISTS(SELECT 1 FROM reserva_jugador rj2 "
                + " WHERE rj2.id_reserva = r.id_reserva "
                + " AND rj2.id_jugador = ?) AS unido "
                + JOINS
                + "WHERE r.visibilidad = 'PUBLICA' AND r.id_jugador <> ? "
                + "AND r.estado IN ('Pendiente de pago', 'Aceptada', 'Pagada') "
                + "AND r.fecha >= CURDATE() "
                + "ORDER BY r.fecha, r.hora_inicio";

        List<Map<String, Object>> reservas = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idJugador);
            ps.setInt(2, idJugador);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    Map<String, Object> reserva = mapearReserva(rs);
                    reserva.put("unido", rs.getBoolean("unido"));
                    reservas.add(reserva);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al listar reservas públicas: " + e.getMessage(), e);
        }

        return reservas;
    }

    /** Jugadores interesados con los datos de contacto de su perfil. */
    public List<Map<String, Object>> listarJugadores(int idReserva) {

        String sql = "SELECT j.id_jugador, "
                + "CONCAT(j.nombres, ' ', j.apellidos) AS jugador, "
                + "j.genero, j.celular, j.correo, rj.es_organizador, "
                + "(SELECT COUNT(*) FROM inscripcion i "
                + " WHERE i.id_jugador = j.id_jugador) AS participaciones, "
                + "(SELECT COALESCE(SUM(i.victoria), 0) FROM inscripcion i "
                + " WHERE i.id_jugador = j.id_jugador) AS victorias "
                + "FROM reserva_jugador rj "
                + "JOIN jugador j ON j.id_jugador = rj.id_jugador "
                + "WHERE rj.id_reserva = ? "
                + "ORDER BY rj.es_organizador DESC, j.apellidos, j.nombres";

        List<Map<String, Object>> jugadores = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idReserva);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Map<String, Object> jugador = new LinkedHashMap<>();

                    int participaciones = rs.getInt("participaciones");
                    int victorias = rs.getInt("victorias");
                    int puntos = participaciones * 10 + victorias * 25;

                    jugador.put("idJugador", rs.getInt("id_jugador"));
                    jugador.put("jugador", rs.getString("jugador"));
                    jugador.put("genero", rs.getString("genero"));
                    jugador.put("celular", rs.getString("celular"));
                    jugador.put("correo", rs.getString("correo"));
                    jugador.put("organizador", rs.getBoolean("es_organizador"));
                    jugador.put("participaciones", participaciones);
                    jugador.put("victorias", victorias);
                    jugador.put("habilidad", clasificarHabilidad(puntos));

                    jugadores.add(jugador);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al listar interesados: " + e.getMessage(), e);
        }

        return jugadores;
    }

    public int contarInteresados(int idReserva) {

        String sql = "SELECT COUNT(*) FROM reserva_jugador WHERE id_reserva = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idReserva);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al contar interesados: " + e.getMessage(), e);
        }

        return 0;
    }

    public boolean esParticipante(int idReserva, int idJugador) {

        String sql = "SELECT COUNT(*) FROM reserva_jugador "
                + "WHERE id_reserva = ? AND id_jugador = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idReserva);
            ps.setInt(2, idJugador);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al verificar la participación: " + e.getMessage(), e);
        }
    }

    public void unir(int idReserva, int idJugador) {

        String sql = "INSERT INTO reserva_jugador "
                + "(id_reserva, id_jugador, es_organizador) VALUES (?, ?, 0)";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idReserva);
            ps.setInt(2, idJugador);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al unirse a la reserva: " + e.getMessage(), e);
        }
    }

    public boolean salir(int idReserva, int idJugador) {

        String sql = "DELETE FROM reserva_jugador "
                + "WHERE id_reserva = ? AND id_jugador = ? "
                + "AND es_organizador = 0";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idReserva);
            ps.setInt(2, idJugador);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al salir de la reserva: " + e.getMessage(), e);
        }
    }

    private String clasificarHabilidad(int puntos) {

        if (puntos >= 60) {
            return "Avanzado";
        }

        if (puntos >= 25) {
            return "Intermedio";
        }

        return "Principiante";
    }

    public int crear(Reserva reserva) {
        return crearLote(List.of(reserva));
    }

    /**
     * Registra varias reservas en una sola transacción. Se usa cuando el
     * jugador solicita varios bloques de horas en la misma operación.
     */
    public int crearLote(List<Reserva> reservas) {

        if (reservas == null || reservas.isEmpty()) {
            return 0;
        }

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {
                int primeraReserva = 0;

                for (Reserva reserva : reservas) {
                    int idReserva = insertarReserva(conexion, reserva);

                    if (primeraReserva == 0) {
                        primeraReserva = idReserva;
                    }
                }

                conexion.commit();
                return primeraReserva;

            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al registrar la reserva: " + e.getMessage(), e);
        }
    }

    private int insertarReserva(Connection conexion, Reserva reserva)
            throws SQLException {

        String sql = "INSERT INTO reserva "
                + "(id_grupo, metodo_pago, id_cancha, id_jugador, fecha, "
                + "hora_inicio, hora_fin, monto_total, estado, vence_en, "
                + "visibilidad, forma_pago, cupo) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conexion.prepareStatement(
                sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, reserva.getIdGrupo());
            ps.setString(2, reserva.getMetodoPago());
            ps.setInt(3, reserva.getIdCancha());
            ps.setInt(4, reserva.getIdJugador());
            ps.setDate(5, Date.valueOf(reserva.getFecha()));
            ps.setTime(6, Time.valueOf(reserva.getHoraInicio()));
            ps.setTime(7, Time.valueOf(reserva.getHoraFin()));
            ps.setBigDecimal(8, reserva.getMontoTotal());
            ps.setString(9, reserva.getEstado());
            ps.setTimestamp(10, Timestamp.valueOf(
                    LocalDateTime.now().plusHours(24)));
            ps.setString(11, reserva.getVisibilidad());
            ps.setString(12, reserva.getFormaPago());
            ps.setInt(13, reserva.getCupo());

            ps.executeUpdate();

            int idReserva = 0;

            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    idReserva = claves.getInt(1);
                }
            }

            if (idReserva > 0) {
                reserva.setIdReserva(idReserva);
                insertarOrganizador(conexion, idReserva, reserva.getIdJugador());
            }

            return idReserva;
        }
    }

    private void insertarOrganizador(Connection conexion, int idReserva,
                                     int idJugador) throws SQLException {

        String sql = "INSERT INTO reserva_jugador "
                + "(id_reserva, id_jugador, es_organizador) VALUES (?, ?, 1)";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idReserva);
            ps.setInt(2, idJugador);
            ps.executeUpdate();
        }
    }

    public Map<String, Object> buscar(int idReserva) {

        String sql = "SELECT r.id_reserva, r.id_grupo, r.metodo_pago, "
                + "r.id_cancha, r.id_jugador, r.estado, r.fecha, "
                + "r.hora_inicio, r.hora_fin, r.monto_total, "
                + "r.visibilidad, r.forma_pago, r.cupo, c.telefono AS telefono_cancha "
                + "FROM reserva r "
                + "JOIN cancha c ON c.id_cancha = r.id_cancha "
                + "WHERE r.id_reserva = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idReserva);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    Map<String, Object> reserva = new LinkedHashMap<>();

                    reserva.put("idReserva", rs.getInt("id_reserva"));
                    reserva.put("idGrupo", rs.getString("id_grupo"));
                    reserva.put("metodoPago", rs.getString("metodo_pago"));
                    reserva.put("idCancha", rs.getInt("id_cancha"));
                    reserva.put("idJugador", rs.getInt("id_jugador"));
                    reserva.put("montoTotal", rs.getBigDecimal("monto_total"));
                    reserva.put("telefonoCancha", rs.getString("telefono_cancha"));
                    reserva.put("estado", rs.getString("estado"));
                    reserva.put("visibilidad", rs.getString("visibilidad"));
                    reserva.put("formaPago", rs.getString("forma_pago"));
                    reserva.put("cupo", rs.getInt("cupo"));
                    reserva.put("fecha", rs.getDate("fecha").toLocalDate());
                    reserva.put("horaInicio",
                            rs.getTime("hora_inicio").toLocalTime());
                    reserva.put("horaFin",
                            rs.getTime("hora_fin").toLocalTime());

                    return reserva;
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al buscar la reserva: " + e.getMessage(), e);
        }

        return null;
    }

    public boolean actualizarEstado(int idReserva, String estado) {

        String sql = "UPDATE reserva SET estado = ? WHERE id_reserva = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, estado);
            ps.setInt(2, idReserva);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al actualizar la reserva: " + e.getMessage(), e);
        }
    }

    /** Todos los bloques que pertenecen a una misma solicitud. */
    public List<Map<String, Object>> listarGrupo(String idGrupo) {

        String sql = "SELECT " + COLUMNAS + " " + JOINS
                + "WHERE r.id_grupo = ? "
                + "ORDER BY r.hora_inicio";

        List<Map<String, Object>> reservas = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, idGrupo);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    reservas.add(mapearReserva(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al leer la solicitud: " + e.getMessage(), e);
        }

        return reservas;
    }

    /** Cambia el estado de todos los bloques de una solicitud. */
    public int actualizarEstadoGrupo(String idGrupo, String estado,
                                     String metodoPago) {

        String sql = metodoPago == null
                ? "UPDATE reserva SET estado = ? WHERE id_grupo = ?"
                : "UPDATE reserva SET estado = ?, metodo_pago = ? "
                  + "WHERE id_grupo = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, estado);

            if (metodoPago == null) {
                ps.setString(2, idGrupo);
            } else {
                ps.setString(2, metodoPago);
                ps.setString(3, idGrupo);
            }

            return ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al actualizar la solicitud: " + e.getMessage(), e);
        }
    }

    /**
     * Genera los bloques de una hora disponibles para una cancha en una
     * fecha, descontando reservas activas y partidos programados.
     */
    public Map<String, Object> disponibilidad(Cancha cancha, LocalDate fecha) {

        LocalTime apertura = cancha.getHorarioInicio() == null
                ? LocalTime.of(7, 0)
                : cancha.getHorarioInicio().toLocalTime();

        LocalTime cierre = cancha.getHorarioFin() == null
                ? LocalTime.of(22, 0)
                : cancha.getHorarioFin().toLocalTime();

        List<Bloque> ocupados = new ArrayList<>();

        ocupados.addAll(bloquesReservados(cancha.getIdCancha(), fecha));
        ocupados.addAll(bloquesPartidos(cancha.getIdCancha(), fecha));

        List<Map<String, Object>> slots = new ArrayList<>();

        for (LocalTime inicio = apertura;
             !inicio.plusHours(1).isAfter(cierre);
             inicio = inicio.plusHours(1)) {

            LocalTime fin = inicio.plusHours(1);
            String estado = "Disponible";

            if (fecha.equals(LocalDate.now()) && inicio.isBefore(LocalTime.now())) {
                estado = "No disponible";
            } else {
                for (Bloque ocupado : ocupados) {
                    if (inicio.isBefore(ocupado.fin) && fin.isAfter(ocupado.inicio)) {
                        if ("Reservado".equals(ocupado.estado)) {
                            estado = "Reservado";
                            break;
                        }

                        estado = "Pendiente";
                    }
                }
            }

            boolean disponible = "Disponible".equals(estado);

            Map<String, Object> slot = new LinkedHashMap<>();

            slot.put("horaInicio", HORA.format(inicio));
            slot.put("horaFin", HORA.format(fin));
            slot.put("estado", estado);
            slot.put("disponible", disponible);
            slot.put("motivo", disponible ? null : estado);

            slots.add(slot);
        }

        Map<String, Object> respuesta = new LinkedHashMap<>();

        respuesta.put("idCancha", cancha.getIdCancha());
        respuesta.put("cancha", cancha.getNombre());
        respuesta.put("direccion", cancha.getDireccion());
        respuesta.put("fecha", fecha.toString());
        respuesta.put("precioHora", cancha.getPrecioHora());
        respuesta.put("apertura", HORA.format(apertura));
        respuesta.put("cierre", HORA.format(cierre));
        respuesta.put("slots", slots);

        return respuesta;
    }

    private List<Bloque> bloquesReservados(int idCancha, LocalDate fecha) {

        List<Bloque> bloques = new ArrayList<>();

        String sql = "SELECT hora_inicio, hora_fin, estado FROM reserva "
                + "WHERE id_cancha = ? AND fecha = ? "
                + "AND estado IN ('Pendiente de pago', 'Aceptada', 'Pagada')";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idCancha);
            ps.setDate(2, Date.valueOf(fecha));

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    String estado = "Pagada".equals(rs.getString("estado"))
                            ? "Reservado"
                            : "Pendiente";

                    bloques.add(new Bloque(
                            rs.getTime("hora_inicio").toLocalTime(),
                            rs.getTime("hora_fin").toLocalTime(),
                            estado
                    ));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al leer la disponibilidad: " + e.getMessage(), e);
        }

        return bloques;
    }

    private List<Bloque> bloquesPartidos(int idCancha, LocalDate fecha) {

        List<Bloque> bloques = new ArrayList<>();

        String sql = "SELECT TIME(fecha_hora) AS hora FROM partido "
                + "WHERE id_cancha = ? AND DATE(fecha_hora) = ? "
                + "AND estado <> 'Cancelado'";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idCancha);
            ps.setDate(2, Date.valueOf(fecha));

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    LocalTime inicio = rs.getTime("hora").toLocalTime();
                    bloques.add(new Bloque(
                            inicio, inicio.plusHours(HORAS_PARTIDO), "Reservado"));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al leer los partidos de la cancha: " + e.getMessage(), e);
        }

        return bloques;
    }

    private static final class Bloque {

        private final LocalTime inicio;
        private final LocalTime fin;
        private final String estado;

        private Bloque(LocalTime inicio, LocalTime fin, String estado) {
            this.inicio = inicio;
            this.fin = fin;
            this.estado = estado;
        }
    }

    /** True si el rango se cruza con una reserva activa o un partido. */
    public boolean haySolapamiento(int idCancha, LocalDate fecha,
                                   LocalTime inicio, LocalTime fin) {

        String sqlReservas = "SELECT COUNT(*) FROM reserva "
                + "WHERE id_cancha = ? AND fecha = ? "
                + "AND estado IN ('Pendiente de pago', 'Aceptada', 'Pagada') "
                + "AND hora_inicio < ? AND hora_fin > ?";

        String sqlPartidos = "SELECT COUNT(*) FROM partido "
                + "WHERE id_cancha = ? AND DATE(fecha_hora) = ? "
                + "AND estado <> 'Cancelado' "
                + "AND TIME(fecha_hora) < ? "
                + "AND ADDTIME(TIME(fecha_hora), '01:00:00') > ?";

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            try (PreparedStatement ps = conexion.prepareStatement(sqlReservas)) {
                ps.setInt(1, idCancha);
                ps.setDate(2, Date.valueOf(fecha));
                ps.setTime(3, Time.valueOf(fin));
                ps.setTime(4, Time.valueOf(inicio));

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        return true;
                    }
                }
            }

            try (PreparedStatement ps = conexion.prepareStatement(sqlPartidos)) {
                ps.setInt(1, idCancha);
                ps.setDate(2, Date.valueOf(fecha));
                ps.setTime(3, Time.valueOf(fin));
                ps.setTime(4, Time.valueOf(inicio));

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        return true;
                    }
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al verificar la disponibilidad: " + e.getMessage(), e);
        }

        return false;
    }

    public BigDecimal precioHora(int idCancha) {

        String sql = "SELECT precio_hora FROM cancha WHERE id_cancha = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idCancha);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("precio_hora");
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al leer el precio de la cancha: " + e.getMessage(), e);
        }

        return BigDecimal.ZERO;
    }

    private String hora(Time valor) {
        return valor == null ? null : HORA.format(valor.toLocalTime());
    }
}
