package cuttherope.juego;

public class Corte {
    private final String idCuerda;
    private final double segundos;
    private final double x;
    private final double y;

    public Corte(String idCuerda, double segundos, double x, double y){
        this.idCuerda = idCuerda;
        this.segundos = segundos;
        this.x = x;
        this.y = y;
    }

    public String getIdCuerda(){ return idCuerda; }
    public double getSegundos(){ return segundos; }
    public double getX(){ return x; }
    public double getY(){ return y; }
}
