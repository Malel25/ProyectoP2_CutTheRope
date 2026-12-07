package cuttherope.modelo;

import java.awt.Color;

public enum EstadoNivel {
    BLOQUEADO(new Color(0xA79B87), "estado.bloqueado", false),
    DISPONIBLE(new Color(0xF2B705), "estado.disponible", true),
    COMPLETADO(new Color(0x43A047), "estado.completado", true);

    private final Color color;
    private final String claveTexto;
    private final boolean jugable;

    EstadoNivel(Color color, String claveTexto, boolean jugable){
        this.color = color;
        this.claveTexto = claveTexto;
        this.jugable = jugable;
    }

    public Color getColor(){ return color; }
    public String getClaveTexto(){ return claveTexto; }
    public boolean esJugable(){ return jugable; }
}
