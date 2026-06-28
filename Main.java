package easystock;

import easystock.exception.EasyStockException;
import easystock.exception.StockInsuficienteException;
import easystock.model.MovimientoStock;
import easystock.model.Producto;
import easystock.pattern.ConexionDB;
import easystock.service.InventarioServicio;
import easystock.util.Consola;

import java.util.ArrayList;

/**
 * Main — Punto de entrada del sistema EasyStock v2.0
 * TP4 - Seminario de Práctica — Licenciatura en Informática
 * Daiana Noemí Villanueva
 */
public class Main {

    private static final InventarioServicio srv = new InventarioServicio();

    public static void main(String[] args) {
        bienvenida();
        menuPrincipal();
        ConexionDB.getInstance().cerrar();
        System.out.println("\n  Sistema EasyStock cerrado. Hasta pronto.\n");
    }

    // ── BIENVENIDA ───────────────────────────────────────────────────────────
    private static void bienvenida() {
        System.out.println();
        System.out.println("╔═══════════════════════════════════════════════════════╗");
        System.out.println("║      EasyStock v2.0 — Sistema de Inventario           ║");
        System.out.println("║      Gestion de Stock para Comercios Minoristas       ║");
        System.out.println("╚═══════════════════════════════════════════════════════╝");
        System.out.println("  Patron de diseno: DAO + Singleton");
        System.out.println("  Persistencia   : MySQL (con fallback a memoria)");
        System.out.println();
    }

    // ── MENU PRINCIPAL ───────────────────────────────────────────────────────
    private static void menuPrincipal() {
        boolean continuar = true;
        while (continuar) {
            Consola.titulo("MENU PRINCIPAL");
            System.out.println("  1. Gestion de Productos");
            System.out.println("  2. Movimientos de Stock");
            System.out.println("  3. Consultas e Informes");
            System.out.println("  4. Archivos y Log");
            System.out.println("  0. Salir");
            Consola.linea();
            switch (Consola.leerEntero("  Opcion: ")) {
                case 1: menuProductos();   break;
                case 2: menuMovimientos(); break;
                case 3: menuConsultas();   break;
                case 4: menuArchivos();    break;
                case 0: continuar = false; break;
                default: System.out.println("  Opcion invalida.");
            }
        }
    }

    // ── MENU PRODUCTOS ───────────────────────────────────────────────────────
    private static void menuProductos() {
        boolean continuar = true;
        while (continuar) {
            Consola.titulo("GESTION DE PRODUCTOS");
            System.out.println("  1. Registrar nuevo producto");
            System.out.println("  2. Actualizar producto");
            System.out.println("  3. Eliminar producto");
            System.out.println("  4. Buscar por nombre");
            System.out.println("  5. Ver detalle");
            System.out.println("  0. Volver");
            switch (Consola.leerEntero("  Opcion: ")) {
                case 1: altaProducto();    break;
                case 2: editarProducto();  break;
                case 3: bajaProducto();    break;
                case 4: buscarProducto();  break;
                case 5: detalleProducto(); break;
                case 0: continuar = false; break;
                default: System.out.println("  Opcion invalida.");
            }
        }
    }

    private static void altaProducto() {
        Consola.titulo("REGISTRAR PRODUCTO");
        try {
            String nombre = Consola.leerTexto("  Nombre      : ");
            String desc   = Consola.leerTexto("  Descripcion : ");
            // Mostrar categorías usando el arreglo del DAO
            System.out.println("  Categorias disponibles:");
            String[] cats = srv.getCategorias();
            for (int i = 0; i < cats.length; i++)
                System.out.printf("    %d. %s%n", i + 1, cats[i]);
            int idxCat = Consola.leerEntero("  Seleccione (1-" + cats.length + "): ") - 1;
            String cat = (idxCat >= 0 && idxCat < cats.length) ? cats[idxCat] : "Otros";
            double precio = Consola.leerDecimal("  Precio ($)  : ");
            int    min    = Consola.leerEntero ("  Stock min.  : ");
            int    actual = Consola.leerEntero ("  Stock act.  : ");

            Producto p = srv.registrarProducto(nombre, desc, cat, precio, min, actual);
            System.out.println("\n  Producto registrado. ID: " + p.getId());
            if (p.tieneStockCritico()) System.out.println("  ALERTA: stock ya esta en estado critico.");
        } catch (EasyStockException e) {
            System.out.println("\n  [ERROR] " + e.getMessage());
        }
        Consola.pausar();
    }

