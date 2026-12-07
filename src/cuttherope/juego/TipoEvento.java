package cuttherope.juego;

import cuttherope.audio.EfectoSonido;

public enum TipoEvento {
    CLIC(null, 0, false, false, null),
    TRAZO(null, 0, false, false, null),
    CORTE(EfectoSonido.CORTE, 0, false, false, null),
    ESTRELLA(EfectoSonido.ACIERTO, 300, false, false, "msg.estrella"),
    BURBUJA_ENTRA(EfectoSonido.BURBUJA, 0, false, false, "msg.burbuja"),
    BURBUJA_REVIENTA(EfectoSonido.BURBUJA, 0, false, false, null),
    REBOTE(EfectoSonido.CLIC, 0, false, false, null),
    PICO(EfectoSonido.FALLO, 0, true, false, "msg.pico"),
    CAIDA(EfectoSonido.FALLO, 0, true, false, "msg.caida"),
    TIEMPO(EfectoSonido.FALLO, 0, false, true, "msg.tiempo"),
    META(EfectoSonido.VICTORIA, 0, false, true, null);

    private final EfectoSonido efecto;
    private final int puntos;
    private final boolean quitaVida;
    private final boolean terminaNivel;
    private final String claveMensaje;

    TipoEvento(EfectoSonido efecto, int puntos, boolean quitaVida, boolean terminaNivel, String claveMensaje){
        this.efecto = efecto;
        this.puntos = puntos;
        this.quitaVida = quitaVida;
        this.terminaNivel = terminaNivel;
        this.claveMensaje = claveMensaje;
    }

    public EfectoSonido getEfecto(){ return efecto; }
    public int getPuntos(){ return puntos; }
    public boolean quitaVida(){ return quitaVida; }
    public boolean terminaNivel(){ return terminaNivel; }
    public String getClaveMensaje(){ return claveMensaje; }
}
