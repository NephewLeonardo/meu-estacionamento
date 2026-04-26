package com.yby.estacionamento.util;

public final class PlacaUtils {

    private PlacaUtils() {
    }

    public static String normalizar(String placa) {
        if (placa == null) {
            return "";
        }
        return placa.trim().toUpperCase().replaceAll("[^A-Z0-9]", "");
    }

    public static boolean valida(String placa) {
        String normalizada = normalizar(placa);
        return normalizada.length() >= 5 && normalizada.length() <= 8;
    }
}
