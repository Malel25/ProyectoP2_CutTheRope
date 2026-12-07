package cuttherope.modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Estadisticas implements Serializable {
    private static final long serialVersionUID = 1L;

    private int intentosJugados;
    private int nivelesCompletados;
    private double segundosVictorias;
    private double tiempoTotal;
    private int puntajeGeneral;
    private final List<RegistroHistorial> historial = new ArrayList<RegistroHistorial>();

    public int getIntentosJugados(){ return intentosJugados; }
    public int getNivelesCompletados(){ return nivelesCompletados; }
    public double getTiempoTotal(){ return tiempoTotal; }
    public int getPuntajeGeneral(){ return puntajeGeneral; }
    public List<RegistroHistorial> getHistorial(){ return historial; }

    public double getTiempoPromedioNivel(){
        return nivelesCompletados == 0 ? 0 : segundosVictorias / nivelesCompletados;
    }

    public void registrarIntento(RegistroHistorial r, int ganancia){
        intentosJugados++;
        if(r.isVictoria()){
            nivelesCompletados++;
            segundosVictorias += r.getSegundos();
        }
        puntajeGeneral += ganancia;
        historial.add(r);
        while(historial.size() > 50) historial.remove(0);
    }

    public void sumarTiempo(double segundos){ tiempoTotal += segundos; }
}
