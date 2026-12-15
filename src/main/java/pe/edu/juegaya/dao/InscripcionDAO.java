package pe.edu.juegaya.dao;

import pe.edu.juegaya.config.ConexionBD;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.*;

@Repository
public class InscripcionDAO {

    public List<Map<String, Object>> listar() {

        List<Map<String, Object>> inscripciones = new ArrayList<>();

        String sql = "SELECT * FROM inscripcion";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            ResultSetMetaData meta = rs.getMetaData();
            int columnas = meta.getColumnCount();

            while (rs.next()) {

                Map<String, Object> fila = new LinkedHashMap<>();

                for (int i = 1; i <= columnas; i++) {
                    fila.put(meta.getColumnLabel(i), rs.getObject(i));
                }

                inscripciones.add(fila);
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al listar inscripciones: " + e.getMessage(), e);
        }

        return inscripciones;
    }

    public boolean registrar(int idJugador, int idPartido, int idPuesto) {

        String sql = "INSERT INTO inscripcion (id_jugador, id_partido, id_puesto) "
                + "VALUES (?, ?, ?)";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idJugador);
            ps.setInt(2, idPartido);
            ps.setInt(3, idPuesto);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al registrar inscripción: " + e.getMessage(), e);
        }
    }

    public boolean eliminar(int idPartido, int idJugador) {

        String sql = "DELETE FROM inscripcion "
                + "WHERE id_partido = ? AND id_jugador = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idPartido);
            ps.setInt(2, idJugador);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al eliminar inscripción: " + e.getMessage(), e);
        }
    }

    public boolean existe(int idPartido, int idJugador) {

        String sql = "SELECT 1 FROM inscripcion "
                + "WHERE id_partido = ? AND id_jugador = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idPartido);
            ps.setInt(2, idJugador);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al verificar la inscripción: " + e.getMessage(), e);
        }
    }

    public int contar(int idPartido) {

        String sql = "SELECT COUNT(*) FROM inscripcion WHERE id_partido = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idPartido);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al contar inscripciones: " + e.getMessage(), e);
        }
    }

    /**
     * Busca el puesto del jugador para un deporte en su perfil. Si no tiene
     * perfil para ese deporte, usa el primer puesto del deporte.
     */
    public int buscarPuesto(int idJugador, int idDeporte) {

        String sqlPerfil = "SELECT id_puesto FROM perfil_jugador "
                + "WHERE id_jugador = ? AND id_deporte = ? "
                + "ORDER BY id_perfil LIMIT 1";

        String sqlPuesto = "SELECT id_puesto FROM puesto "
                + "WHERE id_deporte = ? ORDER BY id_puesto LIMIT 1";

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            try (PreparedStatement ps = conexion.prepareStatement(sqlPerfil)) {
                ps.setInt(1, idJugador);
                ps.setInt(2, idDeporte);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt("id_puesto");
                    }
                }
            }

            try (PreparedStatement ps = conexion.prepareStatement(sqlPuesto)) {
                ps.setInt(1, idDeporte);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt("id_puesto");
                    }
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al buscar el puesto del jugador: " + e.getMessage(), e);
        }

        return 0;
    }
}
