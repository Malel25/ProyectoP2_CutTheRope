package cuttherope.hilos;

public class HiloGuardado extends HiloControlado {
    private final Runnable tareaGuardar;
    private final int intervaloSegundos;
    private int transcurrido;

    public HiloGuardado(Runnable tareaGuardar, int intervaloSegundos){
        super("hilo-guardado");
        this.tareaGuardar = tareaGuardar;
        this.intervaloSegundos = intervaloSegundos;
    }

    @Override
    protected void ciclo() throws InterruptedException {
        Thread.sleep(1000);
        transcurrido++;
        if(transcurrido >= intervaloSegundos){
            transcurrido = 0;
            tareaGuardar.run();
        }
    }
}
