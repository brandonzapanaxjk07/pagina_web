
package pe.edu.juegaya.model;

public class Deporte {

    private int idDeporte;
    private String nombre;
    private String descripcion;
    private String estado;

    public Deporte() {
    }

    public Deporte(int idDeporte, String nombre,
                   String descripcion, String estado) {
        this.idDeporte = idDeporte;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.estado = estado;
    }

    public int getIdDeporte() {
        return idDeporte;
    }

    public void setIdDeporte(int idDeporte) {
        this.idDeporte = idDeporte;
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

