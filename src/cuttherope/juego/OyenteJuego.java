package cuttherope.juego;

public interface OyenteJuego {
    void alPerderVida(int vidasRestantes);
    void alVictoria(ResultadoIntento resultado);
    void alDerrota(String claveMotivo, ResultadoIntento resultado);
}
