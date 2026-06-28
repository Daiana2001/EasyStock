package easystock.model;

/**
 * ProductoEspecial — HERENCIA desde Producto, POLIMORFISMO en mostrarInfo()
 * Producto con descuento y etiqueta promocional.
 */
public class ProductoEspecial extends Producto {

    private double descuento;  // porcentaje 0-100
    private String promocion;

    public ProductoEspecial(int id, String nombre, String desc, String cat,
                            double precio, int min, int actual,
                            double descuento, String promocion) {
        super(id, nombre, desc, cat, precio, min, actual);
        this.descuento = descuento;
        this.promocion = promocion;
    }

    public ProductoEspecial(String nombre, String desc, String cat,
                            double precio, int min, int actual,
                            double descuento, String promocion) {
        super(nombre, desc, cat, precio, min, actual);
        this.descuento = descuento;
        this.promocion = promocion;
    }

    @Override
    public void mostrarInfo() {
        super.mostrarInfo();
        System.out.printf("  Descuento : %.0f%%%n",  descuento);
        System.out.printf("  Promocion : %s%n",       promocion);
        System.out.printf("  Precio c/d: $%.2f%n",    getPrecioConDescuento());
    }

    public double getPrecioConDescuento() {
        return getPrecio() * (1 - descuento / 100.0);
    }

    public double getDescuento()            { return descuento; }
    public void   setDescuento(double d)    { this.descuento = d; }
    public String getPromocion()            { return promocion; }
    public void   setPromocion(String p)    { this.promocion = p; }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Desc:%.0f%%", descuento);
    }
}
