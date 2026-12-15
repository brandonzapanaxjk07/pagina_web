package pe.edu.juegaya.dao;

import org.springframework.stereotype.Repository;
import pe.edu.juegaya.config.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Amistades entre jugadores.
 *
 * <p>Una amistad se guarda en una sola fila. Mientras está pendiente, el
 * dueño de la solicitud es {@code id_solicitante} y quien debe responder es
 * {@code id_receptor}.</p>
 */
@Repository
public class AmistadDAO {

    /**
     * Busca personas activas por nombres, apellidos, nombre completo o correo.
     * Cada resultado incluye el estado de la amistad con el usuario actual.
     */
    public List<Map<String, Object>> buscarUsuarios(int idUsuario, String texto) {

        String consulta = texto == null ? "" : texto.trim();

        if (consulta.length() < 2) {
            return new ArrayList<>();
        }

        String patron = "%" + consulta.toLowerCase(Locale.ROOT) + "%";

        String sql = "SELECT j.id_jugador, j.nombres, j.apellidos, j.correo, j.rol, "
                + "CONCAT(j.nombres, ' ', j.apellidos) AS jugador "
                + "FROM jugador j "
                + "WHERE j.estado = 'Activo' AND j.id_jugador <> ? "
                + "AND (LOWER(j.nombres) LIKE ? "
                + "  OR LOWER(j.apellidos) LIKE ? "
                + "  OR LOWER(CONCAT(j.nombres, ' ', j.apellidos)) LIKE ? "
                + "  OR LOWER(CONCAT(j.apellidos, ' ', j.nombres)) LIKE ? "
                + "  OR LOWER(j.correo) LIKE ?) "
                + "ORDER BY j.apellidos, j.nombres "
                + "LIMIT 30";

        List<Map<String, Object>> personas = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            ps.setString(2, patron);
            ps.setString(3, patron);
            ps.setString(4, patron);
            ps.setString(5, patron);
            ps.setString(6, patron);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> persona = new LinkedHashMap<>();

                    persona.put("idJugador", rs.getInt("id_jugador"));
                    persona.put("nombres", rs.getString("nombres"));
                    persona.put("apellidos", rs.getString("apellidos"));
                    persona.put("jugador", rs.getString("jugador"));
                    persona.put("correo", rs.getString("correo"));
                    persona.put("rol", rs.getString("rol"));
                    persona.put("estadoAmistad", null);

                    personas.add(persona);
                }
            }

            Map<Integer, Map<String, Object>> vinculos = vinculosDe(conexion, idUsuario);

            for (Map<String, Object> persona : personas) {
                Map<String, Object> vinculo = vinculos.get((Integer) persona.get("idJugador"));

                if (vinculo != null) {
                    persona.put("idAmistad", vinculo.get("idAmistad"));
                    persona.put("estadoAmistad", vinculo.get("estado"));
                    persona.put("idSolicitante", vinculo.get("idSolicitante"));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("No se pudo buscar personas.", e);
        }

        return personas;
    }

    /** Amigos aceptados del usuario, sin importar quién envió la solicitud. */
    public List<Map<String, Object>> listarAmigos(int idUsuario) {

        List<Map<String, Object>> amigos = new ArrayList<>();

        String sql = "SELECT a.id_amistad, j.id_jugador, j.correo, j.rol, "
                + "CONCAT(j.nombres, ' ', j.apellidos) AS jugador "
                + "FROM amistad a "
                + "JOIN jugador j ON j.id_jugador = CASE "
                + "  WHEN a.id_solicitante = ? THEN a.id_receptor ELSE a.id_solicitante END "
                + "WHERE a.estado = 'Aceptada' "
                + "AND (a.id_solicitante = ? OR a.id_receptor = ?) "
                + "ORDER BY j.apellidos, j.nombres";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            ps.setInt(2, idUsuario);
            ps.setInt(3, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    amigos.add(personaDeSolicitud(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("No se pudieron listar los amigos.", e);
        }

        return amigos;
    }

    /** Solicitudes pendientes que otras personas enviaron al usuario. */
    public List<Map<String, Object>> listarSolicitudesRecibidas(int idUsuario) {

        List<Map<String, Object>> solicitudes = new ArrayList<>();

        String sql = "SELECT a.id_amistad, j.id_jugador, j.correo, j.rol, "
                + "CONCAT(j.nombres, ' ', j.apellidos) AS jugador, "
                + "a.fecha_solicitud "
                + "FROM amistad a "
                + "JOIN jugador j ON j.id_jugador = a.id_solicitante "
                + "WHERE a.id_receptor = ? AND a.estado = 'Pendiente' "
                + "ORDER BY a.fecha_solicitud DESC";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> solicitud = personaDeSolicitud(rs);
                    Timestamp fecha = rs.getTimestamp("fecha_solicitud");
                    solicitud.put("fechaSolicitud",
                            fecha == null ? null : fecha.toLocalDateTime().toString());
                    solicitudes.add(solicitud);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("No se pudieron listar las solicitudes.", e);
        }

        return solicitudes;
    }

    /** Solicitudes pendientes que el usuario envió y aún no responden. */
    public List<Map<String, Object>> listarSolicitudesEnviadas(int idUsuario) {

        List<Map<String, Object>> solicitudes = new ArrayList<>();

        String sql = "SELECT a.id_amistad, j.id_jugador, j.correo, j.rol, "
                + "CONCAT(j.nombres, ' ', j.apellidos) AS jugador, "
                + "a.fecha_solicitud "
                + "FROM amistad a "
                + "JOIN jugador j ON j.id_jugador = a.id_receptor "
                + "WHERE a.id_solicitante = ? AND a.estado = 'Pendiente' "
                + "ORDER BY a.fecha_solicitud DESC";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> solicitud = personaDeSolicitud(rs);
                    Timestamp fecha = rs.getTimestamp("fecha_solicitud");
                    solicitud.put("fechaSolicitud",
                            fecha == null ? null : fecha.toLocalDateTime().toString());
                    solicitudes.add(solicitud);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("No se pudieron listar las solicitudes enviadas.", e);
        }

        return solicitudes;
    }

    /**
     * Envía una solicitud de amistad. Si la otra persona ya había enviado una
     * solicitud pendiente, se acepta automáticamente.
     *
     * @return estado resultante: enviada, aceptada, amigos o ya_enviada.
     */
    public String enviarSolicitud(int idUsuario, int idDestino) {

        if (idUsuario <= 0 || idDestino <= 0) {
            throw new IllegalArgumentException("La persona no existe.");
        }

        if (idUsuario == idDestino) {
            throw new IllegalArgumentException("No puedes agregarte a ti mismo.");
        }

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            if (!existeActivo(conexion, idDestino)) {
                throw new IllegalArgumentException("La persona no existe o está suspendida.");
            }

            String sql = "SELECT id_amistad, id_solicitante, estado FROM amistad "
                    + "WHERE (id_solicitante = ? AND id_receptor = ?) "
                    + "   OR (id_solicitante = ? AND id_receptor = ?) "
                    + "ORDER BY (estado = 'Aceptada') DESC LIMIT 1";

            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setInt(1, idUsuario);
                ps.setInt(2, idDestino);
                ps.setInt(3, idDestino);
                ps.setInt(4, idUsuario);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return resolverExistente(
                                conexion, rs.getInt("id_amistad"),
                                rs.getString("estado"),
                                rs.getInt("id_solicitante"), idUsuario, idDestino);
                    }
                }
            }

            String insertar = "INSERT INTO amistad "
                    + "(id_solicitante, id_receptor, estado, fecha_solicitud) "
                    + "VALUES (?, ?, 'Pendiente', NOW())";

            try (PreparedStatement ps = conexion.prepareStatement(insertar)) {
                ps.setInt(1, idUsuario);
                ps.setInt(2, idDestino);
                ps.executeUpdate();
            }

            return "enviada";

        } catch (SQLException e) {
            throw new RuntimeException("No se pudo enviar la solicitud.", e);
        }
    }

    private String resolverExistente(Connection conexion, int idAmistad,
                                     String estado, int idSolicitante,
                                     int idUsuario, int idDestino) throws SQLException {

        if ("Aceptada".equalsIgnoreCase(estado)) {
            return "amigos";
        }

        if ("Pendiente".equalsIgnoreCase(estado)) {
            if (idSolicitante == idUsuario) {
                return "ya_enviada";
            }

            responderSolicitud(conexion, idAmistad, idUsuario, true);
            return "aceptada";
        }

        String sql = "UPDATE amistad SET id_solicitante = ?, id_receptor = ?, "
                + "estado = 'Pendiente', fecha_solicitud = NOW(), "
                + "fecha_respuesta = NULL WHERE id_amistad = ?";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idDestino);
            ps.setInt(3, idAmistad);
            ps.executeUpdate();
        }

        return "enviada";
    }

    /** Acepta o rechaza una solicitud recibida. */
    public boolean responderSolicitud(int idUsuario, int idAmistad, boolean aceptar) {

        try (Connection conexion = ConexionBD.obtenerConexion()) {
            return responderSolicitud(conexion, idAmistad, idUsuario, aceptar);
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo responder la solicitud.", e);
        }
    }

    private boolean responderSolicitud(Connection conexion, int idAmistad,
                                       int idUsuario, boolean aceptar) throws SQLException {

        String sql = "UPDATE amistad SET estado = ?, fecha_respuesta = NOW() "
                + "WHERE id_amistad = ? AND id_receptor = ? AND estado = 'Pendiente'";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, aceptar ? "Aceptada" : "Rechazada");
            ps.setInt(2, idAmistad);
            ps.setInt(3, idUsuario);
            return ps.executeUpdate() > 0;
        }
    }

    /** Elimina una amistad aceptada con la persona indicada. */
    public boolean eliminarAmigo(int idUsuario, int idOtro) {

        String sql = "DELETE FROM amistad WHERE estado = 'Aceptada' "
                + "AND ((id_solicitante = ? AND id_receptor = ?) "
                + "  OR (id_solicitante = ? AND id_receptor = ?))";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            ps.setInt(2, idOtro);
            ps.setInt(3, idOtro);
            ps.setInt(4, idUsuario);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("No se pudo quitar al amigo.", e);
        }
    }

    private Map<Integer, Map<String, Object>> vinculosDe(Connection conexion,
                                                         int idUsuario) throws SQLException {

        Map<Integer, Map<String, Object>> vinculos = new LinkedHashMap<>();

        String sql = "SELECT id_amistad, id_solicitante, id_receptor, estado "
                + "FROM amistad WHERE id_solicitante = ? OR id_receptor = ?";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int solicitante = rs.getInt("id_solicitante");
                    int otro = solicitante == idUsuario
                            ? rs.getInt("id_receptor")
                            : solicitante;

                    Map<String, Object> vinculo = new LinkedHashMap<>();
                    vinculo.put("idAmistad", rs.getInt("id_amistad"));
                    vinculo.put("idSolicitante", solicitante);
                    vinculo.put("estado", rs.getString("estado"));

                    Map<String, Object> previo = vinculos.get(otro);

                    if (previo == null
                            || "Aceptada".equals(vinculo.get("estado"))) {
                        vinculos.put(otro, vinculo);
                    }
                }
            }
        }

        return vinculos;
    }

    private boolean existeActivo(Connection conexion, int idJugador) throws SQLException {

        String sql = "SELECT 1 FROM jugador WHERE id_jugador = ? AND estado = 'Activo'";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idJugador);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private Map<String, Object> personaDeSolicitud(ResultSet rs) throws SQLException {
        Map<String, Object> persona = new LinkedHashMap<>();

        persona.put("idAmistad", rs.getInt("id_amistad"));
        persona.put("idJugador", rs.getInt("id_jugador"));
        persona.put("jugador", rs.getString("jugador"));
        persona.put("correo", rs.getString("correo"));
        persona.put("rol", rs.getString("rol"));

        return persona;
    }
}
