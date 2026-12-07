package cuttherope.ui;

import cuttherope.util.Pila;
import javax.swing.JFrame;

public class Navegador {
    private final JFrame ventana;
    private final Pila<Pantalla> pila = new Pila<Pantalla>();

    public Navegador(JFrame ventana){ this.ventana = ventana; }

    public void ir(Pantalla nueva){
        Pantalla actual = pila.peek();
        if(actual != null) actual.ocultar();
        pila.push(nueva);
        mostrarActual();
    }

    public void regresar(){
        if(pila.tamano() <= 1) return;
        Pantalla saliente = pila.pop();
        saliente.ocultar();
        saliente.liberar();
        mostrarActual();
    }

    public void reemplazarTodo(Pantalla nueva){
        while(!pila.estaVacia()){
            Pantalla p = pila.pop();
            p.ocultar();
            p.liberar();
        }
        pila.push(nueva);
        mostrarActual();
    }

    public void liberarTodas(){
        while(!pila.estaVacia()){
            Pantalla p = pila.pop();
            p.ocultar();
            p.liberar();
        }
    }

    public void refrescar(){
        Pantalla p = pila.peek();
        if(p != null) p.mostrar();
    }

    private void mostrarActual(){
        Pantalla p = pila.peek();
        ventana.setContentPane(p);
        p.mostrar();
        ventana.revalidate();
        ventana.repaint();
    }
}
