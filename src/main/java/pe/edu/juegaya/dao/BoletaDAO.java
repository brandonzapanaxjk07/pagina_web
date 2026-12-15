package pe.edu.juegaya.dao;

import pe.edu.juegaya.config.ConexionBD;

import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class BoletaDAO {

    private static final BigDecimal DIVISOR_IGV = new BigDecimal("1.18");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private static final String COLUMNAS =
            "b.id_boleta, b.id_grupo, b.numero, b.id_jugador, b.id_cancha, "
            + "b.fecha_emision, b.fecha_reserva, b.horas, b.subtotal, b.igv, "
            + "b.total, b.metodo_pago, b.detalle, "
            + "CONCAT(j.nombres, ' ', j.apellidos) AS jugador, "
            + "j.correo, j.celular, c.nombre AS cancha, c.direccion";

    private static final String JOINS =
            "FROM boleta b "
            + "JOIN jugador j ON j.id_jugador = b.id_jugador "
            + "JOIN cancha c ON c.id_cancha = b.id_cancha ";

    public Map<String, Object> buscarPorGrupo(String idGrupo) {

        String sql = "SELECT " + COLUMNAS + " " + JOINS
                + "WHERE b.id_grupo = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, idGrupo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al buscar la boleta: " + e.getMessage(), e);
        }

        return null;
    }

    public List<Map<String, Object>> listarPorJugador(int idJugador) {

        String sql = "SELECT " + COLUMNAS + " " + JOINS
                + "WHERE b.id_jugador = ? "
                + "ORDER BY b.fecha_emision DESC";

        return listar(sql, idJugador);
    }

    public List<Map<String, Object>> listarTodas() {

        String sql = "SELECT " + COLUMNAS + " " + JOINS
                + "ORDER BY b.fecha_emision DESC";

        return listar(sql, null);
    }

    /** Boletas emitidas por las canchas de un encargado. */
    public List<Map<String, Object>> listarPorEncargado(int idEncargado) {

        String sql = "SELECT " + COLUMNAS + " " + JOINS
                + "WHERE c.id_encargado = ? "
                + "ORDER BY b.fecha_emision DESC";

        return listar(sql, idEncargado);
    }

    private List<Map<String, Object>> listar(String sql, Integer idJugador) {

        List<Map<String, Object>> boletas = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            if (idJugador != null) {
                ps.setInt(1, idJugador);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    boletas.add(mapear(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al listar las boletas: " + e.getMessage(), e);
        }

        return boletas;
    }

    /**
     * Emite la boleta de todos los bloques de una solicitud. El precio de la
     * cancha ya incluye IGV, por eso el subtotal se obtiene dividiendo entre
     * 1.18 y el IGV es la diferencia.
     */
    public Map<String, Object> crearParaGrupo(String idGrupo, int idJugador,
                                              String metodoPago) {

        Map<String, Object> existente = buscarPorGrupo(idGrupo);

        if (existente != null) {
            return existente;
        }

        String sqlReservas = "SELECT r.id_cancha, r.id_jugador, r.fecha, "
                + "r.hora_inicio, r.hora_fin, r.monto_total, c.nombre AS cancha "
                + "FROM reserva r "
                + "JOIN cancha c ON c.id_cancha = r.id_cancha "
                + "WHERE r.id_grupo = ? "
                + "ORDER BY r.hora_inicio";

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            int idCancha = 0;
            int duenio = 0;
            LocalDate fechaReserva = null;
            BigDecimal total = BigDecimal.ZERO;
            BigDecimal horas = BigDecimal.ZERO;
            String nombreCancha = "";
            List<String> rangos = new ArrayList<>();

            try (PreparedStatement ps = conexion.prepareStatement(sqlReservas)) {

                ps.setString(1, idGrupo);

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        if (idCancha == 0) {
                            idCancha = rs.getInt("id_cancha");
                            duenio = rs.getInt("id_jugador");
                            fechaReserva = rs.getDate("fecha").toLocalDate();
                            nombreCancha = rs.getString("cancha");
                        }

                        LocalTime inicio = rs.getTime("hora_inicio").toLocalTime();
                        LocalTime fin = rs.getTime("hora_fin").toLocalTime();

                        total = total.add(rs.getBigDecimal("monto_total"));
                        horas = horas.add(BigDecimal.valueOf(
                                Duration.between(inicio, fin).toMinutes())
                                .divide(BigDecimal.valueOf(60), 2,
                                        RoundingMode.HALF_UP));
                        rangos.add(HORA.format(inicio) + "–" + HORA.format(fin));
                    }
                }
            }

            if (idCancha == 0 || fechaReserva == null) {
                throw new IllegalArgumentException(
                        "La solicitud no tiene bloques para facturar.");
            }

            if (duenio != idJugador) {
                throw new IllegalStateException(
                        "La boleta solo puede generarla el jugador que reservó.");
            }

            BigDecimal subtotal = total.divide(DIVISOR_IGV, 2,
                    RoundingMode.HALF_UP);
            BigDecimal igv = total.subtract(subtotal);

            String detalle = nombreCancha + " · " + FECHA.format(fechaReserva)
                    + " · " + String.join(", ", rangos);

            if (detalle.length() > 400) {
                detalle = detalle.substring(0, 400);
            }

            String sqlInsert = "INSERT INTO boleta "
                    + "(id_grupo, numero, id_jugador, id_cancha, fecha_reserva, "
                    + "horas, subtotal, igv, total, metodo_pago, detalle) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            conexion.setAutoCommit(false);

            try {
                int idBoleta;

                try (PreparedStatement ps = conexion.prepareStatement(
                        sqlInsert, PreparedStatement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, idGrupo);
                    ps.setString(2, "T" + System.nanoTime());
                    ps.setInt(3, idJugador);
                    ps.setInt(4, idCancha);
                    ps.setDate(5, Date.valueOf(fechaReserva));
                    ps.setBigDecimal(6, horas);
                    ps.setBigDecimal(7, subtotal);
                    ps.setBigDecimal(8, igv);
                    ps.setBigDecimal(9, total);
                    ps.setString(10, metodoPago);
                    ps.setString(11, detalle);

                    ps.executeUpdate();

                    try (ResultSet claves = ps.getGeneratedKeys()) {
                        if (!claves.next()) {
                            throw new SQLException(
                                    "No se pudo obtener el número de boleta.");
                        }
                        idBoleta = claves.getInt(1);
                    }
                }

                String numero = "B-" + String.format("%06d", idBoleta);

                try (PreparedStatement ps = conexion.prepareStatement(
                        "UPDATE boleta SET numero = ? WHERE id_boleta = ?")) {

                    ps.setString(1, numero);
                    ps.setInt(2, idBoleta);
                    ps.executeUpdate();
                }

                conexion.commit();

            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al emitir la boleta: " + e.getMessage(), e);
        }

        return buscarPorGrupo(idGrupo);
    }

    private Map<String, Object> mapear(ResultSet rs) throws SQLException {

        Map<String, Object> boleta = new LinkedHashMap<>();

        boleta.put("idBoleta", rs.getInt("id_boleta"));
        boleta.put("idGrupo", rs.getString("id_grupo"));
        boleta.put("numero", rs.getString("numero"));
        boleta.put("idJugador", rs.getInt("id_jugador"));
        boleta.put("jugador", rs.getString("jugador"));
        boleta.put("correo", rs.getString("correo"));
        boleta.put("celular", rs.getString("celular"));
        boleta.put("idCancha", rs.getInt("id_cancha"));
        boleta.put("cancha", rs.getString("cancha"));
        boleta.put("direccion", rs.getString("direccion"));

        Timestamp emision = rs.getTimestamp("fecha_emision");
        boleta.put("fechaEmision",
                emision == null ? null : emision.toLocalDateTime().toString());

        Date reserva = rs.getDate("fecha_reserva");
        boleta.put("fechaReserva",
                reserva == null ? null : reserva.toLocalDate().toString());

        boleta.put("horas", rs.getBigDecimal("horas"));
        boleta.put("subtotal", rs.getBigDecimal("subtotal"));
        boleta.put("igv", rs.getBigDecimal("igv"));
        boleta.put("total", rs.getBigDecimal("total"));
        boleta.put("metodoPago", rs.getString("metodo_pago"));
        boleta.put("detalle", rs.getString("detalle"));

        return boleta;
    }
}
