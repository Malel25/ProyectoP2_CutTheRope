package cuttherope.modelo;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Partida implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final int NIVELES = 7;
    public static final int MAX_PARTIDAS = 3;

    private final int espacio;
    private final LocalDateTime creada;
    private LocalDateTime ultimoGuardado;
    private int nivelAlcanzado = 1;
    private int puntaje;
    private int vidas = 3;
    private double tiempoJugado;
    private final ResultadoNivel[] niveles = new ResultadoNivel[NIVELES];

    public Partida(int espacio){
        this.espacio = espacio;
        this.creada = LocalDateTime.now();
        this.ultimoGuardado = creada;
        for(int i = 0; i < NIVELES; i++) niveles[i] = new ResultadoNivel();
        niveles[0].desbloquear();
    }

    public int getEspacio(){ return espacio; }
    public LocalDateTime getCreada(){ return creada; }
    public LocalDateTime getUltimoGuardado(){ return ultimoGuardado; }
    public int getNivelAlcanzado(){ return nivelAlcanzado; }
    public int getPuntaje(){ return puntaje; }
    public int getVidas(){ return vidas; }
    public double getTiempoJugado(){ return tiempoJugado; }
    public ResultadoNivel getNivel(int indice){ return niveles[indice]; }

    public void setVidas(int vidas){ this.vidas = vidas; }
    public void sumarTiempo(double segundos){ tiempoJugado += segundos; }
    public void marcarGuardado(){ ultimoGuardado = LocalDateTime.now(); }

    public int registrarVictoria(int indice, int estrellas, int puntajeNivel, double tiempo){
        ResultadoNivel r = niveles[indice];
        int ganancia = Math.max(0, puntajeNivel - r.getMejorPuntaje());
        r.registrarVictoria(estrellas, puntajeNivel, tiempo);
        puntaje += ganancia;
        if(indice + 1 < NIVELES){
            niveles[indice + 1].desbloquear();
            nivelAlcanzado = Math.max(nivelAlcanzado, indice + 2);
        }
        return ganancia;
    }

    public boolean todosCompletados(){
        for(ResultadoNivel r : niveles) if(r.getEstado() != EstadoNivel.COMPLETADO) return false;
        return true;
    }
}
