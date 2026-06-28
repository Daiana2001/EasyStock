package easystock.archivo;

import easystock.model.Producto;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/**
 * GestorArchivos — Manejo de archivos (funcionalidad opcional recomendada por la consigna).
 *
 * Permite exportar el inventario a un archivo .txt y registrar
 * un log de operaciones del sistema.
 */
public class GestorArchivos {

    private static final String DIR_LOG      = "logs/";
    private static final String ARCHIVO_LOG  = DIR_LOG + "easystock_log.txt";
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    // ── Exportar inventario a .txt ───────────────────────────────────────────
    public static String exportarInventario(ArrayList<Producto> productos) {
        new File(DIR_LOG).mkdirs();
        String nombre = DIR_LOG + "inventario_" +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmm")) + ".txt";
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(nombre))) {
            bw.write("=== REPORTE DE INVENTARIO EasyStock ===");
            bw.newLine();
            bw.write("Generado: " + LocalDateTime.now().format(FMT));
            bw.newLine();
            bw.write("Total productos: " + productos.size());
            bw.newLine();
            bw.write("─".repeat(70));
            bw.newLine();
            bw.write(String.format("%-4s | %-24s | %-13s | %-9s | %-5s | %-5s",
                    "ID","Nombre","Categoria","Precio","Stock","Min"));
            bw.newLine();
            bw.write("─".repeat(70));
            bw.newLine();
            for (Producto p : productos) {
                bw.write(p.toString());
                bw.newLine();
            }
            bw.write("─".repeat(70));
            bw.newLine();
            // Alertas
            int alertas = 0;
            for (Producto p : productos) if (p.tieneStockCritico()) alertas++;
            bw.write("Productos con stock critico: " + alertas);
            bw.newLine();
            System.out.println("  Inventario exportado: " + nombre);
            return nombre;
        } catch (IOException e) {
            System.out.println("  [!] Error al exportar: " + e.getMessage());
            return null;
        }
    }

    // ── Log de operaciones ───────────────────────────────────────────────────
    public static void registrarLog(String operacion, String detalle) {
        new File(DIR_LOG).mkdirs();
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ARCHIVO_LOG, true))) {
            bw.write("[" + LocalDateTime.now().format(FMT) + "] " + operacion + " — " + detalle);
            bw.newLine();
        } catch (IOException e) {
            // Log es opcional, no interrumpe el flujo
        }
    }

    // ── Leer últimas N líneas del log ────────────────────────────────────────
    public static ArrayList<String> leerLog(int ultimas) {
        ArrayList<String> lineas = new ArrayList<>();
        File f = new File(ARCHIVO_LOG);
        if (!f.exists()) {
            lineas.add("No hay registros de log todavia.");
            return lineas;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String linea;
            while ((linea = br.readLine()) != null) lineas.add(linea);
        } catch (IOException e) {
            lineas.add("Error al leer log: " + e.getMessage());
        }
        // Retornar las últimas N
        int desde = Math.max(0, lineas.size() - ultimas);
        return new ArrayList<>(lineas.subList(desde, lineas.size()));
    }
}
