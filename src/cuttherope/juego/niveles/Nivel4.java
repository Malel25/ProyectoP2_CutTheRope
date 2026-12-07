package cuttherope.juego.niveles;

import cuttherope.juego.*;

public class Nivel4 extends Nivel {
    public Nivel4(){ super(4, Dificultad.DIFICIL, 70); }

    @Override
    public Escenario construir(){
        Escenario e = new Escenario(new Caramelo(348, 285), new Personaje(194, 498));
        colgar(e, "A", 223, 100, 0);
        colgar(e, "B", 448, 100, 0);
        colgar(e, "C", 501, 137, 60);
        e.agregar(new Burbuja(562, 375));
        e.agregar(new Estrella(431, 310));
        e.agregar(new Estrella(646, 192));
        e.agregar(new Estrella(260, 329));
        e.agregar(new ObstaculoFijo(60, 412, 150, 436));
        e.agregar(new ObstaculoFijo(400, 468, 520, 492));
        e.agregar(new ObstaculoMovil(625, 380, false, 65, 2.8, 3.55, 1));
        e.agregar(new ObstaculoMovil(260, 359, false, 75, 2.4, 4.6, 1));
        return e;
    }
}
