package com.fvn.smart.infrastructure.config;

public final class ConsoleColor {

    private ConsoleColor() {}

    // Estilos de Fuente
    public static final String RESET = "\u001B[0m";


    // Colores de Texto Estándar
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String PURPLE = "\u001B[35m";

    // Colores de Texto Brillantes (Mejor legibilidad en terminales oscuras)
    public static final String RED_BRIGHT = "\u001B[91m";
    public static final String GREEN_BRIGHT = "\u001B[92m";

}