    private static void editarProducto() {
        Consola.titulo("ACTUALIZAR PRODUCTO");
        try {
            int id = Consola.leerEntero("  ID del producto: ");
            Producto p = srv.buscarPorId(id);
            System.out.println("  Producto: " + p.getNombre() + " (deje vacio para no modificar)\n");
            String nombre = Consola.leerTexto("  Nombre    [" + p.getNombre()    + "]: ");
            String cat    = Consola.leerTexto("  Categoria [" + p.getCategoria() + "]: ");
            String pStr   = Consola.leerTexto("  Precio    [" + p.getPrecio()    + "]: ");
            String mStr   = Consola.leerTexto("  Stk.min.  [" + p.getStockMinimo() + "]: ");
            double precio = pStr.isBlank() ? p.getPrecio()      : Double.parseDouble(pStr.replace(",","."));
            int    min    = mStr.isBlank() ? p.getStockMinimo() : Integer.parseInt(mStr);
            srv.actualizarProducto(id,
                nombre.isBlank() ? p.getNombre()    : nombre,
                cat.isBlank()    ? p.getCategoria() : cat,
                precio, min);
            System.out.println("  Producto actualizado.");
        } catch (EasyStockException e) {
            System.out.println("\n  [ERROR] " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("\n  [ERROR] Valor numerico invalido.");
        }
        Consola.pausar();
    }

    private static void bajaProducto() {
        Consola.titulo("ELIMINAR PRODUCTO");
        try {
            int id = Consola.leerEntero("  ID del producto: ");
            Producto p = srv.buscarPorId(id);
            System.out.println("  Producto: " + p.getNombre());
            if ("S".equalsIgnoreCase(Consola.leerTexto("  Confirmar eliminacion (S/N): "))) {
                srv.eliminarProducto(id);
                System.out.println("  Producto eliminado.");
            } else System.out.println("  Cancelado.");
        } catch (EasyStockException e) {
            System.out.println("\n  [ERROR] " + e.getMessage());
        }
        Consola.pausar();
    }

    private static void buscarProducto() {
        Consola.titulo("BUSCAR PRODUCTO");
        try {
            String txt = Consola.leerTexto("  Nombre o parte: ");
            ArrayList<Producto> res = srv.buscarPorNombre(txt);
            System.out.println("\n  Resultados: " + res.size());
            Consola.linea();
            if (res.isEmpty()) System.out.println("  Sin resultados.");
            else for (Producto p : res) System.out.println("  " + p);
        } catch (EasyStockException e) {
            System.out.println("\n  [ERROR] " + e.getMessage());
        }
        Consola.pausar();
    }

    private static void detalleProducto() {
        Consola.titulo("DETALLE DE PRODUCTO");
        try {
            int id = Consola.leerEntero("  ID: ");
            System.out.println();
            srv.buscarPorId(id).mostrarInfo(); // POLIMORFISMO
        } catch (EasyStockException e) {
            System.out.println("\n  [ERROR] " + e.getMessage());
        }
        Consola.pausar();
    }

    // ── MENU MOVIMIENTOS ─────────────────────────────────────────────────────
    private static void menuMovimientos() {
        boolean continuar = true;
        while (continuar) {
            Consola.titulo("MOVIMIENTOS DE STOCK");
            System.out.println("  1. Registrar entrada");
            System.out.println("  2. Registrar salida");
            System.out.println("  3. Ver historial completo");
            System.out.println("  4. Movimientos recientes (ultimos 5)");
            System.out.println("  5. Movimientos por producto");
            System.out.println("  0. Volver");
            switch (Consola.leerEntero("  Opcion: ")) {
                case 1: entrada();            break;
                case 2: salida();             break;
                case 3: historial();          break;
                case 4: recientes();          break;
                case 5: movPorProducto();     break;
                case 0: continuar = false;    break;
                default: System.out.println("  Opcion invalida.");
            }
        }
    }

    private static void entrada() {
        Consola.titulo("REGISTRAR ENTRADA");
        try {
            int id       = Consola.leerEntero("  ID producto : ");
            int cant     = Consola.leerEntero("  Cantidad    : ");
            String obs   = Consola.leerTexto ("  Observacion : ");
            srv.registrarEntrada(id, cant, obs);
            System.out.println("  Entrada registrada. Stock nuevo: " +
                    srv.buscarPorId(id).getStockActual());
        } catch (EasyStockException e) { System.out.println("\n  [ERROR] " + e.getMessage()); }
        Consola.pausar();
    }

    private static void salida() {
        Consola.titulo("REGISTRAR SALIDA");
        try {
            int id     = Consola.leerEntero("  ID producto : ");
            int cant   = Consola.leerEntero("  Cantidad    : ");
            String obs = Consola.leerTexto ("  Observacion : ");
            srv.registrarSalida(id, cant, obs);
            Producto p = srv.buscarPorId(id);
            System.out.println("  Salida registrada. Stock nuevo: " + p.getStockActual());
            if (p.tieneStockCritico()) System.out.println("  ALERTA: stock critico!");
        } catch (StockInsuficienteException e) {
            System.out.println("\n  [ERROR] " + e.getMessage());
        } catch (EasyStockException e) {
            System.out.println("\n  [ERROR] " + e.getMessage());
        }
        Consola.pausar();
    }

    private static void historial() {
        Consola.titulo("HISTORIAL DE MOVIMIENTOS");
        try {
            ArrayList<MovimientoStock> lista = srv.listarMovimientos();
            if (lista.isEmpty()) System.out.println("  Sin movimientos.");
            else {
                System.out.printf("  %-4s | %-16s | %-7s | %-5s | %-22s | Obs%n",
                        "ID","Fecha","Tipo","Cant","Producto");
                Consola.linea();
                for (MovimientoStock m : lista) System.out.println("  " + m);
            }
        } catch (EasyStockException e) { System.out.println("\n  [ERROR] " + e.getMessage()); }
        Consola.pausar();
    }

    private static void recientes() {
        Consola.titulo("MOVIMIENTOS RECIENTES");
        ArrayList<MovimientoStock> lista = srv.listarRecientes(5);
        if (lista.isEmpty()) System.out.println("  Sin movimientos.");
        else for (MovimientoStock m : lista) { m.mostrarInfo(); System.out.println(); }
        Consola.pausar();
    }

    private static void movPorProducto() {
        Consola.titulo("MOVIMIENTOS POR PRODUCTO");
        try {
            int id = Consola.leerEntero("  ID producto: ");
            ArrayList<MovimientoStock> lista = srv.listarMovPorProducto(id);
            if (lista.isEmpty()) System.out.println("  Sin movimientos para ese producto.");
            else for (MovimientoStock m : lista) System.out.println("  " + m);
        } catch (EasyStockException e) { System.out.println("\n  [ERROR] " + e.getMessage()); }
        Consola.pausar();
    }

    // ── MENU CONSULTAS ───────────────────────────────────────────────────────
    private static void menuConsultas() {
        boolean continuar = true;
        while (continuar) {
            Consola.titulo("CONSULTAS E INFORMES");
            System.out.println("  1. Listar todos los productos");
            System.out.println("  2. Ordenar por nombre (A-Z)");
            System.out.println("  3. Ordenar por stock (menor a mayor)");
            System.out.println("  4. Productos con stock critico");
            System.out.println("  5. Resumen general");
            System.out.println("  0. Volver");
            switch (Consola.leerEntero("  Opcion: ")) {
                case 1: mostrarLista(srv::listarTodos,      "TODOS LOS PRODUCTOS");          break;
                case 2: mostrarLista(srv::listarPorNombre,  "ORDEN ALFABETICO");             break;
                case 3: mostrarLista(srv::listarPorStock,   "MENOR A MAYOR STOCK");          break;
                case 4: mostrarLista(srv::listarCriticos,   "PRODUCTOS CON STOCK CRITICO");  break;
                case 5: resumen();         break;
                case 0: continuar = false; break;
                default: System.out.println("  Opcion invalida.");
            }
        }
    }

    @FunctionalInterface
    interface ConsultaProductos { ArrayList<Producto> ejecutar() throws EasyStockException; }

    private static void mostrarLista(ConsultaProductos consulta, String titulo) {
        Consola.titulo(titulo);
        try {
            ArrayList<Producto> lista = consulta.ejecutar();
            if (lista.isEmpty()) System.out.println("  Sin resultados.");
            else {
                System.out.printf("  %-4s | %-24s | %-13s | %-9s | %-5s | %-5s%n",
                        "ID","Nombre","Categoria","Precio","Stock","Min");
                Consola.linea();
                for (Producto p : lista) System.out.println("  " + p);
            }
        } catch (EasyStockException e) { System.out.println("\n  [ERROR] " + e.getMessage()); }
        Consola.pausar();
    }

    private static void resumen() {
        Consola.titulo("RESUMEN DEL INVENTARIO");
        try {
            ArrayList<Producto> todos    = srv.listarTodos();
            ArrayList<Producto> criticos = srv.listarCriticos();
            ArrayList<MovimientoStock> movs = srv.listarMovimientos();
            System.out.println("  Productos registrados : " + todos.size());
            System.out.println("  Stock critico         : " + criticos.size());
            System.out.println("  Movimientos totales   : " + movs.size());
        } catch (EasyStockException e) { System.out.println("\n  [ERROR] " + e.getMessage()); }
        Consola.pausar();
    }

    // ── MENU ARCHIVOS ────────────────────────────────────────────────────────
    private static void menuArchivos() {
        boolean continuar = true;
        while (continuar) {
            Consola.titulo("ARCHIVOS Y LOG");
            System.out.println("  1. Exportar inventario a .txt");
            System.out.println("  2. Ver log de operaciones");
            System.out.println("  0. Volver");
            switch (Consola.leerEntero("  Opcion: ")) {
                case 1:
                    try {
                        String archivo = srv.exportarInventario();
                        if (archivo != null) System.out.println("  Archivo generado: " + archivo);
                    } catch (EasyStockException e) { System.out.println("  [ERROR] " + e.getMessage()); }
                    Consola.pausar(); break;
                case 2:
                    Consola.titulo("ULTIMAS OPERACIONES");
                    ArrayList<String> log = srv.leerLog();
                    if (log.isEmpty()) System.out.println("  Sin registros.");
                    else for (String l : log) System.out.println("  " + l);
                    Consola.pausar(); break;
                case 0: continuar = false; break;
                default: System.out.println("  Opcion invalida.");
            }
        }
    }
}
