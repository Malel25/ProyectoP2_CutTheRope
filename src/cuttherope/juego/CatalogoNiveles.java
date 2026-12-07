package cuttherope.juego;

import cuttherope.juego.niveles.Nivel1;
import cuttherope.juego.niveles.Nivel2;
import cuttherope.juego.niveles.Nivel3;
import cuttherope.juego.niveles.Nivel4;
import cuttherope.juego.niveles.Nivel5;
import cuttherope.juego.niveles.Nivel6;
import cuttherope.juego.niveles.Nivel7;

public final class CatalogoNiveles {
    private static final Nivel[] TODOS = {
        new Nivel1(), new Nivel2(), new Nivel3(), new Nivel4(), new Nivel5(), new Nivel6(), new Nivel7()
    };

    private CatalogoNiveles(){ }

    public static int cantidad(){ return TODOS.length; }

    public static Nivel porNumero(int numero){ return TODOS[numero - 1]; }
}
