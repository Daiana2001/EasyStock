package easystock.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * MovimientoStock — HERENCIA desde EntidadBase
 * Registra entradas y salidas de mercadería.
 */
public class MovimientoStock extends EntidadBase {

    public enum TipoMovimiento { ENTRADA, SALIDA }

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private LocalDateTime fecha;
    private TipoMovimiento tipo;
    private int    cantidad;
    private String observacion;
    private int    idUsuario;
    private int    idProducto;
    private String nombreProducto;

    public MovimientoStock(int id, LocalDateTime fecha, TipoMovimiento tipo,
                           int cantidad, String observacion,
                           int idUsuario, int idProducto, String nombreProducto) {
        super(id, true);
        this.fecha          = fecha;
        this.tipo           = tipo;
        this.cantidad       = cantidad;
        this.observacion    = observacion;
        this.idUsuario      = idUsuario;
        this.idProducto     = idProducto;
        this.nombreProducto = nombreProducto;
    }

    public MovimientoStock(TipoMovimiento tipo, int cantidad, String observacion,
                           int idUsuario, int idProducto, String nombreProducto) {
        super();
        this.fecha          = LocalDateTime.now();
        this.tipo           = tipo;
        this.cantidad       = cantidad;
        this.observacion    = observacion;
        this.idUsuario      = idUsuario;
        this.idProducto     = idProducto;
        this.nombreProducto = nombreProducto;
    }

    @Override public String getNombre()      { return "Movimiento #" + getId(); }
    @Override public String getDescripcion() { return tipo + " x" + cantidad + " - " + nombreProducto; }

    @Override
    public void mostrarInfo() {
        System.out.println("=== MOVIMIENTO ===");
        System.out.printf("  ID       : %d%n",    getId());
        System.out.printf("  Fecha    : %s%n",    fecha.format(FMT));
        System.out.printf("  Tipo     : %s%n",    tipo);
        System.out.printf("  Cantidad : %d%n",    cantidad);
        System.out.printf("  Producto : %s%n",    nombreProducto);
        System.out.printf("  Obs.     : %s%n",    observacion);
    }

    // Getters
    public LocalDateTime  getFecha()          { return fecha; }
    public TipoMovimiento getTipo()           { return tipo; }
    public int            getCantidad()       { return cantidad; }
    public String         getObservacion()    { return observacion; }
    public int            getIdUsuario()      { return idUsuario; }
    public int            getIdProducto()     { return idProducto; }
    public String         getNombreProducto() { return nombreProducto; }

    @Override
    public String toString() {
        return String.format("%-4d | %-16s | %-7s | %-5d | %-22s | %s",
                getId(), fecha.format(FMT), tipo, cantidad, nombreProducto, observacion);
    }
}
