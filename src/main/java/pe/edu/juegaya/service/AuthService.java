
package pe.edu.juegaya.service;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import pe.edu.juegaya.dao.JugadorDAO;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class AuthService {

    private final JugadorDAO jugadorDAO;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthService(JugadorDAO jugadorDAO) {
        this.jugadorDAO = jugadorDAO;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    public Map<String, Object> iniciarSesion(
            String correo, String clave) {

        Map<String, Object> usuario =
                jugadorDAO.buscarPorCorreo(correo);

        if (usuario == null) {
            throw new RuntimeException("Usuario no encontrado");
        }

        String estado = String.valueOf(usuario.get("estado"));
        String claveHash = String.valueOf(usuario.get("clave_hash"));

        if (!"ACTIVO".equalsIgnoreCase(estado)) {
            throw new RuntimeException("Cuenta inactiva");
        }

        if (!passwordEncoder.matches(clave, claveHash)) {
            throw new RuntimeException("Contraseña incorrecta");
        }

        Map<String, Object> respuesta = new LinkedHashMap<>();

        respuesta.put("id_jugador", usuario.get("id_jugador"));
        respuesta.put("nombres", usuario.get("nombres"));
        respuesta.put("apellidos", usuario.get("apellidos"));
        respuesta.put("correo", usuario.get("correo"));
        respuesta.put("rol", usuario.get("rol"));
        respuesta.put("id_cancha", usuario.get("id_cancha"));
        respuesta.put("mensaje", "Inicio de sesión exitoso");

        return respuesta;
    }
}
