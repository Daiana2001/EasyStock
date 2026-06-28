package easystock.model;

/**
 * Clase abstracta base — ABSTRACCIÓN + ENCAPSULAMIENTO
 * Define el contrato común para todas las entidades del sistema.
 */
public abstract class EntidadBase {

    private int    id;
    private boolean estado;

    public EntidadBase(int id, boolean estado) {
        this.id     = id;
        this.estado = estado;
    }

    public EntidadBase() {
        this.estado = true;
    }

    // Métodos abstractos que cada subclase debe implementar
    public abstract String getNombre();
    public abstract String getDescripcion();
    public abstract void   mostrarInfo();

    // Getters / Setters
    public int     getId()               { return id; }
    public void    setId(int id)         { this.id = id; }
    public boolean isEstado()            { return estado; }
    public void    setEstado(boolean e)  { this.estado = e; }

    @Override
    public String toString() {
        return "ID: " + id + " | Estado: " + (estado ? "Activo" : "Inactivo");
    }
}
