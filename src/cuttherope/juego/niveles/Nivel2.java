package cuttherope.juego.niveles;

import cuttherope.juego.*;

public class Nivel2 extends Nivel {
    public Nivel2(){ super(2, Dificultad.FACIL, 80); }

    @Override
    public Escenario construir(){
        Escenario e = new Escenario(new Caramelo(360, 262), new Personaje(677, 498));
        colgar(e, "A", 240, 100, 0);
        colgar(e, "B", 500, 100, 0);
        e.agregar(new Estrella(453, 309));
        e.agregar(new Estrella(608, 371));
        e.agregar(new ObstaculoFijo(300, 404, 420, 428));
        return e;
    }
}
