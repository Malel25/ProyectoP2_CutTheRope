package cuttherope.juego;

import java.util.ArrayList;
import java.util.List;

public class Escenario {
    private final Caramelo caramelo;
    private final Personaje personaje;
    final List<Gancho> ganchos = new ArrayList<Gancho>();
    final List<Cuerda> cuerdas = new ArrayList<Cuerda>();
    final List<Estrella> estrellas = new ArrayList<Estrella>();
    final List<Burbuja> burbujas = new ArrayList<Burbuja>();
    final List<Obstaculo> obstaculos = new ArrayList<Obstaculo>();

    public Escenario(Caramelo caramelo, Personaje personaje){
        this.caramelo = caramelo;
        this.personaje = personaje;
    }

    public Caramelo getCaramelo(){ return caramelo; }
    public Personaje getPersonaje(){ return personaje; }
    public List<Cuerda> getCuerdas(){ return cuerdas; }
    public List<Estrella> getEstrellas(){ return estrellas; }
    public List<Burbuja> getBurbujas(){ return burbujas; }
    public List<Obstaculo> getObstaculos(){ return obstaculos; }

    public void agregar(Estrella e){ estrellas.add(e); }
    public void agregar(Burbuja b){ burbujas.add(b); }
    public void agregar(Obstaculo o){ obstaculos.add(o); }

    public int estrellasRecogidas(){
        int n = 0;
        for(Estrella e : estrellas) if(e.isRecogida()) n++;
        return n;
    }

    public void actualizarGeometria(){
        for(Cuerda c : cuerdas) c.actualizarGeometria(caramelo);
    }

    public List<Dibujable> enOrdenDeDibujo(){
        List<Dibujable> lista = new ArrayList<Dibujable>();
        lista.addAll(obstaculos);
        lista.addAll(cuerdas);
        lista.addAll(ganchos);
        lista.addAll(estrellas);
        lista.add(personaje);
        lista.add(caramelo);
        lista.addAll(burbujas);
        return lista;
    }
}
