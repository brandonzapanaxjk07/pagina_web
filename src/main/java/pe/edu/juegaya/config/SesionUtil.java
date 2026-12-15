package pe.edu.juegaya.config;

import jakarta.servlet.http.HttpSession;

import java.util.Map;

/**
 * Utilidades para leer la sesión del usuario autenticado.
 *
 * <p>La plataforma maneja exactamente tres roles:
 * {@code ADMINISTRADOR}, {@code ENCARGADO} y {@code JUGADOR}.</p>
 */
public final class SesionUtil {

    public static final String ADMINISTRADOR = "ADMINISTRADOR";
    public static final String ENCARGADO = "ENCARGADO";
    public static final String JUGADOR = "JUGADOR";

    private SesionUtil() {
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> usuario(HttpSession sesion) {

        if (sesion == null) {
            return null;
        }

        Object datos = sesion.getAttribute("usuario");

        if (datos instanceof Map<?, ?>) {
            return (Map<String, Object>) datos;
        }

        return null;
    }

    public static Integer idJugador(HttpSession sesion) {

        Map<String, Object> usuario = usuario(sesion);

        if (usuario == null) {
            return null;
        }

        Object id = usuario.get("id_jugador");

        if (id instanceof Number numero) {
            return numero.intValue();
        }

        return null;
    }

    public static String rol(HttpSession sesion) {

        Map<String, Object> usuario = usuario(sesion);

        if (usuario == null || usuario.get("rol") == null) {
            return "";
        }

        return String.valueOf(usuario.get("rol")).trim().toUpperCase();
    }

    /** Administrador global: controla la plataforma, no las reservas. */
    public static boolean esAdministrador(HttpSession sesion) {
        return ADMINISTRADOR.equals(rol(sesion));
    }

    /**
     * Encargado de cancha. Se acepta el valor legado {@code ADMIN} para no
     * romper sesiones abiertas antes de la migración de roles.
     */
    public static boolean esEncargado(HttpSession sesion) {

        String rol = rol(sesion);

        return ENCARGADO.equals(rol) || "ADMIN".equals(rol);
    }

    /** Alias legado: ahora solo representa al encargado de cancha. */
    public static boolean esAdmin(HttpSession sesion) {
        return esEncargado(sesion);
    }
}
