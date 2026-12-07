package cuttherope.juego;

public abstract class JuegoBase implements Dibujable {
    protected final Object candado = new Object();
    protected boolean pausado;
    protected boolean terminado;

    public abstract void iniciar();
    public abstract void actualizar(double segundos);
    public abstract boolean verificarVictoria();

    public void pausar(){ synchronized(candado){ pausado = true; } }
    public void reanudar(){ synchronized(candado){ pausado = false; } }
    public boolean isTerminado(){ synchronized(candado){ return terminado; } }
    public boolean isPausado(){ synchronized(candado){ return pausado; } }
}
