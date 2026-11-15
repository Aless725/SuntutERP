package com.suntur.util;

import java.util.regex.Pattern;

/** Validaciones de formato compartidas por los servicios (DNI, correo, teléfono y texto vacío). */
public final class Validaciones {

    public static final Pattern DNI = Pattern.compile("\\d{8}");
    public static final Pattern CORREO = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    public static final Pattern TELEFONO = Pattern.compile("\\d{7,15}");

    private Validaciones() {
    }

    public static boolean esVacio(String s) {
        return s == null || s.isBlank();
    }
}
