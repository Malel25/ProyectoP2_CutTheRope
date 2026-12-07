package cuttherope.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class Formato {
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Formato(){ }

    public static String fecha(LocalDateTime f){ return f == null ? "-" : FECHA.format(f); }

    public static String tiempo(double segundos){
        int total = (int) Math.max(0, Math.round(segundos));
        int h = total / 3600, m = (total % 3600) / 60, s = total % 60;
        return h > 0 ? String.format("%d:%02d:%02d", h, m, s) : String.format("%02d:%02d", m, s);
    }
}
