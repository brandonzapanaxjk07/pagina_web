package pe.edu.juegaya.dao;

import pe.edu.juegaya.config.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

/**
 * Recomendaciones que los jugadores dejan en el perfil de otros jugadores.
 * Cada autor puede tener una sola recomendación por jugador recomendado.
 */
@Repository
public class RecomendacionDAO {

    private static final DateTimeFormatter FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public List<Map<String, Object>> listar(int idJugador) {

        List<Map<String, Object>> recomendaciones = new ArrayList<>();

        String sql = "SELECT r.id_recomendacion, r.id_autor, "
                + "CONCAT(j.nombres, ' ', j.apellidos) AS autor, "
                + "r.estrellas, r.comentario, r.fecha_alta "
                + "FROM recomendacion_jugador r "
                + "JOIN jugador j ON j.id_jugador = r.id_autor "
                + "WHERE r.id_jugador = ? "
                + "ORDER BY r.fecha_alta DESC, r.id_recomendacion DESC";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idJugador);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Map<String, Object> recomendacion = new LinkedHashMap<>();

                    recomendacion.put("idRecomendacion", rs.getInt("id_recomendacion"));
                    recomendacion.put("idAutor", rs.getInt("id_autor"));
                    recomendacion.put("autor", rs.getString("autor"));
                    recomendacion.put("estrellas", rs.getInt("estrellas"));
                    recomendacion.put("comentario", rs.getString("comentario"));

                    Timestamp fecha = rs.getTimestamp("fecha_alta");

                    recomendacion.put("fecha",
                            fecha == null ? null : fecha.toLocalDateTime().format(FECHA));

                    recomendaciones.add(recomendacion);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al listar recomendaciones: " + e.getMessage(), e);
        }

        return recomendaciones;
    }

    /**
     * Publica o actualiza la recomendación de un autor sobre un jugador.
     * La clave única (id_jugador, id_autor) evita recomendaciones duplicadas.
     */
    public void guardar(int idJugador, int idAutor, int estrellas,
                        String comentario) {

        String sql = "INSERT INTO recomendacion_jugador "
                + "(id_jugador, id_autor, estrellas, comentario) "
                + "VALUES (?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE estrellas = VALUES(estrellas), "
                + "comentario = VALUES(comentario), "
                + "fecha_alta = CURRENT_TIMESTAMP";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idJugador);
            ps.setInt(2, idAutor);
            ps.setInt(3, estrellas);
            ps.setString(4, comentario);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al guardar la recomendación: " + e.getMessage(), e);
        }
    }
}
