package cuttherope.hilos;

import cuttherope.juego.JuegoCutTheRope;

public class HiloLogica extends HiloControlado {
    private final JuegoCutTheRope juego;
    private long ultimaMarca = System.nanoTime();

    public HiloLogica(JuegoCutTheRope juego){
        super("hilo-logica");
        this.juego = juego;
    }

    @Override
    protected void ciclo() throws InterruptedException {
        Thread.sleep(4);
        long ahora = System.nanoTime();
        double dt = (ahora - ultimaMarca) / 1e9;
        ultimaMarca = ahora;
        juego.actualizar(dt);
        juego.procesarEventos();
    }

    @Override
    protected void alReanudar(){ ultimaMarca = System.nanoTime(); }
}
