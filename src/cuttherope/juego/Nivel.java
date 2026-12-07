package cuttherope.juego;

import cuttherope.audio.Pista;

public abstract class Nivel {
    private final int numero;
    private final Dificultad dificultad;
    private final int tiempoLimite;

    protected Nivel(int numero, Dificultad dificultad, int tiempoLimite){
        this.numero = numero;
        this.dificultad = dificultad;
        this.tiempoLimite = tiempoLimite;
    }

    public int getNumero(){ return numero; }
    public Dificultad getDificultad(){ return dificultad; }
    public int getTiempoLimite(){ return tiempoLimite; }
    public String getClaveNombre(){ return "nivel." + numero; }

    public Pista getPista(){ return Pista.deNivel(numero); }

    public abstract Escenario construir();

    public int puntajeFinal(int estrellas, double segundosRestantes, int fallos){
        double bruto = 500 + estrellas * 300 + segundosRestantes * 5 - fallos * 100;
        return (int) Math.max(100, bruto * dificultad.getMultiplicador());
    }

    protected Cuerda colgar(Escenario e, String id, double ax, double ay, double holgura){
        Gancho gancho = new Gancho(ax, ay);
        double largo = Math.hypot(ax - e.getCaramelo().getX(), ay - e.getCaramelo().getY()) + holgura;
        Cuerda cuerda = new Cuerda(id, gancho, largo);
        e.ganchos.add(gancho);
        e.cuerdas.add(cuerda);
        return cuerda;
    }
}
