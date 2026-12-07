package cuttherope.juego.niveles;

import cuttherope.juego.*;

public class Nivel7 extends Nivel {
    public Nivel7(){ super(7, Dificultad.MUY_DIFICIL, 50); }

    @Override
    public Escenario construir(){
        Escenario e = new Escenario(new Caramelo(315, 247), new Personaje(670, 498));
        colgar(e, "A", 198, 100, 0);
        colgar(e, "B", 409, 100, 0);
        colgar(e, "C", 382, 170, 36);
        colgar(e, "D", 456, 182, 40);
        e.agregar(new Burbuja(456, 286));
        e.agregar(new Burbuja(410, 372));
        e.agregar(new Burbuja(652, 279));
        e.agregar(new Estrella(369, 270));
        e.agregar(new Estrella(340, 179));
        e.agregar(new Estrella(527, 364));
        e.agregar(new ObstaculoFijo(440, 452, 560, 476));
        e.agregar(new ObstaculoFijo(520, 150, 600, 174));
        e.agregar(new Picos(250, 44, 430, 66, true));
        e.agregar(new Picos(20, 510, 590, 532, false));
        e.agregar(new Picos(440, 430, 560, 452, false));
        e.agregar(new Picos(520, 174, 600, 196, true));
        e.agregar(new ObstaculoMovil(277, 146, true, 55, 2.4, 3.3, -1));
        e.agregar(new ObstaculoMovil(350, 391, false, 55, 3.6, 4.3, 1));
        e.agregar(new ObstaculoMovil(591, 218, true, 75, 2.4, 5.5, -1));
        return e;
    }
}
