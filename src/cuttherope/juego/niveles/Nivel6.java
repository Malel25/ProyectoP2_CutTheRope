package cuttherope.juego.niveles;

import cuttherope.juego.*;

public class Nivel6 extends Nivel {
    public Nivel6(){ super(6, Dificultad.MUY_DIFICIL, 55); }

    @Override
    public Escenario construir(){
        Escenario e = new Escenario(new Caramelo(332, 241), new Personaje(126, 498));
        colgar(e, "A", 193, 100, 0);
        colgar(e, "B", 453, 100, 0);
        colgar(e, "C", 493, 111, 57);
        colgar(e, "D", 491, 152, 54);
        e.agregar(new Burbuja(608, 386));
        e.agregar(new Burbuja(325, 403));
        e.agregar(new Estrella(440, 285));
        e.agregar(new Estrella(641, 258));
        e.agregar(new Estrella(193, 313));
        e.agregar(new ObstaculoFijo(300, 452, 400, 476));
        e.agregar(new ObstaculoFijo(520, 452, 620, 476));
        e.agregar(new Picos(90, 44, 260, 68, true));
        e.agregar(new Picos(200, 510, 420, 532, false));
        e.agregar(new Picos(470, 510, 700, 532, false));
        e.agregar(new ObstaculoMovil(472, 286, false, 55, 2.4, 0.7, -1));
        e.agregar(new ObstaculoMovil(242, 316, false, 55, 3.6, 3.7, -1));
        e.agregar(new ObstaculoMovil(145, 258, true, 65, 3.6, 4.75, -1));
        return e;
    }
}
