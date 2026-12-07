package cuttherope.juego.niveles;

import cuttherope.juego.*;

public class Nivel5 extends Nivel {
    public Nivel5(){ super(5, Dificultad.DIFICIL, 60); }

    @Override
    public Escenario construir(){
        Escenario e = new Escenario(new Caramelo(314, 246), new Personaje(183, 498));
        colgar(e, "A", 203, 100, 0);
        colgar(e, "B", 407, 100, 0);
        colgar(e, "C", 512, 115, 45);
        e.agregar(new Burbuja(537, 380));
        e.agregar(new Burbuja(357, 414));
        e.agregar(new Estrella(409, 273));
        e.agregar(new Estrella(630, 201));
        e.agregar(new Estrella(252, 334));
        e.agregar(new ObstaculoFijo(330, 470, 450, 494));
        e.agregar(new ObstaculoFijo(540, 452, 640, 476));
        e.agregar(new Picos(560, 44, 700, 68, true));
        e.agregar(new Picos(250, 510, 420, 532, false));
        e.agregar(new Picos(470, 510, 700, 532, false));
        e.agregar(new ObstaculoMovil(391, 272, false, 55, 2.8, 0.55, -1));
        e.agregar(new ObstaculoMovil(548, 273, true, 55, 2.8, 1.75, -1));
        e.agregar(new ObstaculoMovil(246, 358, false, 75, 2.4, 5.05, 1));
        return e;
    }
}
