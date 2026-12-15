package pe.edu.juegaya.dao;

import pe.edu.juegaya.config.ConexionBD;
import pe.edu.juegaya.model.Cancha;

import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Repository
public class CanchaDAO {

    public List<Cancha> listar() {

        List<Cancha> canchas = new ArrayList<>();

        String sql = "SELECT c.id_cancha, c.id_encargado, c.nombre, c.direccion, "
                + "c.referencias, c.detalles, c.latitud, "
                + "c.longitud, c.superficie, c.techada, c.precio_hora, "
                + "c.telefono, c.horario_inicio, c.horario_fin, "
                + "(SELECT GROUP_CONCAT(d.nombre ORDER BY d.nombre) "
                + " FROM cancha_deporte cd "
                + " JOIN deporte d ON d.id_deporte = cd.id_deporte "
                + " WHERE cd.id_cancha = c.id_cancha) AS deportes "
                + "FROM cancha c ORDER BY c.nombre";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Cancha cancha = new Cancha();

                cancha.setIdCancha(rs.getInt("id_cancha"));
                cancha.setIdEncargado(rs.getInt("id_encargado"));
                cancha.setNombre(rs.getString("nombre"));
                cancha.setDireccion(rs.getString("direccion"));
                cancha.setReferencias(rs.getString("referencias"));
                cancha.setDetalles(rs.getString("detalles"));
                cancha.setLatitud(rs.getBigDecimal("latitud"));
                cancha.setLongitud(rs.getBigDecimal("longitud"));
                cancha.setSuperficie(rs.getString("superficie"));
                cancha.setTechada(rs.getBoolean("techada"));
                cancha.setPrecioHora(rs.getBigDecimal("precio_hora"));
                cancha.setTelefono(rs.getString("telefono"));
                cancha.setHorarioInicio(rs.getTime("horario_inicio"));
                cancha.setHorarioFin(rs.getTime("horario_fin"));

                String deportes = rs.getString("deportes");

                if (deportes != null && !deportes.isBlank()) {
                    cancha.setDeportes(Arrays.asList(deportes.split(",")));
                }

                canchas.add(cancha);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar las canchas: " + e.getMessage(), e);
        }

