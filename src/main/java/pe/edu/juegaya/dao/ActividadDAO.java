package pe.edu.juegaya.dao;

import org.springframework.stereotype.Repository;

import pe.edu.juegaya.config.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Historial de accesos y actividad de un jugador para su panel personal.
 */
@Repository
public class ActividadDAO {

    private static final Locale ESPANOL = Locale.forLanguageTag("es-PE");

    public void registrarAcceso(int idJugador) {

        String sql = "INSERT INTO acceso_jugador (id_jugador) VALUES (?)";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idJugador);
            ps.executeUpdate();

        } catch (SQLException e) {
            // Un fallo al registrar el acceso no debe impedir el inicio de sesión.
            System.err.println("No se pudo registrar el acceso: " + e.getMessage());
        }
    }

    public Map<String, Object> actividad(int idJugador) {

        Map<String, Object> jugador = buscarJugador(idJugador);

        if (jugador == null) {
            return null;
        }

        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("jugador", jugador);

        Map<String, Object> resumen = new LinkedHashMap<>();

        int accesos = 0;
        String ultimoAcceso = null;

        String sqlAccesos = "SELECT COUNT(*) AS total, MAX(fecha) AS ultimo "
                + "FROM acceso_jugador WHERE id_jugador = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sqlAccesos)) {

            ps.setInt(1, idJugador);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    accesos = rs.getInt("total");
                    Timestamp ultimo = rs.getTimestamp("ultimo");
                    ultimoAcceso = ultimo == null
                            ? null
                            : ultimo.toLocalDateTime().toString();
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al consultar los accesos: " + e.getMessage(), e);
        }

        resumen.put("accesos", accesos);
        resumen.put("ultimoAcceso", ultimoAcceso);
        resumen.put("partidos", jugador.get("participaciones"));
        resumen.put("victorias", jugador.get("victorias"));
        resumen.put("miembroDesde", jugador.get("miembroDesde"));

        List<Map<String, Object>> partidos = listarPartidos(idJugador);
        List<Map<String, Object>> reservas = listarReservas(idJugador);

        int reservasPagadas = 0;

        for (Map<String, Object> reserva : reservas) {
            if ("Pagada".equalsIgnoreCase(String.valueOf(reserva.get("estado")))) {
                reservasPagadas++;
            }
        }

        resumen.put("reservas", reservas.size());
        resumen.put("reservasPagadas", reservasPagadas);

        List<Map<String, Object>> frecuencia = listarFrecuencia(idJugador);

        respuesta.put("resumen", resumen);
        respuesta.put("frecuencia", frecuencia);
        respuesta.put("partidos", partidos);
        respuesta.put("reservas", reservas);
        respuesta.put("accesos", listarAccesos(idJugador));

        return respuesta;
    }

    private Map<String, Object> buscarJugador(int idJugador) {

        String sql = "SELECT j.id_jugador, "
                + "CONCAT(j.nombres, ' ', j.apellidos) AS nombre, "
                + "j.nombres, j.apellidos, j.correo, j.celular, j.genero, "
                + "j.rol, j.fecha_alta, "
                + "(SELECT COUNT(*) FROM inscripcion i "
                + " WHERE i.id_jugador = j.id_jugador) AS participaciones, "
                + "(SELECT COALESCE(SUM(i.victoria), 0) FROM inscripcion i "
                + " WHERE i.id_jugador = j.id_jugador) AS victorias "
                + "FROM jugador j WHERE j.id_jugador = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idJugador);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    return null;
                }

                int participaciones = rs.getInt("participaciones");
                int victorias = rs.getInt("victorias");

                Map<String, Object> jugador = new LinkedHashMap<>();

                jugador.put("idJugador", rs.getInt("id_jugador"));
                jugador.put("nombre", rs.getString("nombre"));
                jugador.put("nombres", rs.getString("nombres"));
                jugador.put("apellidos", rs.getString("apellidos"));
                jugador.put("correo", rs.getString("correo"));
                jugador.put("celular", rs.getString("celular"));
                jugador.put("genero", rs.getString("genero"));
                jugador.put("rol", rs.getString("rol"));
                jugador.put("participaciones", participaciones);
                jugador.put("victorias", victorias);
                jugador.put("habilidad", clasificarHabilidad(
                        participaciones * 10 + victorias * 25));

                Timestamp alta = rs.getTimestamp("fecha_alta");
                jugador.put("miembroDesde", alta == null
                        ? null
                        : alta.toLocalDateTime().toString());

                return jugador;
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al consultar el jugador: " + e.getMessage(), e);
        }
    }

    private List<Map<String, Object>> listarPartidos(int idJugador) {

        String sql = "SELECT p.id_partido, d.nombre AS deporte, "
                + "c.nombre AS cancha, p.fecha_hora, p.categoria, "
                + "n.nombre AS nivel, p.estado, i.victoria "
                + "FROM inscripcion i "
                + "JOIN partido p ON p.id_partido = i.id_partido "
                + "JOIN deporte d ON d.id_deporte = p.id_deporte "
                + "JOIN nivel n ON n.id_nivel = p.id_nivel "
                + "JOIN cancha c ON c.id_cancha = p.id_cancha "
                + "WHERE i.id_jugador = ? "
                + "ORDER BY p.fecha_hora DESC";

        List<Map<String, Object>> partidos = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idJugador);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Map<String, Object> partido = new LinkedHashMap<>();

                    partido.put("idPartido", rs.getInt("id_partido"));
                    partido.put("deporte", rs.getString("deporte"));
                    partido.put("cancha", rs.getString("cancha"));
                    partido.put("fechaHora",
                            rs.getTimestamp("fecha_hora").toLocalDateTime().toString());
                    partido.put("categoria", rs.getString("categoria"));
                    partido.put("nivel", rs.getString("nivel"));
                    partido.put("estado", rs.getString("estado"));
                    partido.put("victoria", rs.getBoolean("victoria"));

                    partidos.add(partido);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al listar los partidos del jugador: " + e.getMessage(), e);
        }

        return partidos;
    }

    private List<Map<String, Object>> listarReservas(int idJugador) {

        String sql = "SELECT r.id_reserva, r.id_grupo, r.id_cancha, "
                + "c.nombre AS cancha, c.direccion, c.telefono AS telefono_cancha, "
                + "r.fecha, r.hora_inicio, r.hora_fin, r.estado, r.visibilidad, "
                + "r.forma_pago, r.metodo_pago, r.monto_total, r.cupo, "
                + "rj.es_organizador, "
                + "(SELECT COUNT(*) FROM reserva_jugador rj2 "
                + " WHERE rj2.id_reserva = r.id_reserva) AS interesados "
                + "FROM reserva_jugador rj "
                + "JOIN reserva r ON r.id_reserva = rj.id_reserva "
                + "JOIN cancha c ON c.id_cancha = r.id_cancha "
                + "WHERE rj.id_jugador = ? "
                + "ORDER BY r.fecha DESC, r.hora_inicio DESC";

        List<Map<String, Object>> reservas = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idJugador);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Map<String, Object> reserva = new LinkedHashMap<>();

                    reserva.put("idReserva", rs.getInt("id_reserva"));
                    reserva.put("idGrupo", rs.getString("id_grupo"));
                    reserva.put("idCancha", rs.getInt("id_cancha"));
                    reserva.put("cancha", rs.getString("cancha"));
                    reserva.put("direccion", rs.getString("direccion"));
                    reserva.put("telefonoCancha", rs.getString("telefono_cancha"));
                    reserva.put("fecha", rs.getDate("fecha").toLocalDate().toString());
                    reserva.put("horaInicio",
                            rs.getTime("hora_inicio").toLocalTime().toString());
                    reserva.put("horaFin",
                            rs.getTime("hora_fin").toLocalTime().toString());
                    reserva.put("estado", rs.getString("estado"));
                    reserva.put("visibilidad", rs.getString("visibilidad"));
                    reserva.put("formaPago", rs.getString("forma_pago"));
                    reserva.put("metodoPago", rs.getString("metodo_pago"));
                    reserva.put("montoTotal", rs.getBigDecimal("monto_total"));
                    reserva.put("cupo", rs.getInt("cupo"));
                    reserva.put("interesados", rs.getInt("interesados"));
                    reserva.put("organizador", rs.getBoolean("es_organizador"));

                    reservas.add(reserva);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al listar las reservas del jugador: " + e.getMessage(), e);
        }

        return reservas;
    }

    private List<Map<String, Object>> listarAccesos(int idJugador) {

        String sql = "SELECT fecha FROM acceso_jugador "
                + "WHERE id_jugador = ? ORDER BY fecha DESC LIMIT 15";

        List<Map<String, Object>> accesos = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idJugador);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    Map<String, Object> acceso = new LinkedHashMap<>();
                    acceso.put("fecha",
                            rs.getTimestamp("fecha").toLocalDateTime().toString());
                    accesos.add(acceso);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al listar los accesos del jugador: " + e.getMessage(), e);
        }

        return accesos;
    }

    /** Une accesos, partidos y reservas por mes para la tabla de frecuencia. */
    private List<Map<String, Object>> listarFrecuencia(int idJugador) {

        TreeMap<String, int[]> meses = new TreeMap<>();

        String sqlAccesos = "SELECT DATE_FORMAT(fecha, '%Y-%m') AS mes, "
                + "COUNT(*) AS total FROM acceso_jugador "
                + "WHERE id_jugador = ? GROUP BY mes";

        String sqlPartidos = "SELECT DATE_FORMAT(p.fecha_hora, '%Y-%m') AS mes, "
                + "COUNT(*) AS total, COALESCE(SUM(i.victoria), 0) AS victorias "
                + "FROM inscripcion i "
                + "JOIN partido p ON p.id_partido = i.id_partido "
                + "WHERE i.id_jugador = ? GROUP BY mes";

        String sqlReservas = "SELECT DATE_FORMAT(r.fecha, '%Y-%m') AS mes, "
                + "COUNT(*) AS total FROM reserva_jugador rj "
                + "JOIN reserva r ON r.id_reserva = rj.id_reserva "
                + "WHERE rj.id_jugador = ? GROUP BY mes";

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            try (PreparedStatement ps = conexion.prepareStatement(sqlAccesos)) {
                ps.setInt(1, idJugador);

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        meses.computeIfAbsent(
                                rs.getString("mes"), clave -> new int[4])[0] += rs.getInt("total");
                    }
                }
            }

            try (PreparedStatement ps = conexion.prepareStatement(sqlPartidos)) {
                ps.setInt(1, idJugador);

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        int[] fila = meses.computeIfAbsent(
                                rs.getString("mes"), clave -> new int[4]);
                        fila[1] += rs.getInt("total");
                        fila[2] += rs.getInt("victorias");
                    }
                }
            }

            try (PreparedStatement ps = conexion.prepareStatement(sqlReservas)) {
                ps.setInt(1, idJugador);

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        meses.computeIfAbsent(
                                rs.getString("mes"), clave -> new int[4])[3] += rs.getInt("total");
                    }
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al calcular la frecuencia: " + e.getMessage(), e);
        }

        List<Map<String, Object>> frecuencia = new ArrayList<>();

        for (Map.Entry<String, int[]> entrada
                : meses.descendingMap().entrySet()) {

            String mes = entrada.getKey();
            int[] valores = entrada.getValue();

            Map<String, Object> fila = new LinkedHashMap<>();
            fila.put("mes", mes);
            fila.put("etiqueta", etiquetaMes(mes));
            fila.put("accesos", valores[0]);
            fila.put("partidos", valores[1]);
            fila.put("victorias", valores[2]);
            fila.put("reservas", valores[3]);

            frecuencia.add(fila);
        }

        return frecuencia;
    }

    private String etiquetaMes(String mes) {

        try {
            String[] partes = mes.split("-");
            int anio = Integer.parseInt(partes[0]);
            int numero = Integer.parseInt(partes[1]);
            Month mesEnum = Month.of(numero);

            String nombre = mesEnum.getDisplayName(
                    TextStyle.FULL, ESPANOL);

            return nombre.substring(0, 1).toUpperCase(ESPANOL)
                    + nombre.substring(1) + " " + anio;

        } catch (RuntimeException e) {
            return mes;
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
}
