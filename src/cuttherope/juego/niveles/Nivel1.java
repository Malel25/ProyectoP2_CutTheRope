package cuttherope.juego.niveles;

import cuttherope.juego.*;

public class Nivel1 extends Nivel {
    public Nivel1(){ super(1, Dificultad.MUY_FACIL, 90); }

    @Override
    public Escenario construir(){
        Escenario e = new Escenario(new Caramelo(360, 260), new Personaje(360, 498));
        colgar(e, "A", 360, 110, 0);
        e.agregar(new Estrella(360, 372));
        return e;
    }
}
