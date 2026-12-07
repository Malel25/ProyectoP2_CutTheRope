package cuttherope.modelo;

import java.io.Serializable;
import java.time.LocalDateTime;

public class RegistroHistorial implements Serializable {
    private static final long serialVersionUID = 1L;

    private final LocalDateTime fecha = LocalDateTime.now();
    private final int nivel;
    private final boolean victoria;
    private final int estrellas;
    private final int puntaje;
    private final double segundos;

    public RegistroHistorial(int nivel, boolean victoria, int estrellas, int puntaje, double segundos){
        this.nivel = nivel;
        this.victoria = victoria;
        this.estrellas = estrellas;
        this.puntaje = puntaje;
        this.segundos = segundos;
    }

    public LocalDateTime getFecha(){ return fecha; }
    public int getNivel(){ return nivel; }
    public boolean isVictoria(){ return victoria; }
    public int getEstrellas(){ return estrellas; }
    public int getPuntaje(){ return puntaje; }
    public double getSegundos(){ return segundos; }
}
