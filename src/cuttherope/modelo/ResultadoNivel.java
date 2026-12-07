package cuttherope.modelo;

import java.io.Serializable;

public class ResultadoNivel implements Serializable {
    private static final long serialVersionUID = 1L;

    private EstadoNivel estado = EstadoNivel.BLOQUEADO;
    private int mejoresEstrellas;
    private int mejorPuntaje;
    private double mejorTiempo;
    private int intentos;

    public EstadoNivel getEstado(){ return estado; }
    public int getMejoresEstrellas(){ return mejoresEstrellas; }
    public int getMejorPuntaje(){ return mejorPuntaje; }
    public double getMejorTiempo(){ return mejorTiempo; }
    public int getIntentos(){ return intentos; }

    public void desbloquear(){ if(estado == EstadoNivel.BLOQUEADO) estado = EstadoNivel.DISPONIBLE; }

    public void registrarVictoria(int estrellas, int puntaje, double tiempo){
        estado = EstadoNivel.COMPLETADO;
        intentos++;
        mejoresEstrellas = Math.max(mejoresEstrellas, estrellas);
        mejorPuntaje = Math.max(mejorPuntaje, puntaje);
        if(mejorTiempo == 0 || tiempo < mejorTiempo) mejorTiempo = tiempo;
    }

    public void registrarDerrota(){ intentos++; }
}
