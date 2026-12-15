
package pe.edu.juegaya.model;

public class PerfilJugador {

    private int idPerfil;
    private int idJugador;
    private int idDeporte;
    private int idNivel;
    private int idPuesto;
    private String genero;
    private String descripcion;

    public PerfilJugador() {
    }

    public PerfilJugador(int idPerfil, int idJugador, int idDeporte,
                         int idNivel, int idPuesto, String genero,
                         String descripcion) {
        this.idPerfil = idPerfil;
        this.idJugador = idJugador;
        this.idDeporte = idDeporte;
        this.idNivel = idNivel;
        this.idPuesto = idPuesto;
        this.genero = genero;
        this.descripcion = descripcion;
    }

    public int getIdPerfil() {
        return idPerfil;
    }

    public void setIdPerfil(int idPerfil) {
        this.idPerfil = idPerfil;
    }

    public int getIdJugador() {
        return idJugador;
    }

    public void setIdJugador(int idJugador) {
        this.idJugador = idJugador;
    }

    public int getIdDeporte() {
        return idDeporte;
    }

    public void setIdDeporte(int idDeporte) {
        this.idDeporte = idDeporte;
    }

    public int getIdNivel() {
        return idNivel;
    }

    public void setIdNivel(int idNivel) {
        this.idNivel = idNivel;
    }

    public int getIdPuesto() {
        return idPuesto;
    }

    public void setIdPuesto(int idPuesto) {
        this.idPuesto = idPuesto;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}

