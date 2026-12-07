package cuttherope.audio;

public enum EfectoSonido {
    CLIC(70, 900),
    ACIERTO(90, 660, 880, 1175),
    FALLO(140, 330, 247, 165),
    VICTORIA(130, 523, 659, 784, 1047, 1319),
    CORTE(45, 1400, 900, 500),
    BURBUJA(60, 500, 750);

    private final int msPorNota;
    private final int[] frecuencias;
    private short[] cache;

    EfectoSonido(int msPorNota, int... frecuencias){
        this.msPorNota = msPorNota;
        this.frecuencias = frecuencias;
    }

    public synchronized short[] sintetizar(){
        if(cache != null) return cache;
        int porNota = Pista.HZ * msPorNota / 1000;
        cache = new short[porNota * frecuencias.length];
        for(int n = 0; n < frecuencias.length; n++){
            for(int i = 0; i < porNota; i++){
                double caida = 1.0 - (double) i / porNota;
                double s = Math.sin(2 * Math.PI * frecuencias[n] * i / Pista.HZ) * caida * 0.5;
                cache[n * porNota + i] = (short) (s * 32000);
            }
        }
        return cache;
    }
}
