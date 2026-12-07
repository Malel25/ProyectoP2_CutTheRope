package cuttherope;

import cuttherope.juego.*;
import java.util.Random;

public class PruebaNiveles {
    public static final Object[][][] SOLUCIONES = {
        {{0.0, "A"}},
        {{0.0, "A"}, {0.69, "B"}},
        {{0.0, "A"}, {0.723, "B"}, {1.879, "C"}},
        {{0.0, "A"}, {0.852, "B"}, {2.686, "P"}, {4.268, "C"}},
        {{0.0, "A"}, {0.711, "B"}, {3.123, "P"}, {4.265, "C"}, {5.81, "P"}},
        {{0.0, "A"}, {0.54, "B"}, {0.99, "C"}, {2.075, "P"}, {3.045, "D"}, {4.02, "P"}},
        {{0.0, "A"}, {0.496, "B"}, {0.855, "P"}, {1.342, "C"}, {3.471, "P"}, {5.01, "D"}, {5.407, "P"}},
    };

    static class Salida implements OyenteJuego {
        boolean gano, perdio; int vidasPerdidas; String motivo = ""; int estrellas;
        public void alPerderVida(int v){ vidasPerdidas++; }
        public void alVictoria(ResultadoIntento r){ gano = true; estrellas = r.getEstrellas(); }
        public void alDerrota(String m, ResultadoIntento r){ perdio = true; motivo = m; }
    }

    static Salida simular(int numeroNivel, double[] desfase){
        JuegoCutTheRope juego = new JuegoCutTheRope(CatalogoNiveles.porNumero(numeroNivel), null, new ColaMensajes());
        Salida s = new Salida();
        juego.setOyente(s);
        juego.iniciar();
        Object[][] plan = SOLUCIONES[numeroNivel - 1];
        int siguiente = 0;
        double t = 0;
        while(t < 12 && !s.gano && !s.perdio && s.vidasPerdidas == 0){
            while(siguiente < plan.length && t >= (Double) plan[siguiente][0] + (siguiente == 0 ? 0 : desfase[siguiente]) - 1e-9){
                String a = (String) plan[siguiente][1];
                if(a.equals("P")) juego.reventarActiva(); else juego.cortarPorId(a);
                siguiente++;
            }
            juego.actualizar(JuegoCutTheRope.PASO);
            juego.procesarEventos();
            t += JuegoCutTheRope.PASO;
        }
        return s;
    }

    public static void main(String[] args){
        Random azar = new Random(7);
        double[] sin = new double[10];
        System.out.println("== Solucion nominal en el motor real ==");
        for(int n = 1; n <= 7; n++){
            Salida s = simular(n, sin);
            System.out.println("Nivel " + n + ": " + (s.gano ? "VICTORIA con " + s.estrellas + " estrellas" : "FALLA vidasPerdidas=" + s.vidasPerdidas + " " + s.motivo));
        }
        for(double error : new double[]{0.02, 0.05}){
            System.out.println("== Con error de tiempo aleatorio de +-" + (int) (error * 1000) + " ms en cada accion (300 intentos) ==");
            for(int n = 1; n <= 7; n++){
                int ok = 0;
                for(int k = 0; k < 300; k++){
                    double[] d = new double[10];
                    for(int i = 0; i < d.length; i++) d[i] = (azar.nextDouble() * 2 - 1) * error;
                    if(simular(n, d).gano) ok++;
                }
                System.out.println("Nivel " + n + ": " + ok + "/300 victorias");
            }
        }
    }
}
