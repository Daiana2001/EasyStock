package easystock.exception;

public class StockInsuficienteException extends EasyStockException {
    private final int disponible;
    private final int solicitado;
    public StockInsuficienteException(int disponible, int solicitado) {
        super("Stock insuficiente. Disponible: " + disponible +
              " | Solicitado: " + solicitado, "STOCK_INSUFICIENTE");
        this.disponible = disponible;
        this.solicitado = solicitado;
    }
    public int getDisponible() { return disponible; }
    public int getSolicitado() { return solicitado; }
}
