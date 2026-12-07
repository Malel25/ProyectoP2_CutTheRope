package cuttherope.hilos;

import cuttherope.juego.JuegoCutTheRope;

public class HiloTemporizador extends HiloControlado {
    private final JuegoCutTheRope juego;
    private long ultimaMarca = System.nanoTime();

    public HiloTemporizador(JuegoCutTheRope juego){
        super("hilo-temporizador");
        this.juego = juego;
    }

    @Override
    protected void ciclo() throws InterruptedException {
        Thread.sleep(100);
        long ahora = System.nanoTime();
        double segundos = (ahora - ultimaMarca) / 1e9;
        ultimaMarca = ahora;
        juego.restarTiempo(segundos);
    }

    @Override
    protected void alReanudar(){ ultimaMarca = System.nanoTime(); }
}
