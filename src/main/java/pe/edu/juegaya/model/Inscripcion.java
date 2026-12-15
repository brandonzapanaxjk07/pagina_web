
package pe.edu.juegaya.model;

public class Inscripcion {

    private int idInscripcion;
    private int idJugador;
    private int idPartido;
    private String estado;

    public Inscripcion() {
    }

    public Inscripcion(int idInscripcion, int idJugador,
                       int idPartido, String estado) {
        this.idInscripcion = idInscripcion;
        this.idJugador = idJugador;
        this.idPartido = idPartido;
        this.estado = estado;
    }

    public int getIdInscripcion() {
        return idInscripcion;
    }

    public void setIdInscripcion(int idInscripcion) {
        this.idInscripcion = idInscripcion;
    }

    public int getIdJugador() {
        return idJugador;
    }

    public void setIdJugador(int idJugador) {
        this.idJugador = idJugador;
    }

    public int getIdPartido() {
        return idPartido;
    }

    public void setIdPartido(int idPartido) {
        this.idPartido = idPartido;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}

