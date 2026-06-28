package easystock.util;

import java.util.Scanner;

public class Consola {
    private static final Scanner sc = new Scanner(System.in);

    public static String leerTexto(String msg) {
        System.out.print(msg); return sc.nextLine().trim();
    }
    public static int leerEntero(String msg) {
        while (true) {
            try { System.out.print(msg); return Integer.parseInt(sc.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.println("  Ingrese un numero entero valido."); }
        }
    }
    public static double leerDecimal(String msg) {
        while (true) {
            try { System.out.print(msg); return Double.parseDouble(sc.nextLine().trim().replace(",",".")); }
            catch (NumberFormatException e) { System.out.println("  Ingrese un numero valido."); }
        }
    }
    public static void linea()            { System.out.println("─".repeat(60)); }
    public static void titulo(String t)   { linea(); System.out.println("  " + t); linea(); }
    public static void pausar()           { System.out.print("\n  Presione ENTER para continuar..."); sc.nextLine(); }
}
