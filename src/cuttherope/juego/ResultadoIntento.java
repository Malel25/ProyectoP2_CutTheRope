package cuttherope.juego;

import java.util.List;

public class ResultadoIntento {
    private final int nivel;
    private final boolean victoria;
    private final int estrellas;
    private final double segundosUsados;
    private final int fallos;
    private final int puntaje;
    private final List<String> cortes;

    public ResultadoIntento(int nivel, boolean victoria, int estrellas, double segundosUsados, int fallos,
                            int puntaje, List<String> cortes){
        this.nivel = nivel;
        this.victoria = victoria;
        this.estrellas = estrellas;
        this.segundosUsados = segundosUsados;
        this.fallos = fallos;
        this.puntaje = puntaje;
        this.cortes = cortes;
    }

    public int getNivel(){ return nivel; }
    public boolean isVictoria(){ return victoria; }
    public int getEstrellas(){ return estrellas; }
    public double getSegundosUsados(){ return segundosUsados; }
    public int getFallos(){ return fallos; }
    public int getPuntaje(){ return puntaje; }
    public List<String> getCortes(){ return cortes; }
}
