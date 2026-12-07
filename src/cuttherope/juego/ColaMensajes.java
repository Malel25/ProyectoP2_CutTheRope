package cuttherope.juego;

import java.util.ArrayDeque;
import java.util.Deque;

public class ColaMensajes {
    private static final long DURACION_MS = 2200;
    private static final int MAXIMO = 6;

    private final Deque<String> pendientes = new ArrayDeque<String>();
    private String actual;
    private long venceEn;

    public synchronized void agregar(String texto){
        if(texto != null && pendientes.size() < MAXIMO) pendientes.addLast(texto);
    }

    public synchronized String actual(){
        long ahora = System.currentTimeMillis();
        if(actual != null && ahora >= venceEn) actual = null;
        if(actual == null && !pendientes.isEmpty()){
            actual = pendientes.pollFirst();
            venceEn = ahora + DURACION_MS;
        }
        return actual;
    }

    public synchronized void limpiar(){
        pendientes.clear();
        actual = null;
    }
}
