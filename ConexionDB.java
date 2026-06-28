package easystock.pattern;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * PATRÓN SINGLETON — ConexionDB
 *
 * Garantiza que exista una única instancia de conexión a la base de datos
 * MySQL durante toda la ejecución del sistema. Evita el desperdicio de
 * recursos y los problemas de concurrencia asociados a múltiples conexiones.
 *
 * Justificación: el acceso a una base de datos es un recurso costoso.
 * El patrón Singleton asegura que todos los componentes del sistema
 * compartan la misma conexión sin necesidad de instanciarla repetidamente.
 */
public class ConexionDB {

    // ── Configuración de conexión ────────────────────────────────────────────
    private static final String URL      = "jdbc:mysql://localhost:3306/easystockdb"
                                           + "?useSSL=false&serverTimezone=UTC"
                                           + "&allowPublicKeyRetrieval=true";
    private static final String USUARIO  = "root";
    private static final String PASSWORD = "root";
    private static final String DRIVER   = "com.mysql.cj.jdbc.Driver";

    // ── Instancia única (Singleton) ──────────────────────────────────────────
    private static ConexionDB instancia;
    private Connection conexion;
    private boolean disponible = false;

    // Constructor privado — impide instanciación externa
    private ConexionDB() {
        intentarConexion();
    }

    /**
     * Retorna la única instancia del gestor de conexión.
     * Thread-safe con doble verificación (double-checked locking).
     */
    public static ConexionDB getInstance() {
        if (instancia == null) {
            synchronized (ConexionDB.class) {
                if (instancia == null) {
                    instancia = new ConexionDB();
                }
            }
        }
        return instancia;
    }

    private void intentarConexion() {
        try {
            Class.forName(DRIVER);
            this.conexion  = DriverManager.getConnection(URL, USUARIO, PASSWORD);
            this.disponible = true;
            System.out.println("  [DB] Conexion MySQL establecida correctamente.");
        } catch (ClassNotFoundException e) {
            System.out.println("  [DB] Driver MySQL no encontrado. Operando en modo memoria.");
            System.out.println("       Detalle: " + e.getMessage());
            this.disponible = false;
        } catch (SQLException e) {
            System.out.println("  [DB] No se pudo conectar a MySQL. Operando en modo memoria.");
            System.out.println("       Detalle: " + e.getMessage());
            this.disponible = false;
        }
    }

    /**
     * Retorna la conexión activa. Intenta reconectar si fue cerrada.
     */
    public Connection getConexion() throws SQLException {
        if (!disponible) {
            throw new SQLException("Base de datos no disponible. Sistema en modo memoria.");
        }
        if (conexion == null || conexion.isClosed()) {
            intentarConexion();
        }
        return conexion;
    }

    public boolean isDisponible() { return disponible; }

    public void cerrar() {
        try {
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
                disponible = false;
                System.out.println("  [DB] Conexion cerrada.");
            }
        } catch (SQLException e) {
            System.out.println("  [DB] Error al cerrar conexion: " + e.getMessage());
        }
    }
}
