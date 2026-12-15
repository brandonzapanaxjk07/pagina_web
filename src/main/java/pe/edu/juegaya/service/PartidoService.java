package pe.edu.juegaya.service;

import org.springframework.stereotype.Service;
import pe.edu.juegaya.dao.InscripcionDAO;
import pe.edu.juegaya.dao.PartidoDAO;
import pe.edu.juegaya.model.Partido;

import java.util.List;
import java.util.Map;

@Service
public class PartidoService {

    private final PartidoDAO partidoDAO;
    private final InscripcionDAO inscripcionDAO;

    public PartidoService(PartidoDAO partidoDAO,
                          InscripcionDAO inscripcionDAO) {
        this.partidoDAO = partidoDAO;
        this.inscripcionDAO = inscripcionDAO;
    }

    public List<Partido> listarPartidos() {
        return partidoDAO.listar();
    }

    public List<Map<String, Object>> listarDetallados(Integer idJugador) {
        return partidoDAO.listarDetallados(idJugador);
    }

    public Partido buscarPartido(int id) {

        if (id <= 0) {
            throw new IllegalArgumentException("El ID del partido no es válido.");
        }

        return partidoDAO.buscarPorId(id);
    }

    public boolean registrarPartido(Partido partido) {

        if (partido == null) {
            throw new IllegalArgumentException("Los datos del partido son obligatorios.");
        }

        if (partido.getIdCancha() <= 0) {
            throw new IllegalArgumentException("Seleccione una cancha válida.");
        }

        if (partido.getIdDeporte() <= 0) {
            throw new IllegalArgumentException("Seleccione un deporte válido.");
        }

        if (partido.getIdNivel() <= 0) {
            throw new IllegalArgumentException("Seleccione un nivel válido.");
        }

        if (partido.getIdOrganizador() <= 0) {
            throw new IllegalArgumentException("El jugador organizador no es válido.");
        }

        if (partido.getCategoria() == null || partido.getCategoria().isBlank()) {
            throw new IllegalArgumentException("Seleccione la categoría del partido.");
        }

        if (partido.getFechaHora() == null) {
            throw new IllegalArgumentException("Seleccione la fecha y hora del partido.");
        }

        if (partido.getCupo() <= 0) {
            throw new IllegalArgumentException("El cupo del partido debe ser mayor a cero.");
        }

        return partidoDAO.registrar(partido);
    }

    public void inscribir(int idPartido, int idJugador) {

        Partido partido = partidoDAO.buscarPorId(idPartido);

        if (partido == null) {
            throw new IllegalArgumentException("El partido no existe.");
        }

        if (inscripcionDAO.existe(idPartido, idJugador)) {
            throw new IllegalStateException("Ya estás inscrito en este partido.");
        }

        boolean disponible = "Abierto".equalsIgnoreCase(partido.getEstado())
                || "Completo".equalsIgnoreCase(partido.getEstado());

        if (!disponible) {
            throw new IllegalStateException(
                    "Este partido ya no admite inscripciones.");
        }

        int inscritos = inscripcionDAO.contar(idPartido);

        if (inscritos >= partido.getCupo()) {
            throw new IllegalStateException(
                    "El partido está completo. Prueba con otro.");
        }

        int idPuesto = inscripcionDAO.buscarPuesto(
                idJugador, partido.getIdDeporte());

        if (idPuesto <= 0) {
            throw new IllegalStateException(
                    "No se encontró un puesto disponible para tu deporte.");
        }

        inscripcionDAO.registrar(idJugador, idPartido, idPuesto);

        if (inscritos + 1 >= partido.getCupo()) {
            partidoDAO.actualizarEstado(idPartido, "Completo");
        }
    }

    public void retirar(int idPartido, int idJugador) {

        if (!inscripcionDAO.existe(idPartido, idJugador)) {
            throw new IllegalStateException(
                    "No estás inscrito en este partido.");
        }

        inscripcionDAO.eliminar(idPartido, idJugador);

        Partido partido = partidoDAO.buscarPorId(idPartido);

        if (partido != null && "Completo".equalsIgnoreCase(partido.getEstado())) {
            partidoDAO.actualizarEstado(idPartido, "Abierto");
        }
    }
}
