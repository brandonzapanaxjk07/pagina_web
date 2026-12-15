package pe.edu.juegaya.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.sql.Date;

/**
 * Jugador registrado. El campo {@code clave} solo se usa al registrar o
 * actualizar la cuenta: nunca se devuelve en las respuestas de la API.
 */
public class Jugador {

    private int idJugador;
    private String nombres;
    private String apellidos;
    private String genero;
    private Date fechaNac;
    private String correo;
    private String telefono;
    private String clave;
    private String rol = "JUGADOR";

    public Jugador() {
    }

    public Jugador(int idJugador, String nombres, String apellidos,
                   String correo, String telefono) {
        this.idJugador = idJugador;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.correo = correo;
        this.telefono = telefono;
    }

    public int getIdJugador() {
        return idJugador;
    }

    public void setIdJugador(int idJugador) {
        this.idJugador = idJugador;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public Date getFechaNac() {
        return fechaNac;
    }

    public void setFechaNac(Date fechaNac) {
        this.fechaNac = fechaNac;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    @JsonProperty("celular")
    public String getTelefono() {
        return telefono;
    }

    @JsonAlias({"telefono", "celular"})
    @JsonProperty("celular")
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    public String getClave() {
        return clave;
    }

    public void setClave(String clave) {
        this.clave = clave;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }
}
