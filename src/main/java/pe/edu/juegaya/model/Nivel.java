
package pe.edu.juegaya.model;

public class Nivel {

    private int idNivel;
    private String nombre;
    private String descripcion;
    private String estado;

    public Nivel() {
    }

    public Nivel(int idNivel, String nombre,
                 String descripcion, String estado) {
        this.idNivel = idNivel;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.estado = estado;
    }

    public int getIdNivel() {
        return idNivel;
    }

    public void setIdNivel(int idNivel) {
        this.idNivel = idNivel;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
