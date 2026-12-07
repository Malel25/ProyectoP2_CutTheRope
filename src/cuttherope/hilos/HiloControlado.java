package cuttherope.hilos;

public abstract class HiloControlado extends Thread {
    private volatile boolean activo = true;
    private boolean enPausa;
    private final Object candadoPausa = new Object();

    protected HiloControlado(String nombre){
        super(nombre);
        setDaemon(true);
    }

    protected abstract void ciclo() throws InterruptedException;

    protected void alReanudar(){ }

    @Override
    public final void run(){
        while(activo){
            try{
                esperarSiEstaEnPausa();
                if(!activo) break;
                ciclo();
            }catch(InterruptedException e){
                if(!activo) break;
            }
        }
        alTerminar();
    }

    private void esperarSiEstaEnPausa() throws InterruptedException {
        synchronized(candadoPausa){
            while(enPausa && activo) candadoPausa.wait();
        }
    }

    public void pausar(){
        synchronized(candadoPausa){ enPausa = true; }
    }

    public void reanudar(){
        synchronized(candadoPausa){
            enPausa = false;
            candadoPausa.notifyAll();
        }
        alReanudar();
    }

    public void detener(){
        activo = false;
        reanudar();
        interrupt();
        try{
            if(Thread.currentThread() != this) join(800);
        }catch(InterruptedException e){
            Thread.currentThread().interrupt();
        }
    }

    protected boolean estaActivo(){ return activo; }

    protected void alTerminar(){ }
}
