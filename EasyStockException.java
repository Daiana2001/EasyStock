package easystock.exception;

public class EasyStockException extends Exception {
    private final String codigo;
    public EasyStockException(String mensaje, String codigo) {
        super(mensaje); this.codigo = codigo;
    }
    public EasyStockException(String mensaje) {
        super(mensaje); this.codigo = "ERROR_GENERAL";
    }
    public String getCodigo() { return codigo; }
}
