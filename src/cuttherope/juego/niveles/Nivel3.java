package cuttherope.juego.niveles;

import cuttherope.juego.*;

public class Nivel3 extends Nivel {
    public Nivel3(){ super(3, Dificultad.MEDIA, 70); }

    @Override
    public Escenario construir(){
        Escenario e = new Escenario(new Caramelo(345, 244), new Personaje(222, 498));
        colgar(e, "A", 212, 100, 0);
        colgar(e, "B", 481, 100, 0);
        colgar(e, "C", 448, 201, 59);
        e.agregar(new Estrella(441, 294));
        e.agregar(new Estrella(513, 359));
        e.agregar(new Estrella(312, 352));
        e.agregar(new ObstaculoFijo(120, 318, 260, 342));
        e.agregar(new ObstaculoFijo(440, 452, 570, 476));
        return e;
    }
}
