
package pe.edu.juegaya.service;

import org.springframework.stereotype.Service;
import pe.edu.juegaya.dao.JugadorDAO;
import pe.edu.juegaya.model.Jugador;

import java.util.List;

@Service
public class JugadorService {

    private final JugadorDAO jugadorDAO;

    public JugadorService(JugadorDAO jugadorDAO) {
        this.jugadorDAO = jugadorDAO;
    }

    public List<Jugador> listarJugadores() {
        return jugadorDAO.listar();
    }

    public Jugador buscarJugador(int id) {

        if (id <= 0) {
            throw new IllegalArgumentException("El ID del jugador no es válido.");
        }

        return jugadorDAO.buscarPorId(id);
    }

    public boolean registrarJugador(Jugador jugador) {

        if (jugador == null) {
            throw new IllegalArgumentException("Los datos del jugador son obligatorios.");
        }

        if (jugador.getNombres() == null || jugador.getNombres().trim().isEmpty()) {
            throw new IllegalArgumentException("Ingrese los nombres del jugador.");
        }

        if (jugador.getApellidos() == null || jugador.getApellidos().trim().isEmpty()) {
            throw new IllegalArgumentException("Ingrese los apellidos del jugador.");
        }

        if (jugador.getCorreo() == null || jugador.getCorreo().trim().isEmpty()) {
            throw new IllegalArgumentException("Ingrese el correo del jugador.");
        }

        return jugadorDAO.registrar(jugador);
    }
}
