package cuttherope.juego;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class ColaEventos {
    private final BlockingQueue<EventoJuego> cola = new LinkedBlockingQueue<EventoJuego>();

    public void encolar(EventoJuego e){ cola.offer(e); }

    public EventoJuego tomar(){ return cola.poll(); }

    public void limpiar(){ cola.clear(); }
}
