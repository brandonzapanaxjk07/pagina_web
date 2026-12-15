package pe.edu.juegaya.dao;

import pe.edu.juegaya.config.ConexionBD;
import pe.edu.juegaya.model.Partido;

import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class PartidoDAO {

    private static final String COLUMNAS =
            "id_partido, id_cancha, id_deporte, id_nivel, id_organizador, "
            + "id_reserva, categoria, fecha_hora, cupo, estado";

    public List<Partido> listar() {

        List<Partido> partidos = new ArrayList<>();

        String sql = "SELECT " + COLUMNAS + " FROM partido ORDER BY fecha_hora";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                partidos.add(mapear(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al listar partidos: " + e.getMessage(), e);
        }

        return partidos;
    }

    /**
     * Lista los partidos con los datos que necesita la interfaz web:
     * nombre de cancha, deporte, nivel, organizador, cupos e indicador
     * de si el jugador de la sesión ya está inscrito.
     *
     * @param idJugador jugador de la sesión, o {@code null} si no hay sesión.
     */
    public List<Map<String, Object>> listarDetallados(Integer idJugador) {

        List<Map<String, Object>> partidos = new ArrayList<>();

        String sql = "SELECT p.id_partido, p.id_cancha, c.nombre AS cancha, "
                + "c.direccion, p.id_deporte, d.nombre AS deporte, "
                + "p.id_nivel, n.nombre AS nivel, p.id_organizador, "
                + "CONCAT(j.nombres, ' ', j.apellidos) AS organizador, "
                + "p.categoria, p.fecha_hora, p.cupo, p.estado, "
                + "(SELECT COUNT(*) FROM inscripcion i "
                + " WHERE i.id_partido = p.id_partido) AS inscritos, "
                + "(SELECT COUNT(*) FROM inscripcion i2 "
                + " WHERE i2.id_partido = p.id_partido "
                + " AND i2.id_jugador = ?) AS inscrito "
                + "FROM partido p "
                + "JOIN cancha c ON c.id_cancha = p.id_cancha "
                + "JOIN deporte d ON d.id_deporte = p.id_deporte "
                + "JOIN nivel n ON n.id_nivel = p.id_nivel "
                + "JOIN jugador j ON j.id_jugador = p.id_organizador "
                + "ORDER BY p.fecha_hora";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idJugador == null ? -1 : idJugador);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Map<String, Object> partido = new LinkedHashMap<>();

                    int cupo = rs.getInt("cupo");
                    int inscritos = rs.getInt("inscritos");

                    LocalDateTime fechaHora =
                            rs.getObject("fecha_hora", LocalDateTime.class);

                    partido.put("idPartido", rs.getInt("id_partido"));
                    partido.put("idCancha", rs.getInt("id_cancha"));
                    partido.put("cancha", rs.getString("cancha"));
                    partido.put("direccion", rs.getString("direccion"));
                    partido.put("idDeporte", rs.getInt("id_deporte"));
                    partido.put("deporte", rs.getString("deporte"));
                    partido.put("idNivel", rs.getInt("id_nivel"));
                    partido.put("nivel", rs.getString("nivel"));
                    partido.put("idOrganizador", rs.getInt("id_organizador"));
                    partido.put("organizador", rs.getString("organizador"));
                    partido.put("categoria", rs.getString("categoria"));
                    partido.put("fechaHora", fechaHora);
                    partido.put("cupo", cupo);
                    partido.put("inscritos", inscritos);
                    partido.put("cuposLibres", Math.max(cupo - inscritos, 0));
                    partido.put("estado", rs.getString("estado"));
                    partido.put("inscrito", rs.getInt("inscrito") > 0);

                    partidos.add(partido);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al listar partidos: " + e.getMessage(), e);
        }

        return partidos;
    }

    public Partido buscarPorId(int id) {

        String sql = "SELECT " + COLUMNAS + " FROM partido WHERE id_partido = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapear(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al buscar partido: " + e.getMessage(), e);
        }

        return null;
    }

    public boolean registrar(Partido partido) {

        String sql = "INSERT INTO partido "
                + "(id_cancha, id_deporte, id_nivel, id_organizador, id_reserva, "
                + "categoria, fecha_hora, cupo, estado) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, partido.getIdCancha());
            ps.setInt(2, partido.getIdDeporte());
            ps.setInt(3, partido.getIdNivel());
            ps.setInt(4, partido.getIdOrganizador());
            ps.setObject(5, partido.getIdReserva());
            ps.setString(6, partido.getCategoria());
            ps.setObject(7, partido.getFechaHora());
            ps.setInt(8, partido.getCupo());
            ps.setString(9, partido.getEstado() == null
                    ? "Abierto" : partido.getEstado());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al registrar partido: " + e.getMessage(), e);
        }
    }

    public void actualizarEstado(int idPartido, String estado) {

        String sql = "UPDATE partido SET estado = ? WHERE id_partido = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, estado);
            ps.setInt(2, idPartido);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al actualizar el partido: " + e.getMessage(), e);
        }
    }

    private Partido mapear(ResultSet rs) throws SQLException {

        Partido partido = new Partido();

        partido.setIdPartido(rs.getInt("id_partido"));
        partido.setIdCancha(rs.getInt("id_cancha"));
        partido.setIdDeporte(rs.getInt("id_deporte"));
        partido.setIdNivel(rs.getInt("id_nivel"));
        partido.setIdOrganizador(rs.getInt("id_organizador"));

        int idReserva = rs.getInt("id_reserva");
        partido.setIdReserva(rs.wasNull() ? null : idReserva);

        partido.setCategoria(rs.getString("categoria"));

        java.sql.Timestamp fechaHora = rs.getTimestamp("fecha_hora");
        partido.setFechaHora(fechaHora == null ? null : fechaHora.toLocalDateTime());

        partido.setCupo(rs.getInt("cupo"));
        partido.setEstado(rs.getString("estado"));

        return partido;
    }
}
