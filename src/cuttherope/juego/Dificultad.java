package cuttherope.juego;

import java.awt.Color;

public enum Dificultad {
    MUY_FACIL("dif.muyfacil", 1.0, new Color(0x7CB342)),
    FACIL("dif.facil", 1.0, new Color(0xAED581)),
    MEDIA("dif.media", 1.2, new Color(0xF2B705)),
    DIFICIL("dif.dificil", 1.5, new Color(0xFB8C00)),
    MUY_DIFICIL("dif.muydificil", 2.0, new Color(0xE53935));

    private final String claveTexto;
    private final double multiplicador;
    private final Color color;

    Dificultad(String claveTexto, double multiplicador, Color color){
        this.claveTexto = claveTexto;
        this.multiplicador = multiplicador;
        this.color = color;
    }

    public String getClaveTexto(){ return claveTexto; }
    public double getMultiplicador(){ return multiplicador; }
    public Color getColor(){ return color; }
}
