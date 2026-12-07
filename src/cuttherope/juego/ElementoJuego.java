package cuttherope.juego;

public abstract class ElementoJuego implements Dibujable {
    protected double x;
    protected double y;

    protected ElementoJuego(double x, double y){
        this.x = x;
        this.y = y;
    }

    public double getX(){ return x; }
    public double getY(){ return y; }

    public void actualizar(double reloj){ }

    protected double distanciaA(double px, double py){ return Math.hypot(x - px, y - py); }
}
