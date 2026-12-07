package cuttherope.juego;

public class EventoJuego {
    private final TipoEvento tipo;
    private final double x;
    private final double y;

    public EventoJuego(TipoEvento tipo, double x, double y){
        this.tipo = tipo;
        this.x = x;
        this.y = y;
    }

    public TipoEvento getTipo(){ return tipo; }
    public double getX(){ return x; }
    public double getY(){ return y; }
}
