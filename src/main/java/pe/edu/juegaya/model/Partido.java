package pe.edu.juegaya.model;

import java.time.LocalDateTime;

/**
 * Partido organizado. Los campos coinciden con la tabla {@code partido}
 * de la base de datos {@code juega_ya}.
 */
public class Partido {

    private int idPartido;
    private int idCancha;
    private int idDeporte;
    private int idNivel;
    private int idOrganizador;
    private Integer idReserva;
    private String categoria;
    private LocalDateTime fechaHora;
    private int cupo;
    private String estado;

    public Partido() {
    }

    public Partido(int idPartido, int idCancha, int idDeporte, int idNivel,
                   int idOrganizador, Integer idReserva, String categoria,
                   LocalDateTime fechaHora, int cupo, String estado) {
        this.idPartido = idPartido;
        this.idCancha = idCancha;
        this.idDeporte = idDeporte;
        this.idNivel = idNivel;
        this.idOrganizador = idOrganizador;
        this.idReserva = idReserva;
        this.categoria = categoria;
        this.fechaHora = fechaHora;
        this.cupo = cupo;
        this.estado = estado;
    }

    public int getIdPartido() {
        return idPartido;
    }

    public void setIdPartido(int idPartido) {
        this.idPartido = idPartido;
    }

    public int getIdCancha() {
        return idCancha;
    }

    public void setIdCancha(int idCancha) {
        this.idCancha = idCancha;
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

    public int getIdOrganizador() {
        return idOrganizador;
    }

    public void setIdOrganizador(int idOrganizador) {
        this.idOrganizador = idOrganizador;
    }

    public Integer getIdReserva() {
        return idReserva;
    }

    public void setIdReserva(Integer idReserva) {
        this.idReserva = idReserva;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public int getCupo() {
        return cupo;
    }

    public void setCupo(int cupo) {
        this.cupo = cupo;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
