package cuttherope.util;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

public class Pila<T> implements Iterable<T> {
    private static class Nodo<E> {
        final E valor;
        final Nodo<E> abajo;
        Nodo(E valor, Nodo<E> abajo){ this.valor = valor; this.abajo = abajo; }
    }

    private Nodo<T> cima;
    private int tamano;

    public synchronized void push(T valor){
        cima = new Nodo<T>(valor, cima);
        tamano++;
    }

    public synchronized T pop(){
        if(cima == null) throw new NoSuchElementException("la pila esta vacia");
        T valor = cima.valor;
        cima = cima.abajo;
        tamano--;
        return valor;
    }

    public synchronized T peek(){ return cima == null ? null : cima.valor; }

    public synchronized boolean estaVacia(){ return cima == null; }

    public synchronized int tamano(){ return tamano; }

    public synchronized void vaciar(){ cima = null; tamano = 0; }

    @Override
    public synchronized Iterator<T> iterator(){
        List<T> copia = new ArrayList<T>();
        for(Nodo<T> n = cima; n != null; n = n.abajo) copia.add(n.valor);
        return copia.iterator();
    }
}