        return canchas;
    }

    public Cancha buscarPorId(int idCancha) {

        String sql = "SELECT c.id_cancha, c.id_encargado, c.nombre, c.direccion, "
                + "c.referencias, c.detalles, c.latitud, "
                + "c.longitud, c.superficie, c.techada, c.precio_hora, "
                + "c.telefono, c.horario_inicio, c.horario_fin, "
                + "(SELECT GROUP_CONCAT(d.nombre ORDER BY d.nombre) "
                + " FROM cancha_deporte cd "
                + " JOIN deporte d ON d.id_deporte = cd.id_deporte "
                + " WHERE cd.id_cancha = c.id_cancha) AS deportes "
                + "FROM cancha c WHERE c.id_cancha = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idCancha);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapearCancha(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al buscar la cancha: " + e.getMessage(), e);
        }

        return null;
    }

    /** El encargado de la cancha actualiza su horario de atención. */
    public boolean actualizarHorario(int idCancha, Time inicio, Time fin) {

        String sql = "UPDATE cancha SET horario_inicio = ?, horario_fin = ? "
                + "WHERE id_cancha = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setTime(1, inicio);
            ps.setTime(2, fin);
            ps.setInt(3, idCancha);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al actualizar el horario: " + e.getMessage(), e);
        }
    }

    /** El administrador actualiza los datos generales de una cancha. */
    public boolean actualizarCancha(Cancha cancha) {

        String sql = "UPDATE cancha SET nombre = ?, direccion = ?, "
                + "referencias = ?, detalles = ?, "
                + "superficie = ?, techada = ?, precio_hora = ?, telefono = ?, "
                + "horario_inicio = ?, horario_fin = ? WHERE id_cancha = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, cancha.getNombre());
            ps.setString(2, cancha.getDireccion());
            ps.setString(3, cancha.getReferencias());
            ps.setString(4, cancha.getDetalles());
            ps.setString(5, cancha.getSuperficie());
            ps.setBoolean(6, cancha.isTechada());
            ps.setBigDecimal(7, cancha.getPrecioHora());
            ps.setString(8, cancha.getTelefono());
            ps.setTime(9, cancha.getHorarioInicio());
            ps.setTime(10, cancha.getHorarioFin());
            ps.setInt(11, cancha.getIdCancha());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al actualizar la cancha: " + e.getMessage(), e);
        }
    }

    /** Canchas que pertenecen a un encargado. */
    public List<Cancha> listarPorEncargado(int idEncargado) {
        List<Cancha> canchas = new ArrayList<>();

        String sql = "SELECT c.id_cancha, c.id_encargado, c.nombre, c.direccion, "
                + "c.referencias, c.detalles, c.latitud, "
                + "c.longitud, c.superficie, c.techada, c.precio_hora, "
                + "c.telefono, c.horario_inicio, c.horario_fin, "
                + "(SELECT GROUP_CONCAT(d.nombre ORDER BY d.nombre) "
                + " FROM cancha_deporte cd "
                + " JOIN deporte d ON d.id_deporte = cd.id_deporte "
                + " WHERE cd.id_cancha = c.id_cancha) AS deportes "
                + "FROM cancha c WHERE c.id_encargado = ? ORDER BY c.nombre";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idEncargado);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    canchas.add(mapearCancha(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al listar las canchas del encargado: " + e.getMessage(), e);
        }

        return canchas;
    }

    /** True si la cancha pertenece al encargado indicado. */
    public boolean esPropietario(int idCancha, int idEncargado) {

        String sql = "SELECT COUNT(*) FROM cancha "
                + "WHERE id_cancha = ? AND id_encargado = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idCancha);
            ps.setInt(2, idEncargado);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al verificar la cancha del encargado: "
                    + e.getMessage(), e);
        }
    }

    /** Reemplaza los deportes admitidos por una cancha. */
    public void actualizarDeportes(int idCancha, List<String> deportes) {

        String borrar = "DELETE FROM cancha_deporte WHERE id_cancha = ?";

        String insertar = "INSERT INTO cancha_deporte (id_cancha, id_deporte) "
                + "SELECT ?, id_deporte FROM deporte WHERE nombre = ?";

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try (PreparedStatement psBorrar =
                         conexion.prepareStatement(borrar)) {

                psBorrar.setInt(1, idCancha);
                psBorrar.executeUpdate();
            }

            try (PreparedStatement psInsertar =
                         conexion.prepareStatement(insertar)) {

                for (String deporte : deportes) {
                    psInsertar.setInt(1, idCancha);
                    psInsertar.setString(2, deporte);
                    psInsertar.addBatch();
                }

                psInsertar.executeBatch();
            }

            conexion.commit();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al actualizar los deportes de la cancha: "
                    + e.getMessage(), e);
        }
    }

    /**
     * Registra la cancha de un encargado recién creado. La cancha queda
     * habilitada para fútbol y vóley por defecto.
     */
    public int registrar(Cancha cancha) {

        String sql = "INSERT INTO cancha "
                + "(id_encargado, nombre, direccion, referencias, detalles, "
                + "latitud, longitud, superficie, techada, precio_hora, telefono, "
                + "horario_inicio, horario_fin) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(
                     sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, cancha.getIdEncargado());
            ps.setString(2, cancha.getNombre());
            ps.setString(3, cancha.getDireccion());
            ps.setString(4, cancha.getReferencias());
            ps.setString(5, cancha.getDetalles());
            ps.setBigDecimal(6, cancha.getLatitud());
            ps.setBigDecimal(7, cancha.getLongitud());
            ps.setString(8, cancha.getSuperficie());
            ps.setBoolean(9, cancha.isTechada());
            ps.setBigDecimal(10, cancha.getPrecioHora());
            ps.setString(11, cancha.getTelefono());
            ps.setTime(12, cancha.getHorarioInicio());
            ps.setTime(13, cancha.getHorarioFin());

            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    cancha.setIdCancha(claves.getInt(1));
                }
            }

            String deportes = "INSERT INTO cancha_deporte (id_cancha, id_deporte) "
                    + "SELECT ?, id_deporte FROM deporte "
                    + "WHERE nombre IN ('Fútbol', 'Vóley')";

            try (PreparedStatement psDeportes =
                         conexion.prepareStatement(deportes)) {
                psDeportes.setInt(1, cancha.getIdCancha());
                psDeportes.executeUpdate();
            }

            return cancha.getIdCancha();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al registrar la cancha: " + e.getMessage(), e);
        }
    }

    private Cancha mapearCancha(ResultSet rs) throws SQLException {

        Cancha cancha = new Cancha();

        cancha.setIdCancha(rs.getInt("id_cancha"));
        cancha.setIdEncargado(rs.getInt("id_encargado"));
        cancha.setNombre(rs.getString("nombre"));
        cancha.setDireccion(rs.getString("direccion"));
        cancha.setReferencias(rs.getString("referencias"));
        cancha.setDetalles(rs.getString("detalles"));
        cancha.setLatitud(rs.getBigDecimal("latitud"));
        cancha.setLongitud(rs.getBigDecimal("longitud"));
        cancha.setSuperficie(rs.getString("superficie"));
        cancha.setTechada(rs.getBoolean("techada"));
        cancha.setPrecioHora(rs.getBigDecimal("precio_hora"));
        cancha.setTelefono(rs.getString("telefono"));
        cancha.setHorarioInicio(rs.getTime("horario_inicio"));
        cancha.setHorarioFin(rs.getTime("horario_fin"));

        String deportes = rs.getString("deportes");

        if (deportes != null && !deportes.isBlank()) {
            cancha.setDeportes(Arrays.asList(deportes.split(",")));
        }

        return cancha;
    }
}
