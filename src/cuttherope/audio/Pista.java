package cuttherope.audio;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import cuttherope.util.Textos;

public enum Pista {
    MENU_ALEGRE("Alegre", 112, Escala.PENTA_MAYOR, 11, false),
    MENU_CALMA("Calma", 84, Escala.LIDIA, 23, false),
    MAPA_AVENTURA("Aventura", 104, Escala.MAYOR, 37, false),
    MAPA_SUENO("Sueno", 76, Escala.PENTA_MENOR, 41, false),
    MENU_JUGUETON("Juguetona", 126, Escala.DORICA, 53, false),
    MAPA_BRISA("Brisa", 92, Escala.PENTA_MAYOR, 67, false),
    NIVEL_1("Nivel 1", 100, Escala.PENTA_MAYOR, 101, true),
    NIVEL_2("Nivel 2", 108, Escala.MAYOR, 102, true),
    NIVEL_3("Nivel 3", 116, Escala.LIDIA, 103, true),
    NIVEL_4("Nivel 4", 124, Escala.DORICA, 104, true),
    NIVEL_5("Nivel 5", 132, Escala.PENTA_MENOR, 105, true),
    NIVEL_6("Nivel 6", 140, Escala.BLUES, 106, true),
    NIVEL_7("Nivel 7", 150, Escala.BLUES, 107, true);

    public enum Escala {
        PENTA_MAYOR(0, 2, 4, 7, 9),
        PENTA_MENOR(0, 3, 5, 7, 10),
        MAYOR(0, 2, 4, 5, 7, 9, 11),
        DORICA(0, 2, 3, 5, 7, 9, 10),
        LIDIA(0, 2, 4, 6, 7, 9, 11),
        BLUES(0, 3, 5, 6, 7, 10);

        private final int[] grados;
        Escala(int... grados){ this.grados = grados; }
        int notasPorOctava(){ return grados.length; }
        int semitonos(int indice){
            int octava = Math.floorDiv(indice, grados.length);
            int grado = Math.floorMod(indice, grados.length);
            return grados[grado] + 12 * octava;
        }
    }

    public static final int HZ = 22050;
    private static final int PASOS = 32;

    private final String nombre;
    private final int bpm;
    private final Escala escala;
    private final long semilla;
    private final boolean deNivel;
    private short[] cache;

    Pista(String nombre, int bpm, Escala escala, long semilla, boolean deNivel){
        this.nombre = nombre;
        this.bpm = bpm;
        this.escala = escala;
        this.semilla = semilla;
        this.deNivel = deNivel;
    }

    public String getNombre(){ return Textos.t("pista." + name().toLowerCase()); }
    public boolean esDeNivel(){ return deNivel; }

    public static Pista deNivel(int numero){ return valueOf("NIVEL_" + numero); }

    public static List<Pista> seleccionables(){
        List<Pista> lista = new ArrayList<Pista>();
        for(Pista p : values()) if(!p.deNivel) lista.add(p);
        return lista;
    }

    @Override
    public String toString(){ return getNombre(); }

    public synchronized short[] sintetizar(){
        if(cache != null) return cache;
        int muestrasPaso = (int) (HZ * 60.0 / bpm / 2);
        double[] mezcla = new double[muestrasPaso * PASOS];
        Random azar = new Random(semilla);
        int indice = escala.notasPorOctava();
        for(int paso = 0; paso < PASOS; paso++){
            indice = Math.max(0, Math.min(escala.notasPorOctava() * 2, indice + azar.nextInt(5) - 2));
            if(azar.nextInt(6) != 0){
                nota(mezcla, paso * muestrasPaso, muestrasPaso, midiAHz(57 + escala.semitonos(indice)), 0.22);
            }
            if(paso % 8 == 0){
                nota(mezcla, paso * muestrasPaso, muestrasPaso * 4, midiAHz(45 + escala.semitonos(0)), 0.18);
            }
        }
        cache = new short[mezcla.length];
        for(int i = 0; i < mezcla.length; i++){
            cache[i] = (short) (Math.max(-1, Math.min(1, mezcla[i])) * 32000);
        }
        return cache;
    }

    private static double midiAHz(int midi){ return 440.0 * Math.pow(2, (midi - 69) / 12.0); }

    private static void nota(double[] destino, int inicio, int largo, double hz, double volumen){
        for(int i = 0; i < largo && inicio + i < destino.length; i++){
            double t = i / (double) HZ;
            double ataque = Math.min(1, i / 200.0);
            double caida = Math.exp(-3.0 * i / largo);
            double onda = Math.sin(2 * Math.PI * hz * t) + 0.3 * Math.sin(4 * Math.PI * hz * t);
            destino[inicio + i] += onda * ataque * caida * volumen;
        }
    }
}
