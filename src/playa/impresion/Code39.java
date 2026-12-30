// Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
// SPDX-License-Identifier: AGPL-3.0-only

package playa.impresion;

import java.util.HashMap;
import java.util.Map;

/**
 * Codificador CODE39 para dibujar el codigo de barras en pantalla
 * (vista previa) o en impresoras normales. La termica lo dibuja ella misma.
 */
public final class Code39 {

    private static final Map<Character, String> TABLA = new HashMap<>();

    static {
        String[][] t = {
            {"0", "nnnwwnwnn"}, {"1", "wnnwnnnnw"}, {"2", "nnwwnnnnw"}, {"3", "wnwwnnnnn"},
            {"4", "nnnwwnnnw"}, {"5", "wnnwwnnnn"}, {"6", "nnwwwnnnn"}, {"7", "nnnwnnwnw"},
            {"8", "wnnwnnwnn"}, {"9", "nnwwnnwnn"}, {"A", "wnnnnwnnw"}, {"B", "nnwnnwnnw"},
            {"C", "wnwnnwnnn"}, {"D", "nnnnwwnnw"}, {"E", "wnnnwwnnn"}, {"F", "nnwnwwnnn"},
            {"G", "nnnnnwwnw"}, {"H", "wnnnnwwnn"}, {"I", "nnwnnwwnn"}, {"J", "nnnnwwwnn"},
            {"K", "wnnnnnnww"}, {"L", "nnwnnnnww"}, {"M", "wnwnnnnwn"}, {"N", "nnnnwnnww"},
            {"O", "wnnnwnnwn"}, {"P", "nnwnwnnwn"}, {"Q", "nnnnnnwww"}, {"R", "wnnnnnwwn"},
            {"S", "nnwnnnwwn"}, {"T", "nnnnwnwwn"}, {"U", "wwnnnnnnw"}, {"V", "nwwnnnnnw"},
            {"W", "wwwnnnnnn"}, {"X", "nwnnwnnnw"}, {"Y", "wwnnwnnnn"}, {"Z", "nwwnwnnnn"},
            {"-", "nwnnnnwnw"}, {".", "wwnnnnwnn"}, {" ", "nwwnnnwnn"}, {"*", "nwnnwnwnn"},
        };
        for (String[] f : t) {
            TABLA.put(f[0].charAt(0), f[1]);
        }
    }

    private Code39() { }

    /**
     * Devuelve los modulos del codigo: true = barra negra, false = espacio.
     * Barra angosta = 1 modulo, ancha = 3 modulos, separador entre caracteres = 1.
     */
    public static boolean[] modulos(String codigo) {
        String texto = "*" + codigo.toUpperCase() + "*";
        StringBuilder sb = new StringBuilder();
        for (int c = 0; c < texto.length(); c++) {
            String patron = TABLA.get(texto.charAt(c));
            if (patron == null) {
                throw new IllegalArgumentException("Caracter no valido en CODE39: " + texto.charAt(c));
            }
            for (int k = 0; k < 9; k++) {
                char color = (k % 2 == 0) ? '1' : '0';
                int ancho = patron.charAt(k) == 'w' ? 3 : 1;
                for (int a = 0; a < ancho; a++) {
                    sb.append(color);
                }
            }
            if (c < texto.length() - 1) {
                sb.append('0');
            }
        }
        boolean[] r = new boolean[sb.length()];
        for (int k = 0; k < r.length; k++) {
            r[k] = sb.charAt(k) == '1';
        }
        return r;
    }

    /** Para pruebas: cada patron debe tener exactamente 3 elementos anchos. */
    static boolean tablaValida() {
        for (String p : TABLA.values()) {
            int anchos = 0;
            for (char ch : p.toCharArray()) {
                if (ch == 'w') {
                    anchos++;
                }
            }
            if (p.length() != 9 || anchos != 3) {
                return false;
            }
        }
        return TABLA.values().stream().distinct().count() == TABLA.size();
    }
}
