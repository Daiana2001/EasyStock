package easystock.model;

/**
 * Clase Producto — HERENCIA desde EntidadBase
 * Representa un artículo del inventario del comercio.
 */
public class Producto extends EntidadBase {

    private String nombre;
    private String descripcion;
    private String categoria;
    private double precio;
    private int    stockMinimo;
    private int    stockActual;

    // Constructor completo (recuperación desde BD)
    public Producto(int id, String nombre, String descripcion, String categoria,
                    double precio, int stockMinimo, int stockActual) {
        super(id, true);
        this.nombre       = nombre;
        this.descripcion  = descripcion;
        this.categoria    = categoria;
        this.precio       = precio;
        this.stockMinimo  = stockMinimo;
        this.stockActual  = stockActual;
    }

    // Constructor sin ID (nuevo producto)
    public Producto(String nombre, String descripcion, String categoria,
                    double precio, int stockMinimo, int stockActual) {
        super();
        this.nombre      = nombre;
        this.descripcion = descripcion;
        this.categoria   = categoria;
        this.precio      = precio;
        this.stockMinimo = stockMinimo;
        this.stockActual = stockActual;
    }

    // Implementación de métodos abstractos — POLIMORFISMO
    @Override public String getNombre()      { return nombre; }
    @Override public String getDescripcion() { return descripcion; }

    @Override
    public void mostrarInfo() {
        System.out.println("=== PRODUCTO ===");
        System.out.printf ("  ID        : %d%n",    getId());
        System.out.printf ("  Nombre    : %s%n",    nombre);
        System.out.printf ("  Categoria : %s%n",    categoria);
        System.out.printf ("  Precio    : $%.2f%n", precio);
        System.out.printf ("  Stock     : %d (min: %d)%n", stockActual, stockMinimo);
        if (tieneStockCritico())
            System.out.println("  ** ALERTA: stock por debajo del minimo **");
    }

    public boolean tieneStockCritico() { return stockActual <= stockMinimo; }

    // Getters / Setters
    public void   setNombre(String n)       { this.nombre      = n; }
    public void   setDescripcion(String d)  { this.descripcion = d; }
    public String getCategoria()            { return categoria; }
    public void   setCategoria(String c)    { this.categoria   = c; }
    public double getPrecio()               { return precio; }
    public void   setPrecio(double p)       { this.precio      = p; }
    public int    getStockMinimo()          { return stockMinimo; }
    public void   setStockMinimo(int m)     { this.stockMinimo = m; }
    public int    getStockActual()          { return stockActual; }
    public void   setStockActual(int s)     { this.stockActual = s; }

    @Override
    public String toString() {
        return String.format("%-4d | %-24s | %-14s | $%-9.2f | Stock:%-4d | Min:%-4d%s",
                getId(), nombre, categoria, precio, stockActual, stockMinimo,
                tieneStockCritico() ? " [!]" : "");
    }
}
