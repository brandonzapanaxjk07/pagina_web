package pe.edu.juegaya.dao;

import pe.edu.juegaya.config.ConexionBD;
import pe.edu.juegaya.model.Jugador;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Repository
public class JugadorDAO {

    private final BCryptPasswordEncoder codificador = new BCryptPasswordEncoder();

    /**
     * Lista todos los jugadores activos ordenados por apellido y nombre.
     * Incluye genero y fecha_nac en el resultado.
     */
    public List<Jugador> listar() {

        List<Jugador> jugadores = new ArrayList<>();

        String sql = "SELECT id_jugador, nombres, apellidos, genero, fecha_nac, "
                + "correo, celular, rol FROM jugador WHERE estado = 'Activo' "
                + "ORDER BY apellidos, nombres";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                jugadores.add(mapear(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "No se pudieron listar los jugadores.", e);
        }

        return jugadores;
    }

    /**
     * Jugadores con su habilidad calculada a partir de las participaciones
     * en partidos y de las victorias registradas en cada inscripción.
     *
     * <p>La habilidad se clasifica en Principiante, Intermedio o Avanzado
     * según los puntos obtenidos: cada participación vale 10 puntos y cada
     * victoria 25 puntos.</p>
     */
    public List<Map<String, Object>> listarPerfiles() {

        List<Map<String, Object>> perfiles = new ArrayList<>();

        String sql = "SELECT j.id_jugador, "
                + "CONCAT(j.nombres, ' ', j.apellidos) AS jugador, "
                + "j.genero, perf.deportes, perf.puestos, "
                + "(SELECT COUNT(*) FROM inscripcion i "
                + " WHERE i.id_jugador = j.id_jugador) AS participaciones, "
                + "(SELECT COALESCE(SUM(i.victoria), 0) FROM inscripcion i "
                + " WHERE i.id_jugador = j.id_jugador) AS victorias, "
                + "(SELECT COALESCE(AVG(r.estrellas), 0) FROM recomendacion_jugador r "
                + " WHERE r.id_jugador = j.id_jugador) AS promedio, "
                + "(SELECT COUNT(*) FROM recomendacion_jugador r "
                + " WHERE r.id_jugador = j.id_jugador) AS recomendaciones "
                + "FROM jugador j "
                + "LEFT JOIN ( "
                + "  SELECT pj.id_jugador, "
                + "    GROUP_CONCAT(DISTINCT d.nombre ORDER BY d.nombre "
                + "      SEPARATOR ',') AS deportes, "
                + "    GROUP_CONCAT(DISTINCT p.nombre ORDER BY p.nombre "
                + "      SEPARATOR ',') AS puestos "
                + "  FROM perfil_jugador pj "
                + "  JOIN deporte d ON d.id_deporte = pj.id_deporte "
                + "  JOIN puesto p ON p.id_puesto = pj.id_puesto "
                + "  GROUP BY pj.id_jugador "
                + ") perf ON perf.id_jugador = j.id_jugador "
                + "WHERE j.estado = 'Activo' AND j.rol = 'JUGADOR' "
                + "ORDER BY j.genero, j.apellidos, j.nombres";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Map<String, Object> perfil = new LinkedHashMap<>();

                int participaciones = rs.getInt("participaciones");
                int victorias = rs.getInt("victorias");
                int puntos = participaciones * 10 + victorias * 25;

                perfil.put("idJugador", rs.getInt("id_jugador"));
                perfil.put("jugador", rs.getString("jugador"));
                perfil.put("genero", rs.getString("genero"));
                perfil.put("deportes", separar(rs.getString("deportes")));
                perfil.put("puestos", separar(rs.getString("puestos")));
                perfil.put("participaciones", participaciones);
                perfil.put("victorias", victorias);
                perfil.put("puntos", puntos);
                perfil.put("habilidad", clasificarHabilidad(puntos));

                double promedio = rs.getDouble("promedio");

                perfil.put("promedio", Math.round(promedio * 10) / 10.0);
                perfil.put("recomendaciones", rs.getInt("recomendaciones"));

                perfiles.add(perfil);
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "No se pudieron listar los perfiles.", e);
        }

        return perfiles;
    }

    private List<String> separar(String valor) {

        List<String> lista = new ArrayList<>();

        if (valor == null || valor.isBlank()) {
            return lista;
        }

        for (String parte : valor.split(",")) {
            if (!parte.isBlank()) {
                lista.add(parte.trim());
            }
        }

        return lista;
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

    public Jugador buscarPorId(int id) {

        String sql = "SELECT id_jugador, nombres, apellidos, genero, fecha_nac, "
                + "correo, celular, rol FROM jugador WHERE id_jugador = ?";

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
                    "No se pudo buscar al jugador.", e);
        }

        return null;
    }

    /**
     * Alta de cuentas desde administración.
     * Valida duplicados de correo y celular, encripta la clave y registra.
     */
    public boolean registrar(Jugador jugador) {

        if (jugador == null) {
            throw new IllegalArgumentException(
                    "Los datos del jugador son obligatorios.");
        }

        String nombres = limpiar(jugador.getNombres());
        String apellidos = limpiar(jugador.getApellidos());
        String correo = limpiar(jugador.getCorreo());
        String celular = limpiar(jugador.getTelefono());
        String genero = limpiar(jugador.getGenero());
        String clave = jugador.getClave();
        String rol = normalizarRol(jugador.getRol());

        if (nombres.isEmpty() || apellidos.isEmpty()) {
            throw new IllegalArgumentException(
                    "Los nombres y apellidos son obligatorios.");
        }

        if (nombres.length() > 60 || apellidos.length() > 60) {
            throw new IllegalArgumentException(
                    "Los nombres y apellidos no deben superar los 60 caracteres.");
        }

        if (correo.isEmpty() || !esCorreoValido(correo)) {
            throw new IllegalArgumentException("Ingresa un correo válido.");
        }

        if (correo.length() > 80) {
            throw new IllegalArgumentException(
                    "El correo no debe superar los 80 caracteres.");
        }

        if (celular.length() > 15) {
            throw new IllegalArgumentException(
                    "El celular no debe superar los 15 caracteres.");
        }

        if (!"Varón".equals(genero) && !"Mujer".equals(genero)) {
            throw new IllegalArgumentException("Selecciona un género válido.");
        }

        if (clave == null || clave.isBlank()) {
            throw new IllegalArgumentException(
                    "La contraseña del jugador es obligatoria.");
        }

        if (clave.length() < 6) {
            throw new IllegalArgumentException(
                    "La contraseña debe tener al menos 6 caracteres.");
        }

        if (existeCorreo(correo)) {
            throw new IllegalArgumentException(
                    "Ya existe una cuenta con ese correo.");
        }

        if (!celular.isEmpty() && existeCelular(celular)) {
            throw new IllegalArgumentException(
                    "Ya existe una cuenta con ese celular.");
        }

        String sql = "INSERT INTO jugador "
                + "(nombres, apellidos, genero, fecha_nac, celular, correo, clave_hash, rol) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(
                     sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, nombres);
            ps.setString(2, apellidos);
            ps.setString(3, genero);

            if (jugador.getFechaNac() == null) {
                ps.setNull(4, Types.DATE);
            } else {
                ps.setDate(4, new java.sql.Date(jugador.getFechaNac().getTime()));
            }

            if (celular.isEmpty()) {
                ps.setNull(5, Types.VARCHAR);
            } else {
                ps.setString(5, celular);
            }

            ps.setString(6, correo);
            ps.setString(7, codificador.encode(clave));
            ps.setString(8, rol);

            boolean creado = ps.executeUpdate() > 0;

            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    jugador.setIdJugador(claves.getInt(1));
                }
            }

            jugador.setNombres(nombres);
            jugador.setApellidos(apellidos);
            jugador.setCorreo(correo);
            jugador.setTelefono(celular.isEmpty() ? null : celular);
            jugador.setGenero(genero);
            jugador.setRol(rol);

            return creado;

        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException(
                    "Ya existe una cuenta con ese correo o celular.", e);
        } catch (SQLException e) {
            throw new RuntimeException(
                    "No se pudo registrar al jugador. Intenta nuevamente.", e);
        }
    }

    public Map<String, Object> buscarPorCorreo(String correo) {

        String identificador = limpiar(correo);

        if (identificador.isEmpty()) {
            return null;
        }

        String sql = "SELECT j.id_jugador, j.nombres, j.apellidos, j.correo, "
                + "j.clave_hash, j.estado, j.rol, "
                + "(SELECT c.id_cancha FROM cancha c "
                + " WHERE c.id_encargado = j.id_jugador "
                + " ORDER BY c.id_cancha LIMIT 1) AS id_cancha "
                + "FROM jugador j "
                + "WHERE j.correo = ? OR j.celular = ? "
                + "ORDER BY (j.correo = ?) DESC, j.id_jugador "
                + "LIMIT 1";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, identificador);
            ps.setString(2, identificador);
            ps.setString(3, identificador);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    Map<String, Object> usuario = new LinkedHashMap<>();

                    usuario.put("id_jugador", rs.getInt("id_jugador"));
                    usuario.put("nombres", rs.getString("nombres"));
                    usuario.put("apellidos", rs.getString("apellidos"));
                    usuario.put("correo", rs.getString("correo"));
                    usuario.put("clave_hash", rs.getString("clave_hash"));
                    usuario.put("estado", rs.getString("estado"));
                    usuario.put("rol", rs.getString("rol"));
                    usuario.put("id_cancha", rs.getObject("id_cancha"));

                    return usuario;
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "No se pudo buscar el usuario. Intenta nuevamente.", e);
        }

        return null;
    }

    /** Comprueba si el correo ya está registrado. */
    public boolean existeCorreo(String correo) {

        String valor = limpiar(correo);

        if (valor.isEmpty()) {
            return false;
        }

        String sql = "SELECT 1 FROM jugador WHERE correo = ? LIMIT 1";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, valor);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "No se pudo verificar el correo. Intenta nuevamente.", e);
        }
    }

    private boolean existeCelular(String celular) {

        String valor = limpiar(celular);

        if (valor.isEmpty()) {
            return false;
        }

        String sql = "SELECT 1 FROM jugador WHERE celular = ? LIMIT 1";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, valor);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "No se pudo verificar el celular. Intenta nuevamente.", e);
        }
    }

    /** Jugadores con rol y estado para el panel de administración. */
    public List<Map<String, Object>> listarGestion() {

        List<Map<String, Object>> jugadores = new ArrayList<>();

        String sql = "SELECT id_jugador, nombres, apellidos, correo, celular, "
                + "rol, estado, fecha_alta FROM jugador "
                + "ORDER BY (rol = 'ADMINISTRADOR') DESC, "
                + "(rol = 'ENCARGADO') DESC, apellidos, nombres";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Map<String, Object> jugador = new LinkedHashMap<>();

                jugador.put("idJugador", rs.getInt("id_jugador"));
                jugador.put("nombres", rs.getString("nombres"));
                jugador.put("apellidos", rs.getString("apellidos"));
                jugador.put("correo", rs.getString("correo"));
                jugador.put("celular", rs.getString("celular"));
                jugador.put("rol", rs.getString("rol"));
                jugador.put("estado", rs.getString("estado"));

                Timestamp alta = rs.getTimestamp("fecha_alta");

                jugador.put("fechaAlta",
                        alta == null ? null : alta.toLocalDateTime().toString());

                jugadores.add(jugador);
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "No se pudieron listar los usuarios.", e);
        }

        return jugadores;
    }

    /** El administrador cambia el rol o el estado de un jugador. */
    public boolean actualizarGestion(int idJugador, String rol, String estado) {

        if (idJugador <= 0) {
            throw new IllegalArgumentException("El jugador no existe.");
        }

        String rolNormalizado = limpiar(rol).toUpperCase(Locale.ROOT);
        String estadoNormalizado = limpiar(estado);

        if (!List.of("ENCARGADO", "JUGADOR").contains(rolNormalizado)) {
            throw new IllegalArgumentException(
                    "Rol no válido. Solo se puede asignar JUGADOR o ENCARGADO.");
        }

        if (!List.of("Activo", "Suspendido").contains(estadoNormalizado)) {
            throw new IllegalArgumentException("Estado no válido.");
        }

        String sql = "UPDATE jugador SET rol = ?, estado = ? WHERE id_jugador = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, rolNormalizado);
            ps.setString(2, estadoNormalizado);
            ps.setInt(3, idJugador);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "No se pudo actualizar al jugador. Intenta nuevamente.", e);
        }
    }

    /** El administrador restablece la contraseña de una cuenta. */
    public boolean restablecerClave(int idJugador, String clave) {

        if (idJugador <= 0) {
            throw new IllegalArgumentException("El jugador no existe.");
        }

        if (clave == null || clave.length() < 6) {
            throw new IllegalArgumentException(
                    "La contraseña debe tener al menos 6 caracteres.");
        }

        String sql = "UPDATE jugador SET clave_hash = ? WHERE id_jugador = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, codificador.encode(clave));
            ps.setInt(2, idJugador);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "No se pudo restablecer la contraseña. Intenta nuevamente.", e);
        }
    }

    /**
     * Perfil público de cualquier usuario registrado. Se usa en la búsqueda
     * por ID disponible solo para sesiones autenticadas.
     */
    public Map<String, Object> buscarPerfil(int idJugador) {

        String sql = "SELECT j.id_jugador, j.nombres, j.apellidos, j.genero, "
                + "j.fecha_nac, j.correo, j.celular, j.rol, j.estado, "
                + "j.fecha_alta, perf.deportes, perf.puestos, "
                + "(SELECT COUNT(*) FROM inscripcion i "
                + " WHERE i.id_jugador = j.id_jugador) AS participaciones, "
                + "(SELECT COALESCE(SUM(i.victoria), 0) FROM inscripcion i "
                + " WHERE i.id_jugador = j.id_jugador) AS victorias, "
                + "(SELECT COALESCE(AVG(r.estrellas), 0) FROM recomendacion_jugador r "
                + " WHERE r.id_jugador = j.id_jugador) AS promedio, "
                + "(SELECT COUNT(*) FROM recomendacion_jugador r "
                + " WHERE r.id_jugador = j.id_jugador) AS recomendaciones "
                + "FROM jugador j "
                + "LEFT JOIN ( "
                + "  SELECT pj.id_jugador, "
                + "    GROUP_CONCAT(DISTINCT d.nombre ORDER BY d.nombre "
                + "      SEPARATOR ',') AS deportes, "
                + "    GROUP_CONCAT(DISTINCT p.nombre ORDER BY p.nombre "
                + "      SEPARATOR ',') AS puestos "
                + "  FROM perfil_jugador pj "
                + "  JOIN deporte d ON d.id_deporte = pj.id_deporte "
                + "  JOIN puesto p ON p.id_puesto = pj.id_puesto "
                + "  GROUP BY pj.id_jugador "
                + ") perf ON perf.id_jugador = j.id_jugador "
                + "WHERE j.id_jugador = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idJugador);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    return null;
                }

                int participaciones = rs.getInt("participaciones");
                int victorias = rs.getInt("victorias");
                int puntos = participaciones * 10 + victorias * 25;

                Map<String, Object> perfil = new LinkedHashMap<>();

                perfil.put("idJugador", rs.getInt("id_jugador"));
                perfil.put("nombres", rs.getString("nombres"));
                perfil.put("apellidos", rs.getString("apellidos"));
                perfil.put("jugador", (rs.getString("nombres") + " "
                        + rs.getString("apellidos")).trim());
                perfil.put("genero", rs.getString("genero"));
                perfil.put("fechaNac", rs.getDate("fecha_nac") == null
                        ? null : rs.getDate("fecha_nac").toLocalDate().toString());
                perfil.put("correo", rs.getString("correo"));
                perfil.put("celular", rs.getString("celular"));
                perfil.put("rol", rs.getString("rol"));
                perfil.put("estado", rs.getString("estado"));
                perfil.put("deportes", separar(rs.getString("deportes")));
                perfil.put("puestos", separar(rs.getString("puestos")));
                perfil.put("participaciones", participaciones);
                perfil.put("victorias", victorias);
                perfil.put("puntos", puntos);
                perfil.put("habilidad", clasificarHabilidad(puntos));

                double promedio = rs.getDouble("promedio");

                perfil.put("promedio", Math.round(promedio * 10) / 10.0);
                perfil.put("recomendaciones", rs.getInt("recomendaciones"));

                Timestamp alta = rs.getTimestamp("fecha_alta");
                perfil.put("fechaAlta",
                        alta == null ? null : alta.toLocalDateTime().toString());

                return perfil;
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "No se pudo buscar el perfil.", e);
        }
    }

    private String normalizarRol(String rol) {

        if (rol == null) {
            return "JUGADOR";
        }

        return switch (rol.trim().toUpperCase(Locale.ROOT)) {
            case "ENCARGADO", "ADMIN" -> "ENCARGADO";
            case "JUGADOR" -> "JUGADOR";
            default -> "JUGADOR";
        };
    }

    private String limpiar(String valor) {
        return valor == null ? "" : valor.trim();
    }

    private boolean esCorreoValido(String correo) {
        return correo != null
                && correo.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    }

    private Jugador mapear(ResultSet rs) throws SQLException {
        Jugador jugador = new Jugador();

        jugador.setIdJugador(rs.getInt("id_jugador"));
        jugador.setNombres(rs.getString("nombres"));
        jugador.setApellidos(rs.getString("apellidos"));
        jugador.setGenero(rs.getString("genero"));
        jugador.setFechaNac(rs.getDate("fecha_nac"));
        jugador.setCorreo(rs.getString("correo"));
        jugador.setTelefono(rs.getString("celular"));
        jugador.setRol(rs.getString("rol"));

        return jugador;
    }
}